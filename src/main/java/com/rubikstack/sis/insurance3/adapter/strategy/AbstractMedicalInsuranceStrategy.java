package com.rubikstack.sis.insurance3.adapter.strategy;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.service.MedicalLogService;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.common.validation.HisRequestValidator;
import com.rubikstack.sis.insurance3.common.validation.ValidationResult;
import com.rubikstack.sis.insurance3.infrastructure.cache.MedicalCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;

@Slf4j
public abstract class AbstractMedicalInsuranceStrategy implements MedicalInsuranceStrategy {

    protected final Map<String, Function<HisRequestDTO, MedicalResponseVO>> transactionHandlers = new HashMap<>();

    @Autowired
    protected MedicalLogService logService;

    @Autowired
    protected MedicalCacheService cacheService;

    @Autowired
    protected HisRequestValidator hisRequestValidator;
    /**
     * 初始化交易处理器映射
     */
    protected void initTransactionHandlers() {
        // 结算相关
        registerHandler("PRE_SETTLEMENT", this::preSettlement);
        registerHandler("SETTLEMENT", this::settlement);
        registerHandler("CANCEL_SETTLEMENT", this::cancelSettlement);
        registerHandler("BATCH_SETTLEMENT", this::batchSettlement);

        // 查询相关
        registerHandler("QUERY_SETTLEMENT", this::querySettlement);
        registerHandler("QUERY_PATIENT", this::queryPatient);
        registerHandler("QUERY_MEDICAL_ITEMS", this::queryMedicalItems);
        registerHandler("QUERY_REIMBURSEMENT", this::queryReimbursement);

        // 对账相关
        registerHandler("RECONCILIATION", this::reconciliation);
        registerHandler("DOWNLOAD_RECONCILIATION", this::downloadReconciliation);
        registerHandler("UPLOAD_RECONCILIATION", this::uploadReconciliation);

        // 下载相关
        registerHandler("DOWNLOAD_POLICY", this::downloadPolicy);
        registerHandler("DOWNLOAD_RATE", this::downloadRate);
        registerHandler("DOWNLOAD_ITEMS", this::downloadItems);
        registerHandler("DOWNLOAD_FORM", this::downloadForm);

        // 上传相关
        registerHandler("UPLOAD_MEDICAL_RECORD", this::uploadMedicalRecord);
        registerHandler("UPLOAD_PRESCRIPTION", this::uploadPrescription);
        registerHandler("UPLOAD_REPORT", this::uploadReport);
        registerHandler("UPLOAD_IMAGE", this::uploadImage);

        // 备案相关
        registerHandler("RECORD_PATIENT", this::recordPatient);
        registerHandler("RECORD_HOSPITALIZATION", this::recordHospitalization);
        registerHandler("RECORD_SPECIAL_DISEASE", this::recordSpecialDisease);
        registerHandler("RECORD_TRANSFER", this::recordTransfer);

        // 其他业务
        registerHandler("VERIFY_CARD", this::verifyCard);
        registerHandler("CHANGE_PATIENT_INFO", this::changePatientInfo);
        registerHandler("APPLY_REFUND", this::applyRefund);
        registerHandler("CONFIRM_REFUND", this::confirmRefund);

        // 注册更多处理器...
    }

    /**
     * 注册交易处理器
     */
    protected void registerHandler(String transactionType, Function<HisRequestDTO, MedicalResponseVO> handler) {
        transactionHandlers.put(transactionType.toUpperCase(), handler);
    }

    /**
     * 执行交易 - 通用模板方法
     */
    @Override
    public MedicalResponseVO executeTransaction(String transactionType, HisRequestDTO request) {
        String normalizedType = transactionType.toUpperCase();
        String requestId = generateRequestId();

        // 1. 交易前通用处理
        MedicalResponseVO preCheckResult = beforeTransaction(request, normalizedType, requestId);
        if (preCheckResult != null) {
            return preCheckResult;
        }

        Function<HisRequestDTO, MedicalResponseVO> handler = transactionHandlers.get(normalizedType);
        if (handler == null) {
            throw new MedicalInsuranceException("HANDLER_NOT_FOUND",
                    "未找到交易类型对应的处理器: " + transactionType);
        }

        try {
            // 2. 执行具体交易
            MedicalResponseVO response = handler.apply(request);

            // 3. 交易后通用处理
            afterTransaction(request, response, normalizedType, requestId);

            return response;

        } catch (MedicalInsuranceException e) {
            // 4. 业务异常处理
            return handleBusinessException(e, request, normalizedType, requestId);
        } catch (Exception e) {
            // 5. 系统异常处理
            return handleSystemException(e, request, normalizedType, requestId);
        }
    }

    /**
     * 交易前通用处理
     */
    protected MedicalResponseVO beforeTransaction(HisRequestDTO request, String transactionType, String requestId) {
        try {
            // 1. 省份特有参数校验
            ValidationResult provinceValidation = validateProvinceSpecificRules(request, transactionType);
            if (!provinceValidation.isValid()) {
                log.warn("省份特有参数校验失败 - province: {}, type: {}, errors: {}",
                        getPatientTypeCode(), transactionType, provinceValidation.getErrorMessages());
                return buildValidationErrorResponse(provinceValidation, requestId);
            }

            // 2. 重复交易检查
            if (isDuplicateTransaction(request, transactionType)) {
                log.warn("检测到重复交易 - province: {}, hisOrderNo: {}, type: {}",
                        getPatientTypeCode(), request.getHisOrderNo(), transactionType);
                return buildDuplicateTransactionResponse(request, requestId);
            }

            // 3. 业务状态检查（如取消结算需要原交易存在）
            MedicalResponseVO statusCheckResult = checkBusinessStatus(request, transactionType);
            if (statusCheckResult != null && !statusCheckResult.getSuccess()) {
                return statusCheckResult;
            }

            return null;

        } catch (Exception e) {
            log.error("交易前处理异常", e);
            return buildSystemErrorResponse("交易前处理异常", requestId);
        }
    }

    /**
     * 交易后通用处理
     */
    protected void afterTransaction(HisRequestDTO request, MedicalResponseVO response,
                                    String transactionType, String requestId) {
        try {
            // 1. 记录交易结果
            logTransactionResult(request, response, transactionType, requestId);

            // 2. 更新业务状态
            updateBusinessStatus(request, response, transactionType);

            // 3. 触发后续处理（如消息通知）
            triggerPostProcessing(request, response, transactionType);

        } catch (Exception e) {
            log.error("交易后处理异常", e);
            // 不影响主流程，只记录日志
        }
    }

    /**
     * 处理业务异常
     */
    protected MedicalResponseVO handleBusinessException(MedicalInsuranceException e,
                                                        HisRequestDTO request,
                                                        String transactionType,
                                                        String requestId) {
        log.warn("医保业务异常 - province: {}, type: {}, hisOrderNo: {}, error: {}",
                getPatientTypeCode(), transactionType, request.getHisOrderNo(), e.getMessage());

        return buildErrorResponse(e.getCode(), e.getMessage(), requestId)
                .withExtendInfo("province", getProvinceName())
                .withExtendInfo("transactionType", transactionType)
                .withExtendInfo("hisOrderNo", request.getHisOrderNo());
    }

    /**
     * 处理系统异常
     */
    protected MedicalResponseVO handleSystemException(Exception e,
                                                      HisRequestDTO request,
                                                      String transactionType,
                                                      String requestId) {
        log.error("医保系统异常 - province: {}, type: {}, hisOrderNo: {}",
                getPatientTypeCode(), transactionType, request.getHisOrderNo(), e);

        return buildSystemErrorResponse("系统处理异常", requestId)
                .withExtendInfo("province", getProvinceName())
                .withExtendInfo("transactionType", transactionType)
                .withExtendInfo("hisOrderNo", request.getHisOrderNo())
                .withExtendInfo("suggestion", "请记录请求ID并联系技术支持");
    }

    /**
     * 省份特有规则校验（由子类实现）
     */
    protected abstract ValidationResult validateProvinceSpecificRules(HisRequestDTO request, String transactionType);

    /**
     * 检查业务状态（由子类实现）
     */
    protected abstract MedicalResponseVO checkBusinessStatus(HisRequestDTO request, String transactionType);

    /**
     * 更新业务状态（由子类实现）
     */
    protected abstract void updateBusinessStatus(HisRequestDTO request, MedicalResponseVO response, String transactionType);

    /**
     * 获取省份名称（由子类实现）
     */
    protected abstract String getProvinceName();

    // ========== 通用交易处理器（子类可以重写） ==========

    /**
     * 处理预结算 - 通用模板
     */
    protected MedicalResponseVO handlePreSettlement(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "预结算功能未实现");
    }

    /**
     * 处理结算 - 通用模板
     */
    protected MedicalResponseVO handleSettlement(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "结算功能未实现");
    }

    /**
     * 处理取消结算 - 通用模板
     */
    protected MedicalResponseVO handleCancelSettlement(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "取消结算功能未实现");
    }

    /**
     * 处理患者查询 - 通用模板
     */
    protected MedicalResponseVO handleQueryPatient(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "患者查询功能未实现");
    }

    /**
     * 处理结算查询 - 通用模板
     */
    protected MedicalResponseVO handleQuerySettlement(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "结算查询功能未实现");
    }

    // ========== 通用工具方法 ==========

    /**
     * 检查重复交易
     */
    protected boolean isDuplicateTransaction(HisRequestDTO request, String transactionType) {
        String cacheKey = buildTransactionKey(request, transactionType);
        return cacheService.exists(cacheKey);
    }

    /**
     * 记录交易键（用于重复交易检查）
     */
    protected void recordTransaction(HisRequestDTO request, String transactionType) {
        String cacheKey = buildTransactionKey(request, transactionType);
        cacheService.cacheInterfaceResult(cacheKey, "PROCESSING", 5 * 60 * 1000L); // 5分钟
    }

    /**
     * 构建交易键
     */
    protected String buildTransactionKey(HisRequestDTO request, String transactionType) {
        return String.join(":",
                "transaction",
                getPatientTypeCode(),
                transactionType,
                request.getHisOrderNo(),
                request.getPatientId()
        );
    }

    /**
     * 记录交易结果
     */
    protected void logTransactionResult(HisRequestDTO request, MedicalResponseVO response,
                                        String transactionType, String requestId) {
        log.info("交易执行完成 - province: {}, type: {}, hisOrderNo: {}, success: {}, requestId: {}",
                getPatientTypeCode(), transactionType, request.getHisOrderNo(), response.getSuccess(), requestId);
    }

    /**
     * 触发后续处理
     */
    protected void triggerPostProcessing(HisRequestDTO request, MedicalResponseVO response, String transactionType) {
        // 可以发送消息到消息队列，触发对账、统计等后续处理
        if (response.getSuccess() && ("SETTLEMENT".equals(transactionType) || "CANCEL_SETTLEMENT".equals(transactionType))) {
            // 发送结算消息
            // messageProducer.sendSettlementMessage(buildSettlementMessage(request, response));
        }
    }

    /**
     * 构建校验错误响应
     */
    protected MedicalResponseVO buildValidationErrorResponse(ValidationResult validationResult, String requestId) {
        return MedicalResponseVO.fail("PARAM_VALIDATION_ERROR",
                        "参数校验失败: " + validationResult.getErrorMessages())
                .withExtendInfo("requestId", requestId)
                .withExtendInfo("province", getProvinceName())
                .withExtendInfo("errorCount", validationResult.getErrors().size())
                .withExtendInfo("errorDetails", validationResult.getErrors())
                .withExtendInfo("timestamp", new Date())
                .withExtendInfo("suggestion", "请根据错误信息修正请求参数");
    }

    /**
     * 构建重复交易响应
     */
    protected MedicalResponseVO buildDuplicateTransactionResponse(HisRequestDTO request, String requestId) {
        return MedicalResponseVO.fail("DUPLICATE_TRANSACTION",
                        "检测到重复交易，请勿重复提交")
                .withExtendInfo("requestId", requestId)
                .withExtendInfo("province", getProvinceName())
                .withExtendInfo("hisOrderNo", request.getHisOrderNo())
                .withExtendInfo("timestamp", new Date())
                .withExtendInfo("suggestion", "请检查是否已处理过该交易");
    }

    /**
     * 构建错误响应
     */
    protected MedicalResponseVO buildErrorResponse(String errorCode, String errorMessage, String requestId) {
        return MedicalResponseVO.fail(errorCode, errorMessage)
                .withExtendInfo("requestId", requestId)
                .withExtendInfo("province", getProvinceName())
                .withExtendInfo("timestamp", new Date());
    }

    /**
     * 构建系统错误响应
     */
    protected MedicalResponseVO buildSystemErrorResponse(String message, String requestId) {
        return MedicalResponseVO.fail("SYSTEM_ERROR", message)
                .withExtendInfo("requestId", requestId)
                .withExtendInfo("province", getProvinceName())
                .withExtendInfo("suggestion", "请记录请求ID并联系技术支持")
                .withExtendInfo("timestamp", new Date());
    }

    /**
     * 生成请求ID
     */
    protected String generateRequestId() {
        return getPatientTypeCode().substring(0, 2) + System.currentTimeMillis() +
                String.format("%04d", (int)(Math.random() * 10000));
    }

    @Override
    public List<String> supportedBusinessTypes() {
        return new ArrayList<>(transactionHandlers.keySet());
    }

    // 默认实现（子类可以重写）
    protected MedicalResponseVO preSettlement(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "预结算功能未实现");
    }

    protected MedicalResponseVO settlement(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "结算功能未实现");
    }

    protected MedicalResponseVO cancelSettlement(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "取消结算功能未实现");
    }

    protected MedicalResponseVO batchSettlement(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "批量结算功能未实现");
    }

    protected MedicalResponseVO querySettlement(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "结算查询功能未实现");
    }

    protected MedicalResponseVO queryPatient(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "患者信息查询功能未实现");
    }

    protected MedicalResponseVO queryMedicalItems(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "医疗项目查询功能未实现");
    }

    protected MedicalResponseVO queryReimbursement(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "报销比例查询功能未实现");
    }

    protected MedicalResponseVO reconciliation(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "对账功能未实现");
    }

    protected MedicalResponseVO downloadReconciliation(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "下载对账文件功能未实现");
    }

    protected MedicalResponseVO uploadReconciliation(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "上传对账结果功能未实现");
    }

    // 更多默认实现...
    protected MedicalResponseVO downloadPolicy(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "下载医保政策功能未实现");
    }

    protected MedicalResponseVO downloadRate(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "下载报销比例功能未实现");
    }

    protected MedicalResponseVO downloadItems(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "下载医疗项目功能未实现");
    }

    protected MedicalResponseVO downloadForm(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "下载业务表单功能未实现");
    }

    protected MedicalResponseVO uploadMedicalRecord(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "上传病历功能未实现");
    }

    protected MedicalResponseVO uploadPrescription(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "上传处方功能未实现");
    }

    protected MedicalResponseVO uploadReport(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "上传检查报告功能未实现");
    }

    protected MedicalResponseVO uploadImage(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "上传影像资料功能未实现");
    }

    protected MedicalResponseVO recordPatient(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "患者备案功能未实现");
    }

    protected MedicalResponseVO recordHospitalization(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "住院备案功能未实现");
    }

    protected MedicalResponseVO recordSpecialDisease(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "特殊病种备案功能未实现");
    }

    protected MedicalResponseVO recordTransfer(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "转诊备案功能未实现");
    }

    protected MedicalResponseVO verifyCard(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "医保卡验证功能未实现");
    }

    protected MedicalResponseVO changePatientInfo(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "患者信息变更功能未实现");
    }

    protected MedicalResponseVO applyRefund(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "退费申请功能未实现");
    }

    protected MedicalResponseVO confirmRefund(HisRequestDTO request) {
        throw new MedicalInsuranceException("UNSUPPORTED_OPERATION", "退费确认功能未实现");
    }

    // 可以继续添加更多交易类型的默认实现...
}
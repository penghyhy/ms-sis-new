package com.rubikstack.sis.insurance3.adapter.strategy.impl;

import com.rubikstack.sis.insurance3.adapter.domain.dto.*;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.service.converter.ShanghaiDataConverter;
import com.rubikstack.sis.insurance3.adapter.strategy.AbstractMedicalInsuranceStrategy;
import com.rubikstack.sis.insurance3.adapter.strategy.MedicalInsuranceStrategy;
import com.rubikstack.sis.insurance3.common.exception.ErrorCode;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.common.validation.ValidationResult;
import com.rubikstack.sis.insurance3.infrastructure.client.ShanghaiMedicalClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class ShanghaiMedicalStrategy extends AbstractMedicalInsuranceStrategy {

    @Autowired
    private ShanghaiMedicalClient medicalClient;

    @Autowired
    private ShanghaiDataConverter dataConverter;

    @Override
    public String getProvinceName() {
        return "上海";
    }

    @Override
    public MedicalResponseVO preSettlement(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
            // 上海医保特有的校验逻辑
            validateShanghaiSpecificRules(request);

            ShanghaiPreSettlementRequest shRequest = dataConverter.convertToPreSettlement(request);
            ShanghaiMedicalResponse response = medicalClient.preSettlement(shRequest, requestId);

            return dataConverter.convertToStandardResponse(response);

        } catch (MedicalInsuranceException e) {
            log.warn("上海医保预结算业务异常 - requestId: {}, hisOrderNo: {}, error: {}",
                    requestId, request.getHisOrderNo(), e.getMessage());
            return buildErrorResponse(e.getCode(), e.getMessage(), requestId);

        } catch (Exception e) {
            log.error("上海医保预结算系统异常 - requestId: {}, hisOrderNo: {}",
                    requestId, request.getHisOrderNo(), e);
            return buildSystemErrorResponse(requestId);
        }
    }

    @Override
    public MedicalResponseVO settlement(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
            validateShanghaiSpecificRules(request);

            ShanghaiSettlementRequest shRequest = dataConverter.convertToSettlement(request);
            ShanghaiMedicalResponse response = medicalClient.settlement(shRequest, requestId);

            return dataConverter.convertToStandardResponse(response);

        } catch (MedicalInsuranceException e) {
            log.warn("上海医保结算业务异常 - requestId: {}, hisOrderNo: {}, error: {}",
                    requestId, request.getHisOrderNo(), e.getMessage());
            return buildErrorResponse(e.getCode(), e.getMessage(), requestId);

        } catch (Exception e) {
            log.error("上海医保结算系统异常 - requestId: {}, hisOrderNo: {}",
                    requestId, request.getHisOrderNo(), e);
            return buildSystemErrorResponse(requestId);
        }
    }

    @Override
    public MedicalResponseVO cancelSettlement(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
            // 上海医保取消结算有特殊逻辑
//            if (StringUtils.isBlank(request.getExtendParam("cancelReason"))) {
//                throw new MedicalInsuranceException(ErrorCode.PARAM_VALIDATION_ERROR.getCode(),
//                        "上海医保取消结算必须填写原因");
//            }

            ShanghaiCancelRequest cancelRequest = dataConverter.convertToCancel(request);
            ShanghaiMedicalResponse response = medicalClient.cancelSettlement(cancelRequest, requestId);

            return dataConverter.convertToStandardResponse(response);

        } catch (MedicalInsuranceException e) {
            log.warn("上海医保取消结算业务异常 - requestId: {}, hisOrderNo: {}, error: {}",
                    requestId, request.getHisOrderNo(), e.getMessage());
            return buildErrorResponse(e.getCode(), e.getMessage(), requestId);

        } catch (Exception e) {
            log.error("上海医保取消结算系统异常 - requestId: {}, hisOrderNo: {}",
                    requestId, request.getHisOrderNo(), e);
            return buildSystemErrorResponse(requestId);
        }
    }

    /**
     * 构建错误响应（业务异常）
     */
    protected MedicalResponseVO buildErrorResponse(String errorCode, String errorMessage, String requestId) {
        return MedicalResponseVO.fail(errorCode, errorMessage)
                .withExtendInfo("requestId", requestId)
                .withExtendInfo("province", "上海")
                .withExtendInfo("suggestion", getSuggestionByErrorCode(errorCode))
                .withExtendInfo("timestamp", new Date());
    }

    /**
     * 构建系统错误响应
     */
    private MedicalResponseVO buildSystemErrorResponse(String requestId) {
        return MedicalResponseVO.fail(ErrorCode.SYSTEM_ERROR.getCode(), "上海医保接口暂时不可用")
                .withExtendInfo("requestId", requestId)
                .withExtendInfo("province", "上海")
                .withExtendInfo("suggestion", "请稍后重试或联系上海医保技术支持")
                .withExtendInfo("timestamp", new Date());
    }

    /**
     * 根据错误码提供建议
     */
    private String getSuggestionByErrorCode(String errorCode) {
        switch (errorCode) {
            case "PARAM_VALIDATION_ERROR":
                return "请检查请求参数格式和必填字段";
            case "SHANGHAI_MEDICAL_CARD_ERROR":
                return "请检查医保卡状态和有效期";
            case "SHANGHAI_NETWORK_ERROR":
                return "网络连接异常，请检查网络配置";
            default:
                return "请记录错误码并联系技术支持";
        }
    }

    private void validateShanghaiSpecificRules(HisRequestDTO request) {
        // 上海特有的校验规则
//        if (request.getTotalAmount().compareTo(new BigDecimal("0.01")) < 0) {
//            throw new MedicalInsuranceException(ErrorCode.PARAM_VALIDATION_ERROR.getCode(),
//                    "上海医保金额不能小于0.01元");
//        }
//
//        // 检查医疗项目
//        if (request.getMedicalItems() == null || request.getMedicalItems().isEmpty()) {
//            throw new MedicalInsuranceException(ErrorCode.PARAM_VALIDATION_ERROR.getCode(),
//                    "上海医保必须提供医疗项目明细");
//        }
    }

    protected String generateRequestId() {
        return "SH" + System.currentTimeMillis() +
                String.format("%04d", (int)(Math.random() * 10000));
    }

    @Override
    public String getPatientTypeCode() {
        return "310000";
    }

    @Override
    public List<String> supportedBusinessTypes() {
        return Arrays.asList("PRE_SETTLEMENT", "SETTLEMENT", "CANCEL_SETTLEMENT", "QUERY");
    }
    @Override
    protected ValidationResult validateProvinceSpecificRules(HisRequestDTO request, String businessType) {
        // 示例：根据不同的业务类型进行特定校验
        if ("PRE_SETTLEMENT".equals(businessType) || "SETTLEMENT".equals(businessType)) {
            if (request.getTotalAmount() == null || request.getTotalAmount().compareTo(new BigDecimal("0.01")) < 0) {
                throw new MedicalInsuranceException(ErrorCode.PARAM_VALIDATION_ERROR.getCode(),
                        "上海医保金额不能小于0.01元");
            }

            if (request.getMedicalItems() == null || request.getMedicalItems().isEmpty()) {
                throw new MedicalInsuranceException(ErrorCode.PARAM_VALIDATION_ERROR.getCode(),
                        "上海医保必须提供医疗项目明细");
            }
        }

        // 可以继续添加其他业务类型的特有校验逻辑
        return null;
    }

    @Override
    protected MedicalResponseVO checkBusinessStatus(HisRequestDTO request, String transactionType) {
        // 北京医保业务状态检查
        switch (transactionType.toUpperCase()) {
            case "CANCEL_SETTLEMENT":
                return checkCancelSettlementPrerequisite(request);
            case "SETTLEMENT":
                return checkSettlementPrerequisite(request);
            default:
                return null; // 无需检查
        }
    }

    // ========== 北京医保业务状态检查 ==========

    private MedicalResponseVO checkCancelSettlementPrerequisite(HisRequestDTO request) {
//        // 检查原结算记录是否存在
//        String originalMedicalNo = request.getOriginalMedicalNo();
//        String originalHisOrderNo = request.getOriginalHisOrderNo();
//
//        MedicalTransaction originalTransaction = findOriginalTransaction(originalMedicalNo, originalHisOrderNo);
//        if (originalTransaction == null) {
//            return MedicalResponseVO.fail("ORIGINAL_TRANSACTION_NOT_FOUND",
//                    "未找到对应的原结算记录，无法取消");
//        }
//
//        if (!"SUCCESS".equals(originalTransaction.getStatus())) {
//            return MedicalResponseVO.fail("INVALID_ORIGINAL_TRANSACTION",
//                    "原结算记录状态异常，无法取消");
//        }

        return null; // 检查通过
    }

    private MedicalResponseVO checkSettlementPrerequisite(HisRequestDTO request) {
//        // 检查预结算记录
//        String preSettlementNo = request.getExtendParam("preSettlementNo");
//        if (StringUtils.isNotBlank(preSettlementNo)) {
//            MedicalTransaction preTransaction = findTransactionByMedicalNo(preSettlementNo);
//            if (preTransaction == null || !"SUCCESS".equals(preTransaction.getStatus())) {
//                return MedicalResponseVO.fail("INVALID_PRE_SETTLEMENT",
//                        "预结算记录不存在或状态异常");
//            }
//        }

        return null; // 检查通过
    }

    @Override
    protected void updateBusinessStatus(HisRequestDTO request, MedicalResponseVO response, String transactionType) {
        // 北京医保业务状态更新
        switch (transactionType.toUpperCase()) {
            case "SETTLEMENT":
                updateSettlementStatus(request, response);
                break;
            case "CANCEL_SETTLEMENT":
                updateCancelSettlementStatus(request, response);
                break;
            // 其他状态更新...
        }
    }

    // ========== 北京医保业务状态更新 ==========

    private void updateSettlementStatus(HisRequestDTO request, MedicalResponseVO response) {
//        // 更新结算相关状态
//        if (response.getSuccess()) {
//            // 标记预结算记录为已结算
//            String preSettlementNo = request.getExtendParam("preSettlementNo").toString();
//            if (StringUtils.isNotBlank(preSettlementNo)) {
//                updateTransactionStatus(preSettlementNo, "SETTLED");
//            }
//        }
    }

    private void updateCancelSettlementStatus(HisRequestDTO request, MedicalResponseVO response) {
//        // 更新取消结算相关状态
//        if (response.getSuccess()) {
//            // 标记原结算记录为已取消
//            String originalMedicalNo = request.getOriginalMedicalNo();
//            if (StringUtils.isNotBlank(originalMedicalNo)) {
//                updateTransactionStatus(originalMedicalNo, "CANCELLED");
//            }
//        }
    }
}
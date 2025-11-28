package com.rubikstack.sis.insurance3.adapter.strategy.impl;

import com.rubikstack.sis.insurance3.adapter.domain.dto.*;
import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalTransaction;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.service.converter.BeijingDataConverter;
import com.rubikstack.sis.insurance3.adapter.strategy.AbstractMedicalInsuranceStrategy;
import com.rubikstack.sis.insurance3.adapter.strategy.MedicalInsuranceStrategy;
import com.rubikstack.sis.insurance3.common.exception.ErrorCode;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.common.validation.ValidationResult;
import com.rubikstack.sis.insurance3.infrastructure.client.BeijingMedicalClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.*;

@Service
@Slf4j
public class BeijingMedicalStrategy extends AbstractMedicalInsuranceStrategy {
    @Autowired
    private BeijingMedicalClient medicalClient;

    @Autowired
    private BeijingDataConverter dataConverter;

    @PostConstruct
    public void init() {
        // 初始化交易处理器
        initTransactionHandlers();

        // 北京医保特有的交易类型注册
        registerHandler("BEIJING_SPECIAL_QUERY", this::beijingSpecialQuery);
        registerHandler("BEIJING_REPORT_GENERATION", this::beijingReportGeneration);
    }

    @Override
    public String getPatientTypeCode() {
        return "110000";
    }
    @Override
    public String getProvinceName() {
        return "北京";
    }

    // 重写支持的方法
    @Override
    protected MedicalResponseVO preSettlement(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
            validateBeijingPreSettlement(request);

            BeijingPreSettlementRequest beijingRequest = dataConverter.convertToPreSettlement(request);
            BeijingMedicalResponse response = medicalClient.preSettlement(beijingRequest, requestId);

            return dataConverter.convertToStandardResponse(response);

        } catch (MedicalInsuranceException e) {
            log.warn("北京医保预结算业务异常", e);
            return buildErrorResponse(e.getCode(), e.getMessage(), requestId);
        } catch (Exception e) {
            log.error("北京医保预结算系统异常", e);
            return buildSystemErrorResponse(requestId);
        }
    }

    @Override
    protected MedicalResponseVO settlement(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
            validateBeijingSettlement(request);

            BeijingSettlementRequest beijingRequest = dataConverter.convertToSettlement(request);
            BeijingMedicalResponse response = medicalClient.settlement(beijingRequest, requestId);

            return dataConverter.convertToStandardResponse(response);

        } catch (MedicalInsuranceException e) {
            log.warn("北京医保结算业务异常", e);
            return buildErrorResponse(e.getCode(), e.getMessage(), requestId);
        } catch (Exception e) {
            log.error("北京医保结算系统异常", e);
            return buildSystemErrorResponse(requestId);
        }
    }

    @Override
    protected MedicalResponseVO queryPatient(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
            // 北京医保患者查询特有逻辑
//            BeijingQueryPatientRequest queryRequest = dataConverter.convertToQueryPatient(request);
//            BeijingMedicalResponse response = medicalClient.queryPatient(queryRequest, requestId);
//
//            return dataConverter.convertToStandardResponse(response);
            return MedicalResponseVO.success();

        } catch (MedicalInsuranceException e) {
            log.warn("北京医保患者查询业务异常", e);
            return buildErrorResponse(e.getCode(), e.getMessage(), requestId);
        } catch (Exception e) {
            log.error("北京医保患者查询系统异常", e);
            return buildSystemErrorResponse(requestId);
        }
    }

    // 北京医保特有的交易类型实现
    private MedicalResponseVO beijingSpecialQuery(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
//            // 北京特有的查询逻辑
//            BeijingSpecialQueryRequest specialRequest = dataConverter.convertToSpecialQuery(request);
//            BeijingMedicalResponse response = medicalClient.specialQuery(specialRequest, requestId);
//
//            return dataConverter.convertToStandardResponse(response);
            return MedicalResponseVO.success();

        } catch (MedicalInsuranceException e) {
            log.warn("北京医保特殊查询业务异常", e);
            return buildErrorResponse(e.getCode(), e.getMessage(), requestId);
        } catch (Exception e) {
            log.error("北京医保特殊查询系统异常", e);
            return buildSystemErrorResponse(requestId);
        }
    }

    private MedicalResponseVO beijingReportGeneration(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
//            // 北京特有的报表生成逻辑
//            BeijingReportRequest reportRequest = dataConverter.convertToReport(request);
//            BeijingMedicalResponse response = medicalClient.generateReport(reportRequest, requestId);
//
//            return dataConverter.convertToStandardResponse(response);
            return MedicalResponseVO.success();

        } catch (MedicalInsuranceException e) {
            log.warn("北京医保报表生成业务异常", e);
            return buildErrorResponse(e.getCode(), e.getMessage(), requestId);
        } catch (Exception e) {
            log.error("北京医保报表生成系统异常", e);
            return buildSystemErrorResponse(requestId);
        }
    }

    // 其他交易类型的实现...

    private void validateBeijingPreSettlement(HisRequestDTO request) {
        // 北京医保预结算特有校验
    }

    private void validateBeijingSettlement(HisRequestDTO request) {
        // 北京医保结算特有校验
    }

    protected MedicalResponseVO buildErrorResponse(String errorCode, String errorMessage, String requestId) {
        return MedicalResponseVO.fail(errorCode, errorMessage)
                .withExtendInfo("requestId", requestId)
                .withExtendInfo("province", "北京")
                .withExtendInfo("timestamp", new Date());
    }

    private MedicalResponseVO buildSystemErrorResponse(String requestId) {
        return MedicalResponseVO.fail("SYSTEM_ERROR", "系统繁忙，请稍后重试")
                .withExtendInfo("requestId", requestId)
                .withExtendInfo("province", "北京")
                .withExtendInfo("suggestion", "请记录请求ID并联系技术支持")
                .withExtendInfo("timestamp", new Date());
    }

    protected String generateRequestId() {
        return "BJ" + System.currentTimeMillis() +
                String.format("%04d", (int)(Math.random() * 10000));
    }

    // ========== 省份特有校验实现 ==========

    @Override
    protected ValidationResult validateProvinceSpecificRules(HisRequestDTO request, String transactionType) {
        List<ValidationResult.FieldError> errors = new ArrayList<>();

        // 北京医保通用校验规则
        validateBeijingCommonRules(request, errors);

        // 交易类型特有校验
        switch (transactionType.toUpperCase()) {
            case "PRE_SETTLEMENT":
                validateBeijingPreSettlement(request, errors);
                break;
            case "SETTLEMENT":
                validateBeijingSettlement(request, errors);
                break;
            case "CANCEL_SETTLEMENT":
                validateBeijingCancelSettlement(request, errors);
                break;
            case "QUERY_PATIENT":
                validateBeijingQueryPatient(request, errors);
                break;
            // 其他交易类型校验...
        }

        if (!errors.isEmpty()) {
            return ValidationResult.fail(errors);
        }

        return ValidationResult.success();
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

    // ========== 具体交易处理器实现 ==========

    @Override
    protected MedicalResponseVO handlePreSettlement(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
            // 记录交易开始
            recordTransaction(request, "PRE_SETTLEMENT");

            // 数据转换
            BeijingPreSettlementRequest beijingRequest = dataConverter.convertToPreSettlement(request);

            // 调用医保接口
            BeijingMedicalResponse response = medicalClient.preSettlement(beijingRequest, requestId);

            // 响应转换
            MedicalResponseVO result = dataConverter.convertToStandardResponse(response);
            result.withExtendInfo("requestId", requestId);

            return result;

        } catch (MedicalInsuranceException e) {
            throw e; // 重新抛出业务异常
        } catch (Exception e) {
            log.error("北京医保预结算系统异常", e);
            throw new MedicalInsuranceException("BEIJING_PRE_SETTLEMENT_ERROR",
                    "北京医保预结算系统异常: " + e.getMessage());
        }
    }

    @Override
    protected MedicalResponseVO handleSettlement(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
            // 记录交易开始
            recordTransaction(request, "SETTLEMENT");

            // 数据转换
            BeijingSettlementRequest beijingRequest = dataConverter.convertToSettlement(request);

            // 调用医保接口
            BeijingMedicalResponse response = medicalClient.settlement(beijingRequest, requestId);

            // 响应转换
            MedicalResponseVO result = dataConverter.convertToStandardResponse(response);
            result.withExtendInfo("requestId", requestId);

            return result;

        } catch (MedicalInsuranceException e) {
            throw e;
        } catch (Exception e) {
            log.error("北京医保结算系统异常", e);
            throw new MedicalInsuranceException("BEIJING_SETTLEMENT_ERROR",
                    "北京医保结算系统异常: " + e.getMessage());
        }
    }

    @Override
    protected MedicalResponseVO handleCancelSettlement(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
            // 记录交易开始
            recordTransaction(request, "CANCEL_SETTLEMENT");

            // 数据转换
            BeijingCancelRequest cancelRequest = dataConverter.convertToCancel(request);

            // 调用医保接口
            BeijingMedicalResponse response = medicalClient.cancelSettlement(cancelRequest, requestId);

            // 响应转换
            MedicalResponseVO result = dataConverter.convertToStandardResponse(response);
            result.withExtendInfo("requestId", requestId);

            return result;

        } catch (MedicalInsuranceException e) {
            throw e;
        } catch (Exception e) {
            log.error("北京医保取消结算系统异常", e);
            throw new MedicalInsuranceException("BEIJING_CANCEL_ERROR",
                    "北京医保取消结算系统异常: " + e.getMessage());
        }
    }

    @Override
    protected MedicalResponseVO handleQueryPatient(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
//            // 数据转换
//            BeijingQueryPatientRequest queryRequest = dataConverter.convertToQueryPatient(request);
//
//            // 调用医保接口
//            BeijingMedicalResponse response = medicalClient.queryPatient(queryRequest, requestId);
//
//            // 响应转换
//            MedicalResponseVO result = dataConverter.convertToStandardResponse(response);
//            result.withExtendInfo("requestId", requestId);
//
//            return result;
            return MedicalResponseVO.success();

        } catch (MedicalInsuranceException e) {
            throw e;
        } catch (Exception e) {
            log.error("北京医保患者查询系统异常", e);
            throw new MedicalInsuranceException("BEIJING_QUERY_PATIENT_ERROR",
                    "北京医保患者查询系统异常: " + e.getMessage());
        }
    }

    // 北京特有交易类型实现
    private MedicalResponseVO handleBeijingSpecialQuery(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
//            // 北京特有的查询逻辑
//            BeijingSpecialQueryRequest specialRequest = dataConverter.convertToSpecialQuery(request);
//            BeijingMedicalResponse response = medicalClient.specialQuery(specialRequest, requestId);
//
//            MedicalResponseVO result = dataConverter.convertToStandardResponse(response);
//            result.withExtendInfo("requestId", requestId);
//
//            return result;
            return MedicalResponseVO.success();

        } catch (MedicalInsuranceException e) {
            throw e;
        } catch (Exception e) {
            log.error("北京医保特殊查询系统异常", e);
            throw new MedicalInsuranceException("BEIJING_SPECIAL_QUERY_ERROR",
                    "北京医保特殊查询系统异常: " + e.getMessage());
        }
    }

    private MedicalResponseVO handleBeijingReportGeneration(HisRequestDTO request) {
        String requestId = generateRequestId();

        try {
//            // 北京特有的报表生成逻辑
//            BeijingReportRequest reportRequest = dataConverter.convertToReport(request);
//            BeijingMedicalResponse response = medicalClient.generateReport(reportRequest, requestId);
//
//            MedicalResponseVO result = dataConverter.convertToStandardResponse(response);
//            result.withExtendInfo("requestId", requestId);
//
//            return result;
            return MedicalResponseVO.success();

        } catch (MedicalInsuranceException e) {
            throw e;
        } catch (Exception e) {
            log.error("北京医保报表生成系统异常", e);
            throw new MedicalInsuranceException("BEIJING_REPORT_GENERATION_ERROR",
                    "北京医保报表生成系统异常: " + e.getMessage());
        }
    }

    // ========== 北京医保特有校验方法 ==========

    private void validateBeijingCommonRules(HisRequestDTO request, List<ValidationResult.FieldError> errors) {
        // 北京医保通用校验规则
        if (request.getTotalAmount() != null &&
                request.getTotalAmount().compareTo(new BigDecimal("0.01")) < 0) {
            errors.add(new ValidationResult.FieldError("totalAmount", "北京医保金额不能小于0.01元"));
        }

        // 北京医保项目编码校验
        if (request.getMedicalItems() != null) {
            for (int i = 0; i < request.getMedicalItems().size(); i++) {
                MedicalItem item = request.getMedicalItems().get(i);
                if (!isValidBeijingItemCode(item.getItemCode())) {
                    errors.add(new ValidationResult.FieldError(
                            "medicalItems[" + i + "].itemCode",
                            "北京医保项目编码格式不正确: " + item.getItemCode()
                    ));
                }
            }
        }

//        // 北京医保患者类型校验
//        if (StringUtils.isNotBlank(request.getPatientType()) &&
//                !isValidBeijingPatientType(request.getPatientType())) {
//            errors.add(new ValidationResult.FieldError("patientType",
//                    "不支持的北京医保患者类型: " + request.getPatientType()));
//        }
    }

    private void validateBeijingPreSettlement(HisRequestDTO request, List<ValidationResult.FieldError> errors) {
        // 北京预结算特有校验
        if (request.getMedicalItems() == null || request.getMedicalItems().isEmpty()) {
            errors.add(new ValidationResult.FieldError("medicalItems", "北京医保预结算必须提供医疗项目明细"));
        }
    }

    private void validateBeijingSettlement(HisRequestDTO request, List<ValidationResult.FieldError> errors) {
//        // 北京结算特有校验
//        if (StringUtils.isBlank(request.getExtendParam("settlementPerson"))) {
//            errors.add(new ValidationResult.FieldError("settlementPerson", "北京医保结算必须指定结算人"));
//        }
    }

    private void validateBeijingCancelSettlement(HisRequestDTO request, List<ValidationResult.FieldError> errors) {
//        // 北京取消结算特有校验
//        if (StringUtils.isBlank(request.getOriginalMedicalNo()) &&
//                StringUtils.isBlank(request.getOriginalHisOrderNo())) {
//            errors.add(new ValidationResult.FieldError("originalMedicalNo",
//                    "北京医保取消结算必须提供原医保流水号或原HIS订单号"));
//        }
//
//        if (StringUtils.isBlank(request.getExtendParam("cancelReason"))) {
//            errors.add(new ValidationResult.FieldError("cancelReason", "北京医保取消结算必须填写取消原因"));
//        }
    }

    private void validateBeijingQueryPatient(HisRequestDTO request, List<ValidationResult.FieldError> errors) {
        // 北京患者查询特有校验
        if (StringUtils.isBlank(request.getPatientId())) {
            errors.add(new ValidationResult.FieldError("patientId", "北京医保患者查询必须提供患者ID"));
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

    // ========== 工具方法 ==========

    private boolean isValidBeijingItemCode(String itemCode) {
        // 北京医保项目编码规则：以BJ开头，后跟8位数字
        return itemCode != null && itemCode.matches("^BJ\\d{8}$");
    }

    private boolean isValidBeijingPatientType(String patientType) {
        return Arrays.asList("01", "02", "03", "04").contains(patientType);
    }

    private MedicalTransaction findOriginalTransaction(String medicalNo, String hisOrderNo) {
        // 从数据库或缓存查询原交易记录
        // 简化实现
        return null;
    }

    private MedicalTransaction findTransactionByMedicalNo(String medicalNo) {
        // 从数据库或缓存查询交易记录
        // 简化实现
        return null;
    }

    private void updateTransactionStatus(String medicalNo, String status) {
        // 更新交易状态
        // 简化实现
    }
}


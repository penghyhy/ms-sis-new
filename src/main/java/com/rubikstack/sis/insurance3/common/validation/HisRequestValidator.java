package com.rubikstack.sis.insurance3.common.validation;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.dto.MedicalItem;
import com.rubikstack.sis.insurance3.adapter.enums.TransactionTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * HIS请求参数校验器
 */
@Component
@Slf4j
public class HisRequestValidator {

    /**
     * 完整校验HIS请求参数
     */
    public ValidationResult validate(HisRequestDTO request) {
        ValidationResult result = ValidationResult.success();

        if (request == null) {
            result.addError("request", "请求参数不能为空");
            return result;
        }

        // 基础字段校验
        validateBasicFields(request, result);

        // 业务字段校验
        validateBusinessFields(request, result);

        // 交易类型相关校验
        validateTransactionSpecificFields(request, result);

        // 金额相关校验
        validateAmountFields(request, result);

        // 患者信息校验
//        validatePatientFields(request, result);

        // 医疗项目校验
        validateMedicalItems(request, result);

        return result;
    }

    /**
     * 快速校验（只校验必填字段）
     */
    public ValidationResult quickValidate(HisRequestDTO request) {
        ValidationResult result = ValidationResult.success();

        if (request == null) {
            result.addError("request", "请求参数不能为空");
            return result;
        }

        // 基础必填字段校验
        ValidationUtils.validateRequired(result, "patientTypeCode", request.getPatientTypeCode(), "省份代码");
        ValidationUtils.validateRequired(result, "transactionType", request.getTransactionType(), "交易类型");
        ValidationUtils.validateRequired(result, "hisOrderNo", request.getHisOrderNo(), "HIS订单号");
        ValidationUtils.validateRequired(result, "patientId", request.getPatientId(), "患者ID");
        ValidationUtils.validateRequired(result, "totalAmount", request.getTotalAmount(), "总金额");
        ValidationUtils.validateRequired(result, "hospitalCode", request.getHospitalCode(), "医院编码");

        return result;
    }

    /**
     * 基础字段校验
     */
    private void validateBasicFields(HisRequestDTO request, ValidationResult result) {
        // 省份代码校验
        ValidationUtils.validateRequired(result, "patientTypeCode", request.getPatientTypeCode(), "类别代码");
        if (StringUtils.isNotBlank(request.getPatientTypeCode()) && !isValidpatientTypeCode(request.getPatientTypeCode())) {
            result.addErrorToString("patientTypeCode", "不支持的类别代码: " + request.getPatientTypeCode());
        }

        // 交易类型校验
        ValidationUtils.validateRequired(result, "transactionType", request.getTransactionType(), "交易类型");
        if (StringUtils.isNotBlank(request.getTransactionType()) && !TransactionTypeEnum.isValid(request.getTransactionType())) {
            result.addErrorToString("transactionType", "不支持的交易类型: " + request.getTransactionType());
        }

        // HIS订单号校验
//        ValidationUtils.validateRequired(result, "hisOrderNo", request.getHisOrderNo(), "HIS订单号");
//        ValidationUtils.validateLength(result, "hisOrderNo", request.getHisOrderNo(), 1, 64, "HIS订单号");

        // 医院编码校验
        ValidationUtils.validateRequired(result, "hospitalCode", request.getHospitalCode(), "医院编码");
        ValidationUtils.validateLength(result, "hospitalCode", request.getHospitalCode(), 1, 32, "医院编码");
    }

    /**
     * 业务字段校验
     */
    private void validateBusinessFields(HisRequestDTO request, ValidationResult result) {
        // 就诊日期校验
        ValidationUtils.validateRequiredString(result, "treatmentDate", request.getTreatmentDate(), "就诊日期");
        if (request.getTreatmentDate() != null && request.getTreatmentDate().after(new Date())) {
            result.addError("treatmentDate", "就诊日期不能晚于当前日期");
        }

//        // 请求时间校验
//        if (request.getRequestTime() == null) {
//            result.addError("requestTime", "请求时间不能为空");
//        }
//
//        // 扩展参数校验
//        if (request.getExtendParams() != null) {
//            validateExtendParams(request.getExtendParams(), result);
//        }
    }

    /**
     * 交易类型相关校验
     */
    private void validateTransactionSpecificFields(HisRequestDTO request, ValidationResult result) {
        String transactionType = request.getTransactionType();
        if (transactionType == null) {
            return;
        }

        switch (transactionType.toUpperCase()) {
            case "CANCEL_SETTLEMENT":
                validateCancelSettlementFields(request, result);
                break;
            case "SETTLEMENT":
            case "0303":
            case "0403":
                validateSettlementFields(request, result);
                break;
            case "QUERY_SETTLEMENT":
                validateQuerySettlementFields(request, result);
                break;
            // 可以添加更多交易类型的特有校验
        }
    }

    /**
     * 取消结算字段校验
     */
    private void validateCancelSettlementFields(HisRequestDTO request, ValidationResult result) {
        // 取消结算需要原交易流水号
//        if (StringUtils.isBlank(request.getOriginalMedicalNo()) &&
//                StringUtils.isBlank(request.getOriginalHisOrderNo())) {
//            result.addError("originalMedicalNo", "取消结算必须提供原医保流水号或原HIS订单号");
//        }
//
//        // 取消原因
//        if (request.getExtendParams() == null ||
//                StringUtils.isBlank((String) request.getExtendParams().get("cancelReason"))) {
//            result.addError("cancelReason", "取消结算必须填写取消原因");
//        }
    }

    /**
     * 结算字段校验
     */
    private void validateSettlementFields(HisRequestDTO request, ValidationResult result) {
        // 结算和预结算需要医疗项目
        if (request.getMedicalItems() == null || request.getMedicalItems().isEmpty()) {
            result.addErrorToString("medicalItems", "结算交易必须提供医疗项目明细");
        }
    }

    /**
     * 结算查询字段校验
     */
    private void validateQuerySettlementFields(HisRequestDTO request, ValidationResult result) {
        // 结算查询需要查询条件
//        if (StringUtils.isBlank(request.getOriginalMedicalNo()) &&
//                StringUtils.isBlank(request.getOriginalHisOrderNo()) &&
//                StringUtils.isBlank(request.getHisOrderNo())) {
//            result.addError("originalMedicalNo", "结算查询必须提供医保流水号、HIS订单号或原HIS订单号");
//        }
    }

    /**
     * 金额相关校验
     */
    private void validateAmountFields(HisRequestDTO request, ValidationResult result) {
//        // 总金额校验
//        ValidationUtils.validateRequired(result, "totalAmount", request.getTotalAmount(), "总金额");
//        ValidationUtils.validateAmount(result, "totalAmount", request.getTotalAmount(), "总金额",
//                new BigDecimal("0.01"), new BigDecimal("9999999.99"));
//
//        // 医保金额校验
//        ValidationUtils.validateRequired(result, "medicalAmount", request.getMedicalAmount(), "医保金额");
//        if (request.getMedicalAmount() != null) {
//            if (request.getMedicalAmount().compareTo(BigDecimal.ZERO) < 0) {
//                result.addError("medicalAmount", "医保金额不能小于0");
//            }
//            if (request.getTotalAmount() != null &&
//                    request.getMedicalAmount().compareTo(request.getTotalAmount()) > 0) {
//                result.addError("medicalAmount", "医保金额不能大于总金额");
//            }
//        }
    }

    /**
     * 患者信息校验
     */
    private void validatePatientFields(HisRequestDTO request, ValidationResult result) {
//        // 患者ID校验
//        ValidationUtils.validateRequired(result, "patientId", request.getPatientId(), "患者ID");
//        if (StringUtils.isNotBlank(request.getPatientId()) && !isValidPatientId(request.getPatientId())) {
//            result.addError("patientId", "患者ID格式不正确");
//        }
//
//        // 患者姓名校验
//        ValidationUtils.validateRequired(result, "patientName", request.getPatientName(), "患者姓名");
//        ValidationUtils.validateLength(result, "patientName", request.getPatientName(), 2, 50, "患者姓名");
//        if (StringUtils.isNotBlank(request.getPatientName()) && !ValidationUtils.isValidChineseName(request.getPatientName())) {
//            result.addError("patientName", "患者姓名只能包含中文");
//        }
    }

    /**
     * 医疗项目校验
     */
    private void validateMedicalItems(HisRequestDTO request, ValidationResult result) {
//        if (request.getMedicalItems() != null) {
//            for (int i = 0; i < request.getMedicalItems().size(); i++) {
//                MedicalItem item = request.getMedicalItems().get(i);
//                validateMedicalItem(item, i, result);
//            }
//        }
    }

    /**
     * 单个医疗项目校验
     */
    private void validateMedicalItem(MedicalItem item, int index, ValidationResult result) {
        String prefix = "medicalItems[" + index + "].";

        // 项目编码校验
        ValidationUtils.validateRequired(result, prefix + "itemCode", item.getItemCode(), "项目编码");
        ValidationUtils.validateLength(result, prefix + "itemCode", item.getItemCode(), 1, 50, "项目编码");

        // 项目名称校验
        ValidationUtils.validateRequired(result, prefix + "itemName", item.getItemName(), "项目名称");
        ValidationUtils.validateLength(result, prefix + "itemName", item.getItemName(), 1, 100, "项目名称");

//        // 单价校验
//        ValidationUtils.validateRequired(result, prefix + "unitPrice", item.getUnitPrice(), "单价");
//        ValidationUtils.validateAmount(result, prefix + "unitPrice", item.getUnitPrice(), "单价",
//                new BigDecimal("0.01"), new BigDecimal("999999.99"));
//
//        // 数量校验
//        ValidationUtils.validateRequired(result, prefix + "quantity", item.getQuantity(), "数量");
//        ValidationUtils.validateIntegerInRange(result, prefix + "quantity", item.getQuantity(), "数量", 1, 9999);
//
//        // 剂型校验
//        ValidationUtils.validateLength(result, prefix + "dosageForm", item.getDosageForm(), 0, 50, "剂型");
//
//        // 计算总金额校验
//        if (item.getUnitPrice() != null && item.getQuantity() != null) {
//            BigDecimal itemTotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
//            if (itemTotal.compareTo(new BigDecimal("999999.99")) > 0) {
//                result.addError(prefix + "unitPrice", "项目总金额不能超过999999.99");
//            }
//        }
    }

    /**
     * 扩展参数校验
     */
    private void validateExtendParams(Map<String, Object> extendParams, ValidationResult result) {
        // 可以根据业务需求添加扩展参数的校验规则
        // 例如：特定交易类型需要的扩展参数校验
    }

    /**
     * 添加整数范围校验
     */
    private void validateIntegerInRange(ValidationResult result, String field, Integer value,
                                        String fieldName, Integer min, Integer max) {
        if (value != null && !ValidationUtils.isIntegerInRange(value, min, max)) {
            String message = fieldName;
            if (min != null && max != null) {
                message += "必须在" + min + "到" + max + "之间";
            } else if (min != null) {
                message += "不能小于" + min;
            } else if (max != null) {
                message += "不能大于" + max;
            }
            result.addError(field, message);
        }
    }

    /**
     * 校验省份代码
     */
    private boolean isValidpatientTypeCode(String patientTypeCode) {
        return Arrays.asList("33", "418", "440000", "330000", "320000")
                .contains(patientTypeCode);
    }

    /**
     * 校验患者ID格式（身份证号或医保卡号）
     */
    private boolean isValidPatientId(String patientId) {
        // 身份证号校验
        if (ValidationUtils.isValidIdCard(patientId)) {
            return true;
        }

        // 医保卡号校验（10-20位数字字母）
        if (patientId.matches("^[A-Za-z0-9]{10,20}$")) {
            return true;
        }

        return false;
    }
}

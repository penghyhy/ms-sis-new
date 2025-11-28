package com.rubikstack.sis.insurance3.adapter.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum TransactionTypeEnum {

    // 结算相关
    PRE_SETTLEMENT_0303("0303", "预结算"),
    PRE_SETTLEMENT_0403("0403", "预结算"),
    PRE_SETTLEMENT("PRE_SETTLEMENT", "预结算"),
    SETTLEMENT("SETTLEMENT", "结算"),
    CANCEL_SETTLEMENT("CANCEL_SETTLEMENT", "取消结算"),
    BATCH_SETTLEMENT("BATCH_SETTLEMENT", "批量结算"),

    // 查询相关
    QUERY_SETTLEMENT("QUERY_SETTLEMENT", "结算查询"),
    QUERY_PATIENT("QUERY_PATIENT", "患者信息查询"),
    QUERY_MEDICAL_ITEMS("QUERY_MEDICAL_ITEMS", "医疗项目查询"),
    QUERY_REIMBURSEMENT("QUERY_REIMBURSEMENT", "报销比例查询"),

    // 对账相关
    RECONCILIATION("RECONCILIATION", "对账"),
    DOWNLOAD_RECONCILIATION("DOWNLOAD_RECONCILIATION", "下载对账文件"),
    UPLOAD_RECONCILIATION("UPLOAD_RECONCILIATION", "上传对账结果"),

    // 下载相关
    DOWNLOAD_POLICY("DOWNLOAD_POLICY", "下载医保政策"),
    DOWNLOAD_RATE("DOWNLOAD_RATE", "下载报销比例"),
    DOWNLOAD_ITEMS("DOWNLOAD_ITEMS", "下载医疗项目"),
    DOWNLOAD_FORM("DOWNLOAD_FORM", "下载业务表单"),

    // 上传相关
    UPLOAD_MEDICAL_RECORD("UPLOAD_MEDICAL_RECORD", "上传病历"),
    UPLOAD_PRESCRIPTION("UPLOAD_PRESCRIPTION", "上传处方"),
    UPLOAD_REPORT("UPLOAD_REPORT", "上传检查报告"),
    UPLOAD_IMAGE("UPLOAD_IMAGE", "上传影像资料"),

    // 备案相关
    RECORD_PATIENT("RECORD_PATIENT", "患者备案"),
    RECORD_HOSPITALIZATION("RECORD_HOSPITALIZATION", "住院备案"),
    RECORD_SPECIAL_DISEASE("RECORD_SPECIAL_DISEASE", "特殊病种备案"),
    RECORD_TRANSFER("RECORD_TRANSFER", "转诊备案"),

    // 其他业务
    VERIFY_CARD("VERIFY_CARD", "医保卡验证"),
    CHANGE_PATIENT_INFO("CHANGE_PATIENT_INFO", "患者信息变更"),
    APPLY_REFUND("APPLY_REFUND", "退费申请"),
    CONFIRM_REFUND("CONFIRM_REFUND", "退费确认"),

    // 更多交易类型...
    ;

    private final String code;
    private final String description;

    TransactionTypeEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static TransactionTypeEnum getByCode(String code) {
        for (TransactionTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    public static boolean isValid(String code) {
        return getByCode(code) != null;
    }

    public static List<String> getAllCodes() {
        return Arrays.stream(values())
                .map(TransactionTypeEnum::getCode)
                .collect(Collectors.toList());
    }

    // getters...
    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
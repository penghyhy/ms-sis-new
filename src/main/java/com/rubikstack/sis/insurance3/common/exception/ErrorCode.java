package com.rubikstack.sis.insurance3.common.exception;


/**
 * 错误码枚举类
 * 定义了系统、业务和医保接口等不同类型的错误码。
 * 每个错误码都有一个唯一的代码和描述信息，方便异常处理和日志记录。
 */
public enum ErrorCode {
    // 系统错误
    SYSTEM_ERROR("SYSTEM_ERROR", "系统错误"),
    NETWORK_ERROR("NETWORK_ERROR", "网络错误"),
    DATABASE_ERROR("DATABASE_ERROR", "数据库错误"),
    CACHE_ERROR("CACHE_ERROR", "缓存错误"),

    // 业务错误
    PARAM_VALIDATION_ERROR("PARAM_VALIDATION_ERROR", "参数校验失败"),
    PROVINCE_NOT_SUPPORTED("PROVINCE_NOT_SUPPORTED", "不支持的省份"),
    BUSINESS_TYPE_NOT_SUPPORTED("BUSINESS_TYPE_NOT_SUPPORTED", "不支持的交易类型"),

    // 医保接口错误
    MEDICAL_INTERFACE_ERROR("MEDICAL_INTERFACE_ERROR", "医保接口调用失败"),
    MEDICAL_SIGN_ERROR("MEDICAL_SIGN_ERROR", "签名验证失败"),
    MEDICAL_TIMEOUT_ERROR("MEDICAL_TIMEOUT_ERROR", "医保接口超时"),
    MEDICAL_CONFIG_ERROR("MEDICAL_CONFIG_ERROR", "医保配置错误"),

    // 省份特定的错误码
    BEIJING_PRE_SETTLEMENT_ERROR("BEIJING_PRE_SETTLEMENT_ERROR", "北京医保预结算失败"),
    BEIJING_SETTLEMENT_ERROR("BEIJING_SETTLEMENT_ERROR", "北京医保结算失败"),
    BEIJING_CANCEL_ERROR("BEIJING_CANCEL_ERROR", "北京医保取消结算失败"),

    SHANGHAI_PRE_SETTLEMENT_ERROR("SHANGHAI_PRE_SETTLEMENT_ERROR", "上海医保预结算失败"),
    SHANGHAI_SETTLEMENT_ERROR("SHANGHAI_SETTLEMENT_ERROR", "上海医保结算失败"),
    SHANGHAI_CANCEL_ERROR("SHANGHAI_CANCEL_ERROR", "上海医保取消结算失败"),

    // 数据转换错误
    DATA_CONVERT_ERROR("DATA_CONVERT_ERROR", "数据转换失败"),
    DATA_VALIDATION_ERROR("DATA_VALIDATION_ERROR", "数据校验失败"),

    // 重试相关错误
    RETRY_EXHAUSTED("RETRY_EXHAUSTED", "重试次数耗尽");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public static ErrorCode getByCode(String code) {
        for (ErrorCode errorCode : values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return SYSTEM_ERROR;
    }
}

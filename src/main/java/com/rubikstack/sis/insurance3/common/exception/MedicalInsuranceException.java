package com.rubikstack.sis.insurance3.common.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
/**
 * 医保异常类
 * 自定义的异常类，用于处理医保相关的异常情况。
 * 包含异常代码和异常信息，方便异常处理和日志记录。
 */
public class MedicalInsuranceException extends RuntimeException {

    private String code;
    private String message;

    public MedicalInsuranceException(String message) {
        super(message);
        this.code = "MEDICAL_ERROR";
        this.message = message;
    }

    public MedicalInsuranceException(String code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public MedicalInsuranceException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }
}

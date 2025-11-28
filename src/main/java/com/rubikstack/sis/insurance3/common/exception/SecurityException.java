package com.rubikstack.sis.insurance3.common.exception;


import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SecurityException extends MedicalInsuranceException {

    private String securityLevel;
    private String clientIp;
    private String hospitalCode;

    public SecurityException(String code, String message) {
        super(code, message);
        this.securityLevel = "MEDIUM";
    }

    public SecurityException(String code, String message, String securityLevel) {
        super(code, message);
        this.securityLevel = securityLevel;
    }

    public SecurityException(String code, String message, String securityLevel,
                             String clientIp, String hospitalCode) {
        super(code, message);
        this.securityLevel = securityLevel;
        this.clientIp = clientIp;
        this.hospitalCode = hospitalCode;
    }
}
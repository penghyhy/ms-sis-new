package com.rubikstack.sis.insurance3.common.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecurityValidationResult {

    private boolean valid;
    private String errorCode;
    private String errorMessage;
    private String suggestion;
    private Map<String, Object> details;

    public static SecurityValidationResult success() {
        return SecurityValidationResult.builder()
                .valid(true)
                .details(new HashMap<>())
                .build();
    }

    public static SecurityValidationResult fail(String errorCode, String errorMessage) {
        return SecurityValidationResult.builder()
                .valid(false)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .suggestion("请检查安全配置或联系系统管理员")
                .details(new HashMap<>())
                .build();
    }

    public static SecurityValidationResult fail(String errorCode, String errorMessage, String suggestion) {
        return SecurityValidationResult.builder()
                .valid(false)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .suggestion(suggestion)
                .details(new HashMap<>())
                .build();
    }

    public void addDetail(String key, Object value) {
        if (details == null) {
            details = new HashMap<>();
        }
        details.put(key, value);
    }

    public Object getDetail(String key) {
        return details != null ? details.get(key) : null;
    }
}

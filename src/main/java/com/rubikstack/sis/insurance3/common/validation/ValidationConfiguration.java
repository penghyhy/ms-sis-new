package com.rubikstack.sis.insurance3.common.validation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 校验配置类
 */
@Configuration
public class ValidationConfiguration {

    @Bean
    public HisRequestValidator hisRequestValidator() {
        return new HisRequestValidator();
    }

    @Bean
    public ValidationUtils validationUtils() {
        return new ValidationUtils();
    }
}
package com.rubikstack.sis.insurance3.common.ratelimit;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "rate-limiter")
@Data
public class RateLimitProperties {

    /**
     * 是否启用全局限流
     */
    private boolean enabled = true;

    /**
     * 默认限流配置
     */
    private RateLimitConfig defaultConfig = new RateLimitConfig();

    /**
     * 省份特定配置
     */
    private Map<String, RateLimitConfig> provinceConfigs = new HashMap<>();

    /**
     * 获取省份配置
     */
    public RateLimitConfig getProvinceConfig(String patientTypeCode) {
        RateLimitConfig config = provinceConfigs.get(patientTypeCode);
        if (config == null) {
            config = defaultConfig;
            config.setPatientTypeCode(patientTypeCode);
        }
        return config;
    }
}

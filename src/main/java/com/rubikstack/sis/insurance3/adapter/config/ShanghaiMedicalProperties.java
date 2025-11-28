package com.rubikstack.sis.insurance3.adapter.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "medical.shanghai")
public class ShanghaiMedicalProperties {
    private String baseUrl;
    private String appId;
    private String appSecret;
    private Integer timeout = 30000;
    private Integer maxRetries = 3;
    private String version = "1.0";
    private String charset = "UTF-8";

    // 北京医保特有配置
    private String hospitalCode;
    private String operatorCode;
    private String operatorName;
    private String businessType;
}

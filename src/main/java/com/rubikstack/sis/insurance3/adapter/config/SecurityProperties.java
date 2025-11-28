package com.rubikstack.sis.insurance3.adapter.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "security")
@Data
public class SecurityProperties {

    /**
     * 是否启用安全校验
     */
    private boolean enabled = true;

    /**
     * IP白名单配置
     */
    private IpWhitelistProperties ipWhitelist = new IpWhitelistProperties();

    /**
     * 签名配置
     */
    private SignatureProperties signature = new SignatureProperties();

    /**
     * 频率限制配置
     */
    private RateLimitProperties rateLimit = new RateLimitProperties();

    @Data
    public static class IpWhitelistProperties {
        private boolean enabled = true;
        private boolean allowEmpty = false; // 是否允许空白名单（允许所有IP）
        private int cacheTimeout = 1800; // 缓存超时时间（秒）
    }

    @Data
    public static class SignatureProperties {
        private boolean enabled = false;
        private String algorithm = "MD5";
        private int timestampTolerance = 300; // 时间戳容差（秒）
        private boolean nonceRequired = false; // 是否要求随机数
    }

    @Data
    public static class RateLimitProperties {
        private boolean enabled = true;
        private int defaultMaxRequests = 100; // 默认最大请求数
        private int timeWindow = 60; // 时间窗口（秒）
    }
}

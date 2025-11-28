package com.rubikstack.sis.insurance3.adapter.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.*;

@Configuration
@ConfigurationProperties(prefix = "security.hospitals")
@Data
public class HospitalSecurityConfig {

    private Map<String, HospitalConfig> configs = new HashMap<>();

    /**
     * 获取医院配置
     */
    public HospitalConfig getHospitalConfig(String hospitalCode) {
        return configs.get(hospitalCode);
    }

    /**
     * 获取所有医院配置
     */
    public Set<String> getAllHospitalCodes() {
        return configs.keySet();
    }

    /**
     * 医院配置类
     */
    @Data
    public static class HospitalConfig {

        /**
         * 医院名称
         */
        private String hospitalName;

        /**
         * 是否启用
         */
        private boolean enabled = true;

        /**
         * 医院密钥（用于签名）
         */
        private String secret;

        /**
         * IP白名单
         */
        private Set<String> ipWhitelist = new HashSet<>();

        /**
         * 允许访问的接口列表（为空表示允许所有）
         */
        private Set<String> allowedInterfaces = new HashSet<>();

        /**
         * 服务过期时间
         */
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime expireTime;

        /**
         * 每分钟最大请求数（0表示无限制）
         */
        private int maxRequestsPerMinute = 100;

        /**
         * 医院等级
         */
        private String hospitalLevel;

        /**
         * 联系人信息
         */
        private String contactPerson;
        private String contactPhone;
        private String contactEmail;

        /**
         * 备注信息
         */
        private String remark;
    }
}

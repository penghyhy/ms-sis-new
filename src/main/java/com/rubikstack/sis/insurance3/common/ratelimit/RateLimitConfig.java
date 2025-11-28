package com.rubikstack.sis.insurance3.common.ratelimit;

import com.rubikstack.sis.insurance3.adapter.enums.RateLimitDimension;
import com.rubikstack.sis.insurance3.adapter.enums.RateLimitStrategy;
import com.rubikstack.sis.insurance3.adapter.enums.RateLimitType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitConfig {

    /**
     * 省份代码
     */
    private String patientTypeCode;

    /**
     * 每秒允许的请求数
     */
    private double permitsPerSecond;

    /**
     * 限流器类型
     */
    private RateLimitType rateLimitType;

    /**
     * 突发流量允许的倍数
     */
    private int burstFactor;

    /**
     * 是否启用限流
     */
    private boolean enabled;

    /**
     * 限流维度
     */
    private RateLimitDimension dimension;

    /**
     * 限流策略
     */
    private RateLimitStrategy strategy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 默认配置
     */
    public static RateLimitConfig defaultConfig(String patientTypeCode) {
        return RateLimitConfig.builder()
                .patientTypeCode(patientTypeCode)
                .permitsPerSecond(10.0)
                .rateLimitType(RateLimitType.TOKEN_BUCKET)
                .burstFactor(2)
                .enabled(true)
                .dimension(RateLimitDimension.PROVINCE)
                .strategy(RateLimitStrategy.FAST_FAIL)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
    }
}






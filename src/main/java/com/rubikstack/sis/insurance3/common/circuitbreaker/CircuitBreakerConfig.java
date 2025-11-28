package com.rubikstack.sis.insurance3.common.circuitbreaker;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 熔断器配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "circuit-breaker")
public class CircuitBreakerConfig {

    /**
     * 失败阈值 - 达到此失败次数后打开熔断器
     */
    private int failureThreshold = 10;

    /**
     * 失败率阈值 - 达到此失败率后打开熔断器（百分比）
     */
    private double failureRateThreshold = 50.0;

    /**
     * 时间窗口大小（毫秒）- 统计失败率的时间窗口
     */
    private long timeWindowMillis = 60000; // 1分钟

    /**
     * 熔断器打开后的等待时间（毫秒）- 多久后进入半开状态
     */
    private long waitDurationInOpenState = 30000; // 30秒

    /**
     * 半开状态允许的请求数
     */
    private int permittedNumberOfCallsInHalfOpenState = 5;

    /**
     * 半开状态成功率阈值（百分比）- 达到此成功率后关闭熔断器
     */
    private double successRateInHalfOpenState = 80.0;

    /**
     * 是否启用熔断器
     */
    private boolean enabled = true;

    /**
     * 滑动窗口大小 - 用于统计的请求数量
     */
    private int slidingWindowSize = 100;
}

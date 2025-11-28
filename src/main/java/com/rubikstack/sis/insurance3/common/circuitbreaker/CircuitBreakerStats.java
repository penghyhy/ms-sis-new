package com.rubikstack.sis.insurance3.common.circuitbreaker;

import lombok.Builder;
import lombok.Data;

/**
 * 熔断器统计信息
 */
@Data
@Builder
public class CircuitBreakerStats {

    /**
     * 熔断器名称
     */
    private String name;

    /**
     * 当前状态
     */
    private CircuitBreakerState state;

    /**
     * 失败次数
     */
    private int failureCount;

    /**
     * 成功次数
     */
    private int successCount;

    /**
     * 总请求数
     */
    private int totalRequests;

    /**
     * 失败率
     */
    private double failureRate;

    /**
     * 成功率
     */
    private double successRate;

    /**
     * 最后一次失败时间
     */
    private long lastFailureTime;

    /**
     * 熔断器打开时间
     */
    private long openTime;

    /**
     * 半开状态尝试次数
     */
    private int halfOpenAttempts;

    /**
     * 半开状态成功次数
     */
    private int halfOpenSuccesses;

    /**
     * 获取半开状态成功率
     */
    public double getHalfOpenSuccessRate() {
        if (halfOpenAttempts == 0) {
            return 0.0;
        }
        return (double) halfOpenSuccesses / halfOpenAttempts * 100;
    }
}

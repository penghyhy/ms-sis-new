package com.rubikstack.sis.insurance3.common.circuitbreaker;

/**
 * 熔断器状态枚举
 */
public enum CircuitBreakerState {
    /**
     * 关闭状态 - 正常处理请求
     */
    CLOSED,

    /**
     * 打开状态 - 快速失败，不处理请求
     */
    OPEN,

    /**
     * 半开状态 - 尝试恢复，允许部分请求通过
     */
    HALF_OPEN
}

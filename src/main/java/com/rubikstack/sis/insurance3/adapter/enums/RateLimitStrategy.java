package com.rubikstack.sis.insurance3.adapter.enums;

/**
 * 限流策略
 */
public enum RateLimitStrategy {
    FAST_FAIL,       // 快速失败
    BLOCKING,        // 阻塞等待
    WARM_UP          // 预热
}
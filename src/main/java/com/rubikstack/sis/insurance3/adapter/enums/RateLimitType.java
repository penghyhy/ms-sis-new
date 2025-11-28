package com.rubikstack.sis.insurance3.adapter.enums;

/**
 * 限流器类型
 */
public enum RateLimitType {
    TOKEN_BUCKET,    // 令牌桶
    LEAKY_BUCKET,    // 漏桶
    FIXED_WINDOW,    // 固定窗口
    SLIDING_WINDOW   // 滑动窗口
}


package com.rubikstack.sis.insurance3.infrastructure.service;

import com.rubikstack.sis.insurance3.common.ratelimit.RateLimitConfig;
import com.rubikstack.sis.insurance3.common.ratelimit.RateLimitStats;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public interface RateLimiterService {

    /**
     * 尝试获取许可（省份维度限流）
     */
    boolean tryAcquire(String patientTypeCode);

    /**
     * 尝试获取许可（医院维度限流）
     */
    boolean tryAcquire(String patientTypeCode, String hospitalCode);

    /**
     * 尝试获取许可（交易类型维度限流）
     */
    boolean tryAcquire(String patientTypeCode, String hospitalCode, String transactionType);

    /**
     * 尝试获取许可（带超时时间）
     */
    boolean tryAcquire(String patientTypeCode, long timeout, TimeUnit unit);

    /**
     * 获取剩余许可数量
     */
    long getRemainingPermits(String patientTypeCode);

    /**
     * 获取限流配置
     */
    RateLimitConfig getRateLimitConfig(String patientTypeCode);

    /**
     * 更新限流配置
     */
    void updateRateLimitConfig(String patientTypeCode, RateLimitConfig config);

    /**
     * 重置限流器
     */
    void resetRateLimiter(String patientTypeCode);

    /**
     * 获取限流统计信息
     */
    RateLimitStats getRateLimitStats(String patientTypeCode);

    /**
     * 获取所有省份的限流统计
     */
    Map<String, RateLimitStats> getAllRateLimitStats();
}
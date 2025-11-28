package com.rubikstack.sis.insurance3.adapter.ratelimit;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.common.ratelimit.RateLimitConfig;
import com.rubikstack.sis.insurance3.common.ratelimit.RateLimitStats;
import com.rubikstack.sis.insurance3.infrastructure.cache.MedicalCacheService;
import com.rubikstack.sis.insurance3.infrastructure.service.RateLimiterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class RateLimitManager {

    @Autowired
    private RateLimiterService rateLimiterService;

    @Autowired
    private MedicalCacheService cacheService;

    /**
     * 检查限流
     */
    public boolean checkRateLimit(HisRequestDTO request) {
        String patientTypeCode = request.getPatientTypeCode();
        String hospitalCode = request.getHospitalCode();
        String transactionType = request.getTransactionType();

        return rateLimiterService.tryAcquire(patientTypeCode, hospitalCode, transactionType);
    }

    /**
     * 构建限流响应
     */
    public MedicalResponseVO buildRateLimitResponse(HisRequestDTO request) {
        String patientTypeCode = request.getPatientTypeCode();
        RateLimitStats stats = rateLimiterService.getRateLimitStats(patientTypeCode);

        return MedicalResponseVO.fail("RATE_LIMIT_EXCEEDED", "请求频率超限，请稍后重试")
                .withExtendInfo("province", patientTypeCode)
                .withExtendInfo("currentQps", stats.getCurrentQps())
                .withExtendInfo("rejectionRate", stats.getRejectionRate())
                .withExtendInfo("suggestion", "请降低请求频率或联系管理员调整限流配置")
                .withExtendInfo("retryAfter", "5") // 5秒后重试
                .withExtendInfo("timestamp", new Date());
    }

    /**
     * 获取限流面板信息
     */
    public Map<String, Object> getRateLimitDashboard() {
        Map<String, Object> dashboard = new HashMap<>();

        Map<String, RateLimitStats> allStats = rateLimiterService.getAllRateLimitStats();
        dashboard.put("stats", allStats);

        // 计算总体统计
        long totalRequests = 0;
        long totalAllowed = 0;
        long totalRejected = 0;

        for (RateLimitStats stats : allStats.values()) {
            totalRequests += stats.getTotalRequests();
            totalAllowed += stats.getAllowedRequests();
            totalRejected += stats.getRejectedRequests();
        }

        dashboard.put("totalRequests", totalRequests);
        dashboard.put("totalAllowed", totalAllowed);
        dashboard.put("totalRejected", totalRejected);
        dashboard.put("globalRejectionRate", totalRequests > 0 ?
                (double) totalRejected / totalRequests * 100 : 0.0);

        return dashboard;
    }

    /**
     * 动态调整限流配置
     */
    public void adjustRateLimit(String patientTypeCode, double newPermitsPerSecond) {
        RateLimitConfig currentConfig = rateLimiterService.getRateLimitConfig(patientTypeCode);
        currentConfig.setPermitsPerSecond(newPermitsPerSecond);
        currentConfig.setUpdateTime(new Date());

        rateLimiterService.updateRateLimitConfig(patientTypeCode, currentConfig);

        log.info("调整限流配置 - province: {}, newPermitsPerSecond: {}",
                patientTypeCode, newPermitsPerSecond);
    }
}
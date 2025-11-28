package com.rubikstack.sis.insurance3.adapter.task;

import com.rubikstack.sis.insurance3.common.circuitbreaker.impl.CircuitBreakerServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.var;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 熔断器清理定时任务
 */
@Component
@Slf4j
public class CircuitBreakerCleanupTask {

    @Autowired
    private CircuitBreakerServiceImpl circuitBreakerService;

    /**
     * 每小时清理一次非活跃的熔断器
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void cleanupInactiveCircuitBreakers() {
        try {
            // 清理24小时内没有活动的熔断器
            circuitBreakerService.cleanupInactiveCircuitBreakers(24 * 60 * 60 * 1000L);
            log.debug("熔断器清理任务执行完成");
        } catch (Exception e) {
            log.error("熔断器清理任务执行失败", e);
        }
    }

    /**
     * 每5分钟记录一次熔断器状态
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void logCircuitBreakerStatus() {
        try {
            var stats = circuitBreakerService.getAllStats();
            if (!stats.isEmpty()) {
                long openCount = stats.values().stream()
                        .filter(stat -> stat.getState().name().equals("OPEN"))
                        .count();
                long halfOpenCount = stats.values().stream()
                        .filter(stat -> stat.getState().name().equals("HALF_OPEN"))
                        .count();

                if (openCount > 0 || halfOpenCount > 0) {
                    log.info("熔断器状态统计 - 总数: {}, 打开: {}, 半开: {}",
                            stats.size(), openCount, halfOpenCount);
                }
            }
        } catch (Exception e) {
            log.error("记录熔断器状态失败", e);
        }
    }
}

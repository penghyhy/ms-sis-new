package com.rubikstack.sis.insurance3.common.circuitbreaker;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 熔断器实例
 */
@Data
@Slf4j
public class CircuitBreakerInstance {

    /**
     * 熔断器名称（通常是省份代码）
     */
    private final String name;

    /**
     * 熔断器配置
     */
    private final CircuitBreakerConfig config;

    /**
     * 当前状态
     */
    private final AtomicReference<CircuitBreakerState> state;

    /**
     * 失败次数
     */
    private final AtomicInteger failureCount;

    /**
     * 成功次数
     */
    private final AtomicInteger successCount;

    /**
     * 总请求数
     */
    private final AtomicInteger totalRequests;

    /**
     * 最后一次失败时间
     */
    private final AtomicLong lastFailureTime;

    /**
     * 熔断器打开时间
     */
    private final AtomicLong openTime;

    /**
     * 半开状态下的尝试请求数
     */
    private final AtomicInteger halfOpenAttempts;

    /**
     * 半开状态下的成功请求数
     */
    private final AtomicInteger halfOpenSuccesses;

    public CircuitBreakerInstance(String name, CircuitBreakerConfig config) {
        this.name = name;
        this.config = config;
        this.state = new AtomicReference<>(CircuitBreakerState.CLOSED);
        this.failureCount = new AtomicInteger(0);
        this.successCount = new AtomicInteger(0);
        this.totalRequests = new AtomicInteger(0);
        this.lastFailureTime = new AtomicLong(0);
        this.openTime = new AtomicLong(0);
        this.halfOpenAttempts = new AtomicInteger(0);
        this.halfOpenSuccesses = new AtomicInteger(0);
    }

    /**
     * 记录成功请求
     */
    public void recordSuccess() {
        successCount.incrementAndGet();
        totalRequests.incrementAndGet();

        if (state.get() == CircuitBreakerState.HALF_OPEN) {
            halfOpenAttempts.incrementAndGet();
            halfOpenSuccesses.incrementAndGet();

            // 检查是否应该关闭熔断器
            checkHalfOpenState();
        } else {
            // 在关闭状态下，定期重置计数器
            resetCountersIfNeeded();
        }

        log.debug("熔断器记录成功 - name: {}, state: {}, success: {}, total: {}",
                name, state.get(), successCount.get(), totalRequests.get());
    }

    /**
     * 记录失败请求
     */
    public void recordFailure() {
        failureCount.incrementAndGet();
        totalRequests.incrementAndGet();
        lastFailureTime.set(System.currentTimeMillis());

        if (state.get() == CircuitBreakerState.HALF_OPEN) {
            halfOpenAttempts.incrementAndGet();

            // 半开状态下失败，重新打开熔断器
            if (shouldOpenFromHalfOpen()) {
                transitionToOpen();
            }
        } else if (state.get() == CircuitBreakerState.CLOSED) {
            // 检查是否应该打开熔断器
            if (shouldOpen()) {
                transitionToOpen();
            }
        }

        log.debug("熔断器记录失败 - name: {}, state: {}, failure: {}, total: {}",
                name, state.get(), failureCount.get(), totalRequests.get());
    }

    /**
     * 判断是否允许请求通过
     */
    public boolean allowRequest() {
        if (!config.isEnabled()) {
            return true;
        }

        CircuitBreakerState currentState = state.get();

        switch (currentState) {
            case CLOSED:
                return true;

            case OPEN:
                // 检查是否应该进入半开状态
                if (shouldAttemptHalfOpen()) {
                    transitionToHalfOpen();
                    return true;
                }
                return false;

            case HALF_OPEN:
                // 半开状态下限制请求数量
                return halfOpenAttempts.get() < config.getPermittedNumberOfCallsInHalfOpenState();

            default:
                return true;
        }
    }

    /**
     * 判断是否应该打开熔断器
     */
    private boolean shouldOpen() {
        // 基于失败次数
        if (failureCount.get() >= config.getFailureThreshold()) {
            log.warn("熔断器达到失败次数阈值 - name: {}, failures: {}, threshold: {}",
                    name, failureCount.get(), config.getFailureThreshold());
            return true;
        }

        // 基于失败率
        if (totalRequests.get() >= config.getSlidingWindowSize()) {
            double failureRate = (double) failureCount.get() / totalRequests.get() * 100;
            if (failureRate >= config.getFailureRateThreshold()) {
                log.warn("熔断器达到失败率阈值 - name: {}, failureRate: {}%, threshold: {}%",
                        name, failureRate, config.getFailureRateThreshold());
                return true;
            }
        }

        return false;
    }

    /**
     * 判断是否应该从半开状态打开熔断器
     */
    private boolean shouldOpenFromHalfOpen() {
        if (halfOpenAttempts.get() < config.getPermittedNumberOfCallsInHalfOpenState()) {
            return false;
        }

        double successRate = (double) halfOpenSuccesses.get() / halfOpenAttempts.get() * 100;
        return successRate < config.getSuccessRateInHalfOpenState();
    }

    /**
     * 检查半开状态是否应该关闭
     */
    private void checkHalfOpenState() {
        if (halfOpenAttempts.get() >= config.getPermittedNumberOfCallsInHalfOpenState()) {
            double successRate = (double) halfOpenSuccesses.get() / halfOpenAttempts.get() * 100;
            if (successRate >= config.getSuccessRateInHalfOpenState()) {
                transitionToClosed();
            } else {
                transitionToOpen();
            }
        }
    }

    /**
     * 判断是否应该尝试进入半开状态
     */
    private boolean shouldAttemptHalfOpen() {
        long openDuration = System.currentTimeMillis() - openTime.get();
        return openDuration >= config.getWaitDurationInOpenState();
    }

    /**
     * 切换到打开状态
     */
    private void transitionToOpen() {
        state.set(CircuitBreakerState.OPEN);
        openTime.set(System.currentTimeMillis());
        halfOpenAttempts.set(0);
        halfOpenSuccesses.set(0);

        log.warn("熔断器切换到打开状态 - name: {}", name);
    }

    /**
     * 切换到半开状态
     */
    private void transitionToHalfOpen() {
        state.set(CircuitBreakerState.HALF_OPEN);
        halfOpenAttempts.set(0);
        halfOpenSuccesses.set(0);

        log.info("熔断器切换到半开状态 - name: {}", name);
    }

    /**
     * 切换到关闭状态
     */
    private void transitionToClosed() {
        state.set(CircuitBreakerState.CLOSED);
        resetCounters();

        log.info("熔断器切换到关闭状态 - name: {}", name);
    }

    /**
     * 重置计数器
     */
    private void resetCounters() {
        failureCount.set(0);
        successCount.set(0);
        totalRequests.set(0);
        halfOpenAttempts.set(0);
        halfOpenSuccesses.set(0);
    }

    /**
     * 如果需要则重置计数器（基于时间窗口）
     */
    private void resetCountersIfNeeded() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastFailureTime.get() > config.getTimeWindowMillis()) {
            resetCounters();
            log.debug("熔断器计数器重置 - name: {}", name);
        }
    }

    /**
     * 获取当前状态
     */
    public CircuitBreakerState getState() {
        return state.get();
    }

    /**
     * 获取失败率
     */
    public double getFailureRate() {
        int total = totalRequests.get();
        if (total == 0) {
            return 0.0;
        }
        return (double) failureCount.get() / total * 100;
    }

    /**
     * 获取成功率
     */
    public double getSuccessRate() {
        int total = totalRequests.get();
        if (total == 0) {
            return 0.0;
        }
        return (double) successCount.get() / total * 100;
    }

    /**
     * 获取统计信息
     */
    public CircuitBreakerStats getStats() {
        return CircuitBreakerStats.builder()
                .name(name)
                .state(state.get())
                .failureCount(failureCount.get())
                .successCount(successCount.get())
                .totalRequests(totalRequests.get())
                .failureRate(getFailureRate())
                .successRate(getSuccessRate())
                .lastFailureTime(lastFailureTime.get())
                .openTime(openTime.get())
                .halfOpenAttempts(halfOpenAttempts.get())
                .halfOpenSuccesses(halfOpenSuccesses.get())
                .build();
    }
}

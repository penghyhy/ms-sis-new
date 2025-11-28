package com.rubikstack.sis.insurance3.common.circuitbreaker;

import java.util.List;
import java.util.Map;

/**
 * 熔断器服务接口
 */
public interface CircuitBreakerService {

    /**
     * 判断熔断器是否打开
     */
    boolean isOpen(String circuitBreakerName);

    /**
     * 记录成功请求
     */
    void recordSuccess(String circuitBreakerName);

    /**
     * 记录失败请求
     */
    void recordFailure(String circuitBreakerName);

    /**
     * 判断是否允许请求通过
     */
    boolean allowRequest(String circuitBreakerName);

    /**
     * 获取熔断器状态
     */
    String getState(String circuitBreakerName);

    /**
     * 获取熔断器统计信息
     */
    CircuitBreakerStats getStats(String circuitBreakerName);

    /**
     * 获取所有熔断器统计信息
     */
    Map<String, CircuitBreakerStats> getAllStats();

    /**
     * 重置熔断器
     */
    void reset(String circuitBreakerName);

    /**
     * 重置所有熔断器
     */
    void resetAll();

    /**
     * 手动打开熔断器
     */
    void forceOpen(String circuitBreakerName);

    /**
     * 手动关闭熔断器
     */
    void forceClose(String circuitBreakerName);

    /**
     * 获取所有熔断器名称
     */
    List<String> getAllCircuitBreakerNames();
}

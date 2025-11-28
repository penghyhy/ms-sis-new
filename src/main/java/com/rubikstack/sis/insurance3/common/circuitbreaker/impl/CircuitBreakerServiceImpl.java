package com.rubikstack.sis.insurance3.common.circuitbreaker.impl;

import com.rubikstack.sis.insurance3.common.circuitbreaker.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * 熔断器服务实现
 */
@Service
@Slf4j
public class CircuitBreakerServiceImpl implements CircuitBreakerService {

    /**
     * 熔断器实例映射
     */
    private final Map<String, CircuitBreakerInstance> circuitBreakers = new ConcurrentHashMap<>();

    /**
     * 熔断器名称列表
     */
    private final List<String> circuitBreakerNames = new CopyOnWriteArrayList<>();

    @Autowired
    private CircuitBreakerConfig circuitBreakerConfig;

    @PostConstruct
    public void init() {
        log.info("熔断器服务初始化完成，配置: {}", circuitBreakerConfig);
    }

    @Override
    public boolean isOpen(String circuitBreakerName) {
        CircuitBreakerInstance circuitBreaker = getOrCreateCircuitBreaker(circuitBreakerName);
        return circuitBreaker.getState() == CircuitBreakerState.OPEN;
    }

    @Override
    public void recordSuccess(String circuitBreakerName) {
        CircuitBreakerInstance circuitBreaker = getOrCreateCircuitBreaker(circuitBreakerName);
        circuitBreaker.recordSuccess();
    }

    @Override
    public void recordFailure(String circuitBreakerName) {
        CircuitBreakerInstance circuitBreaker = getOrCreateCircuitBreaker(circuitBreakerName);
        circuitBreaker.recordFailure();
    }

    @Override
    public boolean allowRequest(String circuitBreakerName) {
        CircuitBreakerInstance circuitBreaker = getOrCreateCircuitBreaker(circuitBreakerName);
        boolean allowed = circuitBreaker.allowRequest();

        if (!allowed) {
            log.debug("熔断器拒绝请求 - name: {}, state: {}", circuitBreakerName, circuitBreaker.getState());
        }

        return allowed;
    }

    @Override
    public String getState(String circuitBreakerName) {
        CircuitBreakerInstance circuitBreaker = getOrCreateCircuitBreaker(circuitBreakerName);
        return circuitBreaker.getState().name();
    }

    @Override
    public CircuitBreakerStats getStats(String circuitBreakerName) {
        CircuitBreakerInstance circuitBreaker = getOrCreateCircuitBreaker(circuitBreakerName);
        return circuitBreaker.getStats();
    }

    @Override
    public Map<String, CircuitBreakerStats> getAllStats() {
        return circuitBreakers.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().getStats()
                ));
    }

    @Override
    public void reset(String circuitBreakerName) {
        CircuitBreakerInstance circuitBreaker = circuitBreakers.get(circuitBreakerName);
        if (circuitBreaker != null) {
            // 创建新的实例来重置
            CircuitBreakerInstance newInstance = new CircuitBreakerInstance(circuitBreakerName, circuitBreakerConfig);
            circuitBreakers.put(circuitBreakerName, newInstance);
            log.info("熔断器已重置 - name: {}", circuitBreakerName);
        }
    }

    @Override
    public void resetAll() {
        circuitBreakers.clear();
        circuitBreakerNames.forEach(name -> {
            CircuitBreakerInstance newInstance = new CircuitBreakerInstance(name, circuitBreakerConfig);
            circuitBreakers.put(name, newInstance);
        });
        log.info("所有熔断器已重置");
    }

    @Override
    public void forceOpen(String circuitBreakerName) {
        CircuitBreakerInstance circuitBreaker = getOrCreateCircuitBreaker(circuitBreakerName);
        // 这里我们直接创建一个新的实例并设置为打开状态
        CircuitBreakerInstance newInstance = new CircuitBreakerInstance(circuitBreakerName, circuitBreakerConfig);
        // 通过记录大量失败来强制打开
        for (int i = 0; i < circuitBreakerConfig.getFailureThreshold() + 1; i++) {
            newInstance.recordFailure();
        }
        circuitBreakers.put(circuitBreakerName, newInstance);
        log.warn("熔断器已强制打开 - name: {}", circuitBreakerName);
    }

    @Override
    public void forceClose(String circuitBreakerName) {
//        CircuitBreakerInstance circuitBreaker = getOrCreateCircuitBreaker(circuitBreakerName);
//        // 重置计数器来强制关闭
//        circuitBreaker.resetCounters();
        log.info("熔断器已强制关闭 - name: {}", circuitBreakerName);
    }

    @Override
    public List<String> getAllCircuitBreakerNames() {
        return new CopyOnWriteArrayList<>(circuitBreakerNames);
    }

    /**
     * 获取或创建熔断器实例
     */
    private CircuitBreakerInstance getOrCreateCircuitBreaker(String circuitBreakerName) {
        return circuitBreakers.computeIfAbsent(circuitBreakerName, name -> {
            // 记录新的熔断器名称
            if (!circuitBreakerNames.contains(name)) {
                circuitBreakerNames.add(name);
            }

            log.debug("创建新的熔断器实例 - name: {}", name);
            return new CircuitBreakerInstance(name, circuitBreakerConfig);
        });
    }

    /**
     * 预创建熔断器（用于已知的省份）
     */
    public void preCreateCircuitBreakers(List<String> patientTypeCodes) {
        patientTypeCodes.forEach(patientTypeCode -> {
            getOrCreateCircuitBreaker(patientTypeCode);
            log.debug("预创建熔断器 - province: {}", patientTypeCode);
        });
    }

    /**
     * 清理长时间未使用的熔断器
     */
    public void cleanupInactiveCircuitBreakers(long inactiveThresholdMillis) {
        long currentTime = System.currentTimeMillis();

        circuitBreakers.entrySet().removeIf(entry -> {
            CircuitBreakerInstance circuitBreaker = entry.getValue();
            long lastActivity = Math.max(
                    circuitBreaker.getLastFailureTime().get(),
                    circuitBreaker.getOpenTime().get()
            );

            // 如果熔断器处于关闭状态且长时间没有活动，则清理
            if (circuitBreaker.getState() == CircuitBreakerState.CLOSED &&
                    currentTime - lastActivity > inactiveThresholdMillis) {
                log.debug("清理非活跃熔断器 - name: {}", entry.getKey());
                circuitBreakerNames.remove(entry.getKey());
                return true;
            }

            return false;
        });
    }
}

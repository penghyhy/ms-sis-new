package com.rubikstack.sis.insurance3.adapter.controller;

import com.rubikstack.sis.insurance3.common.circuitbreaker.CircuitBreakerService;
import com.rubikstack.sis.insurance3.common.circuitbreaker.CircuitBreakerStats;
import com.rubikstack.sis.insurance3.common.result.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 熔断器管理控制器
 */
@RestController
@RequestMapping("/api/circuit-breaker")
@Slf4j
public class CircuitBreakerController {

    @Autowired
    private CircuitBreakerService circuitBreakerService;

    /**
     * 获取所有熔断器状态
     */
    @GetMapping("/status")
    public CommonResult<Map<String, CircuitBreakerStats>> getAllStatus() {
        try {
            Map<String, CircuitBreakerStats> stats = circuitBreakerService.getAllStats();
            return CommonResult.success(stats);
        } catch (Exception e) {
            log.error("获取熔断器状态失败", e);
            return CommonResult.fail("GET_CIRCUIT_BREAKER_STATUS_ERROR", "获取熔断器状态失败");
        }
    }

    /**
     * 获取指定熔断器状态
     */
    @GetMapping("/status/{name}")
    public CommonResult<CircuitBreakerStats> getStatus(@PathVariable String name) {
        try {
            CircuitBreakerStats stats = circuitBreakerService.getStats(name);
            return CommonResult.success(stats);
        } catch (Exception e) {
            log.error("获取熔断器状态失败: {}", name, e);
            return CommonResult.fail("GET_CIRCUIT_BREAKER_STATUS_ERROR", "获取熔断器状态失败: " + name);
        }
    }

    /**
     * 重置指定熔断器
     */
    @PostMapping("/reset/{name}")
    public CommonResult<Void> resetCircuitBreaker(@PathVariable String name) {
        try {
            circuitBreakerService.reset(name);
            log.info("熔断器已重置: {}", name);
            return CommonResult.success();
        } catch (Exception e) {
            log.error("重置熔断器失败: {}", name, e);
            return CommonResult.fail("RESET_CIRCUIT_BREAKER_ERROR", "重置熔断器失败: " + name);
        }
    }

    /**
     * 重置所有熔断器
     */
    @PostMapping("/reset-all")
    public CommonResult<Void> resetAllCircuitBreakers() {
        try {
            circuitBreakerService.resetAll();
            log.info("所有熔断器已重置");
            return CommonResult.success();
        } catch (Exception e) {
            log.error("重置所有熔断器失败", e);
            return CommonResult.fail("RESET_ALL_CIRCUIT_BREAKERS_ERROR", "重置所有熔断器失败");
        }
    }

    /**
     * 强制打开熔断器
     */
    @PostMapping("/force-open/{name}")
    public CommonResult<Void> forceOpenCircuitBreaker(@PathVariable String name) {
        try {
            circuitBreakerService.forceOpen(name);
            log.warn("熔断器已强制打开: {}", name);
            return CommonResult.success();
        } catch (Exception e) {
            log.error("强制打开熔断器失败: {}", name, e);
            return CommonResult.fail("FORCE_OPEN_CIRCUIT_BREAKER_ERROR", "强制打开熔断器失败: " + name);
        }
    }

    /**
     * 强制关闭熔断器
     */
    @PostMapping("/force-close/{name}")
    public CommonResult<Void> forceCloseCircuitBreaker(@PathVariable String name) {
        try {
            circuitBreakerService.forceClose(name);
            log.info("熔断器已强制关闭: {}", name);
            return CommonResult.success();
        } catch (Exception e) {
            log.error("强制关闭熔断器失败: {}", name, e);
            return CommonResult.fail("FORCE_CLOSE_CIRCUIT_BREAKER_ERROR", "强制关闭熔断器失败: " + name);
        }
    }
}
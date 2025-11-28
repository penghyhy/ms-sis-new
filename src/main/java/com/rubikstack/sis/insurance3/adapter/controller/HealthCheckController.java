package com.rubikstack.sis.insurance3.adapter.controller;

import com.rubikstack.sis.insurance3.adapter.strategy.factory.MedicalStrategyFactory;
import com.rubikstack.sis.insurance3.common.result.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/health")
@Slf4j
public class HealthCheckController {

    @Autowired
    private MedicalStrategyFactory strategyFactory;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @GetMapping
    public CommonResult<Map<String, Object>> health() {
        Map<String, Object> healthInfo = new HashMap<>();

        // 数据库健康检查
        healthInfo.put("database", checkDatabase());

        // Redis健康检查
        healthInfo.put("redis", checkRedis());

        // 支持的省份
        healthInfo.put("supportedProvinces", strategyFactory.getSupportedProvinces());

        // 系统信息
        healthInfo.put("system", getSystemInfo());

        return CommonResult.success(healthInfo);
    }

    private String checkDatabase() {
        try {
            dataSource.getConnection().close();
            return "UP";
        } catch (Exception e) {
            log.error("数据库健康检查失败", e);
            return "DOWN";
        }
    }

    private String checkRedis() {
        try {
            redisTemplate.opsForValue().get("health-check");
            return "UP";
        } catch (Exception e) {
            log.error("Redis健康检查失败", e);
            return "DOWN";
        }
    }

    private Map<String, Object> getSystemInfo() {
        Map<String, Object> systemInfo = new HashMap<>();
        systemInfo.put("timestamp", new Date());
        systemInfo.put("javaVersion", System.getProperty("java.version"));
        systemInfo.put("osName", System.getProperty("os.name"));
        systemInfo.put("memoryUsage", Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        return systemInfo;
    }
}
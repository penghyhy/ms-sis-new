package com.rubikstack.sis.insurance3.infrastructure.service.impl;

import com.rubikstack.sis.insurance3.adapter.enums.RateLimitDimension;
import com.rubikstack.sis.insurance3.adapter.enums.RateLimitStrategy;
import com.rubikstack.sis.insurance3.adapter.enums.RateLimitType;
import com.rubikstack.sis.insurance3.adapter.enums.RateLimiterStatus;
import com.rubikstack.sis.insurance3.common.ratelimit.*;
import com.rubikstack.sis.insurance3.infrastructure.cache.MedicalCacheService;
import com.rubikstack.sis.insurance3.infrastructure.service.RateLimiterService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.client.RedisConnection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.ReturnType;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class RedisRateLimiterServiceImpl implements RateLimiterService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private MedicalCacheService cacheService;

    private final Map<String, RateLimitConfig> rateLimitConfigs = new ConcurrentHashMap<>();
    private final Map<String, RateLimitStats> rateLimitStats = new ConcurrentHashMap<>();

    private static final String RATE_LIMIT_KEY_PREFIX = "rate_limit:";
    private static final String CONFIG_KEY_PREFIX = "rate_limit_config:";
    private static final String STATS_KEY_PREFIX = "rate_limit_stats:";

    @PostConstruct
    public void init() {
        // 初始化默认配置
        initDefaultConfigs();

        // 从缓存加载配置
        loadConfigsFromCache();

        // 启动统计任务
        startStatsTask();
    }

    @Override
    public boolean tryAcquire(String patientTypeCode) {
        return tryAcquire(patientTypeCode, null, null);
    }

    @Override
    public boolean tryAcquire(String patientTypeCode, String hospitalCode) {
        return tryAcquire(patientTypeCode, hospitalCode, null);
    }

    @Override
    public boolean tryAcquire(String patientTypeCode, String hospitalCode, String transactionType) {
        RateLimitConfig config = getRateLimitConfig(patientTypeCode);

        // 检查限流是否启用
        if (!config.isEnabled()) {
            return true;
        }

        String rateLimitKey = buildRateLimitKey(patientTypeCode, hospitalCode, transactionType);
        RateLimitStats stats = getOrCreateStats(patientTypeCode);

        try {
            boolean acquired = acquirePermit(rateLimitKey, config);

            if (acquired) {
                stats.incrementAllowed();
                log.debug("限流通过 - province: {}, hospital: {}, type: {}",
                        patientTypeCode, hospitalCode, transactionType);
            } else {
                stats.incrementRejected();
                log.warn("限流拒绝 - province: {}, hospital: {}, type: {}",
                        patientTypeCode, hospitalCode, transactionType);
            }

            // 更新统计信息状态
            updateStatsStatus(stats);

            return acquired;

        } catch (Exception e) {
            log.error("限流检查异常", e);
            // 限流服务异常时，默认允许通过，避免影响正常业务
            return true;
        }
    }

    @Override
    public boolean tryAcquire(String patientTypeCode, long timeout, TimeUnit unit) {
        RateLimitConfig config = getRateLimitConfig(patientTypeCode);

        if (!config.isEnabled()) {
            return true;
        }

        String rateLimitKey = buildRateLimitKey(patientTypeCode, null, null);
        long endTime = System.currentTimeMillis() + unit.toMillis(timeout);

        while (System.currentTimeMillis() < endTime) {
            if (acquirePermit(rateLimitKey, config)) {
                getOrCreateStats(patientTypeCode).incrementAllowed();
                return true;
            }

            try {
                Thread.sleep(10); // 短暂休眠后重试
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        getOrCreateStats(patientTypeCode).incrementRejected();
        return false;
    }

    @Override
    public long getRemainingPermits(String patientTypeCode) {
        RateLimitConfig config = getRateLimitConfig(patientTypeCode);
        String rateLimitKey = buildRateLimitKey(patientTypeCode, null, null);

        try {
            return getRemainingPermits(rateLimitKey, config);
        } catch (Exception e) {
            log.error("获取剩余许可异常", e);
            return Long.MAX_VALUE;
        }
    }

    @Override
    public RateLimitConfig getRateLimitConfig(String patientTypeCode) {
        RateLimitConfig config = rateLimitConfigs.get(patientTypeCode);
        if (config == null) {
            config = loadConfigFromCache(patientTypeCode);
            if (config == null) {
                config = RateLimitConfig.defaultConfig(patientTypeCode);
                rateLimitConfigs.put(patientTypeCode, config);
            }
        }
        return config;
    }

    @Override
    public void updateRateLimitConfig(String patientTypeCode, RateLimitConfig config) {
        config.setUpdateTime(new Date());
        rateLimitConfigs.put(patientTypeCode, config);

        // 更新到缓存
        cacheService.cacheProvinceConfig(CONFIG_KEY_PREFIX + patientTypeCode, config);

        log.info("更新限流配置 - province: {}, permitsPerSecond: {}",
                patientTypeCode, config.getPermitsPerSecond());
    }

    @Override
    public void resetRateLimiter(String patientTypeCode) {
        String rateLimitKey = buildRateLimitKey(patientTypeCode, null, null);
        redisTemplate.delete(rateLimitKey);

        RateLimitStats stats = getOrCreateStats(patientTypeCode);
        stats.setTotalRequests(0);
        stats.setAllowedRequests(0);
        stats.setRejectedRequests(0);
        stats.setCurrentQps(0.0);
        stats.setAverageQps(0.0);
        stats.setStatus(RateLimiterStatus.NORMAL);
        stats.setStartTime(new Date());
        stats.setLastUpdateTime(new Date());

        log.info("重置限流器 - province: {}", patientTypeCode);
    }

    @Override
    public RateLimitStats getRateLimitStats(String patientTypeCode) {
        return rateLimitStats.getOrDefault(patientTypeCode, RateLimitStats.empty(patientTypeCode));
    }

    @Override
    public Map<String, RateLimitStats> getAllRateLimitStats() {
        return new HashMap<>(rateLimitStats);
    }

    /**
     * 获取许可（令牌桶算法）
     */
    private boolean acquirePermit(String rateLimitKey, RateLimitConfig config) {
        switch (config.getRateLimitType()) {
            case TOKEN_BUCKET:
                return acquireTokenBucket(rateLimitKey, config);
            case FIXED_WINDOW:
                return acquireFixedWindow(rateLimitKey, config);
            case SLIDING_WINDOW:
                return acquireSlidingWindow(rateLimitKey, config);
            case LEAKY_BUCKET:
                return acquireLeakyBucket(rateLimitKey, config);
            default:
                return acquireTokenBucket(rateLimitKey, config);
        }
    }

    /**
     * 令牌桶算法
     */
    private boolean acquireTokenBucket(String rateLimitKey, RateLimitConfig config) {
        String tokensKey = rateLimitKey + ":tokens";
        String timestampKey = rateLimitKey + ":timestamp";

        double permitsPerSecond = config.getPermitsPerSecond();
        int burstCapacity = (int) (permitsPerSecond * config.getBurstFactor());

        // 修复后的Lua脚本
        String luaScript =
                "local tokens_key = KEYS[1] " +
                        "local timestamp_key = KEYS[2] " +
                        "local rate = tonumber(ARGV[1]) " +
                        "local capacity = tonumber(ARGV[2]) " +
                        "local now = tonumber(ARGV[3]) " +
                        "local requested = tonumber(ARGV[4]) " +

                        // 设置合理的TTL，最大不超过1小时
                        "local ttl = math.min(3600, math.floor(capacity / rate * 2)) " +

                        "local last_tokens = tonumber(redis.call('get', tokens_key)) " +
                        "if last_tokens == nil then " +
                        "  last_tokens = capacity " +
                        "end " +

                        "local last_refreshed = tonumber(redis.call('get', timestamp_key)) " +
                        "if last_refreshed == nil then " +
                        "  last_refreshed = now " +  // 修正：初始化为当前时间
                        "end " +

                        "local delta = math.max(0, now - last_refreshed) " +
                        "local filled_tokens = math.min(capacity, last_tokens + (delta * rate)) " +
                        "local allowed = filled_tokens >= requested " +
                        "local new_tokens = filled_tokens " +

                        "if allowed then " +
                        "  new_tokens = filled_tokens - requested " +
                        "  redis.call('setex', tokens_key, ttl, new_tokens) " +
                        "  redis.call('setex', timestamp_key, ttl, now) " +
                        "else " +
                        "  -- 被拒绝时只更新时间戳，不更新令牌数" +
                        "  redis.call('setex', timestamp_key, ttl, now) " +
                        "end " +

                        "return allowed and 1 or 0 ";  // 明确返回1或0

        List<String> keys = Arrays.asList(tokensKey, timestampKey);
        List<String> args = Arrays.asList(
                String.valueOf(permitsPerSecond),
                String.valueOf(burstCapacity),
                String.valueOf(System.currentTimeMillis() / 1000),
                "1"
        );

        try {
            Object result = redisTemplate.execute((RedisCallback<Object>) connection -> {
                // 转换为字节数组
                List<byte[]> allBytes = new ArrayList<>();

                // 添加 keys
                for (String key : keys) {
                    allBytes.add(key.getBytes(StandardCharsets.UTF_8));
                }

                // 添加 args
                for (String arg : args) {
                    allBytes.add(arg.getBytes(StandardCharsets.UTF_8));
                }

                return connection.eval(
                        luaScript.getBytes(StandardCharsets.UTF_8),
                        ReturnType.INTEGER,
                        keys.size(), // 前 N 个是 keys
                        allBytes.toArray(new byte[0][])
                );
            });

            // 处理结果
            if (result instanceof Number) {
                return ((Number) result).intValue() == 1;
            }
            return false;

        } catch (Exception e) {
            // 记录日志并降级处理
            log.error("令牌桶限流检查失败, key: {}", rateLimitKey, e);
            // 根据业务需求决定降级策略：true(放行) 或 false(拒绝)
            return true; // 失败时放行，避免影响正常业务
        }
    }

    /**
     * 固定窗口算法
     */
    private boolean acquireFixedWindow(String rateLimitKey, RateLimitConfig config) {
        long currentWindow = System.currentTimeMillis() / 1000; // 每秒一个窗口
        String windowKey = rateLimitKey + ":" + currentWindow;

        Long count = redisTemplate.opsForValue().increment(windowKey);
        if (count != null && count == 1) {
            // 第一个请求，设置过期时间
            redisTemplate.expire(windowKey, Duration.ofSeconds(2)); // 多1秒的缓冲
        }

        return count != null && count <= config.getPermitsPerSecond();
    }

    /**
     * 滑动窗口算法
     */
    private boolean acquireSlidingWindow(String rateLimitKey, RateLimitConfig config) {
        long currentTime = System.currentTimeMillis();
        long windowSize = 1000; // 1秒窗口
        long currentWindow = currentTime / windowSize * windowSize;
        String windowKey = rateLimitKey + ":" + currentWindow;

        // 清理过期窗口（简化实现）
        Long count = redisTemplate.opsForValue().increment(windowKey);
        if (count != null && count == 1) {
            redisTemplate.expire(windowKey, Duration.ofSeconds(2));
        }

        // 检查前一个窗口
        long prevWindow = currentWindow - windowSize;
        String prevWindowKey = rateLimitKey + ":" + prevWindow;
        Long prevCount = (Long) redisTemplate.opsForValue().get(prevWindowKey);

        // 计算加权请求数（简化实现）
        double weightedCount = (count != null ? count : 0) +
                (prevCount != null ? prevCount * 0.3 : 0);

        return weightedCount <= config.getPermitsPerSecond();
    }

    /**
     * 漏桶算法
     */
    private boolean acquireLeakyBucket(String rateLimitKey, RateLimitConfig config) {
        // 简化实现，使用Redis List模拟漏桶
        String bucketKey = rateLimitKey + ":bucket";
        long currentTime = System.currentTimeMillis();

        // 清理过期请求
        Long bucketSize = redisTemplate.opsForList().size(bucketKey);
        if (bucketSize != null && bucketSize > 0) {
            // 计算应该漏出的请求数
            long leakInterval = (long) (1000 / config.getPermitsPerSecond());
            Long firstRequestTime = (Long) redisTemplate.opsForList().index(bucketKey, 0);
            if (firstRequestTime != null) {
                long leakedCount = (currentTime - firstRequestTime) / leakInterval;
                leakedCount = Math.min(leakedCount, bucketSize);

                if (leakedCount > 0) {
                    for (long i = 0; i < leakedCount; i++) {
                        redisTemplate.opsForList().leftPop(bucketKey);
                    }
                }
            }
        }

        // 检查桶容量
        bucketSize = redisTemplate.opsForList().size(bucketKey);
        int capacity = (int) (config.getPermitsPerSecond() * config.getBurstFactor());

        if (bucketSize != null && bucketSize < capacity) {
            // 添加当前请求到桶中
            redisTemplate.opsForList().rightPush(bucketKey, currentTime);
            redisTemplate.expire(bucketKey, Duration.ofSeconds(10));
            return true;
        }

        return false;
    }

    /**
     * 获取剩余许可数量
     */
    private long getRemainingPermits(String rateLimitKey, RateLimitConfig config) {
        // 简化实现，针对令牌桶算法
        String tokensKey = rateLimitKey + ":tokens";
        Long tokens = (Long) redisTemplate.opsForValue().get(tokensKey);

        if (tokens != null) {
            return tokens;
        }

        // 如果没有找到令牌，返回突发容量
        return (long) (config.getPermitsPerSecond() * config.getBurstFactor());
    }

    /**
     * 构建限流键
     */
    private String buildRateLimitKey(String patientTypeCode, String hospitalCode, String transactionType) {
        StringBuilder keyBuilder = new StringBuilder(RATE_LIMIT_KEY_PREFIX);
        keyBuilder.append(patientTypeCode);

        if (hospitalCode != null) {
            keyBuilder.append(":").append(hospitalCode);
        }

        if (transactionType != null) {
            keyBuilder.append(":").append(transactionType);
        }

        return keyBuilder.toString();
    }

    /**
     * 获取或创建统计信息
     */
    private RateLimitStats getOrCreateStats(String patientTypeCode) {
        return rateLimitStats.computeIfAbsent(patientTypeCode,
                key -> RateLimitStats.empty(patientTypeCode));
    }

    /**
     * 更新统计信息状态
     */
    private void updateStatsStatus(RateLimitStats stats) {
        double rejectionRate = stats.getRejectionRate();

        if (rejectionRate > 50) {
            stats.setStatus(RateLimiterStatus.BLOCKED);
        } else if (rejectionRate > 20) {
            stats.setStatus(RateLimiterStatus.CRITICAL);
        } else if (rejectionRate > 5) {
            stats.setStatus(RateLimiterStatus.WARNING);
        } else {
            stats.setStatus(RateLimiterStatus.NORMAL);
        }
    }

    /**
     * 初始化默认配置
     */
    private void initDefaultConfigs() {
        // 浙江医保 - 较严格的限流
        RateLimitConfig beijingConfig = RateLimitConfig.builder()
                .patientTypeCode("33")
                .permitsPerSecond(5.0)
                .rateLimitType(RateLimitType.TOKEN_BUCKET)
                .burstFactor(2)
                .enabled(true)
                .dimension(RateLimitDimension.PROVINCE)
                .strategy(RateLimitStrategy.FAST_FAIL)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        rateLimitConfigs.put("33", beijingConfig);

        // 上海医保 - 中等限流
        RateLimitConfig shanghaiConfig = RateLimitConfig.builder()
                .patientTypeCode("310000")
                .permitsPerSecond(10.0)
                .rateLimitType(RateLimitType.TOKEN_BUCKET)
                .burstFactor(3)
                .enabled(true)
                .dimension(RateLimitDimension.PROVINCE)
                .strategy(RateLimitStrategy.FAST_FAIL)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        rateLimitConfigs.put("310000", shanghaiConfig);

        // 其他省份 - 默认限流
        RateLimitConfig defaultConfig = RateLimitConfig.builder()
                .patientTypeCode("default")
                .permitsPerSecond(20.0)
                .rateLimitType(RateLimitType.TOKEN_BUCKET)
                .burstFactor(5)
                .enabled(true)
                .dimension(RateLimitDimension.PROVINCE)
                .strategy(RateLimitStrategy.FAST_FAIL)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        rateLimitConfigs.put("default", defaultConfig);
    }

    /**
     * 从缓存加载配置
     */
    private void loadConfigsFromCache() {
        for (String patientTypeCode : Arrays.asList("110000", "310000", "440000")) {
            RateLimitConfig cachedConfig = loadConfigFromCache(patientTypeCode);
            if (cachedConfig != null) {
                rateLimitConfigs.put(patientTypeCode, cachedConfig);
                log.info("从缓存加载限流配置 - province: {}", patientTypeCode);
            }
        }
    }

    /**
     * 从缓存加载单个配置
     */
    private RateLimitConfig loadConfigFromCache(String patientTypeCode) {
        return cacheService.getProvinceConfig(CONFIG_KEY_PREFIX + patientTypeCode, RateLimitConfig.class);
    }

    /**
     * 启动统计任务
     */
    private void startStatsTask() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "RateLimit-Stats-Thread");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(() -> {
            try {
                updateCurrentQps();
                saveStatsToCache();
                logStats();
            } catch (Exception e) {
                log.error("限流统计任务异常", e);
            }
        }, 5, 5, TimeUnit.SECONDS);
    }

    /**
     * 更新当前QPS
     */
    private void updateCurrentQps() {
        for (RateLimitStats stats : rateLimitStats.values()) {
            // 计算最近1秒的QPS
            long currentTime = System.currentTimeMillis();
            long timeDiff = currentTime - stats.getLastUpdateTime().getTime();

            if (timeDiff > 0) {
                double qps = (double) stats.getTotalRequests() / (timeDiff / 1000.0);
                stats.setCurrentQps(qps);
            }
        }
    }

    /**
     * 保存统计信息到缓存
     */
    private void saveStatsToCache() {
        for (RateLimitStats stats : rateLimitStats.values()) {
            cacheService.cacheStatistics(STATS_KEY_PREFIX + stats.getPatientTypeCode(), stats, 60000L);
        }
    }

    /**
     * 记录统计日志
     */
    private void logStats() {
        if (log.isDebugEnabled()) {
            for (RateLimitStats stats : rateLimitStats.values()) {
                log.debug("限流统计 - province: {}, total: {}, allowed: {}, rejected: {}, qps: {:.2f}, rejectionRate: {:.2f}%",
                        stats.getPatientTypeCode(), stats.getTotalRequests(), stats.getAllowedRequests(),
                        stats.getRejectedRequests(), stats.getCurrentQps(), stats.getRejectionRate());
            }
        }
    }
}

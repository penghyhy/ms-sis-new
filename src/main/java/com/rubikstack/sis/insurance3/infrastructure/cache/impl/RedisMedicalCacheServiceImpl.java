package com.rubikstack.sis.insurance3.infrastructure.cache.impl;

import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalTransaction;
import com.rubikstack.sis.insurance3.infrastructure.cache.MedicalCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class RedisMedicalCacheServiceImpl implements MedicalCacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String TRANSACTION_KEY_PREFIX = "medical:transaction:";
    private static final String TRANSACTION_HIS_ORDER_KEY_PREFIX = "medical:transaction:his_order:";
    private static final String CONFIG_KEY_PREFIX = "medical:config:";
    private static final String RESULT_KEY_PREFIX = "medical:result:";
    private static final String STATISTICS_KEY_PREFIX = "medical:statistics:";
    private static final String PROVINCE_SUPPORT_KEY_PREFIX = "medical:province:support:";
    private static final String COUNTER_KEY_PREFIX = "medical:counter:";

    @Override
    public void cacheTransaction(String requestId, MedicalTransaction transaction) {
        String key = TRANSACTION_KEY_PREFIX + requestId;
        try {
            redisTemplate.opsForValue().set(key, transaction, Duration.ofHours(24));
        } catch (Exception e) {
            log.warn("缓存交易信息失败", e);
        }
    }

    @Override
    public MedicalTransaction getTransaction(String requestId) {
        String key = TRANSACTION_KEY_PREFIX + requestId;
        try {
            return (MedicalTransaction) redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("获取缓存交易信息失败", e);
            return null;
        }
    }

    @Override
    public MedicalTransaction getTransactionByHisOrderNo(String hisOrderNo) {
        String key = TRANSACTION_HIS_ORDER_KEY_PREFIX + hisOrderNo;
        try {
            String requestId = (String) redisTemplate.opsForValue().get(key);
            if (requestId != null) {
                return getTransaction(requestId);
            }
        } catch (Exception e) {
            log.warn("通过HIS订单号获取缓存交易信息失败", e);
        }
        return null;
    }

    @Override
    public void cacheTransactionByHisOrderNo(String hisOrderNo, MedicalTransaction transaction) {
        String key = TRANSACTION_HIS_ORDER_KEY_PREFIX + hisOrderNo;
        try {
            redisTemplate.opsForValue().set(key, transaction.getRequestId(), Duration.ofHours(24));
        } catch (Exception e) {
            log.warn("缓存HIS订单号映射失败", e);
        }
    }

    @Override
    public void cacheProvinceConfig(String patientTypeCode, Object config) {
        String key = CONFIG_KEY_PREFIX + patientTypeCode;
        try {
            redisTemplate.opsForValue().set(key, config, Duration.ofDays(1));
        } catch (Exception e) {
            log.warn("缓存省份配置失败", e);
        }
    }

    @Override
    public <T> T getProvinceConfig(String patientTypeCode, Class<T> clazz) {
        String key = CONFIG_KEY_PREFIX + patientTypeCode;
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null && clazz.isInstance(value)) {
                return clazz.cast(value);
            }
        } catch (Exception e) {
            log.warn("获取缓存省份配置失败", e);
        }
        return null;
    }

    @Override
    public void cacheInterfaceResult(String key, Object result, long timeout) {
        String cacheKey = RESULT_KEY_PREFIX + key;
        try {
            redisTemplate.opsForValue().set(cacheKey, result, Duration.ofMillis(timeout));
        } catch (Exception e) {
            log.warn("缓存接口结果失败", e);
        }
    }

    @Override
    public <T> T getInterfaceResult(String key, Class<T> clazz) {
        String cacheKey = RESULT_KEY_PREFIX + key;
        try {
            Object value = redisTemplate.opsForValue().get(cacheKey);
            if (value != null && clazz.isInstance(value)) {
                return clazz.cast(value);
            }
        } catch (Exception e) {
            log.warn("获取缓存接口结果失败", e);
        }
        return null;
    }

    @Override
    public void cacheProvinceSupport(String patientTypeCode, List<String> supportedBusinessTypes) {
        String key = PROVINCE_SUPPORT_KEY_PREFIX + patientTypeCode;
        try {
            redisTemplate.opsForValue().set(key, supportedBusinessTypes, Duration.ofDays(1));
        } catch (Exception e) {
            log.warn("缓存省份支持业务类型失败", e);
        }
    }

    @Override
    public List<String> getProvinceSupport(String patientTypeCode) {
        String key = PROVINCE_SUPPORT_KEY_PREFIX + patientTypeCode;
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value instanceof List) {
                return (List<String>) value;
            }
        } catch (Exception e) {
            log.warn("获取缓存省份支持业务类型失败", e);
        }
        return null;
    }

    @Override
    public void cacheStatistics(String key, Object statistics, long timeout) {
        String cacheKey = STATISTICS_KEY_PREFIX + key;
        try {
            redisTemplate.opsForValue().set(cacheKey, statistics, Duration.ofMillis(timeout));
        } catch (Exception e) {
            log.warn("缓存统计信息失败", e);
        }
    }

    @Override
    public <T> T getStatistics(String key, Class<T> clazz) {
        String cacheKey = STATISTICS_KEY_PREFIX + key;
        try {
            Object value = redisTemplate.opsForValue().get(cacheKey);
            if (value != null && clazz.isInstance(value)) {
                return clazz.cast(value);
            }
        } catch (Exception e) {
            log.warn("获取缓存统计信息失败", e);
        }
        return null;
    }

    @Override
    public Long incrementCounter(String key) {
        String counterKey = COUNTER_KEY_PREFIX + key;
        try {
            return redisTemplate.opsForValue().increment(counterKey);
        } catch (Exception e) {
            log.warn("计数器自增失败", e);
            return 0L;
        }
    }

    @Override
    public boolean exists(String key) {
        try {
            Boolean exists = redisTemplate.hasKey(key);
            return exists != null && exists;
        } catch (Exception e) {
            log.warn("检查缓存键是否存在失败", e);
            return false;
        }
    }

    @Override
    public void remove(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("删除缓存键失败", e);
        }
    }

    @Override
    public void setExpire(String key, long timeout) {
        try {
            redisTemplate.expire(key, Duration.ofMillis(timeout));
        } catch (Exception e) {
            log.warn("设置缓存过期时间失败", e);
        }
    }

    @Override
    public Set<String> keys(String pattern) {
        try {
            return redisTemplate.keys(pattern);
        } catch (Exception e) {
            log.warn("查询缓存键失败", e);
            return Collections.emptySet();
        }
    }
}
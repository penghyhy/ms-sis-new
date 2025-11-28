package com.rubikstack.sis.insurance3.infrastructure.cache;

import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalTransaction;

import java.util.List;
import java.util.Set;

/**
 * 医保缓存服务接口
 * 定义了缓存医保交易记录、省份配置、接口调用结果和统计数据等功能的方法。
 * 提供了缓存和查询操作，以及对缓存数据的过期管理。
 */
public interface MedicalCacheService {

    void cacheTransaction(String requestId, MedicalTransaction transaction);

    MedicalTransaction getTransaction(String requestId);

    MedicalTransaction getTransactionByHisOrderNo(String hisOrderNo);

    void cacheProvinceConfig(String patientTypeCode, Object config);

    <T> T getProvinceConfig(String patientTypeCode, Class<T> clazz);

    void cacheInterfaceResult(String key, Object result, long timeout);

    <T> T getInterfaceResult(String key, Class<T> clazz);

    boolean exists(String key);

    void remove(String key);

    // 新增方法
    void cacheTransactionByHisOrderNo(String hisOrderNo, MedicalTransaction transaction);

    void cacheProvinceSupport(String patientTypeCode, List<String> supportedBusinessTypes);

    List<String> getProvinceSupport(String patientTypeCode);

    void cacheStatistics(String key, Object statistics, long timeout);

    <T> T getStatistics(String key, Class<T> clazz);

    Long incrementCounter(String key);

    void setExpire(String key, long timeout);

    Set<String> keys(String pattern);
}
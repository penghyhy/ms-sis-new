package com.rubikstack.sis.insurance3.adapter.strategy.context;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.enums.TransactionTypeEnum;
import com.rubikstack.sis.insurance3.adapter.strategy.MedicalInsuranceStrategy;
import com.rubikstack.sis.insurance3.adapter.strategy.factory.MedicalStrategyFactory;
import com.rubikstack.sis.insurance3.common.circuitbreaker.CircuitBreakerService;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.infrastructure.cache.MedicalCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 医保策略上下文
 * 策略的上下文，执行具体的策略
 * 负责根据省份代码和交易类型选择正确的策略，并执行策略。这里也可以包含一些与策略执行相关的通用逻辑，比如策略的查找、交易类型的路由等。
 * 根据省份代码获取策略：从策略工厂中获取对应省份的策略实现。
 *
 * 根据交易类型执行策略：调用策略的通用执行方法（如executeTransaction）来执行具体交易。
 */
@Component
@Slf4j
public class MedicalStrategyContext {


    @Autowired
    private MedicalStrategyFactory strategyFactory;

    @Autowired
    private MedicalCacheService cacheService;

    @Autowired
    private CircuitBreakerService circuitBreakerService;

    /**
     * 执行医保业务操作（包含策略执行通用逻辑）
     */
    public MedicalResponseVO execute(HisRequestDTO request) {
        String patientTypeCode = request.getPatientTypeCode();
        String transactionType = request.getTransactionType();

        // 1. 验证交易类型
        if (!TransactionTypeEnum.isValid(transactionType)) {
            throw new MedicalInsuranceException("INVALID_TRANSACTION_TYPE",
                    "无效的交易类型: " + transactionType);
        }

        // 2. 获取策略
        MedicalInsuranceStrategy strategy = strategyFactory.getStrategy(patientTypeCode);

        // 3. 验证策略是否支持该交易类型
        if (!strategy.supports(transactionType)) {
            throw new MedicalInsuranceException("UNSUPPORTED_TRANSACTION",
                    String.format("省份[%s]不支持交易类型[%s]", patientTypeCode, transactionType));
        }

        // 4. 熔断器检查
        if (circuitBreakerService.isOpen(patientTypeCode)) {
            log.warn("省份医保接口熔断器已打开: {}", patientTypeCode);
            throw new MedicalInsuranceException("CIRCUIT_BREAKER_OPEN",
                    "医保服务暂时不可用，请稍后重试");
        }

        // 5. 缓存检查（针对查询类交易）
        if (isCacheableTransaction(transactionType)) {
            MedicalResponseVO cachedResponse = checkCache(request, transactionType);
            if (cachedResponse != null) {
                log.debug("从缓存获取交易结果: {}", transactionType);
                return cachedResponse;
            }
        }

        try {
            // 6. 执行策略
            MedicalResponseVO response = strategy.executeTransaction(transactionType, request);

            // 7. 缓存结果（针对查询类交易）
            if (isCacheableTransaction(transactionType) && response.getSuccess()) {
                cacheResult(request, transactionType, response);
            }

            // 8. 记录成功指标
            circuitBreakerService.recordSuccess(patientTypeCode);

            return response;

        } catch (Exception e) {
            // 9. 记录失败指标
            circuitBreakerService.recordFailure(patientTypeCode);
            throw e;
        }
    }

    /**
     * 判断是否为可缓存的交易类型
     */
    private boolean isCacheableTransaction(String transactionType) {
        return transactionType.toUpperCase().startsWith("QUERY_") ||
                transactionType.toUpperCase().startsWith("DOWNLOAD_");
    }

    /**
     * 检查缓存
     */
    private MedicalResponseVO checkCache(HisRequestDTO request, String transactionType) {
        String cacheKey = buildCacheKey(request, transactionType);
        return cacheService.getInterfaceResult(cacheKey, MedicalResponseVO.class);
    }

    /**
     * 缓存结果
     */
    private void cacheResult(HisRequestDTO request, String transactionType, MedicalResponseVO response) {
        String cacheKey = buildCacheKey(request, transactionType);
        long timeout = getCacheTimeout(transactionType);
        cacheService.cacheInterfaceResult(cacheKey, response, timeout);
    }

    /**
     * 构建缓存键
     */
    private String buildCacheKey(HisRequestDTO request, String transactionType) {
        return String.join(":",
                request.getPatientTypeCode(),
                transactionType,
                request.getHisOrderNo(),
                request.getPatientId()
        );
    }

    /**
     * 获取缓存超时时间
     */
    private long getCacheTimeout(String transactionType) {
        switch (transactionType.toUpperCase()) {
            case "QUERY_PATIENT":
            case "QUERY_MEDICAL_ITEMS":
                return 5 * 60 * 1000L; // 5分钟
            case "QUERY_REIMBURSEMENT":
                return 30 * 60 * 1000L; // 30分钟
            case "DOWNLOAD_POLICY":
                return 24 * 60 * 60 * 1000L; // 24小时
            default:
                return 60 * 1000L; // 1分钟
        }
    }

    /**
     * 批量执行
     */
    public List<MedicalResponseVO> batchExecute(List<HisRequestDTO> requests) {
        return requests.parallelStream()
                .map(this::execute)
                .collect(Collectors.toList());
    }

    /**
     * 获取支持的交易类型
     */
    public Map<String, List<String>> getSupportedTransactions() {
        Map<String, List<String>> supportedTransactions = new HashMap<>();

        strategyFactory.getSupportedProvinces().forEach(patientTypeCode -> {
            MedicalInsuranceStrategy strategy = strategyFactory.getStrategy(patientTypeCode);
            supportedTransactions.put(patientTypeCode, strategy.supportedBusinessTypes());
        });

        return supportedTransactions;
    }

    /**
     * 验证交易是否支持
     */
    public boolean isTransactionSupported(String patientTypeCode, String transactionType) {
        try {
            MedicalInsuranceStrategy strategy = strategyFactory.getStrategy(patientTypeCode);
            return strategy.supports(transactionType);
        } catch (MedicalInsuranceException e) {
            return false;
        }
    }
}

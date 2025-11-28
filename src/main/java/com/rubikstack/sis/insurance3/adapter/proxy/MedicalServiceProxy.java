package com.rubikstack.sis.insurance3.adapter.proxy;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.facade.MedicalInsuranceFacade;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.infrastructure.cache.MedicalCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MedicalServiceProxy {

    @Autowired
    private MedicalInsuranceFacade medicalInsuranceFacade;

    @Autowired
    private MedicalCacheService cacheService;

    /**
     * 带缓存的代理方法
     */
    public MedicalResponseVO processWithCache(HisRequestDTO request) {
        // 生成缓存key
        String cacheKey = generateCacheKey(request);

        // 先查缓存
        MedicalResponseVO cachedResult = cacheService.getInterfaceResult(cacheKey, MedicalResponseVO.class);
        if (cachedResult != null) {
            log.info("从缓存获取医保处理结果, key: {}", cacheKey);
            return cachedResult;
        }

        // 调用实际方法
        MedicalResponseVO result = medicalInsuranceFacade.processMedicalRequest(request);

        // 缓存结果（只缓存成功的）
        if (result.getSuccess()) {
            cacheService.cacheInterfaceResult(cacheKey, result, 5 * 60 * 1000); // 5分钟
        }

        return result;
    }

    /**
     * 带重试的代理方法
     */
    public MedicalResponseVO processWithRetry(HisRequestDTO request, int maxRetries) {
        int retryCount = 0;

        while (retryCount <= maxRetries) {
            try {
                return medicalInsuranceFacade.processMedicalRequest(request);
            } catch (Exception e) {
                retryCount++;
                if (retryCount > maxRetries) {
                    throw e;
                }
                log.warn("医保处理失败，进行第{}次重试", retryCount);

                // 指数退避
                try {
                    Thread.sleep(1000L * retryCount);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new MedicalInsuranceException("重试被中断");
                }
            }
        }

        return MedicalResponseVO.fail("RETRY_EXHAUSTED", "重试次数耗尽");
    }

    private String generateCacheKey(HisRequestDTO request) {
        return String.join(":",
                request.getPatientTypeCode(),
                request.getTransactionType(),
                request.getHisOrderNo(),
                request.getPatientId()
//                ,
//                String.valueOf(request.getTotalAmount())
        );
    }
}
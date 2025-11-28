package com.rubikstack.sis.insurance3.infrastructure.client;

import com.rubikstack.sis.insurance3.adapter.config.BeijingMedicalProperties;
import com.rubikstack.sis.insurance3.adapter.config.ShanghaiMedicalProperties;
import com.rubikstack.sis.insurance3.adapter.domain.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class ShanghaiMedicalClient {

    @Autowired
    private MedicalClientTemplate clientTemplate;

    @Autowired
    private ShanghaiMedicalProperties properties;

    /**
     * 上海医保预结算
     */
    public ShanghaiMedicalResponse preSettlement(ShanghaiPreSettlementRequest request, String requestId) {
        String url = properties.getBaseUrl() + "/preSettlement";
        return clientTemplate.postWithSign(requestId, url, request,
                ShanghaiMedicalResponse.class, properties.getAppId(), properties.getAppSecret());
    }

    /**
     * 上海医保结算
     */
    public ShanghaiMedicalResponse settlement(ShanghaiSettlementRequest request, String requestId) {
        String url = properties.getBaseUrl() + "/settlement";
        return clientTemplate.postWithSign(requestId, url, request,
                ShanghaiMedicalResponse.class, properties.getAppId(), properties.getAppSecret());
    }

    /**
     * 北京医保取消结算
     */
    public ShanghaiMedicalResponse cancelSettlement(ShanghaiCancelRequest request, String requestId) {
        String url = properties.getBaseUrl() + "/cancelSettlement";
        return clientTemplate.postWithSign(requestId, url, request,
                ShanghaiMedicalResponse.class, properties.getAppId(), properties.getAppSecret());
    }

    /**
     * 查询结算结果
     */
    public ShanghaiMedicalResponse querySettlement(String medicalSerialNo, String requestId) {
        String url = properties.getBaseUrl() + "/querySettlement";
        Map<String, String> params = new HashMap<>();
        params.put("medicalSerialNo", medicalSerialNo);

        return clientTemplate.postWithSign(requestId, url, params,
                ShanghaiMedicalResponse.class, properties.getAppId(), properties.getAppSecret());
    }
}
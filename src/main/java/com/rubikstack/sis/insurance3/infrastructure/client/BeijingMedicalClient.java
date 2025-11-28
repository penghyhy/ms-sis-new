package com.rubikstack.sis.insurance3.infrastructure.client;

import com.rubikstack.sis.insurance3.adapter.config.BeijingMedicalProperties;
import com.rubikstack.sis.insurance3.adapter.domain.dto.BeijingCancelRequest;
import com.rubikstack.sis.insurance3.adapter.domain.dto.BeijingMedicalResponse;
import com.rubikstack.sis.insurance3.adapter.domain.dto.BeijingPreSettlementRequest;
import com.rubikstack.sis.insurance3.adapter.domain.dto.BeijingSettlementRequest;
import com.rubikstack.sis.insurance3.common.exception.ErrorCode;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class BeijingMedicalClient {

    @Autowired
    private MedicalClientTemplate clientTemplate;

    @Autowired
    private BeijingMedicalProperties properties;

    /**
     * 北京医保预结算
     */
    public BeijingMedicalResponse preSettlement(BeijingPreSettlementRequest request, String requestId) {
        String url = properties.getBaseUrl() + "/preSettlement";

        try {
            return clientTemplate.postWithSign(requestId, url, request,
                    BeijingMedicalResponse.class, properties.getAppId(), properties.getAppSecret());
        } catch (MedicalInsuranceException e) {
            // 重新抛出业务异常
            throw e;
        } catch (Exception e) {
            log.error("北京医保预结算接口调用异常 - requestId: {}", requestId, e);
            throw new MedicalInsuranceException(ErrorCode.BEIJING_PRE_SETTLEMENT_ERROR.getCode(),
                    "北京医保预结算服务暂时不可用");
        }
    }

    /**
     * 北京医保结算
     */
    public BeijingMedicalResponse settlement(BeijingSettlementRequest request, String requestId) {
        String url = properties.getBaseUrl() + "/settlement";

        try {
            return clientTemplate.postWithSign(requestId, url, request,
                    BeijingMedicalResponse.class, properties.getAppId(), properties.getAppSecret());
        } catch (MedicalInsuranceException e) {
            throw e;
        } catch (Exception e) {
            log.error("北京医保结算接口调用异常 - requestId: {}", requestId, e);
            throw new MedicalInsuranceException(ErrorCode.BEIJING_SETTLEMENT_ERROR.getCode(),
                    "北京医保结算服务暂时不可用");
        }
    }

    /**
     * 北京医保取消结算
     */
    public BeijingMedicalResponse cancelSettlement(BeijingCancelRequest request, String requestId) {
        String url = properties.getBaseUrl() + "/cancelSettlement";

        try {
            return clientTemplate.postWithSign(requestId, url, request,
                    BeijingMedicalResponse.class, properties.getAppId(), properties.getAppSecret());
        } catch (MedicalInsuranceException e) {
            throw e;
        } catch (Exception e) {
            log.error("北京医保取消结算接口调用异常 - requestId: {}", requestId, e);
            throw new MedicalInsuranceException(ErrorCode.BEIJING_CANCEL_ERROR.getCode(),
                    "北京医保取消结算服务暂时不可用");
        }
    }
}
package com.rubikstack.sis.insurance3.adapter.strategy;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;

import java.util.List;

/**
 * 医保策略接口
 * 负责具体省份的具体交易类型的业务逻辑，包括调用医保接口和数据转换。
 * 1、省份特有参数校验：对请求参数进行省份特有的校验。
 * 2、数据转换：将HIS请求参数转换为医保接口所需的参数。
 * 3、调用医保接口：通过HTTP客户端调用医保接口。
 * 4、响应转换：将医保接口的响应转换为标准响应格式。
 */
public interface MedicalInsuranceStrategy {

    /**
     * 获取省份代码
     */
    String getPatientTypeCode();

    /**
     * 执行交易
     */
    MedicalResponseVO executeTransaction(String transactionType, HisRequestDTO request);

    /**
     * 支持的业务类型
     */
    List<String> supportedBusinessTypes();

    /**
     * 验证交易类型是否支持
     */
    default boolean supports(String transactionType) {
        return supportedBusinessTypes().contains(transactionType.toUpperCase());
    }
}

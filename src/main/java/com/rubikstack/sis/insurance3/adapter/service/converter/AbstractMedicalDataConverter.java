package com.rubikstack.sis.insurance3.adapter.service.converter;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import org.apache.commons.lang.StringUtils;

/**
 * 医保数据转换器抽象类
 * 定义了将医保请求DTO转换为具体实现类的方法，以及将具体实现类转换为标准响应VO的方法。
 * 提供了通用的数据填充和验证方法，确保所有子类都能正确处理医保数据转换。
 * 定义转换流程，具体省份的转换器继承并实现具体逻辑。
 */
public abstract class AbstractMedicalDataConverter<T> {

    /**
     * 转换为预结算请求
     */
    public abstract T convertToPreSettlement(HisRequestDTO request);

    /**
     * 转换为结算请求
     */
    public abstract T convertToSettlement(HisRequestDTO request);

    /**
     * 转换为取消结算请求
     */
    public abstract T convertToCancel(HisRequestDTO request);

    /**
     * 转换为标准响应
     */
    public abstract MedicalResponseVO convertToStandardResponse(Object originalResponse);

    /**
     * 通用数据填充（模板方法）
     */
    protected void fillCommonData(HisRequestDTO source, Object target) {
        // 通过反射或具体实现类填充通用字段
        // 如医院编码、操作员信息、时间戳等
    }

    /**
     * 验证必要字段
     */
    protected void validateRequiredFields(HisRequestDTO request) {
        if (StringUtils.isBlank(request.getPatientId())) {
            throw new MedicalInsuranceException("患者ID不能为空");
        }
    }
}

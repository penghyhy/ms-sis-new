package com.rubikstack.sis.insurance3.common.security;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;

public interface SecurityValidator {

    /**
     * 校验请求安全性
     */
    SecurityValidationResult validate(HisRequestDTO request);

    /**
     * 快速校验（只校验关键安全项）
     */
    SecurityValidationResult quickValidate(HisRequestDTO request);

    /**
     * 校验签名
     */
    SecurityValidationResult validateSignature(HisRequestDTO request);

    /**
     * 校验IP白名单
     */
    SecurityValidationResult validateIpWhitelist(HisRequestDTO request);

    /**
     * 校验医院权限
     */
    SecurityValidationResult validateHospitalPermission(HisRequestDTO request);

    /**
     * 校验接口权限
     */
    SecurityValidationResult validateInterfacePermission(HisRequestDTO request);

    /**
     * 校验数据安全
     */
    SecurityValidationResult validateDataSecurity(HisRequestDTO request);
}

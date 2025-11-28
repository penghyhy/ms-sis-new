package com.rubikstack.sis.insurance3.adapter.domain.dto;

import lombok.Data;

@Data
public class ShanghaiMedicalResponse {
    private String returnCode;
    private String returnMsg;
    private String ylsh;      // 医保流水号
    private String bxje;      // 保险金额
    private String grzf;      // 个人支付
    private String zfje;      // 自费金额
    private String zjje;      // 总价金额
    private String jzrq;      // 记账日期
    private String extendData;
}
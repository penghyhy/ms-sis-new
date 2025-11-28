package com.rubikstack.sis.insurance3.adapter.domain.dto;

import lombok.Data;

@Data
public class ShanghaiSettlementRequest {
    private String ylzh;
    private String ddbh;  // 订单编号
    private String jsje;  // 结算金额
    private String bxje;  // 保险金额
    private String grzf;  // 个人支付
    private String jbr;
    private String jsrq;
}

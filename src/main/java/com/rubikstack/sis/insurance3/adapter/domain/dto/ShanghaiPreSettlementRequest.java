package com.rubikstack.sis.insurance3.adapter.domain.dto;

import lombok.Data;

import java.util.List;

@Data
public class ShanghaiPreSettlementRequest {
    private String ylzh;  // 医疗机构编码
    private String jzkh;  // 就诊卡号
    private String zfy;   // 总费用
    private String mzfje; // 门诊费用
    private String zyfje; // 住院费用
    private List<BeijingMedicalItem> mxItems;
    private String jbr;   // 经办人
    private String jsrq;  // 结算日期
}
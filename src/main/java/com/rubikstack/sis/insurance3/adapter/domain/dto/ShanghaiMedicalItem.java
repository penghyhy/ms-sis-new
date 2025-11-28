package com.rubikstack.sis.insurance3.adapter.domain.dto;

import lombok.Data;

@Data
public class ShanghaiMedicalItem {
    private String xmbm;  // 项目编码
    private String xmmc;  // 项目名称
    private String dj;    // 单价
    private String sl;    // 数量
    private String je;    // 金额
}

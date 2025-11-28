package com.rubikstack.sis.insurance3.adapter.domain.dto;

import lombok.Data;

@Data
public  class ShanghaiCancelRequest {
    private String yybh;  // 医院编号
    private String fsdd;  // 发送地点
    private String qxyy;  // 取消原因
    private String qxr;   // 取消人
    private String qxsj;  // 取消时间
}

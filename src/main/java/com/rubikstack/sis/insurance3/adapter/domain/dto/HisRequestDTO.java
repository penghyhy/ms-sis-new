package com.rubikstack.sis.insurance3.adapter.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
/**
 * 医保请求DTO
 *
 * @author penghuaiyang
 * @date 2025-11-13
 */
public class HisRequestDTO {
    // 患者类别代码,如浙江33,河南418、贵州58
    private String patientTypeCode;
    // 系统类别 1-窗口、2-自助机、3-微信公众号、4-互联网、5-支付宝移动支付、6-微信移动支付、99-其他
    private String systemType;
    // 业务类别 1-门诊、2-住院、3-其他
    private String businessType;
//    // 接口编号 0303挂号预结算、0304挂号结算、0305挂号取消结算
//    private String interfaceCode;
    // 操作人id
    private String operator;
    // 操作员工号
    private String operatorNo;
    // 操作人名称
    private String operatorName;
    // 操作类别
    private String operateType;
    // 机构编号
    private String orgCode;
    // 操作人科室ID
    private String operatorDeptId;
    // 操作人科室名称
    private String operatorDeptName;
//    private String patientTypeCode;
    // 接口编号 0303挂号预结算、0304挂号结算、0305挂号取消结算
    private String transactionType;

    // 医保接口分配的唯一编号
    private String hospitalCode;

    /**
     * 交易参数
     */
    private Map<String, Object> transactionParams;



    private String cityCode;

    private String hisOrderNo;
    private String patientId;
    private String patientName;
    private BigDecimal totalAmount;
    private BigDecimal medicalAmount;
    private List<MedicalItem> medicalItems;
    private Date treatmentDate;

    private Map<String, Object> extendParam;
    private Map<String, Object> extendParams;
}



package com.rubikstack.sis.insurance3.adapter.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("medical_transaction")
public class MedicalTransaction {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String requestId;
    private String patientTypeCode;
    private String transactionType;
    private String hisOrderNo;
    private String medicalSerialNo;
    private String patientId;
    private String patientName;
    private BigDecimal totalAmount;
    private BigDecimal reimbursementAmount;
    private BigDecimal personalPayment;
    private String status;
    private String errorCode;
    private String errorMsg;
    private Date requestTime;
    private Date responseTime;
    private Date createTime;
    private Date updateTime;

    @TableField(exist = false)
    private String provinceName;

    @TableField(exist = false)
    private String transactionTypeName;
}

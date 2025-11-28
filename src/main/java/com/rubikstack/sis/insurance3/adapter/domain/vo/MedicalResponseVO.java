package com.rubikstack.sis.insurance3.adapter.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
/**
 * 医保响应VO
 * 定义了医保响应的基本参数，包括是否成功、状态码、状态描述、医保订单号、原始数据、请求ID、响应时间、扩展字段。
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalResponseVO {
    private Boolean success;
    private String code;
    private String message;
    private String medicalSerialNo;
    private Object originalData;
    private String requestId;   // 新增，用于系统异常时追踪日志
    private Date responseTime;

    // 扩展字段
    private Map<String, Object> extendInfo;
    private String extendInfoString;

    // 静态工厂方法 - 替代 Builder 模式
    public static MedicalResponseVO success() {
        MedicalResponseVO response = new MedicalResponseVO();
        response.setSuccess(true);
        response.setCode("SUCCESS");
        response.setMessage("操作成功");
        response.setResponseTime(new Date());
        return response;
    }

    public static MedicalResponseVO success(String medicalSerialNo) {
        MedicalResponseVO response = success();
        response.setMedicalSerialNo(medicalSerialNo);
        return response;
    }

    public static MedicalResponseVO success(String medicalSerialNo, BigDecimal reimbursementAmount, BigDecimal personalPayment) {
        MedicalResponseVO response = success(medicalSerialNo);
//        response.setReimbursementAmount(reimbursementAmount);
//        response.setPersonalPayment(personalPayment);
        return response;
    }

    public static MedicalResponseVO fail(String code, String message) {
        MedicalResponseVO response = new MedicalResponseVO();
        response.setSuccess(false);
        response.setCode(code);
        response.setMessage(message);
        response.setResponseTime(new Date());
        return response;
    }

    public static MedicalResponseVO fail(String message) {
        return fail("FAILED", message);
    }

    // 链式设置方法
    public MedicalResponseVO withExtendInfo(String key, Object value) {
        if (this.extendInfo == null) {
            this.extendInfo = new HashMap<>();
        }
        this.extendInfo.put(key, value);
        return this;
    }

    public MedicalResponseVO withOriginalData(Object originalData) {
        this.originalData = originalData;
        return this;
    }

    public MedicalResponseVO withMedicalSerialNo(String medicalSerialNo) {
        this.medicalSerialNo = medicalSerialNo;
        return this;
    }

    public MedicalResponseVO withAmounts(BigDecimal reimbursementAmount, BigDecimal personalPayment) {
//        this.reimbursementAmount = reimbursementAmount;
//        this.personalPayment = personalPayment;
        return this;
    }

    public Object getExtendInfo(String key) {
        return extendInfo != null ? extendInfo.get(key) : null;
    }

    public void addExtendInfo(String key, Object value) {
        if (extendInfo == null) {
            extendInfo = new HashMap<>();
        }
        extendInfo.put(key, value);
    }
}
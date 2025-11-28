package com.rubikstack.sis.insurance3.adapter.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("medical_interface_log")
public class MedicalInterfaceLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String requestId;
    private String patientTypeCode;
    private String interfaceType;
    private String requestUrl;
    private String requestHeader;
    private String requestBody;
    private String responseHeader;
    private String responseBody;
    private Integer httpStatus;
    private Long costTime;
    private String status;
    private String errorMsg;
    private Date createTime;

    public static MedicalInterfaceLog create(String requestId, String patientTypeCode,
                                             String interfaceType, String requestUrl) {
        MedicalInterfaceLog log = new MedicalInterfaceLog();
        log.setRequestId(requestId);
        log.setPatientTypeCode(patientTypeCode);
        log.setInterfaceType(interfaceType);
        log.setRequestUrl(requestUrl);
        log.setCreateTime(new Date());
        return log;
    }
}
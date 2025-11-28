package com.rubikstack.sis.insurance3.adapter.service;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalInterfaceLog;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * 医保接口日志服务接口
 * 定义了记录和查询医保接口调用日志的方法，包括请求日志、响应日志、HTTP请求日志和HTTP响应日志。
 * 提供了查询接口日志、统计接口调用情况和清理过期日志的功能。
 */
public interface MedicalLogService {

    /**
     * 记录请求日志
     */
    String logRequest(HisRequestDTO request);

    /**
     * 记录响应日志
     */
    void logResponse(String requestId, MedicalResponseVO response);

    /**
     * 记录HTTP请求日志
     */
    void logHttpRequest(String requestId, String url, String headers, String body);

    /**
     * 记录HTTP响应日志
     */
    void logHttpResponse(String requestId, int httpStatus, String headers, String body);

    /**
     * 查询接口日志
     */
    MedicalInterfaceLog findByRequestId(String requestId);

    /**
     * 查询时间段内的接口日志
     */
    List<MedicalInterfaceLog> queryInterfaceLogs(Date startTime, Date endTime, String patientTypeCode);

    /**
     * 清理过期日志
     */
    void cleanExpiredLogs(int days);

    /**
     * 统计接口调用情况
     */
    Map<String, Object> getInterfaceStatistics(Date startTime, Date endTime);
}

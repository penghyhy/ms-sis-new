package com.rubikstack.sis.insurance3.adapter.service.impl;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalInterfaceLog;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.service.MedicalLogService;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.common.util.JsonUtils;
import com.rubikstack.sis.insurance3.infrastructure.repository.MedicalLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
public class MedicalLogServiceImpl implements MedicalLogService {

    @Autowired
    private MedicalLogRepository logRepository;

    @Override
    public String logRequest(HisRequestDTO request) {
        String requestId = generateLogId();

        try {
            MedicalInterfaceLog interfaceLog = MedicalInterfaceLog.create(
                    requestId,
                    request.getPatientTypeCode(),
                    request.getTransactionType(),
                    "/api/medical/" + request.getPatientTypeCode() + "/" + request.getTransactionType().toLowerCase()
            );

            interfaceLog.setRequestBody(JsonUtils.toJson(request));
            logRepository.save(interfaceLog);

            log.debug("记录请求日志成功, requestId: {}", requestId);
            return requestId;
        } catch (Exception e) {
            log.warn("记录请求日志失败", e);
            return requestId; // 即使日志记录失败，也返回requestId，不影响主流程
        }
    }

    @Override
    public void logResponse(String requestId, MedicalResponseVO response) {
        try {
            MedicalInterfaceLog interfaceLog = logRepository.findByRequestId(requestId);
            if (interfaceLog != null) {
                interfaceLog.setResponseBody(JsonUtils.toJson(response));
                interfaceLog.setStatus(response.getSuccess() ? "SUCCESS" : "FAILED");
                if (!response.getSuccess()) {
                    interfaceLog.setErrorMsg(response.getMessage());
                }
                interfaceLog.setCostTime(System.currentTimeMillis() - interfaceLog.getCreateTime().getTime());

                logRepository.update(interfaceLog);
                log.debug("记录响应日志成功, requestId: {}", requestId);
            } else {
                log.warn("未找到对应的请求日志, requestId: {}", requestId);
            }
        } catch (Exception e) {
            log.warn("记录响应日志失败, requestId: {}", requestId, e);
        }
    }

    @Override
    public void logHttpRequest(String requestId, String url, String headers, String body) {
        try {
            MedicalInterfaceLog interfaceLog = logRepository.findByRequestId(requestId);
            if (interfaceLog != null) {
                interfaceLog.setRequestUrl(url);
                interfaceLog.setRequestHeader(headers);
                if (body != null && body.length() < 10000) { // 限制body长度，避免过大
                    interfaceLog.setRequestBody(body);
                } else if (body != null) {
                    interfaceLog.setRequestBody(body.substring(0, 10000) + "...[TRUNCATED]");
                }
                logRepository.update(interfaceLog);
            }
        } catch (Exception e) {
            log.warn("记录HTTP请求日志失败, requestId: {}", requestId, e);
        }
    }

    @Override
    public void logHttpResponse(String requestId, int httpStatus, String headers, String body) {
        try {
            MedicalInterfaceLog interfaceLog = logRepository.findByRequestId(requestId);
            if (interfaceLog != null) {
                interfaceLog.setHttpStatus(httpStatus);
                interfaceLog.setResponseHeader(headers);
                if (body != null && body.length() < 10000) { // 限制body长度
                    interfaceLog.setResponseBody(body);
                } else if (body != null) {
                    interfaceLog.setResponseBody(body.substring(0, 10000) + "...[TRUNCATED]");
                }
                logRepository.update(interfaceLog);
            }
        } catch (Exception e) {
            log.warn("记录HTTP响应日志失败, requestId: {}", requestId, e);
        }
    }

    @Override
    public MedicalInterfaceLog findByRequestId(String requestId) {
        try {
            return logRepository.findByRequestId(requestId);
        } catch (Exception e) {
            log.error("查询接口日志失败, requestId: {}", requestId, e);
            return null;
        }
    }

    @Override
    public List<MedicalInterfaceLog> queryInterfaceLogs(Date startTime, Date endTime, String patientTypeCode) {
        try {
            return logRepository.findByTimeRange(startTime, endTime, patientTypeCode);
        } catch (Exception e) {
            log.error("查询接口日志失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    @Transactional
    public void cleanExpiredLogs(int days) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, -days);
            Date expireDate = calendar.getTime();

            int deletedCount = logRepository.deleteBeforeDate(expireDate);
            log.info("清理过期日志成功, 删除数量: {}, 过期时间: {}", deletedCount, expireDate);
        } catch (Exception e) {
            log.error("清理过期日志失败", e);
            throw new MedicalInsuranceException("CLEAN_LOGS_ERROR", "清理过期日志失败");
        }
    }

    @Override
    public Map<String, Object> getInterfaceStatistics(Date startTime, Date endTime) {
        try {
            List<MedicalInterfaceLog> logs = logRepository.findByTimeRange(startTime, endTime, null);

            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalCount", logs.size());

            // 按状态统计
            Map<String, Long> statusCount = logs.stream()
                    .collect(Collectors.groupingBy(
                            MedicalInterfaceLog::getStatus,
                            Collectors.counting()
                    ));
            statistics.put("statusStatistics", statusCount);

            // 按接口类型统计
            Map<String, Long> interfaceCount = logs.stream()
                    .collect(Collectors.groupingBy(
                            MedicalInterfaceLog::getInterfaceType,
                            Collectors.counting()
                    ));
            statistics.put("interfaceStatistics", interfaceCount);

            // 按省份统计
            Map<String, Long> provinceCount = logs.stream()
                    .collect(Collectors.groupingBy(
                            MedicalInterfaceLog::getPatientTypeCode,
                            Collectors.counting()
                    ));
            statistics.put("provinceStatistics", provinceCount);

            // 平均响应时间
            Double averageCostTime = logs.stream()
                    .filter(log -> log.getCostTime() != null && log.getCostTime() > 0)
                    .mapToLong(MedicalInterfaceLog::getCostTime)
                    .average()
                    .orElse(0.0);
            statistics.put("averageCostTime", Math.round(averageCostTime));

            return statistics;
        } catch (Exception e) {
            log.error("获取接口统计信息失败", e);
            return Collections.emptyMap();
        }
    }

    private String generateLogId() {
        return "LOG" + System.currentTimeMillis() +
                String.format("%04d", (int)(Math.random() * 10000));
    }
}
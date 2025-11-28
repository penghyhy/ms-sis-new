package com.rubikstack.sis.insurance3.adapter.controller;

import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalInterfaceLog;
import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalTransaction;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.TransactionStatisticsVO;
import com.rubikstack.sis.insurance3.adapter.service.MedicalLogService;
import com.rubikstack.sis.insurance3.adapter.service.MedicalTransactionService;
import com.rubikstack.sis.insurance3.common.result.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/management")
@Slf4j
public class TransactionManagementController {

    @Autowired
    private MedicalTransactionService transactionService;

    @Autowired
    private MedicalLogService logService;

    /**
     * 查询交易记录
     */
    @GetMapping("/transactions")
    public CommonResult<List<MedicalTransaction>> queryTransactions(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime,
            @RequestParam(required = false) String patientTypeCode) {

        try {
            List<MedicalTransaction> transactions = transactionService.queryTransactions(startTime, endTime, patientTypeCode);
            return CommonResult.success(transactions);
        } catch (Exception e) {
            log.error("查询交易记录失败", e);
            return CommonResult.fail("QUERY_TRANSACTIONS_ERROR", "查询交易记录失败");
        }
    }

    /**
     * 获取交易统计信息
     */
    @GetMapping("/statistics")
    public CommonResult<TransactionStatisticsVO> getStatistics(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {

        try {
            TransactionStatisticsVO statistics = transactionService.getTransactionStatistics(startTime, endTime);
            return CommonResult.success(statistics);
        } catch (Exception e) {
            log.error("获取交易统计信息失败", e);
            return CommonResult.fail("GET_STATISTICS_ERROR", "获取统计信息失败");
        }
    }

    /**
     * 重试失败交易
     */
    @PostMapping("/transactions/{requestId}/retry")
    public CommonResult<MedicalResponseVO> retryTransaction(@PathVariable String requestId) {
        try {
            MedicalResponseVO response = transactionService.retryFailedTransaction(requestId);
            return CommonResult.success(response);
        } catch (Exception e) {
            log.error("重试交易失败, requestId: {}", requestId, e);
            return CommonResult.fail("RETRY_TRANSACTION_ERROR", "重试交易失败");
        }
    }

    /**
     * 查询接口日志
     */
    @GetMapping("/logs")
    public CommonResult<List<MedicalInterfaceLog>> queryInterfaceLogs(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime,
            @RequestParam(required = false) String patientTypeCode) {

        try {
            List<MedicalInterfaceLog> logs = logService.queryInterfaceLogs(startTime, endTime, patientTypeCode);
            return CommonResult.success(logs);
        } catch (Exception e) {
            log.error("查询接口日志失败", e);
            return CommonResult.fail("QUERY_LOGS_ERROR", "查询接口日志失败");
        }
    }

    /**
     * 获取接口统计信息
     */
    @GetMapping("/logs/statistics")
    public CommonResult<Map<String, Object>> getInterfaceStatistics(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {

        try {
            Map<String, Object> statistics = logService.getInterfaceStatistics(startTime, endTime);
            return CommonResult.success(statistics);
        } catch (Exception e) {
            log.error("获取接口统计信息失败", e);
            return CommonResult.fail("GET_INTERFACE_STATISTICS_ERROR", "获取接口统计信息失败");
        }
    }

    /**
     * 清理过期日志
     */
    @PostMapping("/logs/clean")
    public CommonResult<Void> cleanExpiredLogs(@RequestParam(defaultValue = "30") int days) {
        try {
            logService.cleanExpiredLogs(days);
            return CommonResult.success();
        } catch (Exception e) {
            log.error("清理过期日志失败", e);
            return CommonResult.fail("CLEAN_LOGS_ERROR", "清理过期日志失败");
        }
    }
}

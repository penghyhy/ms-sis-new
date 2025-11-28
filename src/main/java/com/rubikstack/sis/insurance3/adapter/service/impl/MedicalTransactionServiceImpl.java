package com.rubikstack.sis.insurance3.adapter.service.impl;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalTransaction;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.TransactionStatisticsVO;
import com.rubikstack.sis.insurance3.adapter.service.MedicalLogService;
import com.rubikstack.sis.insurance3.adapter.service.MedicalTransactionService;
import com.rubikstack.sis.insurance3.adapter.strategy.context.MedicalStrategyContext;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.infrastructure.cache.MedicalCacheService;
import com.rubikstack.sis.insurance3.infrastructure.repository.MedicalTransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MedicalTransactionServiceImpl implements MedicalTransactionService {

    @Autowired
    private MedicalTransactionRepository transactionRepository;

    @Autowired
    private MedicalCacheService cacheService;

    @Autowired
    private MedicalStrategyContext strategyContext;

    @Autowired
    private MedicalLogService logService;

    @Override
    @Transactional
    public void saveTransaction(HisRequestDTO request) {
        try {
            // 检查重复交易
            if (isDuplicateTransaction(request.getHisOrderNo(), request.getTransactionType())) {
                throw new MedicalInsuranceException("DUPLICATE_TRANSACTION",
                        "重复的交易请求: " + request.getHisOrderNo());
            }

            MedicalTransaction transaction = buildTransactionFromRequest(request);
            transactionRepository.save(transaction);

            // 缓存交易信息
            cacheService.cacheTransaction(transaction.getRequestId(), transaction);

            log.info("保存交易记录成功, requestId: {}, hisOrderNo: {}",
                    transaction.getRequestId(), transaction.getHisOrderNo());
        } catch (Exception e) {
            log.error("保存交易记录失败", e);
            throw new MedicalInsuranceException("SAVE_TRANSACTION_ERROR", "保存交易记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void updateTransactionStatus(String requestId, MedicalResponseVO response) {
        try {
            MedicalTransaction transaction = transactionRepository.findByRequestId(requestId);
            if (transaction == null) {
                log.warn("未找到对应的交易记录, requestId: {}", requestId);
                return;
            }

            updateTransactionFromResponse(transaction, response);
            transactionRepository.update(transaction);

            // 更新缓存
            cacheService.cacheTransaction(requestId, transaction);

            log.info("更新交易状态成功, requestId: {}, status: {}", requestId, transaction.getStatus());
        } catch (Exception e) {
            log.error("更新交易状态失败, requestId: {}", requestId, e);
            throw new MedicalInsuranceException("UPDATE_TRANSACTION_ERROR", "更新交易状态失败");
        }
    }

    @Override
    public MedicalTransaction findByHisOrderNo(String hisOrderNo) {
        try {
            // 先查缓存
            MedicalTransaction transaction = cacheService.getTransactionByHisOrderNo(hisOrderNo);
            if (transaction != null) {
                return transaction;
            }

            transaction = transactionRepository.findByHisOrderNo(hisOrderNo);
            if (transaction != null) {
                cacheService.cacheTransaction(transaction.getRequestId(), transaction);
            }

            return transaction;
        } catch (Exception e) {
            log.error("查询交易记录失败, hisOrderNo: {}", hisOrderNo, e);
            return null;
        }
    }

    @Override
    public MedicalTransaction findByRequestId(String requestId) {
        try {
            // 先查缓存
            MedicalTransaction transaction = cacheService.getTransaction(requestId);
            if (transaction != null) {
                return transaction;
            }

            transaction = transactionRepository.findByRequestId(requestId);
            if (transaction != null) {
                cacheService.cacheTransaction(requestId, transaction);
            }

            return transaction;
        } catch (Exception e) {
            log.error("查询交易记录失败, requestId: {}", requestId, e);
            return null;
        }
    }

    @Override
    public List<MedicalTransaction> queryTransactions(Date startTime, Date endTime, String patientTypeCode) {
        try {
            return transactionRepository.findByTimeRange(startTime, endTime, patientTypeCode);
        } catch (Exception e) {
            log.error("查询交易记录失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<MedicalTransaction> findByStatus(String status) {
        try {
            return transactionRepository.findByStatus(status);
        } catch (Exception e) {
            log.error("根据状态查询交易记录失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    @Transactional
    public void batchUpdateStatus(List<String> requestIds, String status) {
        try {
            for (String requestId : requestIds) {
                MedicalTransaction transaction = transactionRepository.findByRequestId(requestId);
                if (transaction != null) {
                    transaction.setStatus(status);
                    transaction.setUpdateTime(new Date());
                    transactionRepository.update(transaction);

                    // 更新缓存
                    cacheService.cacheTransaction(requestId, transaction);
                }
            }
            log.info("批量更新交易状态成功, 数量: {}, status: {}", requestIds.size(), status);
        } catch (Exception e) {
            log.error("批量更新交易状态失败", e);
            throw new MedicalInsuranceException("BATCH_UPDATE_ERROR", "批量更新交易状态失败");
        }
    }

    @Override
    public Map<String, Long> countByProvince(Date startTime, Date endTime) {
        try {
            List<MedicalTransaction> transactions = transactionRepository.findByTimeRange(startTime, endTime, null);

            return transactions.stream()
                    .collect(Collectors.groupingBy(
                            MedicalTransaction::getPatientTypeCode,
                            Collectors.counting()
                    ));
        } catch (Exception e) {
            log.error("统计省份交易量失败", e);
            return Collections.emptyMap();
        }
    }

    @Override
    public TransactionStatisticsVO getTransactionStatistics(Date startTime, Date endTime) {
        try {
            List<MedicalTransaction> transactions = transactionRepository.findByTimeRange(startTime, endTime, null);

            TransactionStatisticsVO statistics = new TransactionStatisticsVO();
            statistics.setTotalCount(transactions.size());
            statistics.setSuccessCount((int) transactions.stream()
                    .filter(t -> "SUCCESS".equals(t.getStatus()))
                    .count());
            statistics.setFailedCount((int) transactions.stream()
                    .filter(t -> "FAILED".equals(t.getStatus()))
                    .count());
            statistics.setProcessingCount((int) transactions.stream()
                    .filter(t -> "PROCESSING".equals(t.getStatus()))
                    .count());

            // 计算成功率
            if (statistics.getTotalCount() > 0) {
                double successRate = (double) statistics.getSuccessCount() / statistics.getTotalCount() * 100;
                statistics.setSuccessRate(Math.round(successRate * 100) / 100.0);
            }

            // 按省份统计
            Map<String, Long> provinceCount = transactions.stream()
                    .collect(Collectors.groupingBy(
                            MedicalTransaction::getPatientTypeCode,
                            Collectors.counting()
                    ));
            statistics.setProvinceStatistics(provinceCount);

            // 按交易类型统计
            Map<String, Long> typeCount = transactions.stream()
                    .collect(Collectors.groupingBy(
                            MedicalTransaction::getTransactionType,
                            Collectors.counting()
                    ));
            statistics.setTypeStatistics(typeCount);

            return statistics;
        } catch (Exception e) {
            log.error("获取交易统计信息失败", e);
            return new TransactionStatisticsVO();
        }
    }

    @Override
    public MedicalResponseVO retryFailedTransaction(String requestId) {
        try {
            MedicalTransaction transaction = findByRequestId(requestId);
            if (transaction == null) {
                return MedicalResponseVO.fail("TRANSACTION_NOT_FOUND", "未找到交易记录");
            }

            if (!"FAILED".equals(transaction.getStatus())) {
                return MedicalResponseVO.fail("INVALID_STATUS", "只有失败状态的交易可以重试");
            }

            // 构建重试请求
            HisRequestDTO retryRequest = buildRetryRequest(transaction);

            // 执行重试
            MedicalResponseVO response = strategyContext.execute(retryRequest);

            // 更新交易状态
            updateTransactionStatus(requestId, response);

            return response;
        } catch (Exception e) {
            log.error("重试失败交易失败, requestId: {}", requestId, e);
            return MedicalResponseVO.fail("RETRY_ERROR", "重试失败: " + e.getMessage());
        }
    }

    @Override
    public boolean isDuplicateTransaction(String hisOrderNo, String transactionType) {
        try {
            MedicalTransaction existing = transactionRepository.findByHisOrderNo(hisOrderNo);
            if (existing == null) {
                return false;
            }

            // 检查是否在短时间内有相同类型的交易
            return transactionType.equals(existing.getTransactionType()) &&
                    isWithinTimeWindow(existing.getCreateTime());
        } catch (Exception e) {
            log.error("检查重复交易失败", e);
            return false;
        }
    }

    private MedicalTransaction buildTransactionFromRequest(HisRequestDTO request) {
        MedicalTransaction transaction = new MedicalTransaction();
        transaction.setRequestId(generateRequestId());
        transaction.setPatientTypeCode(request.getPatientTypeCode());
        transaction.setTransactionType(request.getTransactionType());
        transaction.setHisOrderNo(request.getHisOrderNo());
        transaction.setPatientId(request.getPatientId());
        transaction.setPatientName(request.getPatientName());
//        transaction.setTotalAmount(request.getTotalAmount());
        transaction.setStatus("PROCESSING");
        transaction.setRequestTime(new Date());
        transaction.setCreateTime(new Date());
        transaction.setUpdateTime(new Date());
        return transaction;
    }

    private void updateTransactionFromResponse(MedicalTransaction transaction, MedicalResponseVO response) {
        transaction.setStatus(response.getSuccess() ? "SUCCESS" : "FAILED");
        transaction.setMedicalSerialNo(response.getMedicalSerialNo());
//        transaction.setReimbursementAmount(response.getReimbursementAmount());
//        transaction.setPersonalPayment(response.getPersonalPayment());
        transaction.setErrorCode(response.getCode());
        transaction.setErrorMsg(response.getMessage());
        transaction.setResponseTime(new Date());
        transaction.setUpdateTime(new Date());
    }

    private HisRequestDTO buildRetryRequest(MedicalTransaction transaction) {
        HisRequestDTO request = new HisRequestDTO();
        request.setPatientTypeCode(transaction.getPatientTypeCode());
        request.setTransactionType(transaction.getTransactionType());
        request.setHisOrderNo(transaction.getHisOrderNo());
        request.setPatientId(transaction.getPatientId());
        request.setPatientName(transaction.getPatientName());
//        request.setTotalAmount(transaction.getTotalAmount());
        return request;
    }

    private boolean isWithinTimeWindow(Date createTime) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, -5); // 5分钟内的交易认为是重复的
        return createTime.after(calendar.getTime());
    }

    private String generateRequestId() {
        return "REQ" + System.currentTimeMillis() +
                String.format("%04d", (int)(Math.random() * 10000));
    }
}

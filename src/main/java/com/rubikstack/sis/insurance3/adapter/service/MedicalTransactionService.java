package com.rubikstack.sis.insurance3.adapter.service;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalTransaction;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.TransactionStatisticsVO;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface MedicalTransactionService {

    /**
     * 保存交易记录
     */
    void saveTransaction(HisRequestDTO request);

    /**
     * 更新交易状态
     */
    void updateTransactionStatus(String requestId, MedicalResponseVO response);

    /**
     * 根据HIS订单号查询交易
     */
    MedicalTransaction findByHisOrderNo(String hisOrderNo);

    /**
     * 根据请求ID查询交易
     */
    MedicalTransaction findByRequestId(String requestId);

    /**
     * 查询时间段内的交易记录
     */
    List<MedicalTransaction> queryTransactions(Date startTime, Date endTime, String patientTypeCode);

    /**
     * 根据状态查询交易
     */
    List<MedicalTransaction> findByStatus(String status);

    /**
     * 批量更新交易状态
     */
    void batchUpdateStatus(List<String> requestIds, String status);

    /**
     * 统计省份交易量
     */
    Map<String, Long> countByProvince(Date startTime, Date endTime);

    /**
     * 获取交易统计信息
     */
    TransactionStatisticsVO getTransactionStatistics(Date startTime, Date endTime);

    /**
     * 重新处理失败交易
     */
    MedicalResponseVO retryFailedTransaction(String requestId);

    /**
     * 检查重复交易
     */
    boolean isDuplicateTransaction(String hisOrderNo, String transactionType);
}
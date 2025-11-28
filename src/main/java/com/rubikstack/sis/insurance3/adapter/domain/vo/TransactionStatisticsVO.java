package com.rubikstack.sis.insurance3.adapter.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Data
@Builder
//@NoArgsConstructor
@AllArgsConstructor
public class TransactionStatisticsVO {

    private Integer totalCount;
    private Integer successCount;
    private Integer failedCount;
    private Integer processingCount;
    private Double successRate;

    private Map<String, Long> provinceStatistics;
    private Map<String, Long> typeStatistics;

    private Date startTime;
    private Date endTime;
    private Date generateTime;

    public TransactionStatisticsVO() {
        this.generateTime = new Date();
        this.totalCount = 0;
        this.successCount = 0;
        this.failedCount = 0;
        this.processingCount = 0;
        this.successRate = 0.0;
        this.provinceStatistics = new HashMap<>();
        this.typeStatistics = new HashMap<>();
    }

    public void calculateSuccessRate() {
        if (totalCount > 0) {
            this.successRate = (double) successCount / totalCount * 100;
            this.successRate = Math.round(successRate * 100) / 100.0;
        }
    }
}

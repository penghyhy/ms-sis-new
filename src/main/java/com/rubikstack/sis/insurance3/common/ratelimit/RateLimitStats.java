package com.rubikstack.sis.insurance3.common.ratelimit;

import com.rubikstack.sis.insurance3.adapter.enums.RateLimiterStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitStats {

    /**
     * 省份代码
     */
    private String patientTypeCode;

    /**
     * 总请求数
     */
    private long totalRequests;

    /**
     * 允许的请求数
     */
    private long allowedRequests;

    /**
     * 拒绝的请求数
     */
    private long rejectedRequests;

    /**
     * 当前QPS
     */
    private double currentQps;

    /**
     * 平均QPS
     */
    private double averageQps;

    /**
     * 限流器状态
     */
    private RateLimiterStatus status;

    /**
     * 统计开始时间
     */
    private Date startTime;

    /**
     * 最后更新时间
     */
    private Date lastUpdateTime;

    /**
     * 创建空的统计信息
     */
    public static RateLimitStats empty(String patientTypeCode) {
        return RateLimitStats.builder()
                .patientTypeCode(patientTypeCode)
                .totalRequests(0)
                .allowedRequests(0)
                .rejectedRequests(0)
                .currentQps(0.0)
                .averageQps(0.0)
                .status(RateLimiterStatus.NORMAL)
                .startTime(new Date())
                .lastUpdateTime(new Date())
                .build();
    }

    /**
     * 计算QPS
     */
    public void calculateQps() {
        long duration = System.currentTimeMillis() - startTime.getTime();
        if (duration > 0) {
            this.averageQps = (double) totalRequests / (duration / 1000.0);
        }
    }

    /**
     * 增加允许的请求
     */
    public void incrementAllowed() {
        this.totalRequests++;
        this.allowedRequests++;
        this.lastUpdateTime = new Date();
        calculateQps();
    }

    /**
     * 增加拒绝的请求
     */
    public void incrementRejected() {
        this.totalRequests++;
        this.rejectedRequests++;
        this.lastUpdateTime = new Date();
        calculateQps();
    }

    /**
     * 获取拒绝率
     */
    public double getRejectionRate() {
        if (totalRequests == 0) {
            return 0.0;
        }
        return (double) rejectedRequests / totalRequests * 100;
    }
}
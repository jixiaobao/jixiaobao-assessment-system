package com.ruoyi.saas.monitoring.model;

import lombok.Data;
import java.util.HashMap;
import java.util.Map;

/**
 * API统计信息类
 * 显示API调用的统计数据
 * 
 * @author ruoyi
 */
@Data
public class ApiStatistics {
    private long totalCalls;        // 总调用次数
    private long successfulCalls;      // 成功调用次数
    private long failedCalls;       // 失败调用次数
    private double avgResponseTime; // 平均响应时间(ms)
    private double errorRate;       // 错误率(%)
    private long slowCalls;         // 慢调用次数
    private Map<String, Long> endpointStats = new HashMap<>(); // 各接口调用统计
    
    public ApiStatistics() {
        this.endpointStats = new HashMap<>();
    }
    
    public long getTotalCalls() {
        return totalCalls;
    }
    
    public long getSuccessfulCalls() {
        return successfulCalls;
    }
    
    /**
     * 计算错误率
     */
    public void calculateErrorRate() {
        if (totalCalls > 0) {
            this.errorRate = (double) failedCalls / totalCalls * 100;
        } else {
            this.errorRate = 0;
        }
    }
    
    /**
     * 添加接口调用统计
     */
    public void addEndpointStat(String endpoint, Long count) {
        if (endpointStats == null) {
            endpointStats = new java.util.HashMap<>();
        }
        endpointStats.put(endpoint, count);
    }
    
    public void setErrorRate(double errorRate) {
        this.errorRate = errorRate;
    }
    
    public void setAvgResponseTime(double avgResponseTime) {
        this.avgResponseTime = avgResponseTime;
    }
    
    public void setSuccessfulCalls(long successfulCalls) {
        this.successfulCalls = successfulCalls;
    }
    
    public void setFailedCalls(long failedCalls) {
        this.failedCalls = failedCalls;
    }
    
    public void setTotalCalls(long totalCalls) {
        this.totalCalls = totalCalls;
    }
}
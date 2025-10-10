package com.ruoyi.saas.monitoring.model;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * API调用指标类
 * 包含API调用次数、错误率、响应时间等指标
 * 
 * @author ruoyi
 */
@Data
public class ApiMetrics {
    private String tenantId;
    private long totalCalls;        // 总调用次数
    private long successCalls;      // 成功调用次数
    private long failedCalls;       // 失败调用次数
    private double errorRate;       // 错误率(%)
    private double avgResponseTime; // 平均响应时间(ms)
    private double maxResponseTime; // 最大响应时间(ms)
    private long slowCalls;         // 慢调用次数
    private LocalDateTime timestamp; // 记录时间
    
    public ApiMetrics() {
        this.timestamp = LocalDateTime.now();
    }
    
    public ApiMetrics(String tenantId) {
        this.tenantId = tenantId;
        this.timestamp = LocalDateTime.now();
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
    
    // 手动添加getter方法以确保编译通过
    public String getTenantId() {
        return tenantId;
    }
    
    public double getAvgResponseTime() {
        return avgResponseTime;
    }
    
    public double getErrorRate() {
        return errorRate;
    }
    
    public double getMaxResponseTime() {
        return maxResponseTime;
    }
    
    public long getSlowCalls() {
        return slowCalls;
    }
    
    public long getTotalCalls() {
        return totalCalls;
    }
    
    public long getSuccessCalls() {
        return successCalls;
    }
    
    public long getFailedCalls() {
        return failedCalls;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    // 添加缺少的setter方法
    public void setTotalCalls(long totalCalls) {
        this.totalCalls = totalCalls;
    }
    
    public void setFailedCalls(long failedCalls) {
        this.failedCalls = failedCalls;
    }
    
    public void setSlowCalls(long slowCalls) {
        this.slowCalls = slowCalls;
    }
    
    public void setSuccessCalls(long successCalls) {
        this.successCalls = successCalls;
    }
    
    public void setAvgResponseTime(double avgResponseTime) {
        this.avgResponseTime = avgResponseTime;
    }
    
    public void setMaxResponseTime(double maxResponseTime) {
        this.maxResponseTime = maxResponseTime;
    }
    
    public void setMaxResponseTime(long maxResponseTime) {
        this.maxResponseTime = maxResponseTime;
    }
    
    // 兼容方法，调用getSuccessCalls
    public long getSuccessfulCalls() {
        return getSuccessCalls();
    }
    
    // 兼容方法，调用getSlowCalls
    public long getSlowApiCount() {
        return getSlowCalls();
    }
}
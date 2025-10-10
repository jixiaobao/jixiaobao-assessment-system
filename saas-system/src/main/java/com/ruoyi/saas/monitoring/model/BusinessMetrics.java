package com.ruoyi.saas.monitoring.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 业务指标类
 * 包含业务量、数据增长等业务相关指标
 * 
 * @author ruoyi
 */
@Data
public class BusinessMetrics {
    private String tenantId;
    private long activeUsers;       // 活跃用户数
    private long newUsers;          // 新增用户数
    private long dataRecords;       // 数据记录总数
    private long dataGrowthRate;    // 数据增长率(%)
    private long transactionCount;  // 事务处理数
    private Map<String, Long> customMetrics; // 自定义业务指标
    private LocalDateTime timestamp; // 记录时间
    
    public BusinessMetrics() {
        this.timestamp = LocalDateTime.now();
    }
    
    public BusinessMetrics(String tenantId) {
        this.tenantId = tenantId;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * 添加自定义业务指标
     */
    public void addCustomMetric(String metricName, Long value) {
        if (customMetrics == null) {
            customMetrics = new java.util.HashMap<>();
        }
        customMetrics.put(metricName, value);
    }
    
    // 添加缺少的setter方法
    public void setActiveUsers(long activeUsers) {
        this.activeUsers = activeUsers;
    }
    
    public void setNewUsers(long newUsers) {
        this.newUsers = newUsers;
    }
    
    public long getNewUsers() {
        return newUsers;
    }
    
    public long getActiveUsers() {
        return activeUsers;
    }
    
    public void setDataRecords(long dataRecords) {
        this.dataRecords = dataRecords;
    }
    
    public void setTransactionCount(long transactionCount) {
        this.transactionCount = transactionCount;
    }
}
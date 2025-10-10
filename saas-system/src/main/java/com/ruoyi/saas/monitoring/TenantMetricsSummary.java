package com.ruoyi.saas.monitoring;

import java.io.Serializable;
import java.util.Date;

/**
 * 租户连接池指标统计摘要
 * 存储租户连接池指标的统计数据，用于报表和监控
 * 
 * @author ruoyi
 */
public class TenantMetricsSummary implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // 租户ID
    private String tenantId;
    
    // 统计时间范围
    private Date startTime;
    private Date endTime;
    
    // 活跃连接统计
    private int maxActiveConnections;    // 最大活跃连接数
    private int minActiveConnections;    // 最小活跃连接数
    private double avgActiveConnections; // 平均活跃连接数
    
    // 等待线程统计
    private int maxWaitThreadCount;      // 最大等待线程数
    private int totalWaitEvents;         // 总等待事件数
    
    // 连接使用统计
    private long totalConnectionCreations; // 总创建连接数
    private long totalConnectionCloses;     // 总关闭连接数
    
    // 性能统计
    private long maxActiveTime;          // 最大活跃时间
    private double avgActiveTime;        // 平均活跃时间
    private long maxWaitTime;            // 最大等待时间
    
    // 错误统计
    private long errorCount;             // 错误总数
    private long rollbackCount;          // 回滚总数
    
    // 使用率统计
    private double peakUsageRatio;       // 峰值使用率
    private double avgUsageRatio;        // 平均使用率
    
    // 构造函数、getter和setter方法
    public TenantMetricsSummary() {
    }
    
    public String getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public Date getStartTime() {
        return startTime;
    }
    
    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }
    
    public Date getEndTime() {
        return endTime;
    }
    
    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }
    
    public int getMaxActiveConnections() {
        return maxActiveConnections;
    }
    
    public void setMaxActiveConnections(int maxActiveConnections) {
        this.maxActiveConnections = maxActiveConnections;
    }
    
    public int getMinActiveConnections() {
        return minActiveConnections;
    }
    
    public void setMinActiveConnections(int minActiveConnections) {
        this.minActiveConnections = minActiveConnections;
    }
    
    public double getAvgActiveConnections() {
        return avgActiveConnections;
    }
    
    public void setAvgActiveConnections(double avgActiveConnections) {
        this.avgActiveConnections = avgActiveConnections;
    }
    
    public int getMaxWaitThreadCount() {
        return maxWaitThreadCount;
    }
    
    public void setMaxWaitThreadCount(int maxWaitThreadCount) {
        this.maxWaitThreadCount = maxWaitThreadCount;
    }
    
    public int getTotalWaitEvents() {
        return totalWaitEvents;
    }
    
    public void setTotalWaitEvents(int totalWaitEvents) {
        this.totalWaitEvents = totalWaitEvents;
    }
    
    public long getTotalConnectionCreations() {
        return totalConnectionCreations;
    }
    
    public void setTotalConnectionCreations(long totalConnectionCreations) {
        this.totalConnectionCreations = totalConnectionCreations;
    }
    
    public long getTotalConnectionCloses() {
        return totalConnectionCloses;
    }
    
    public void setTotalConnectionCloses(long totalConnectionCloses) {
        this.totalConnectionCloses = totalConnectionCloses;
    }
    
    public long getMaxActiveTime() {
        return maxActiveTime;
    }
    
    public void setMaxActiveTime(long maxActiveTime) {
        this.maxActiveTime = maxActiveTime;
    }
    
    public double getAvgActiveTime() {
        return avgActiveTime;
    }
    
    public void setAvgActiveTime(double avgActiveTime) {
        this.avgActiveTime = avgActiveTime;
    }
    
    public long getMaxWaitTime() {
        return maxWaitTime;
    }
    
    public void setMaxWaitTime(long maxWaitTime) {
        this.maxWaitTime = maxWaitTime;
    }
    
    public long getErrorCount() {
        return errorCount;
    }
    
    public void setErrorCount(long errorCount) {
        this.errorCount = errorCount;
    }
    
    public long getRollbackCount() {
        return rollbackCount;
    }
    
    public void setRollbackCount(long rollbackCount) {
        this.rollbackCount = rollbackCount;
    }
    
    public double getPeakUsageRatio() {
        return peakUsageRatio;
    }
    
    public void setPeakUsageRatio(double peakUsageRatio) {
        this.peakUsageRatio = peakUsageRatio;
    }
    
    public double getAvgUsageRatio() {
        return avgUsageRatio;
    }
    
    public void setAvgUsageRatio(double avgUsageRatio) {
        this.avgUsageRatio = avgUsageRatio;
    }
    
    @Override
    public String toString() {
        return "TenantMetricsSummary{" +
                "tenantId='" + tenantId + '\'' +
                ", avgActiveConnections=" + avgActiveConnections +
                ", peakUsageRatio=" + String.format("%.2f", peakUsageRatio * 100) + "%" +
                ", errorCount=" + errorCount +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                '}';
    }
}
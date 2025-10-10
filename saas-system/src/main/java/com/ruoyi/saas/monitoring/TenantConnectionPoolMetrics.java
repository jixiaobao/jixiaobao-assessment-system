package com.ruoyi.saas.monitoring;

import java.io.Serializable;

/**
 * 租户连接池指标数据模型
 * 存储租户级别的连接池性能和状态指标
 * 
 * @author ruoyi
 */
public class TenantConnectionPoolMetrics implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // 租户标识
    private String tenantId;
    
    // 指标收集时间戳
    private long collectTime;
    
    // 基础连接数指标
    private int activeConnections;     // 当前活跃连接数
    private int idleConnections;       // 当前空闲连接数
    private int poolingCount;          // 当前连接池中的总连接数
    private int waitThreadCount;       // 等待获取连接的线程数
    private long connectCount;         // 历史总创建连接数
    private long closeCount;           // 历史总关闭连接数
    
    // 指标变化量
    private long activeConnectionChange;  // 活跃连接变化量
    private long waitThreadChange;        // 等待线程变化量
    
    // 性能指标
    private long avgActiveTime;        // 平均活跃时间
    private long avgConnectTime;       // 平均建立连接时间
    private long maxActiveTime;        // 最大活跃时间
    private long maxWaitTime;          // 最大等待时间
    
    // 错误和异常指标
    private long errorCount;           // 错误计数
    private long rollbackCount;        // 回滚计数
    
    // 连接池配置信息（可选）
    private int initialSize;           // 初始连接数
    private int minIdle;               // 最小空闲连接数
    private int maxActive;             // 最大活跃连接数
    private long maxWait;              // 获取连接最大等待时间
    
    // 连接池回收策略配置
    private boolean removeAbandoned;   // 是否启用废弃连接回收
    private long removeAbandonedTimeoutMillis; // 废弃连接超时时间（毫秒）
    private long connectionLeakDetectionThreshold; // 连接泄漏检测阈值（毫秒）
    
    // 构造函数、getter和setter方法
    public TenantConnectionPoolMetrics() {
    }
    
    public String getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public long getCollectTime() {
        return collectTime;
    }
    
    public void setCollectTime(long collectTime) {
        this.collectTime = collectTime;
    }
    
    public int getActiveConnections() {
        return activeConnections;
    }
    
    public void setActiveConnections(int activeConnections) {
        this.activeConnections = activeConnections;
    }
    
    public int getIdleConnections() {
        return idleConnections;
    }
    
    public void setIdleConnections(int idleConnections) {
        this.idleConnections = idleConnections;
    }
    
    public int getPoolingCount() {
        return poolingCount;
    }
    
    public void setPoolingCount(int poolingCount) {
        this.poolingCount = poolingCount;
    }
    
    public int getWaitThreadCount() {
        return waitThreadCount;
    }
    
    public void setWaitThreadCount(int waitThreadCount) {
        this.waitThreadCount = waitThreadCount;
    }
    
    public long getConnectCount() {
        return connectCount;
    }
    
    public void setConnectCount(long connectCount) {
        this.connectCount = connectCount;
    }
    
    public long getCloseCount() {
        return closeCount;
    }
    
    public void setCloseCount(long closeCount) {
        this.closeCount = closeCount;
    }
    
    public long getActiveConnectionChange() {
        return activeConnectionChange;
    }
    
    public void setActiveConnectionChange(long activeConnectionChange) {
        this.activeConnectionChange = activeConnectionChange;
    }
    
    public long getWaitThreadChange() {
        return waitThreadChange;
    }
    
    public void setWaitThreadChange(long waitThreadChange) {
        this.waitThreadChange = waitThreadChange;
    }
    
    public long getAvgActiveTime() {
        return avgActiveTime;
    }
    
    public void setAvgActiveTime(long avgActiveTime) {
        this.avgActiveTime = avgActiveTime;
    }
    
    public long getAvgConnectTime() {
        return avgConnectTime;
    }
    
    public void setAvgConnectTime(long avgConnectTime) {
        this.avgConnectTime = avgConnectTime;
    }
    
    public long getMaxActiveTime() {
        return maxActiveTime;
    }
    
    public void setMaxActiveTime(long maxActiveTime) {
        this.maxActiveTime = maxActiveTime;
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
    
    public int getInitialSize() {
        return initialSize;
    }
    
    public void setInitialSize(int initialSize) {
        this.initialSize = initialSize;
    }
    
    public int getMinIdle() {
        return minIdle;
    }
    
    public void setMinIdle(int minIdle) {
        this.minIdle = minIdle;
    }
    
    public int getMaxActive() {
        return maxActive;
    }
    
    public void setMaxActive(int maxActive) {
        this.maxActive = maxActive;
    }
    
    public long getMaxWait() {
        return maxWait;
    }
    
    public void setMaxWait(long maxWait) {
        this.maxWait = maxWait;
    }
    
    public boolean isRemoveAbandoned() {
        return removeAbandoned;
    }
    
    public void setRemoveAbandoned(boolean removeAbandoned) {
        this.removeAbandoned = removeAbandoned;
    }
    
    public long getRemoveAbandonedTimeoutMillis() {
        return removeAbandonedTimeoutMillis;
    }
    
    public void setRemoveAbandonedTimeoutMillis(long removeAbandonedTimeoutMillis) {
        this.removeAbandonedTimeoutMillis = removeAbandonedTimeoutMillis;
    }
    
    public long getConnectionLeakDetectionThreshold() {
        return connectionLeakDetectionThreshold;
    }
    
    public void setConnectionLeakDetectionThreshold(long connectionLeakDetectionThreshold) {
        this.connectionLeakDetectionThreshold = connectionLeakDetectionThreshold;
    }
    
    /**
     * 计算连接池使用率
     */
    public double getUsageRatio() {
        if (maxActive > 0) {
            return (double) activeConnections / maxActive;
        }
        return 0;
    }
    
    @Override
    public String toString() {
        return "TenantConnectionPoolMetrics{" +
                "tenantId='" + tenantId + '\'' +
                ", activeConnections=" + activeConnections +
                ", idleConnections=" + idleConnections +
                ", waitThreadCount=" + waitThreadCount +
                ", usageRatio=" + String.format("%.2f", getUsageRatio() * 100) + "%" +
                '}';
    }
}
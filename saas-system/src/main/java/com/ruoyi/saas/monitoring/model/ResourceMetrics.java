package com.ruoyi.saas.monitoring.model;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 资源使用指标类
 * 包含CPU、内存、存储等资源使用情况
 * 
 * @author ruoyi
 */
@Data
public class ResourceMetrics {
    private String tenantId;
    private double cpuUsage;        // CPU使用率(%)
    private double memoryUsage;     // 内存使用率(%)
    private double diskUsage;       // 磁盘使用率(%)
    private long memoryUsed;        // 已使用内存(MB)
    private long memoryTotal;       // 总内存(MB)
    private long diskUsed;          // 已使用磁盘(MB)
    private long diskTotal;         // 总磁盘(MB)
    private int activeConnections;  // 活跃连接数
    private LocalDateTime timestamp; // 记录时间
    
    public ResourceMetrics() {
        this.timestamp = LocalDateTime.now();
    }
    
    public ResourceMetrics(String tenantId) {
        this.tenantId = tenantId;
        this.timestamp = LocalDateTime.now();
    }
    
    // 手动添加getter方法以确保编译通过
    public String getTenantId() {
        return tenantId;
    }
    
    public double getCpuUsage() {
        return cpuUsage;
    }
    
    public double getMemoryUsage() {
        return memoryUsage;
    }
    
    public double getDiskUsage() {
        return diskUsage;
    }
    
    public long getMemoryUsed() {
        return memoryUsed;
    }
    
    public long getMemoryTotal() {
        return memoryTotal;
    }
    
    public long getDiskUsed() {
        return diskUsed;
    }
    
    public long getDiskTotal() {
        return diskTotal;
    }
    
    public int getActiveConnections() {
        return activeConnections;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    // 添加缺少的setter方法
    public void setCpuUsage(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }
    
    public void setMemoryUsed(long memoryUsed) {
        this.memoryUsed = memoryUsed;
    }
    
    public void setMemoryTotal(long memoryTotal) {
        this.memoryTotal = memoryTotal;
    }
    
    public void setMemoryUsage(double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }
    
    public void setActiveConnections(int activeConnections) {
        this.activeConnections = activeConnections;
    }
    
    public void setDiskTotal(int diskTotal) {
        this.diskTotal = diskTotal;
    }
    
    public void setDiskUsed(int diskUsed) {
        this.diskUsed = diskUsed;
    }
    
    public void setDiskUsage(double diskUsage) {
        this.diskUsage = diskUsage;
    }
    
    public int getMaxConnections() {
        // 默认返回一个合理的值，实际应该从其他地方获取
        return 100;
    }
}
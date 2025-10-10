package com.ruoyi.saas.monitoring.model;

import lombok.Data;

/**
 * 资源使用概览类
 * 显示租户的资源使用情况
 * 
 * @author ruoyi
 */
@Data
public class ResourceOverview {
    private double cpuUsage;        // CPU使用率(%)
    private double memoryUsage;     // 内存使用率(%)
    private double diskUsage;       // 磁盘使用率(%)
    private int activeConnections;  // 活跃连接数
    private int maxConnections;     // 最大连接数
    private int connectionUsage;    // 连接使用率(%)
    private long requestRate;       // 请求率(次/分钟)
    
    public ResourceOverview() {
    }
    
    /**
     * 计算连接使用率
     */
    public void calculateConnectionUsage() {
        if (maxConnections > 0) {
            this.connectionUsage = (int) ((double) activeConnections / maxConnections * 100);
        } else {
            this.connectionUsage = 0;
        }
    }
    
    public void setMaxConnections(int maxConnections) {
        this.maxConnections = maxConnections;
    }
    
    public void setActiveConnections(int activeConnections) {
        this.activeConnections = activeConnections;
    }
    
    public void setDiskUsage(double diskUsage) {
        this.diskUsage = diskUsage;
    }
    
    public void setMemoryUsage(double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }
    
    public void setCpuUsage(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }
}
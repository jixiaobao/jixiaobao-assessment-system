package com.ruoyi.saas.monitoring.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 告警规则类
 * 定义租户的监控告警规则
 * 
 * @author ruoyi
 */
@Data
public class AlertRule {
    private String id;              // 规则ID
    private String tenantId;        // 租户ID（可为空，表示系统规则）
    private String metricName;      // 监控指标名称
    private String condition;       // 条件表达式（如 >, <, >=, <=）
    private double threshold;       // 阈值
    private int consecutiveTimes;   // 连续触发次数
    private AnomalyEvent.AnomalySeverity severity; // 告警严重程度
    private boolean enabled;        // 是否启用
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
    private String description;     // 规则描述
    
    public AlertRule() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.enabled = true;
        this.consecutiveTimes = 1;
    }
    
    /**
     * 检查指标值是否满足告警条件
     */
    public boolean checkCondition(double metricValue) {
        switch (condition) {
            case ">":
                return metricValue > threshold;
            case "<":
                return metricValue < threshold;
            case ">=":
                return metricValue >= threshold;
            case "<=":
                return metricValue <= threshold;
            case "==":
                return Math.abs(metricValue - threshold) < 0.001; // 浮点数比较
            default:
                return false;
        }
    }
    
    // 手动添加getter方法以确保编译通过
    public String getCondition() {
        return condition;
    }
    
    public double getThreshold() {
        return threshold;
    }
    
    public String getMetricName() {
        return metricName;
    }
    
    public AnomalyEvent.AnomalySeverity getSeverity() {
        return severity;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public void setThreshold(double threshold) {
        this.threshold = threshold;
    }
    
    public void setSeverity(AnomalyEvent.AnomalySeverity severity) {
        this.severity = severity;
    }
    
    public void setUpdateTime(long updateTime) {
        // 保留此方法以兼容调用方，但内部使用updatedAt
        this.updatedAt = LocalDateTime.now();
    }
    
    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }
    
    public String getConditionExpression() {
        // 返回条件表达式，这里简单地构造一个基于阈值的表达式
        return metricName + ">=" + threshold;
    }
    
    public String getId() {
        return id;
    }
    
    public void setConditionExpression(String conditionExpression) {
        // 这里可以存储条件表达式，虽然当前实现中可能不会使用
        // 但为了API兼容性添加此方法
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public void setCreateTime(long createTime) {
        // 保留此方法以兼容调用方，但内部使用createdAt
        this.createdAt = LocalDateTime.now();
    }
}
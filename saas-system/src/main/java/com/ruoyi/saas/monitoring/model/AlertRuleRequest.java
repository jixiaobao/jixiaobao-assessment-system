package com.ruoyi.saas.monitoring.model;

import lombok.Data;

/**
 * 告警规则请求类
 * 用于接收创建告警规则的请求参数
 * 
 * @author ruoyi
 */
@Data
public class AlertRuleRequest {
    private String metricName;      // 监控指标名称
    private String condition;       // 条件表达式（如 >, <, >=, <=）
    private double threshold;       // 阈值
    private int consecutiveTimes = 1; // 连续触发次数
    private AnomalyEvent.AnomalySeverity severity; // 告警严重程度
    private String description;     // 规则描述
    
    // 手动添加getter方法以确保编译通过
    public String getMetricName() {
        return metricName;
    }
    
    public String getCondition() {
        return condition;
    }
    
    public double getThreshold() {
        return threshold;
    }
    
    public AnomalyEvent.AnomalySeverity getSeverity() {
        return severity;
    }
    
    public int getConsecutiveTimes() {
        return consecutiveTimes;
    }
    
    public String getDescription() {
        return description;
    }
}
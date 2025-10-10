package com.ruoyi.saas.monitoring.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 异常事件类
 * 表示检测到的异常情况
 * 
 * @author ruoyi
 */
@Data
public class AnomalyEvent {
    private String id;              // 事件ID
    private String tenantId;        // 租户ID
    private String type;            // 异常类型
    private String message;         // 异常消息
    private AnomalySeverity severity; // 严重程度
    private LocalDateTime timestamp; // 发生时间
    private Map<String, Object> additionalInfo; // 附加信息
    
    public AnomalyEvent() {
        this.id = UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
    }
    
    public AnomalyEvent(String tenantId, String type, String message, AnomalySeverity severity) {
        this.id = UUID.randomUUID().toString();
        this.tenantId = tenantId;
        this.type = type;
        this.message = message;
        this.severity = severity;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * 添加附加信息
     */
    public void addAdditionalInfo(String key, Object value) {
        if (additionalInfo == null) {
            additionalInfo = new HashMap<>();
        }
        additionalInfo.put(key, value);
    }
    
    /**
     * 异常严重程度枚举
     */
    public enum AnomalySeverity {
        INFO,           // 信息
        WARNING,        // 警告
        ERROR,          // 错误
        CRITICAL        // 严重
    }
    
    // 手动添加getter方法以确保编译通过
    public String getTenantId() {
        return tenantId;
    }
    
    public String getType() {
        return type;
    }
    
    public String getMessage() {
        return message;
    }
    
    public AnomalySeverity getSeverity() {
        return severity;
    }
    
    public Map<String, Object> getAdditionalInfo() {
        return additionalInfo;
    }
}
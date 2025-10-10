package com.ruoyi.saas.monitoring.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

/**
 * 告警实体类
 * 表示生成的告警信息
 * 
 * @author ruoyi
 */
@Data
public class Alert {
    private String id;              // 告警ID
    private String tenantId;        // 租户ID
    private String alertType;       // 告警类型
    private String message;         // 告警消息
    private AlertSeverity severity; // 严重程度
    
    /**
     * 告警严重程度枚举
     */
    public enum AlertSeverity {
        INFO,            // 信息
        WARNING,         // 警告
        ERROR,           // 错误
        CRITICAL,        // 严重
        FATAL            // 致命
    }
    private AlertStatus status;     // 告警状态
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
    private String handledBy;       // 处理人
    private String handleRemark;    // 处理备注
    private boolean isSilent;       // 是否静默
    
    public Alert() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = AlertStatus.NEW;
    }
    
    /**
     * 告警状态枚举
     */
    public enum AlertStatus {
        NEW,            // 新建
        PROCESSING,     // 处理中
        RESOLVED,       // 已解决
        CLOSED,         // 已关闭
        IGNORED         // 已忽略
    }
    
    /**
     * 更新告警状态
     */
    public void updateStatus(AlertStatus status, String handledBy, String handleRemark) {
        this.status = status;
        this.handledBy = handledBy;
        this.handleRemark = handleRemark;
        this.updatedAt = LocalDateTime.now();
    }
    
    // 手动添加getter方法以确保编译通过
    public String getId() {
        return id;
    }
    
    public String getTenantId() {
        return tenantId;
    }
    
    public String getAlertType() {
        return alertType;
    }
    
    public String getMessage() {
        return message;
    }
    
    public AlertSeverity getSeverity() {
        return severity;
    }
    
    public AlertStatus getStatus() {
        return status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public String getHandledBy() {
        return handledBy;
    }
    
    public String getHandleRemark() {
        return handleRemark;
    }
    
    public boolean isSilent() {
        return isSilent;
    }
    
    // 添加setter方法
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public void setSeverity(AlertSeverity severity) {
        this.severity = severity;
    }
    
    public void setStatus(AlertStatus status) {
        this.status = status;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public void setHandledBy(String handledBy) {
        this.handledBy = handledBy;
    }
    
    public void setHandleRemark(String handleRemark) {
        this.handleRemark = handleRemark;
    }
    
    public void setSilent(boolean silent) {
        isSilent = silent;
    }
    
    // 添加缺失的方法以兼容代码
    public void setResolutionNote(String resolutionNote) {
        this.handleRemark = resolutionNote;
    }
    
    public void setResolveTime(long resolveTime) {
        // 将long时间戳转换为LocalDateTime
        this.updatedAt = LocalDateTime.ofEpochSecond(resolveTime / 1000, (int)(resolveTime % 1000) * 1000000, ZoneOffset.UTC);
    }
    
    public void setOccurrenceCount(int occurrenceCount) {
        // 我们没有直接的occurrenceCount字段，这里可以根据需要实现
    }
    
    // 兼容方法：获取告警发生次数，默认返回1
    public int getOccurrenceCount() {
        return 1;
    }
    
    // 兼容方法：获取创建时间（返回createdAt）
    public LocalDateTime getCreateTime() {
        return createdAt;
    }
    
    // 兼容方法：获取告警类型（返回alertType）
    public String getType() {
        return alertType;
    }
}
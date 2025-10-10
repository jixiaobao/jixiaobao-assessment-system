package com.ruoyi.saas.compliance;

import java.time.LocalDateTime;

/**
 * 备份策略配置类
 * 管理租户数据自动备份的计划和参数设置
 */
public class BackupPolicy {
    private String id;
    private String tenantId;
    private BackupFrequency frequency;
    private int retentionDays;
    private LocalDateTime nextBackupTime;
    private boolean enabled;
    private String cronExpression;
    private boolean includeAttachments;
    private BackupType backupType;
    
    public BackupPolicy() {
        this.enabled = true;
        this.retentionDays = 30;
        this.includeAttachments = true;
        this.backupType = BackupType.FULL;
    }
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public BackupFrequency getFrequency() {
        return frequency;
    }
    
    public void setFrequency(BackupFrequency frequency) {
        this.frequency = frequency;
    }
    
    public int getRetentionDays() {
        return retentionDays;
    }
    
    public void setRetentionDays(int retentionDays) {
        this.retentionDays = retentionDays;
    }
    
    public LocalDateTime getNextBackupTime() {
        return nextBackupTime;
    }
    
    public void setNextBackupTime(LocalDateTime nextBackupTime) {
        this.nextBackupTime = nextBackupTime;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public String getCronExpression() {
        return cronExpression;
    }
    
    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }
    
    public boolean isIncludeAttachments() {
        return includeAttachments;
    }
    
    public void setIncludeAttachments(boolean includeAttachments) {
        this.includeAttachments = includeAttachments;
    }
    
    public BackupType getBackupType() {
        return backupType;
    }
    
    public void setBackupType(BackupType backupType) {
        this.backupType = backupType;
    }
    
    /**
     * 备份频率枚举
     */
    public enum BackupFrequency {
        DAILY,      // 每日
        WEEKLY,     // 每周
        MONTHLY,    // 每月
        MANUAL,     // 手动
        CUSTOM      // 自定义
    }
    
    /**
     * 备份类型枚举
     */
    public enum BackupType {
        FULL,       // 完整备份
        INCREMENTAL // 增量备份
    }
}
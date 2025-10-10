package com.ruoyi.saas.compliance;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 租户数据备份实体类
 * 存储租户备份的基本信息
 */
public class TenantBackup {
    private String id;
    private String tenantId;
    private String backupName;
    private String backupPath;
    private long fileSize;
    private LocalDateTime backupTime;
    private BackupStatus status;
    private String backupType;
    private String remark;
    
    public TenantBackup() {
        this.id = UUID.randomUUID().toString();
        this.backupTime = LocalDateTime.now();
        this.status = BackupStatus.PENDING;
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
    
    public String getBackupName() {
        return backupName;
    }
    
    public void setBackupName(String backupName) {
        this.backupName = backupName;
    }
    
    public String getBackupPath() {
        return backupPath;
    }
    
    public void setBackupPath(String backupPath) {
        this.backupPath = backupPath;
    }
    
    public long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
    
    public LocalDateTime getBackupTime() {
        return backupTime;
    }
    
    public void setBackupTime(LocalDateTime backupTime) {
        this.backupTime = backupTime;
    }
    
    public BackupStatus getStatus() {
        return status;
    }
    
    public void setStatus(BackupStatus status) {
        this.status = status;
    }
    
    public String getBackupType() {
        return backupType;
    }
    
    public void setBackupType(String backupType) {
        this.backupType = backupType;
    }
    
    public String getRemark() {
        return remark;
    }
    
    public void setRemark(String remark) {
        this.remark = remark;
    }
    
    /**
     * 备份状态枚举
     */
    public enum BackupStatus {
        PENDING,    // 待处理
        IN_PROGRESS, // 进行中
        COMPLETED,  // 已完成
        FAILED,     // 失败
        DELETED     // 已删除
    }
}
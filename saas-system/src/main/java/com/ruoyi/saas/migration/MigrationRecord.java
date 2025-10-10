package com.ruoyi.saas.migration;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 迁移记录类
 * 保存迁移操作的完整历史记录
 * 
 * @author ruoyi
 */
public class MigrationRecord {
    
    /**
     * 迁移ID
     */
    private String migrationId;
    
    /**
     * 租户ID
     */
    private String tenantId;
    
    /**
     * 迁移计划名称
     */
    private String planName;
    
    /**
     * 迁移状态
     */
    private MigrationStatus status;
    
    /**
     * 执行用户
     */
    private String executedBy;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 源数据源信息
     */
    private String sourceDataSourceInfo;
    
    /**
     * 目标数据源信息
     */
    private String targetDataSourceInfo;
    
    /**
     * 迁移的表列表
     */
    private List<String> migratedTables;
    
    /**
     * 总记录数
     */
    private long totalRecords;
    
    /**
     * 成功记录数
     */
    private long successRecords;
    
    /**
     * 失败记录数
     */
    private long failedRecords;
    
    /**
     * 迁移结果摘要
     */
    private String resultSummary;
    
    /**
     * 错误日志
     */
    private String errorLog;
    
    /**
     * 回滚状态
     */
    private String rollbackStatus;
    
    /**
     * 回滚时间
     */
    private LocalDateTime rollbackTime;
    
    /**
     * 回滚执行用户
     */
    private String rollbackBy;
    
    /**
     * 备份文件路径
     */
    private String backupFilePath;
    
    /**
     * 回滚脚本路径
     */
    private String rollbackScriptPath;
    
    /**
     * 验证状态
     */
    private String validationStatus;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public String getMigrationId() {
        return migrationId;
    }
    
    public void setMigrationId(String migrationId) {
        this.migrationId = migrationId;
    }
    
    public String getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public String getPlanName() {
        return planName;
    }
    
    public void setPlanName(String planName) {
        this.planName = planName;
    }
    
    public MigrationStatus getStatus() {
        return status;
    }
    
    public void setStatus(MigrationStatus status) {
        this.status = status;
    }
    
    public String getExecutedBy() {
        return executedBy;
    }
    
    public void setExecutedBy(String executedBy) {
        this.executedBy = executedBy;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public String getSourceDataSourceInfo() {
        return sourceDataSourceInfo;
    }
    
    public void setSourceDataSourceInfo(String sourceDataSourceInfo) {
        this.sourceDataSourceInfo = sourceDataSourceInfo;
    }
    
    public String getTargetDataSourceInfo() {
        return targetDataSourceInfo;
    }
    
    public void setTargetDataSourceInfo(String targetDataSourceInfo) {
        this.targetDataSourceInfo = targetDataSourceInfo;
    }
    
    public List<String> getMigratedTables() {
        return migratedTables;
    }
    
    public void setMigratedTables(List<String> migratedTables) {
        this.migratedTables = migratedTables;
    }
    
    public long getTotalRecords() {
        return totalRecords;
    }
    
    public void setTotalRecords(long totalRecords) {
        this.totalRecords = totalRecords;
    }
    
    public long getSuccessRecords() {
        return successRecords;
    }
    
    public void setSuccessRecords(long successRecords) {
        this.successRecords = successRecords;
    }
    
    public long getFailedRecords() {
        return failedRecords;
    }
    
    public void setFailedRecords(long failedRecords) {
        this.failedRecords = failedRecords;
    }
    
    public String getResultSummary() {
        return resultSummary;
    }
    
    public void setResultSummary(String resultSummary) {
        this.resultSummary = resultSummary;
    }
    
    public String getErrorLog() {
        return errorLog;
    }
    
    public void setErrorLog(String errorLog) {
        this.errorLog = errorLog;
    }
    
    public String getRollbackStatus() {
        return rollbackStatus;
    }
    
    public void setRollbackStatus(String rollbackStatus) {
        this.rollbackStatus = rollbackStatus;
    }
    
    public LocalDateTime getRollbackTime() {
        return rollbackTime;
    }
    
    public void setRollbackTime(LocalDateTime rollbackTime) {
        this.rollbackTime = rollbackTime;
    }
    
    public String getRollbackBy() {
        return rollbackBy;
    }
    
    public void setRollbackBy(String rollbackBy) {
        this.rollbackBy = rollbackBy;
    }
    
    public String getBackupFilePath() {
        return backupFilePath;
    }
    
    public void setBackupFilePath(String backupFilePath) {
        this.backupFilePath = backupFilePath;
    }
    
    public String getRollbackScriptPath() {
        return rollbackScriptPath;
    }
    
    public void setRollbackScriptPath(String rollbackScriptPath) {
        this.rollbackScriptPath = rollbackScriptPath;
    }
    
    public String getValidationStatus() {
        return validationStatus;
    }
    
    public void setValidationStatus(String validationStatus) {
        this.validationStatus = validationStatus;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
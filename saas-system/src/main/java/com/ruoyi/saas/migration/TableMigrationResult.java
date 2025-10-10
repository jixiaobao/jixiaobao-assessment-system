package com.ruoyi.saas.migration;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 表迁移结果类
 * 记录单个表的迁移执行结果
 * 
 * @author ruoyi
 */
public class TableMigrationResult {
    
    /**
     * 源表名
     */
    private String sourceTableName;
    
    /**
     * 目标表名
     */
    private String targetTableName;
    
    /**
     * 迁移状态
     */
    private MigrationStatus status;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 耗时（毫秒）
     */
    private long durationMs;
    
    /**
     * 成功迁移的记录数
     */
    private long successCount;
    
    /**
     * 失败迁移的记录数
     */
    private long failedCount;
    
    /**
     * 跳过的记录数
     */
    private long skippedCount;
    
    /**
     * 错误信息列表
     */
    private List<String> errorMessages = new ArrayList<>();
    
    /**
     * 异常详情
     */
    private String exceptionDetails;
    
    /**
     * 执行的SQL语句
     */
    private String executedSql;
    
    /**
     * 批处理次数
     */
    private int batchCount;
    
    /**
     * 数据验证结果
     */
    private boolean validationPassed;
    
    /**
     * 验证错误信息
     */
    private String validationErrorMessage;
    
    // Getters and Setters
    public String getSourceTableName() {
        return sourceTableName;
    }
    
    public void setSourceTableName(String sourceTableName) {
        this.sourceTableName = sourceTableName;
    }
    
    public String getTargetTableName() {
        return targetTableName;
    }
    
    public void setTargetTableName(String targetTableName) {
        this.targetTableName = targetTableName;
    }
    
    public MigrationStatus getStatus() {
        return status;
    }
    
    public void setStatus(MigrationStatus status) {
        this.status = status;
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
        if (startTime != null && endTime != null) {
            this.durationMs = java.time.Duration.between(startTime, endTime).toMillis();
        }
    }
    
    public long getDurationMs() {
        return durationMs;
    }
    
    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
    }
    
    public long getSuccessCount() {
        return successCount;
    }
    
    public void setSuccessCount(long successCount) {
        this.successCount = successCount;
    }
    
    public long getFailedCount() {
        return failedCount;
    }
    
    public void setFailedCount(long failedCount) {
        this.failedCount = failedCount;
    }
    
    public long getSkippedCount() {
        return skippedCount;
    }
    
    public void setSkippedCount(long skippedCount) {
        this.skippedCount = skippedCount;
    }
    
    public List<String> getErrorMessages() {
        return errorMessages;
    }
    
    public void setErrorMessages(List<String> errorMessages) {
        this.errorMessages = errorMessages;
    }
    
    public void addErrorMessage(String errorMessage) {
        this.errorMessages.add(errorMessage);
    }
    
    public String getExceptionDetails() {
        return exceptionDetails;
    }
    
    public void setExceptionDetails(String exceptionDetails) {
        this.exceptionDetails = exceptionDetails;
    }
    
    public String getExecutedSql() {
        return executedSql;
    }
    
    public void setExecutedSql(String executedSql) {
        this.executedSql = executedSql;
    }
    
    public int getBatchCount() {
        return batchCount;
    }
    
    public void setBatchCount(int batchCount) {
        this.batchCount = batchCount;
    }
    
    public boolean isValid() {
        return validationPassed;
    }
    
    public void setValidationPassed(boolean validationPassed) {
        this.validationPassed = validationPassed;
    }
    
    public String getValidationErrorMessage() {
        return validationErrorMessage;
    }
    
    public void setValidationErrorMessage(String validationErrorMessage) {
        this.validationErrorMessage = validationErrorMessage;
    }
}
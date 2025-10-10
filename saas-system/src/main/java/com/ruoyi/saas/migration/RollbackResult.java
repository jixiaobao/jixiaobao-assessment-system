package com.ruoyi.saas.migration;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 回滚结果类
 * 记录迁移回滚操作的执行结果
 * 
 * @author ruoyi
 */
public class RollbackResult {
    
    /**
     * 迁移ID
     */
    private String migrationId;
    
    /**
     * 回滚ID
     */
    private String rollbackId;
    
    /**
     * 租户ID
     */
    private String tenantId;
    
    /**
     * 回滚状态
     */
    private RollbackStatus status;
    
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
     * 回滚耗时（毫秒）
     */
    private long durationMs;
    
    /**
     * 成功回滚的表数
     */
    private int successTables;
    
    /**
     * 失败回滚的表数
     */
    private int failedTables;
    
    /**
     * 回滚操作详情列表
     */
    private List<RollbackOperation> rollbackOperations = new ArrayList<>();
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 异常详情
     */
    private String exceptionDetails;
    
    /**
     * 执行的回滚脚本路径
     */
    private String executedScriptPath;
    
    /**
     * 恢复的数据记录数
     */
    private long restoredRecords;
    
    // Getters and Setters
    public String getMigrationId() {
        return migrationId;
    }
    
    public void setMigrationId(String migrationId) {
        this.migrationId = migrationId;
    }
    
    public String getRollbackId() {
        return rollbackId;
    }
    
    public void setRollbackId(String rollbackId) {
        this.rollbackId = rollbackId;
    }
    
    public String getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public RollbackStatus getStatus() {
        return status;
    }
    
    public void setStatus(RollbackStatus status) {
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
    
    public int getSuccessTables() {
        return successTables;
    }
    
    public void setSuccessTables(int successTables) {
        this.successTables = successTables;
    }
    
    public int getFailedTables() {
        return failedTables;
    }
    
    public void setFailedTables(int failedTables) {
        this.failedTables = failedTables;
    }
    
    public List<RollbackOperation> getRollbackOperations() {
        return rollbackOperations;
    }
    
    public void setRollbackOperations(List<RollbackOperation> rollbackOperations) {
        this.rollbackOperations = rollbackOperations;
    }
    
    public void addRollbackOperation(RollbackOperation operation) {
        this.rollbackOperations.add(operation);
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    /**
     * 添加错误信息
     * 如果已有错误信息，则追加；否则设置为新的错误信息
     * @param errorMessage 错误信息
     */
    public void addErrorMessage(String errorMessage) {
        if (this.errorMessage == null) {
            this.errorMessage = errorMessage;
        } else {
            this.errorMessage += "; " + errorMessage;
        }
    }
    
    public String getExceptionDetails() {
        return exceptionDetails;
    }
    
    public void setExceptionDetails(String exceptionDetails) {
        this.exceptionDetails = exceptionDetails;
    }
    
    public String getExecutedScriptPath() {
        return executedScriptPath;
    }
    
    public void setExecutedScriptPath(String executedScriptPath) {
        this.executedScriptPath = executedScriptPath;
    }
    
    public long getRestoredRecords() {
        return restoredRecords;
    }
    
    public void setRestoredRecords(long restoredRecords) {
        this.restoredRecords = restoredRecords;
    }
    
    /**
     * 回滚操作类
     */
    public static class RollbackOperation {
        private String tableName;
        private RollbackStatus status;
        private long restoredRecords;
        private String errorMessage;
        private long durationMs;
        
        // Getters and Setters
        public String getTableName() {
            return tableName;
        }
        
        public void setTableName(String tableName) {
            this.tableName = tableName;
        }
        
        public RollbackStatus getStatus() {
            return status;
        }
        
        public void setStatus(RollbackStatus status) {
            this.status = status;
        }
        
        public long getRestoredRecords() {
            return restoredRecords;
        }
        
        public void setRestoredRecords(long restoredRecords) {
            this.restoredRecords = restoredRecords;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
        
        public long getDurationMs() {
            return durationMs;
        }
        
        public void setDurationMs(long durationMs) {
            this.durationMs = durationMs;
        }
    }
}
package com.ruoyi.saas.migration;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 迁移结果类
 * 记录和存储迁移操作的执行结果
 * 
 * @author ruoyi
 */
public class MigrationResult {
    
    /**
     * 迁移ID
     */
    private String migrationId;
    
    /**
     * 租户ID
     */
    private String tenantId;
    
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
     * 总耗时（毫秒）
     */
    private long totalDurationMs;
    
    /**
     * 表迁移统计信息
     */
    private Map<String, TableMigrationResult> tableResults = new HashMap<>();
    
    /**
     * 成功迁移的记录数
     */
    private long successCount;
    
    /**
     * 失败迁移的记录数
     */
    private long failedCount;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 异常详情
     */
    private String exceptionDetails;
    
    /**
     * 执行的SQL脚本记录
     */
    private String executedScripts;
    
    /**
     * 是否可以回滚
     */
    private boolean canRollback = false;
    
    /**
     * 回滚脚本路径
     */
    private String rollbackScriptPath;
    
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
            this.totalDurationMs = java.time.Duration.between(startTime, endTime).toMillis();
        }
    }
    
    public long getTotalDurationMs() {
        return totalDurationMs;
    }
    
    public void setTotalDurationMs(long totalDurationMs) {
        this.totalDurationMs = totalDurationMs;
    }
    
    public Map<String, TableMigrationResult> getTableResults() {
        return tableResults;
    }
    
    public void setTableResults(Map<String, TableMigrationResult> tableResults) {
        this.tableResults = tableResults;
    }
    
    public void addTableResult(String tableName, TableMigrationResult result) {
        this.tableResults.put(tableName, result);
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
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public String getExceptionDetails() {
        return exceptionDetails;
    }
    
    public void setExceptionDetails(String exceptionDetails) {
        this.exceptionDetails = exceptionDetails;
    }
    
    public String getExecutedScripts() {
        return executedScripts;
    }
    
    public void setExecutedScripts(String executedScripts) {
        this.executedScripts = executedScripts;
    }
    
    public boolean isCanRollback() {
        return canRollback;
    }
    
    public void setCanRollback(boolean canRollback) {
        this.canRollback = canRollback;
    }
    
    public String getRollbackScriptPath() {
        return rollbackScriptPath;
    }
    
    public void setRollbackScriptPath(String rollbackScriptPath) {
        this.rollbackScriptPath = rollbackScriptPath;
    }
}
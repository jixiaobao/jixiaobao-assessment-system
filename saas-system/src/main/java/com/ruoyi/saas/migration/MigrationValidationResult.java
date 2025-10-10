package com.ruoyi.saas.migration;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 迁移验证结果类
 * 记录数据迁移后的验证信息
 * 
 * @author ruoyi
 */
public class MigrationValidationResult {
    
    /**
     * 迁移ID
     */
    private String migrationId;
    
    /**
     * 租户ID
     */
    private String tenantId;
    
    /**
     * 验证状态
     */
    private ValidationStatus status;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 验证耗时（毫秒）
     */
    private long durationMs;
    
    /**
     * 表验证结果
     */
    private Map<String, TableValidationResult> tableValidationResults = new HashMap<>();
    
    /**
     * 成功验证的表数
     */
    private int successTables;
    
    /**
     * 失败验证的表数
     */
    private int failedTables;
    
    /**
     * 警告信息
     */
    private String warningMessage;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 异常详情
     */
    private String exceptionDetails;
    
    /**
     * 总记录数一致性验证结果
     */
    private boolean recordCountConsistent;
    
    /**
     * 数据校验和一致性验证结果
     */
    private boolean checksumConsistent;
    
    /**
     * 主键唯一性验证结果
     */
    private boolean primaryKeyUnique;
    
    /**
     * 外键约束验证结果
     */
    private boolean foreignKeyValid;
    
    /**
     * 索引完整性验证结果
     */
    private boolean indexIntact;
    
    /**
     * 推荐操作
     */
    private String recommendedActions;
    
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
    
    public ValidationStatus getStatus() {
        return status;
    }
    
    public void setStatus(ValidationStatus status) {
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
    
    public Map<String, TableValidationResult> getTableValidationResults() {
        return tableValidationResults;
    }
    
    public void setTableValidationResults(Map<String, TableValidationResult> tableValidationResults) {
        this.tableValidationResults = tableValidationResults;
    }
    
    public void addTableValidationResult(String tableName, TableValidationResult result) {
        this.tableValidationResults.put(tableName, result);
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
    
    public String getWarningMessage() {
        return warningMessage;
    }
    
    public void setWarningMessage(String warningMessage) {
        this.warningMessage = warningMessage;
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
    
    public boolean isRecordCountConsistent() {
        return recordCountConsistent;
    }
    
    public void setRecordCountConsistent(boolean recordCountConsistent) {
        this.recordCountConsistent = recordCountConsistent;
    }
    
    public boolean isChecksumConsistent() {
        return checksumConsistent;
    }
    
    public void setChecksumConsistent(boolean checksumConsistent) {
        this.checksumConsistent = checksumConsistent;
    }
    
    public boolean isPrimaryKeyUnique() {
        return primaryKeyUnique;
    }
    
    public void setPrimaryKeyUnique(boolean primaryKeyUnique) {
        this.primaryKeyUnique = primaryKeyUnique;
    }
    
    public boolean isForeignKeyValid() {
        return foreignKeyValid;
    }
    
    public void setForeignKeyValid(boolean foreignKeyValid) {
        this.foreignKeyValid = foreignKeyValid;
    }
    
    public boolean isIndexIntact() {
        return indexIntact;
    }
    
    public void setIndexIntact(boolean indexIntact) {
        this.indexIntact = indexIntact;
    }
    
    public String getRecommendedActions() {
        return recommendedActions;
    }
    
    public void setRecommendedActions(String recommendedActions) {
        this.recommendedActions = recommendedActions;
    }
}
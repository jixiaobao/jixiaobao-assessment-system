package com.ruoyi.saas.migration;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 数据迁移计划类
 * 定义迁移的配置参数、数据范围和策略
 * 
 * @author ruoyi
 */
public class MigrationPlan {
    
    /**
     * 迁移计划名称
     */
    private String planName;
    
    /**
     * 迁移计划描述
     */
    private String description;
    
    /**
     * 源数据源配置
     */
    private DataSourceConfig sourceDataSource;
    
    /**
     * 目标数据源配置
     */
    private DataSourceConfig targetDataSource;
    
    /**
     * 需要迁移的表集合
     */
    private Set<String> tablesToMigrate;
    
    /**
     * 表迁移顺序
     */
    private List<String> migrationOrder;
    
    /**
     * 迁移前执行的SQL脚本
     */
    private String preMigrationScript;
    
    /**
     * 迁移后执行的SQL脚本
     */
    private String postMigrationScript;
    
    /**
     * 批量大小
     */
    private int batchSize = 1000;
    
    /**
     * 是否启用事务
     */
    private boolean enableTransaction = true;
    
    /**
     * 是否备份源数据
     */
    private boolean backupSourceData = true;
    
    /**
     * 是否验证数据完整性
     */
    private boolean validateDataIntegrity = true;
    
    /**
     * 迁移超时时间（毫秒）
     */
    private long timeoutMs = 3600000; // 默认1小时
    
    /**
     * 重试次数
     */
    private int retryCount = 3;
    
    /**
     * 表特定配置
     */
    private Map<String, TableMigrationConfig> tableSpecificConfigs;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 创建者
     */
    private String createdBy;
    
    // Getters and Setters
    public String getPlanName() {
        return planName;
    }
    
    public void setPlanName(String planName) {
        this.planName = planName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public DataSourceConfig getSourceDataSource() {
        return sourceDataSource;
    }
    
    public void setSourceDataSource(DataSourceConfig sourceDataSource) {
        this.sourceDataSource = sourceDataSource;
    }
    
    public DataSourceConfig getTargetDataSource() {
        return targetDataSource;
    }
    
    public void setTargetDataSource(DataSourceConfig targetDataSource) {
        this.targetDataSource = targetDataSource;
    }
    
    public Set<String> getTablesToMigrate() {
        return tablesToMigrate;
    }
    
    public void setTablesToMigrate(Set<String> tablesToMigrate) {
        this.tablesToMigrate = tablesToMigrate;
    }
    
    public List<String> getMigrationOrder() {
        return migrationOrder;
    }
    
    public void setMigrationOrder(List<String> migrationOrder) {
        this.migrationOrder = migrationOrder;
    }
    
    public String getPreMigrationScript() {
        return preMigrationScript;
    }
    
    public void setPreMigrationScript(String preMigrationScript) {
        this.preMigrationScript = preMigrationScript;
    }
    
    public String getPostMigrationScript() {
        return postMigrationScript;
    }
    
    public void setPostMigrationScript(String postMigrationScript) {
        this.postMigrationScript = postMigrationScript;
    }
    
    public int getBatchSize() {
        return batchSize;
    }
    
    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }
    
    public boolean isEnableTransaction() {
        return enableTransaction;
    }
    
    public void setEnableTransaction(boolean enableTransaction) {
        this.enableTransaction = enableTransaction;
    }
    
    public boolean isBackupSourceData() {
        return backupSourceData;
    }
    
    public void setBackupSourceData(boolean backupSourceData) {
        this.backupSourceData = backupSourceData;
    }
    
    public boolean isValidateDataIntegrity() {
        return validateDataIntegrity;
    }
    
    public void setValidateDataIntegrity(boolean validateDataIntegrity) {
        this.validateDataIntegrity = validateDataIntegrity;
    }
    
    public long getTimeoutMs() {
        return timeoutMs;
    }
    
    public void setTimeoutMs(long timeoutMs) {
        this.timeoutMs = timeoutMs;
    }
    
    public int getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }
    
    public Map<String, TableMigrationConfig> getTableSpecificConfigs() {
        return tableSpecificConfigs;
    }
    
    public void setTableSpecificConfigs(Map<String, TableMigrationConfig> tableSpecificConfigs) {
        this.tableSpecificConfigs = tableSpecificConfigs;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}
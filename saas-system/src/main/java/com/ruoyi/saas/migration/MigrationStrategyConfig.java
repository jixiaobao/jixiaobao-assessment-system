package com.ruoyi.saas.migration;

import java.util.ArrayList;
import java.util.List;

/**
 * 迁移策略配置类
 * 用于管理和配置不同的数据迁移策略
 * 
 * @author ruoyi
 */
public class MigrationStrategyConfig {
    
    /**
     * 策略名称
     */
    private String name;
    
    /**
     * 策略描述
     */
    private String description;
    
    /**
     * 是否在迁移前备份目标数据
     */
    private boolean backupBeforeMigration = true;
    
    /**
     * 是否清空目标表
     */
    private boolean truncateTargetTables = false;
    
    /**
     * 是否忽略重复记录
     */
    private boolean ignoreDuplicates = false;
    
    /**
     * 是否更新已存在的记录
     */
    private boolean updateExistingRecords = true;
    
    /**
     * 是否保留源数据
     */
    private boolean preserveSourceData = true;
    
    /**
     * 批量处理大小
     */
    private int batchSize = 1000;
    
    /**
     * 超时时间（秒）
     */
    private int timeoutSeconds = 3600;
    
    /**
     * 是否并行执行迁移
     */
    private boolean parallelExecution = false;
    
    /**
     * 并行线程数
     */
    private int parallelThreads = 4;
    
    /**
     * 是否在错误时继续执行
     */
    private boolean continueOnError = false;
    
    /**
     * 是否执行数据验证
     */
    private boolean performValidation = true;
    
    /**
     * 验证失败时是否回滚
     */
    private boolean rollbackOnValidationFailure = true;
    
    /**
     * 验证采样比例（0.0-1.0）
     */
    private double validationSamplingRatio = 1.0;
    
    /**
     * 迁移前后钩子列表
     */
    private List<MigrationHook> migrationHooks = new ArrayList<>();
    
    /**
     * 特定表的迁移策略覆盖配置
     */
    private List<TableMigrationConfig> tableOverrides = new ArrayList<>();
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public boolean isBackupBeforeMigration() {
        return backupBeforeMigration;
    }
    
    public void setBackupBeforeMigration(boolean backupBeforeMigration) {
        this.backupBeforeMigration = backupBeforeMigration;
    }
    
    public boolean isTruncateTargetTables() {
        return truncateTargetTables;
    }
    
    public void setTruncateTargetTables(boolean truncateTargetTables) {
        this.truncateTargetTables = truncateTargetTables;
    }
    
    public boolean isIgnoreDuplicates() {
        return ignoreDuplicates;
    }
    
    public void setIgnoreDuplicates(boolean ignoreDuplicates) {
        this.ignoreDuplicates = ignoreDuplicates;
    }
    
    public boolean isUpdateExistingRecords() {
        return updateExistingRecords;
    }
    
    public void setUpdateExistingRecords(boolean updateExistingRecords) {
        this.updateExistingRecords = updateExistingRecords;
    }
    
    public boolean isPreserveSourceData() {
        return preserveSourceData;
    }
    
    public void setPreserveSourceData(boolean preserveSourceData) {
        this.preserveSourceData = preserveSourceData;
    }
    
    public int getBatchSize() {
        return batchSize;
    }
    
    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }
    
    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }
    
    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }
    
    public boolean isParallelExecution() {
        return parallelExecution;
    }
    
    public void setParallelExecution(boolean parallelExecution) {
        this.parallelExecution = parallelExecution;
    }
    
    public int getParallelThreads() {
        return parallelThreads;
    }
    
    public void setParallelThreads(int parallelThreads) {
        this.parallelThreads = parallelThreads;
    }
    
    public boolean isContinueOnError() {
        return continueOnError;
    }
    
    public void setContinueOnError(boolean continueOnError) {
        this.continueOnError = continueOnError;
    }
    
    public boolean isPerformValidation() {
        return performValidation;
    }
    
    public void setPerformValidation(boolean performValidation) {
        this.performValidation = performValidation;
    }
    
    public boolean isRollbackOnValidationFailure() {
        return rollbackOnValidationFailure;
    }
    
    public void setRollbackOnValidationFailure(boolean rollbackOnValidationFailure) {
        this.rollbackOnValidationFailure = rollbackOnValidationFailure;
    }
    
    public double getValidationSamplingRatio() {
        return validationSamplingRatio;
    }
    
    public void setValidationSamplingRatio(double validationSamplingRatio) {
        this.validationSamplingRatio = Math.max(0.0, Math.min(1.0, validationSamplingRatio));
    }
    
    public List<MigrationHook> getMigrationHooks() {
        return migrationHooks;
    }
    
    public void setMigrationHooks(List<MigrationHook> migrationHooks) {
        this.migrationHooks = migrationHooks;
    }
    
    public void addMigrationHook(MigrationHook hook) {
        this.migrationHooks.add(hook);
    }
    
    public List<TableMigrationConfig> getTableOverrides() {
        return tableOverrides;
    }
    
    public void setTableOverrides(List<TableMigrationConfig> tableOverrides) {
        this.tableOverrides = tableOverrides;
    }
    
    public void addTableOverride(TableMigrationConfig tableConfig) {
        this.tableOverrides.add(tableConfig);
    }
    
    /**
     * 迁移钩子接口
     */
    public interface MigrationHook {
        /**
         * 在迁移开始前执行
         */
        void beforeMigration(MigrationPlan plan);
        
        /**
         * 在迁移完成后执行
         */
        void afterMigration(MigrationResult result);
        
        /**
         * 在表迁移开始前执行
         */
        void beforeTableMigration(TableMigrationConfig tableConfig);
        
        /**
         * 在表迁移完成后执行
         */
        void afterTableMigration(TableMigrationResult result);
    }
    
    /**
     * 创建默认的迁移策略配置
     */
    public static MigrationStrategyConfig createDefault() {
        MigrationStrategyConfig config = new MigrationStrategyConfig();
        config.setName("default");
        config.setDescription("默认迁移策略");
        config.setBackupBeforeMigration(true);
        config.setTruncateTargetTables(false);
        config.setIgnoreDuplicates(false);
        config.setUpdateExistingRecords(true);
        config.setPreserveSourceData(true);
        config.setBatchSize(1000);
        config.setTimeoutSeconds(3600);
        config.setParallelExecution(false);
        config.setParallelThreads(4);
        config.setContinueOnError(false);
        config.setPerformValidation(true);
        config.setRollbackOnValidationFailure(true);
        config.setValidationSamplingRatio(1.0);
        return config;
    }
    
    /**
     * 创建快速迁移策略配置
     */
    public static MigrationStrategyConfig createFastMigration() {
        MigrationStrategyConfig config = new MigrationStrategyConfig();
        config.setName("fast");
        config.setDescription("快速迁移策略");
        config.setBackupBeforeMigration(false);
        config.setTruncateTargetTables(true);
        config.setIgnoreDuplicates(true);
        config.setUpdateExistingRecords(false);
        config.setPreserveSourceData(true);
        config.setBatchSize(5000);
        config.setTimeoutSeconds(7200);
        config.setParallelExecution(true);
        config.setParallelThreads(8);
        config.setContinueOnError(true);
        config.setPerformValidation(false);
        config.setRollbackOnValidationFailure(false);
        return config;
    }
    
    /**
     * 创建安全迁移策略配置
     */
    public static MigrationStrategyConfig createSafeMigration() {
        MigrationStrategyConfig config = new MigrationStrategyConfig();
        config.setName("safe");
        config.setDescription("安全迁移策略");
        config.setBackupBeforeMigration(true);
        config.setTruncateTargetTables(false);
        config.setIgnoreDuplicates(false);
        config.setUpdateExistingRecords(true);
        config.setPreserveSourceData(true);
        config.setBatchSize(500);
        config.setTimeoutSeconds(14400);
        config.setParallelExecution(false);
        config.setParallelThreads(1);
        config.setContinueOnError(false);
        config.setPerformValidation(true);
        config.setRollbackOnValidationFailure(true);
        config.setValidationSamplingRatio(1.0);
        return config;
    }
    
    @Override
    public String toString() {
        return "MigrationStrategyConfig{" +
                "name='" + name + "'" +
                ", backupBeforeMigration=" + backupBeforeMigration +
                ", truncateTargetTables=" + truncateTargetTables +
                ", batchSize=" + batchSize +
                ", parallelExecution=" + parallelExecution +
                ", performValidation=" + performValidation +
                ", rollbackOnValidationFailure=" + rollbackOnValidationFailure +
                "}";
    }
}
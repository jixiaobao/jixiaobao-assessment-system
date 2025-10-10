package com.ruoyi.saas.migration;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 表迁移配置类
 * 定义特定表的迁移策略和参数
 * 
 * @author ruoyi
 */
public class TableMigrationConfig {
    
    /**
     * 源表名
     */
    private String sourceTableName;
    
    /**
     * 目标表名
     */
    private String targetTableName;
    
    /**
     * 列映射关系
     */
    private Map<String, String> columnMapping;
    
    /**
     * 需要忽略的列
     */
    private Set<String> ignoredColumns;
    
    /**
     * 迁移条件SQL
     */
    private String whereClause;
    
    /**
     * 自定义迁移SQL
     */
    private String customMigrationSql;
    
    /**
     * 主键列名
     */
    private List<String> primaryKeyColumns;
    
    /**
     * 是否截断目标表
     */
    private boolean truncateTargetTable = false;
    
    /**
     * 是否使用批量插入
     */
    private boolean useBatchInsert = true;
    
    /**
     * 自定义处理程序类名
     */
    private String customProcessorClassName;
    
    /**
     * 表特定的批处理大小
     */
    private Integer batchSize;
    
    /**
     * 是否验证数据
     */
    private Boolean validateData;
    
    /**
     * 预插入SQL
     */
    private String preInsertSql;
    
    /**
     * 后插入SQL
     */
    private String postInsertSql;
    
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
    
    public Map<String, String> getColumnMapping() {
        return columnMapping;
    }
    
    public void setColumnMapping(Map<String, String> columnMapping) {
        this.columnMapping = columnMapping;
    }
    
    public Set<String> getIgnoredColumns() {
        return ignoredColumns;
    }
    
    public void setIgnoredColumns(Set<String> ignoredColumns) {
        this.ignoredColumns = ignoredColumns;
    }
    
    public String getWhereClause() {
        return whereClause;
    }
    
    public void setWhereClause(String whereClause) {
        this.whereClause = whereClause;
    }
    
    public String getCustomMigrationSql() {
        return customMigrationSql;
    }
    
    public void setCustomMigrationSql(String customMigrationSql) {
        this.customMigrationSql = customMigrationSql;
    }
    
    public List<String> getPrimaryKeyColumns() {
        return primaryKeyColumns;
    }
    
    public void setPrimaryKeyColumns(List<String> primaryKeyColumns) {
        this.primaryKeyColumns = primaryKeyColumns;
    }
    
    public boolean isTruncateTargetTable() {
        return truncateTargetTable;
    }
    
    public void setTruncateTargetTable(boolean truncateTargetTable) {
        this.truncateTargetTable = truncateTargetTable;
    }
    
    public boolean isUseBatchInsert() {
        return useBatchInsert;
    }
    
    public void setUseBatchInsert(boolean useBatchInsert) {
        this.useBatchInsert = useBatchInsert;
    }
    
    public String getCustomProcessorClassName() {
        return customProcessorClassName;
    }
    
    public void setCustomProcessorClassName(String customProcessorClassName) {
        this.customProcessorClassName = customProcessorClassName;
    }
    
    public Integer getBatchSize() {
        return batchSize;
    }
    
    public void setBatchSize(Integer batchSize) {
        this.batchSize = batchSize;
    }
    
    public Boolean getValidateData() {
        return validateData;
    }
    
    public void setValidateData(Boolean validateData) {
        this.validateData = validateData;
    }
    
    public String getPreInsertSql() {
        return preInsertSql;
    }
    
    public void setPreInsertSql(String preInsertSql) {
        this.preInsertSql = preInsertSql;
    }
    
    public String getPostInsertSql() {
        return postInsertSql;
    }
    
    public void setPostInsertSql(String postInsertSql) {
        this.postInsertSql = postInsertSql;
    }
}
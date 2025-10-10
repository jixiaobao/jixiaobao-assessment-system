package com.ruoyi.saas.migration;

import java.util.ArrayList;
import java.util.List;

/**
 * 表验证结果类
 * 记录单个表的验证详细结果
 * 
 * @author ruoyi
 */
public class TableValidationResult {
    
    /**
     * 表名
     */
    private String tableName;
    
    /**
     * 验证状态
     */
    private ValidationStatus status;
    
    /**
     * 源表记录数
     */
    private long sourceRecordCount;
    
    /**
     * 目标表记录数
     */
    private long targetRecordCount;
    
    /**
     * 源表校验和
     */
    private String sourceChecksum;
    
    /**
     * 目标表校验和
     */
    private String targetChecksum;
    
    /**
     * 记录数一致性检查结果
     */
    private boolean recordCountConsistent;
    
    /**
     * 数据校验和一致性检查结果
     */
    private boolean checksumConsistent;
    
    /**
     * 主键唯一性检查结果
     */
    private boolean primaryKeyUnique;
    
    /**
     * 外键约束检查结果
     */
    private boolean foreignKeyValid;
    
    /**
     * 索引完整性检查结果
     */
    private boolean indexIntact;
    
    /**
     * 缺失字段列表
     */
    private List<String> missingColumns = new ArrayList<>();
    
    /**
     * 数据差异详情
     */
    private List<DataDifference> dataDifferences = new ArrayList<>();
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 警告信息
     */
    private String warningMessage;
    
    // Getters and Setters
    public String getTableName() {
        return tableName;
    }
    
    public void setTableName(String tableName) {
        this.tableName = tableName;
    }
    
    public ValidationStatus getStatus() {
        return status;
    }
    
    public void setStatus(ValidationStatus status) {
        this.status = status;
    }
    
    public long getSourceRecordCount() {
        return sourceRecordCount;
    }
    
    public void setSourceRecordCount(long sourceRecordCount) {
        this.sourceRecordCount = sourceRecordCount;
    }
    
    public long getTargetRecordCount() {
        return targetRecordCount;
    }
    
    public void setTargetRecordCount(long targetRecordCount) {
        this.targetRecordCount = targetRecordCount;
    }
    
    public String getSourceChecksum() {
        return sourceChecksum;
    }
    
    public void setSourceChecksum(String sourceChecksum) {
        this.sourceChecksum = sourceChecksum;
    }
    
    public String getTargetChecksum() {
        return targetChecksum;
    }
    
    public void setTargetChecksum(String targetChecksum) {
        this.targetChecksum = targetChecksum;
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
    
    public List<String> getMissingColumns() {
        return missingColumns;
    }
    
    public void setMissingColumns(List<String> missingColumns) {
        this.missingColumns = missingColumns;
    }
    
    public void addMissingColumn(String column) {
        this.missingColumns.add(column);
    }
    
    public List<DataDifference> getDataDifferences() {
        return dataDifferences;
    }
    
    public void setDataDifferences(List<DataDifference> dataDifferences) {
        this.dataDifferences = dataDifferences;
    }
    
    public void addDataDifference(DataDifference difference) {
        this.dataDifferences.add(difference);
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public String getWarningMessage() {
        return warningMessage;
    }
    
    public void setWarningMessage(String warningMessage) {
        this.warningMessage = warningMessage;
    }
    
    /**
     * 数据差异类
     */
    public static class DataDifference {
        private String primaryKeyValue;
        private String columnName;
        private Object sourceValue;
        private Object targetValue;
        
        public DataDifference(String primaryKeyValue, String columnName, Object sourceValue, Object targetValue) {
            this.primaryKeyValue = primaryKeyValue;
            this.columnName = columnName;
            this.sourceValue = sourceValue;
            this.targetValue = targetValue;
        }
        
        // Getters and Setters
        public String getPrimaryKeyValue() {
            return primaryKeyValue;
        }
        
        public void setPrimaryKeyValue(String primaryKeyValue) {
            this.primaryKeyValue = primaryKeyValue;
        }
        
        public String getColumnName() {
            return columnName;
        }
        
        public void setColumnName(String columnName) {
            this.columnName = columnName;
        }
        
        public Object getSourceValue() {
            return sourceValue;
        }
        
        public void setSourceValue(Object sourceValue) {
            this.sourceValue = sourceValue;
        }
        
        public Object getTargetValue() {
            return targetValue;
        }
        
        public void setTargetValue(Object targetValue) {
            this.targetValue = targetValue;
        }
    }
}
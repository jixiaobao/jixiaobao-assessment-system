package com.ruoyi.saas.deployment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据库结构检查
 * 验证必要的表、字段和索引是否存在
 * 
 * @author ruoyi
 */
@Component
public class DatabaseSchemaCheck implements ValidationCheck {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Override
    public String getName() {
        return "数据库结构检查";
    }
    
    @Override
    public CheckResult execute() {
        List<String> errors = new ArrayList<>();
        
        try {
            // 检查必要的表是否存在
            checkTablesExist(errors);
            
            // 检查必要的字段是否存在
            checkColumnsExist(errors);
            
            // 检查必要的索引是否存在
            checkIndexesExist(errors);
            
        } catch (Exception e) {
            errors.add("数据库检查执行失败: " + e.getMessage());
        }
        
        return errors.isEmpty() ? 
            CheckResult.passed("数据库结构检查通过") : 
            CheckResult.failed("数据库结构检查失败: " + String.join(", ", errors));
    }
    
    /**
     * 检查必要的表是否存在
     */
    private void checkTablesExist(List<String> errors) {
        String[] requiredTables = {
            "saas_tenant",
            "sys_user",
            "saas_training_record"
        };
        
        for (String table : requiredTables) {
            if (!tableExists(table)) {
                errors.add("缺少必要表: " + table);
            }
        }
    }
    
    /**
     * 检查必要的字段是否存在
     */
    private void checkColumnsExist(List<String> errors) {
        // 检查表-字段映射
        String[][] requiredColumns = {
            {"sys_user", "tenant_id"},
            {"saas_training_record", "tenant_id"},
            {"saas_training_record", "create_time"},
            {"saas_training_record", "name"}
        };
        
        for (String[] columnInfo : requiredColumns) {
            String table = columnInfo[0];
            String column = columnInfo[1];
            
            if (!columnExists(table, column)) {
                errors.add(table + " 表缺少必要字段: " + column);
            }
        }
    }
    
    /**
     * 检查必要的索引是否存在
     */
    private void checkIndexesExist(List<String> errors) {
        // 检查表-索引映射
        String[][] requiredIndexes = {
            {"saas_training_record", "idx_tenant_created"},
            {"saas_tenant", "idx_tenant_id"},
            {"sys_user", "idx_user_tenant_id"}
        };
        
        for (String[] indexInfo : requiredIndexes) {
            String table = indexInfo[0];
            String indexName = indexInfo[1];
            
            if (!indexExists(indexName, table)) {
                errors.add(table + " 表缺少必要索引: " + indexName);
            }
        }
    }
    
    /**
     * 检查表是否存在
     */
    private boolean tableExists(String tableName) {
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.tables " +
                         "WHERE table_schema = DATABASE() AND table_name = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 检查字段是否存在
     */
    private boolean columnExists(String tableName, String columnName) {
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.columns " +
                         "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName, columnName);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 检查索引是否存在
     */
    private boolean indexExists(String indexName, String tableName) {
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.statistics " +
                         "WHERE table_schema = DATABASE() AND table_name = ? AND index_name = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName, indexName);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
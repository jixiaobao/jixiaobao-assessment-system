package com.ruoyi.saas.deployment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 索引完整性检查
 * 验证数据库索引的有效性和性能
 * 
 * @author ruoyi
 */
@Component
public class IndexIntegrityCheck implements ValidationCheck {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Override
    public String getName() {
        return "索引完整性检查";
    }
    
    @Override
    public CheckResult execute() {
        List<String> errors = new ArrayList<>();
        
        try {
            // 检查索引是否有效
            checkIndexesValidity(errors);
            
            // 检查是否缺少必要的索引
            checkMissingImportantIndexes(errors);
            
            // 检查重复索引
            checkDuplicateIndexes(errors);
            
        } catch (Exception e) {
            errors.add("索引完整性检查失败: " + e.getMessage());
        }
        
        return errors.isEmpty() ? 
            CheckResult.passed("索引完整性检查通过") : 
            CheckResult.failed("索引完整性检查失败: " + String.join(", ", errors));
    }
    
    /**
     * 检查索引有效性
     */
    private void checkIndexesValidity(List<String> errors) {
        try {
            // 查询所有索引信息
            String sql = "SELECT table_name, index_name, non_unique " +
                         "FROM information_schema.statistics " +
                         "WHERE table_schema = DATABASE()";
            
            List<Map<String, Object>> indexes = jdbcTemplate.queryForList(sql);
            
            // 检查是否有索引（至少应该有主键索引）
            if (indexes.isEmpty()) {
                errors.add("数据库中没有发现任何索引");
            }
            
            // 检查重要表是否有索引
            String[] importantTables = {"saas_tenant", "sys_user", "saas_training_record"};
            
            for (String table : importantTables) {
                boolean hasIndex = indexes.stream()
                    .anyMatch(idx -> table.equals(idx.get("table_name")));
                
                if (!hasIndex) {
                    errors.add("重要表 " + table + " 没有任何索引");
                }
            }
            
        } catch (Exception e) {
            errors.add("索引有效性检查失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查缺少重要索引
     */
    private void checkMissingImportantIndexes(List<String> errors) {
        try {
            // 检查培训记录表的关键索引
            String sql = "SELECT COUNT(*) FROM information_schema.statistics " +
                         "WHERE table_schema = DATABASE() AND table_name = 'saas_training_record' " +
                         "AND (index_name = 'idx_tenant_created' OR index_name = 'PRIMARY')";
            
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            
            if (count == null || count < 2) {
                errors.add("saas_training_record 表缺少关键索引 idx_tenant_created 或主键索引");
            }
            
            // 检查租户表的租户ID索引
            sql = "SELECT COUNT(*) FROM information_schema.statistics " +
                  "WHERE table_schema = DATABASE() AND table_name = 'saas_tenant' " +
                  "AND (index_name = 'idx_tenant_id' OR index_name = 'PRIMARY')";
            
            count = jdbcTemplate.queryForObject(sql, Integer.class);
            
            if (count == null || count < 2) {
                errors.add("saas_tenant 表缺少租户ID索引 idx_tenant_id 或主键索引");
            }
            
        } catch (Exception e) {
            errors.add("重要索引检查失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查重复索引
     */
    private void checkDuplicateIndexes(List<String> errors) {
        try {
            // 查询可能的重复索引（简化实现）
            String sql = "SELECT table_name, GROUP_CONCAT(DISTINCT index_name) as indexes " +
                         "FROM information_schema.statistics " +
                         "WHERE table_schema = DATABASE() AND non_unique = 1 " +
                         "GROUP BY table_name, column_name " +
                         "HAVING COUNT(DISTINCT index_name) > 1";
            
            List<Map<String, Object>> duplicateCandidates = jdbcTemplate.queryForList(sql);
            
            if (!duplicateCandidates.isEmpty()) {
                for (Map<String, Object> candidate : duplicateCandidates) {
                    String tableName = (String) candidate.get("table_name");
                    String indexes = (String) candidate.get("indexes");
                    errors.add("表 " + tableName + " 可能存在重复索引: " + indexes);
                }
            }
            
        } catch (Exception e) {
            // 重复索引检查失败不影响整体验证
            System.err.println("重复索引检查失败（非致命）: " + e.getMessage());
        }
    }
}
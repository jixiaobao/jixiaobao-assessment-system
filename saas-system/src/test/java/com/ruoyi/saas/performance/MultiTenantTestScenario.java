package com.ruoyi.saas.performance;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import com.ruoyi.saas.context.TenantContextHolder;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.Logger;

/**
 * 多租户测试场景
 * 提供各种测试场景的实现，包括准备测试数据和执行测试操作
 */
@Component
public class MultiTenantTestScenario {

    private static final Logger logger = Logger.getLogger(MultiTenantTestScenario.class.getName());
    private static final Random random = new Random();
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    /**
     * 准备测试数据
     * @param tenantId 租户ID
     * @param recordCount 要创建的记录数
     */
    public void prepareTestData(String tenantId, int recordCount) {
        logger.info("为租户 " + tenantId + " 准备 " + recordCount + " 条测试数据...");
        
        try {
            // 清理现有测试数据
            cleanupTestData(tenantId);
            
            // 插入新的测试数据
            for (int i = 0; i < recordCount; i++) {
                String name = "性能测试记录_" + tenantId + "_" + i;
                String description = "这是租户 " + tenantId + " 的性能测试记录 " + i;
                int value = random.nextInt(1000);
                
                String sql = "INSERT INTO saas_training_record (name, description, value, tenant_id, create_by, create_time) " +
                             "VALUES (?, ?, ?, ?, 'system', NOW())";
                
                jdbcTemplate.update(sql, name, description, value, tenantId);
                
                // 每插入100条记录记录一次进度
                if ((i + 1) % 100 == 0) {
                    logger.info("租户 " + tenantId + " 已插入 " + (i + 1) + " 条测试数据");
                }
            }
            
            logger.info("租户 " + tenantId + " 测试数据准备完成，共 " + recordCount + " 条记录");
            
        } catch (Exception e) {
            logger.warning("准备测试数据时出错: " + e.getMessage());
            // 继续执行，不中断测试
        }
    }
    
    /**
     * 清理测试数据
     * @param tenantId 租户ID
     */
    public void cleanupTestData(String tenantId) {
        try {
            String sql = "DELETE FROM saas_training_record WHERE tenant_id = ? AND name LIKE ?";
            int deletedRows = jdbcTemplate.update(sql, tenantId, "性能测试记录_" + tenantId + "_%");
            
            if (deletedRows > 0) {
                logger.info("清理了租户 " + tenantId + " 的 " + deletedRows + " 条旧测试数据");
            }
        } catch (Exception e) {
            logger.warning("清理测试数据时出错: " + e.getMessage());
        }
    }
    
    /**
     * 执行查询操作测试
     * @return 查询返回的记录数
     */
    public Map<String, Object> executeQueryAndMeasureTime() {
        long startTime = System.currentTimeMillis();
        String tenantId = "test_tenant_1";
        boolean success = false;
        String errorMessage = null;
        
        try {
            // 尝试从上下文中获取租户ID
            try {
                tenantId = (String) TenantContextHolder.class.getMethod("getTenantId").invoke(null);
            } catch (Exception e) {
                // 如果反射调用失败，使用默认值
            }
            
            String sql = "SELECT id, name, description, value, tenant_id, create_time " +
                         "FROM saas_training_record " +
                         "WHERE tenant_id = ? " +
                         "ORDER BY create_time DESC " +
                         "LIMIT 100";
            
            // 执行查询但不保存结果，仅用于测量性能
            jdbcTemplate.queryForList(sql, tenantId);
            success = true;
            
        } catch (Exception e) {
            logger.warning("执行查询操作时出错: " + e.getMessage());
            errorMessage = e.getMessage();
        }
        
        long responseTime = System.currentTimeMillis() - startTime;
        Map<String, Object> result = new HashMap<>();
        result.put("tenantId", tenantId);
        result.put("responseTime", responseTime);
        result.put("success", success);
        result.put("errorMessage", errorMessage);
        return result;
    }
    
    /**
     * 执行查询操作测试
     * @return 查询返回的记录数
     */
    public int executeQueryOperation() {
        try {
            // 执行基本的列表查询，模拟典型业务场景
            String sql = "SELECT id, name, description, value, tenant_id, create_time " +
                         "FROM saas_training_record " +
                         "WHERE tenant_id = ? " +
                         "ORDER BY create_time DESC " +
                         "LIMIT 100";
            
            String currentTenantId = org.apache.ibatis.logging.LogFactory.getLog(TenantContextHolder.class.getName()).toString();
            // 尝试从上下文中获取租户ID的另一种方式
            try {
                currentTenantId = (String) TenantContextHolder.class.getMethod("getTenantId").invoke(null);
            } catch (Exception e) {
                // 如果反射调用失败，使用默认值
                currentTenantId = "test_tenant_1";
            }
            
            List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, currentTenantId);
            return results.size();
            
        } catch (Exception e) {
            logger.warning("执行查询操作时出错: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * 执行复杂查询操作测试
     * @return 查询返回的记录数
     */
    public int executeComplexQueryOperation() {
        try {
            // 执行带条件和排序的复杂查询
            String sql = "SELECT id, name, description, value, tenant_id, create_time " +
                         "FROM saas_training_record " +
                         "WHERE tenant_id = ? AND value > ? " +
                         "ORDER BY value DESC, create_time ASC " +
                         "LIMIT 50";
            
            String currentTenantId = "test_tenant_1";
            try {
                currentTenantId = (String) TenantContextHolder.class.getMethod("getTenantId").invoke(null);
            } catch (Exception e) {
                // 如果反射调用失败，保持默认值
            }
            
            int randomValue = random.nextInt(500); // 随机值用于条件过滤
            List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, currentTenantId, randomValue);
            
            return results.size();
            
        } catch (Exception e) {
            logger.warning("执行复杂查询操作时出错: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * 执行更新操作测试
     * @return 更新的记录数
     */
    public int executeUpdateOperation() {
        try {
            // 执行更新操作
            String sql = "UPDATE saas_training_record " +
                         "SET description = ?, value = ? " +
                         "WHERE tenant_id = ? AND name LIKE ? " +
                         "ORDER BY create_time DESC " +
                         "LIMIT 10";
            
            String currentTenantId = "test_tenant_1";
            try {
                currentTenantId = (String) TenantContextHolder.class.getMethod("getTenantId").invoke(null);
            } catch (Exception e) {
                // 如果反射调用失败，保持默认值
            }
            
            String newDescription = "更新后的测试描述 " + System.currentTimeMillis();
            int newValue = random.nextInt(1000);
            
            int updatedRows = jdbcTemplate.update(sql, newDescription, newValue, 
                                    currentTenantId, "性能测试记录_" + currentTenantId + "_%");
            
            return updatedRows;
            
        } catch (Exception e) {
            logger.warning("执行更新操作时出错: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * 执行批量操作测试
     * @param batchSize 批量大小
     * @return 操作的记录数
     */
    public int executeBatchOperation(final int batchSize) {
        try {
            // 模拟批量插入操作
            String sql = "INSERT INTO saas_training_record (name, description, value, tenant_id, create_by, create_time) " +
                         "VALUES (?, ?, ?, ?, 'system', NOW())";
            
            String tenantIdStr = "test_tenant_1";
            try {
                tenantIdStr = (String) TenantContextHolder.class.getMethod("getTenantId").invoke(null);
            } catch (Exception e) {
                // 如果反射调用失败，保持默认值
            }
            
            final String currentTenantId = tenantIdStr;
            
            // 使用批量更新
            jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement ps, int i) throws SQLException {
                    String name = "批量测试记录_" + currentTenantId + "_" + System.currentTimeMillis() + "_" + i;
                    String description = "这是批量插入的测试记录 " + i;
                    int value = random.nextInt(1000);
                    
                    ps.setString(1, name);
                    ps.setString(2, description);
                    ps.setInt(3, value);
                    ps.setString(4, currentTenantId);
                    ps.setString(5, "system");
                    ps.setTimestamp(6, new java.sql.Timestamp(System.currentTimeMillis()));
                }
                
                @Override
                public int getBatchSize() {
                    return batchSize;
                }
            });
            
            return batchSize;
            
        } catch (Exception e) {
            logger.warning("执行批量操作时出错: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * 执行高负载查询测试
     * 模拟复杂的聚合查询操作
     * @return 查询结果数
     */
    public int executeHighLoadQuery() {
        try {
            // 执行聚合查询
            String sql = "SELECT COUNT(*) as count, AVG(value) as avg_value, MAX(value) as max_value, MIN(value) as min_value " +
                         "FROM saas_training_record " +
                         "WHERE tenant_id = ?";
            
            String currentTenantId = "test_tenant_1";
            try {
                currentTenantId = (String) TenantContextHolder.class.getMethod("getTenantId").invoke(null);
            } catch (Exception e) {
                // 如果反射调用失败，保持默认值
            }
            
            Map<String, Object> result = jdbcTemplate.queryForMap(sql, currentTenantId);
            
            // 获取记录数
            Long count = (Long) result.get("count");
            return count.intValue();
            
        } catch (Exception e) {
            logger.warning("执行高负载查询时出错: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * 获取租户数据统计信息
     * @param tenantId 租户ID
     * @return 统计信息映射
     */
    public Map<String, Object> getTenantDataStatistics(String tenantId) {
        try {
            String sql = "SELECT COUNT(*) as total_records, " +
                         "       COUNT(CASE WHEN value > 500 THEN 1 END) as high_value_records, " +
                         "       MAX(create_time) as latest_record_time " +
                         "FROM saas_training_record " +
                         "WHERE tenant_id = ?";
            
            return jdbcTemplate.queryForMap(sql, tenantId);
            
        } catch (Exception e) {
            logger.warning("获取租户数据统计时出错: " + e.getMessage());
            Map<String, Object> emptyMap = new HashMap<>();
            return emptyMap;
        }
    }
    
    // 使用Spring框架的BatchPreparedStatementSetter接口
}
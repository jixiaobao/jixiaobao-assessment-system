package com.ruoyi.saas.deployment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 租户数据一致性检查
 * 验证租户数据的完整性和一致性
 * 
 * @author ruoyi
 */
@Component
public class TenantDataConsistencyCheck implements ValidationCheck {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Override
    public String getName() {
        return "租户数据一致性检查";
    }
    
    @Override
    public CheckResult execute() {
        List<String> errors = new ArrayList<>();
        
        try {
            // 检查用户-租户关系一致性
            checkUserTenantConsistency(errors);
            
            // 检查培训记录-租户关系一致性
            checkTrainingRecordConsistency(errors);
            
            // 检查租户数据完整性
            checkTenantDataIntegrity(errors);
            
        } catch (Exception e) {
            errors.add("租户数据一致性检查失败: " + e.getMessage());
        }
        
        return errors.isEmpty() ? 
            CheckResult.passed("租户数据一致性检查通过") : 
            CheckResult.failed("租户数据一致性检查失败: " + String.join(", ", errors));
    }
    
    /**
     * 检查用户-租户关系一致性
     */
    private void checkUserTenantConsistency(List<String> errors) {
        try {
            // 检查没有租户ID的用户
            String sql = "SELECT COUNT(*) FROM sys_user WHERE tenant_id IS NULL OR tenant_id = ''";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            
            if (count != null && count > 0) {
                errors.add("存在" + count + "个用户缺少租户ID");
            }
            
            // 检查引用不存在租户的用户
            sql = "SELECT COUNT(*) FROM sys_user u " +
                 "LEFT JOIN saas_tenant t ON u.tenant_id = t.tenant_id " +
                 "WHERE t.tenant_id IS NULL AND u.tenant_id != ''";
            count = jdbcTemplate.queryForObject(sql, Integer.class);
            
            if (count != null && count > 0) {
                errors.add("存在" + count + "个用户引用了不存在的租户");
            }
            
        } catch (Exception e) {
            errors.add("用户-租户关系检查失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查培训记录-租户关系一致性
     */
    private void checkTrainingRecordConsistency(List<String> errors) {
        try {
            // 检查没有租户ID的培训记录
            String sql = "SELECT COUNT(*) FROM saas_training_record WHERE tenant_id IS NULL OR tenant_id = ''";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            
            if (count != null && count > 0) {
                errors.add("存在" + count + "条培训记录缺少租户ID");
            }
            
            // 检查引用不存在租户的培训记录
            sql = "SELECT COUNT(*) FROM saas_training_record r " +
                 "LEFT JOIN saas_tenant t ON r.tenant_id = t.tenant_id " +
                 "WHERE t.tenant_id IS NULL AND r.tenant_id != ''";
            count = jdbcTemplate.queryForObject(sql, Integer.class);
            
            if (count != null && count > 0) {
                errors.add("存在" + count + "条培训记录引用了不存在的租户");
            }
            
        } catch (Exception e) {
            errors.add("培训记录-租户关系检查失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查租户数据完整性
     */
    private void checkTenantDataIntegrity(List<String> errors) {
        try {
            // 检查缺少必要字段的租户
            String sql = "SELECT COUNT(*) FROM saas_tenant " +
                         "WHERE tenant_id IS NULL OR tenant_id = '' OR status IS NULL";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            
            if (count != null && count > 0) {
                errors.add("存在" + count + "个租户缺少必要字段");
            }
            
            // 检查租户ID重复
            sql = "SELECT COUNT(*) FROM (" +
                 "    SELECT tenant_id, COUNT(*) as cnt FROM saas_tenant " +
                 "    GROUP BY tenant_id HAVING COUNT(*) > 1" +
                 ") t";
            count = jdbcTemplate.queryForObject(sql, Integer.class);
            
            if (count != null && count > 0) {
                errors.add("存在" + count + "个重复的租户ID");
            }
            
        } catch (Exception e) {
            errors.add("租户数据完整性检查失败: " + e.getMessage());
        }
    }
}
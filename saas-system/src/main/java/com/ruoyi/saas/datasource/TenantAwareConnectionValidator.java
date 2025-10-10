package com.ruoyi.saas.datasource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 租户感知的连接验证器
 * 用于验证连接是否属于正确的租户
 * 
 * @author ruoyi
 */
public class TenantAwareConnectionValidator implements ConnectionValidator {
    
    private static final Logger log = LoggerFactory.getLogger(TenantAwareConnectionValidator.class);
    
    @Override
    public boolean isValid(Connection connection, String tenantId) {
        try {
            // 如果连接已关闭，直接返回无效
            if (connection.isClosed()) {
                return false;
            }
            
            // 主数据源不需要租户验证
            if (tenantId == null || "master".equals(tenantId)) {
                return true;
            }
            
            // 验证连接是否属于正确的租户
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT DATABASE()")) {
                if (rs.next()) {
                    String currentDatabase = rs.getString(1);
                    // 检查数据库名称是否包含租户ID标识
                    boolean isValidTenant = currentDatabase.endsWith("_" + tenantId) || 
                                          currentDatabase.equals("ry-vue") && tenantId.equals("master");
                    
                    if (!isValidTenant) {
                        log.warn("连接租户验证失败：当前数据库[{}]，预期租户[{}]", currentDatabase, tenantId);
                    }
                    return isValidTenant;
                }
            }
            
            // 无法验证时返回false
            return false;
            
        } catch (SQLException e) {
            log.error("租户连接验证异常：{}", e.getMessage(), e);
            return false;
        }
    }
}
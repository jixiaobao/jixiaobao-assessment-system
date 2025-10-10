package com.ruoyi.saas.datasource;

import java.sql.Connection;

/**
 * 连接验证器接口
 * 用于验证数据库连接是否有效且属于正确的租户
 * 
 * @author ruoyi
 */
public interface ConnectionValidator {
    
    /**
     * 验证连接是否有效且属于指定租户
     * @param connection 数据库连接
     * @param tenantId 租户ID
     * @return true表示连接有效且属于指定租户，false表示无效
     */
    boolean isValid(Connection connection, String tenantId);
}
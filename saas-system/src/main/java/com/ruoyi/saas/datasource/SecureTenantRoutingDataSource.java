package com.ruoyi.saas.datasource;

import com.ruoyi.saas.context.TenantContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * 安全的租户路由数据源
 * 实现租户数据源的隔离和连接验证
 * 
 * @author ruoyi
 */
public class SecureTenantRoutingDataSource extends AbstractRoutingDataSource {
    
    private static final Logger log = LoggerFactory.getLogger(SecureTenantRoutingDataSource.class);
    
    // 连接验证器列表
    private List<ConnectionValidator> connectionValidators = Collections.emptyList();
    
    /**
     * 设置连接验证器
     * @param connectionValidators 验证器列表
     */
    public void setConnectionValidators(List<ConnectionValidator> connectionValidators) {
        this.connectionValidators = connectionValidators != null ? connectionValidators : Collections.emptyList();
    }
    
    @Override
    protected Object determineCurrentLookupKey() {
        // 从ThreadLocal获取当前租户ID
        return TenantContextHolder.getTenantId();
    }
    
    @Override
    @NonNull
    public Connection getConnection() throws SQLException {
        Connection connection = super.getConnection();
        // 父类方法已保证返回非null连接，直接验证
        return validateConnection(connection);
    }
    
    @Override
    @NonNull
    public Connection getConnection(String username, String password) throws SQLException {
        Connection connection = super.getConnection(username, password);
        // 父类方法已保证返回非null连接，直接验证
        return validateConnection(connection);
    }
    
    /**
     * 验证连接是否有效且属于正确的租户
     * @param connection 数据库连接
     * @return 验证通过的连接，永远不会返回null
     * @throws SQLException 连接无效时抛出异常
     */
    @NonNull
    protected Connection validateConnection(Connection connection) throws SQLException {
        if (connection == null) {
            throw new SQLException("获取的数据库连接为null");
        }
        
        String tenantId = TenantContextHolder.getTenantId();
        
        // 如果没有设置租户ID，使用默认
        if (tenantId == null) {
            tenantId = "master";
        }
        
        // 执行所有验证器的验证
        for (ConnectionValidator validator : connectionValidators) {
            if (!validator.isValid(connection, tenantId)) {
                String errorMsg = String.format("连接验证失败：租户ID=%s", tenantId);
                log.error(errorMsg);
                try {
                    connection.close();
                } catch (SQLException e) {
                    log.warn("关闭无效连接时发生异常", e);
                }
                throw new SQLException(errorMsg);
            }
        }
        
        return connection;
    }
    
    /**
     * 获取指定租户的数据源
     * @param tenantId 租户ID
     * @return 对应的数据源
     */
    public DataSource getTenantDataSource(String tenantId) {
        return determineTargetDataSource(tenantId);
    }
    
    /**
     * 根据租户ID确定目标数据源
     * @param tenantId 租户ID
     * @return 目标数据源
     */
    protected DataSource determineTargetDataSource(String tenantId) {
        Object lookupKey = tenantId;
        DataSource dataSource = this.getResolvedDataSources().get(lookupKey);
        if (dataSource == null) {
            dataSource = this.getResolvedDefaultDataSource();
        }
        return dataSource;
    }
}
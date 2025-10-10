package com.ruoyi.saas.migration;

import java.util.Map;

/**
 * 数据源配置类
 * 定义数据库连接的配置信息
 * 
 * @author ruoyi
 */
public class DataSourceConfig {
    
    /**
     * 数据库URL
     */
    private String url;
    
    /**
     * 数据库用户名
     */
    private String username;
    
    /**
     * 数据库密码
     */
    private String password;
    
    /**
     * 数据库驱动类名
     */
    private String driverClassName;
    
    /**
     * 连接池配置
     */
    private ConnectionPoolConfig connectionPoolConfig;
    
    /**
     * 附加属性
     */
    private Map<String, Object> additionalProperties;
    
    /**
     * 是否使用当前应用的数据源
     */
    private boolean useApplicationDataSource;
    
    // Getters and Setters
    public String getUrl() {
        return url;
    }
    
    public void setUrl(String url) {
        this.url = url;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getDriverClassName() {
        return driverClassName;
    }
    
    public void setDriverClassName(String driverClassName) {
        this.driverClassName = driverClassName;
    }
    
    public ConnectionPoolConfig getConnectionPoolConfig() {
        return connectionPoolConfig;
    }
    
    public void setConnectionPoolConfig(ConnectionPoolConfig connectionPoolConfig) {
        this.connectionPoolConfig = connectionPoolConfig;
    }
    
    public Map<String, Object> getAdditionalProperties() {
        return additionalProperties;
    }
    
    public void setAdditionalProperties(Map<String, Object> additionalProperties) {
        this.additionalProperties = additionalProperties;
    }
    
    public boolean isUseApplicationDataSource() {
        return useApplicationDataSource;
    }
    
    public void setUseApplicationDataSource(boolean useApplicationDataSource) {
        this.useApplicationDataSource = useApplicationDataSource;
    }
}
package com.ruoyi.saas.migration;

/**
 * 连接池配置类
 * 定义数据库连接池的各项参数
 * 
 * @author ruoyi
 */
public class ConnectionPoolConfig {
    
    /**
     * 初始连接数
     */
    private int initialSize = 5;
    
    /**
     * 最小空闲连接数
     */
    private int minIdle = 5;
    
    /**
     * 最大活跃连接数
     */
    private int maxActive = 100;
    
    /**
     * 获取连接的最大等待时间（毫秒）
     */
    private long maxWait = 60000;
    
    /**
     * 连接验证查询
     */
    private String validationQuery = "SELECT 1";
    
    /**
     * 连接验证超时时间（毫秒）
     */
    private int validationQueryTimeout = 5000;
    
    /**
     * 是否在获取连接时验证
     */
    private boolean testOnBorrow = false;
    
    /**
     * 是否在空闲时验证
     */
    private boolean testWhileIdle = true;
    
    /**
     * 是否在归还连接时验证
     */
    private boolean testOnReturn = false;
    
    /**
     * 空闲连接检查间隔时间（毫秒）
     */
    private long timeBetweenEvictionRunsMillis = 60000;
    
    /**
     * 连接最大空闲时间（毫秒）
     */
    private long minEvictableIdleTimeMillis = 300000;
    
    // Getters and Setters
    public int getInitialSize() {
        return initialSize;
    }
    
    public void setInitialSize(int initialSize) {
        this.initialSize = initialSize;
    }
    
    public int getMinIdle() {
        return minIdle;
    }
    
    public void setMinIdle(int minIdle) {
        this.minIdle = minIdle;
    }
    
    public int getMaxActive() {
        return maxActive;
    }
    
    public void setMaxActive(int maxActive) {
        this.maxActive = maxActive;
    }
    
    public long getMaxWait() {
        return maxWait;
    }
    
    public void setMaxWait(long maxWait) {
        this.maxWait = maxWait;
    }
    
    public String getValidationQuery() {
        return validationQuery;
    }
    
    public void setValidationQuery(String validationQuery) {
        this.validationQuery = validationQuery;
    }
    
    public int getValidationQueryTimeout() {
        return validationQueryTimeout;
    }
    
    public void setValidationQueryTimeout(int validationQueryTimeout) {
        this.validationQueryTimeout = validationQueryTimeout;
    }
    
    public boolean isTestOnBorrow() {
        return testOnBorrow;
    }
    
    public void setTestOnBorrow(boolean testOnBorrow) {
        this.testOnBorrow = testOnBorrow;
    }
    
    public boolean isTestWhileIdle() {
        return testWhileIdle;
    }
    
    public void setTestWhileIdle(boolean testWhileIdle) {
        this.testWhileIdle = testWhileIdle;
    }
    
    public boolean isTestOnReturn() {
        return testOnReturn;
    }
    
    public void setTestOnReturn(boolean testOnReturn) {
        this.testOnReturn = testOnReturn;
    }
    
    public long getTimeBetweenEvictionRunsMillis() {
        return timeBetweenEvictionRunsMillis;
    }
    
    public void setTimeBetweenEvictionRunsMillis(long timeBetweenEvictionRunsMillis) {
        this.timeBetweenEvictionRunsMillis = timeBetweenEvictionRunsMillis;
    }
    
    public long getMinEvictableIdleTimeMillis() {
        return minEvictableIdleTimeMillis;
    }
    
    public void setMinEvictableIdleTimeMillis(long minEvictableIdleTimeMillis) {
        this.minEvictableIdleTimeMillis = minEvictableIdleTimeMillis;
    }
}
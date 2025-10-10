package com.ruoyi.saas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 租户连接池配置属性
 * 用于加载和管理租户级别的连接池参数
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "saas.tenant-pooling")
public class TenantConnectionPoolProperties {

    /**
     * 默认租户连接池配置
     */
    private PoolConfig defaultConfig = new PoolConfig();

    /**
     * 大型租户配置
     */
    private PoolConfig large = new PoolConfig();

    /**
     * 小型租户配置
     */
    private PoolConfig small = new PoolConfig();

    /**
     * 资源隔离配置
     */
    private ResourceIsolation resourceIsolation = new ResourceIsolation();

    /**
     * 连接池回收策略配置
     */
    private RecoveryConfig recovery = new RecoveryConfig();

    /**
     * 租户类型配置映射
     */
    private Map<String, PoolConfig> tenantTypeConfigs = new HashMap<>();

    public TenantConnectionPoolProperties() {
        // 初始化租户类型配置映射
        tenantTypeConfigs.put("default", defaultConfig);
        tenantTypeConfigs.put("large", large);
        tenantTypeConfigs.put("small", small);
    }

    /**
     * 根据租户类型获取对应的连接池配置
     *
     * @param tenantType 租户类型
     * @return 连接池配置
     */
    public PoolConfig getPoolConfigByType(String tenantType) {
        return tenantTypeConfigs.getOrDefault(tenantType, defaultConfig);
    }

    public PoolConfig getDefault() {
        return defaultConfig;
    }

    public void setDefault(PoolConfig defaultConfig) {
        this.defaultConfig = defaultConfig;
        this.tenantTypeConfigs.put("default", defaultConfig);
    }

    public PoolConfig getLarge() {
        return large;
    }

    public void setLarge(PoolConfig large) {
        this.large = large;
        this.tenantTypeConfigs.put("large", large);
    }

    public PoolConfig getSmall() {
        return small;
    }

    public void setSmall(PoolConfig small) {
        this.small = small;
        this.tenantTypeConfigs.put("small", small);
    }

    public ResourceIsolation getResourceIsolation() {
        return resourceIsolation;
    }

    public void setResourceIsolation(ResourceIsolation resourceIsolation) {
        this.resourceIsolation = resourceIsolation;
    }

    public RecoveryConfig getRecovery() {
        return recovery;
    }

    public void setRecovery(RecoveryConfig recovery) {
        this.recovery = recovery;
    }

    /**
     * 连接池配置内部类
     */
    public static class PoolConfig {
        private int initialSize = 3;
        private int minIdle = 5;
        private int maxActive = 15;
        private long maxWait = 30000;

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
    }

    /**
     * 资源隔离配置内部类
     */
    public static class ResourceIsolation {
        private int maxConnectionPercent = 15;
        private boolean enabled = true;

        public int getMaxConnectionPercent() {
            return maxConnectionPercent;
        }

        public void setMaxConnectionPercent(int maxConnectionPercent) {
            this.maxConnectionPercent = maxConnectionPercent;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    /**
     * 连接池回收策略配置内部类
     */
    public static class RecoveryConfig {
        private int inactiveDetectionMinutes = 30;
        private boolean autoShrink = true;
        private int minReservedConnections = 2;
        private int validationInterval = 180;
        private boolean enabled = true; // 是否启用回收策略

        public int getInactiveDetectionMinutes() {
            return inactiveDetectionMinutes;
        }

        public void setInactiveDetectionMinutes(int inactiveDetectionMinutes) {
            this.inactiveDetectionMinutes = inactiveDetectionMinutes;
        }

        public boolean isAutoShrink() {
            return autoShrink;
        }

        public void setAutoShrink(boolean autoShrink) {
            this.autoShrink = autoShrink;
        }

        public int getMinReservedConnections() {
            return minReservedConnections;
        }

        public void setMinReservedConnections(int minReservedConnections) {
            this.minReservedConnections = minReservedConnections;
        }

        public int getValidationInterval() {
            return validationInterval;
        }

        public void setValidationInterval(int validationInterval) {
            this.validationInterval = validationInterval;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
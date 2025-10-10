package com.ruoyi.saas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import com.ruoyi.saas.model.DataIsolationModel;

/**
 * SaaS多租户配置属性类
 * 用于绑定application-saas.yml中的saas相关配置
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "saas")
public class SaasProperties {

    /**
     * 是否启用SaaS多租户功能
     */
    private boolean enabled = true;

    /**
     * 渐进式启用阶段：1-基础功能，2-高级功能，3-完整功能
     */
    private int phase = 1;

    /**
     * 多租户配置
     */
    private MultiTenant multiTenant = new MultiTenant();

    /**
     * 租户配置
     */
    private Tenant tenant = new Tenant();

    /**
     * 性能配置
     */
    private Performance performance = new Performance();

    /**
     * 容错与回退配置
     */
    private Fallback fallback = new Fallback();

    /**
     * 隔离配置
     */
    private Isolation isolation = new Isolation();

    /**
     * 监控配置
     */
    private Monitoring monitoring = new Monitoring();

    // getters and setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getPhase() {
        return phase;
    }

    public void setPhase(int phase) {
        this.phase = phase;
    }

    public MultiTenant getMultiTenant() {
        return multiTenant;
    }

    public void setMultiTenant(MultiTenant multiTenant) {
        this.multiTenant = multiTenant;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }

    public Performance getPerformance() {
        return performance;
    }

    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    public Fallback getFallback() {
        return fallback;
    }

    public void setFallback(Fallback fallback) {
        this.fallback = fallback;
    }

    public Isolation getIsolation() {
        return isolation;
    }

    public void setIsolation(Isolation isolation) {
        this.isolation = isolation;
    }

    public Monitoring getMonitoring() {
        return monitoring;
    }

    /**
     * 获取默认租户ID
     * 
     * @return 默认租户ID
     */
    public Long getDefaultTenantId() {
        return Long.valueOf("0"); // 默认租户ID为0
    }
    
    /**
     * 获取租户隔离级别
     * 
     * @return 隔离级别
     */
    public String getIsolationLevel() {
        return "schema"; // 默认使用schema级别隔离
    }

    public void setMonitoring(Monitoring monitoring) {
        this.monitoring = monitoring;
    }

    // 内部类定义
    public static class MultiTenant {
        private boolean enabled = true;
        private DataIsolationModel isolationLevel = DataIsolationModel.DATABASE_PER_TENANT;
        private boolean autoRegister = true;
        private String defaultProduct = "performance";
        private String tenantIdGeneratorType = "SIMPLE";

        // getters and setters
        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public DataIsolationModel getIsolationLevel() {
            return isolationLevel;
        }

        public void setIsolationLevel(DataIsolationModel isolationLevel) {
            this.isolationLevel = isolationLevel;
        }
        
        // 为了兼容配置文件中的字符串配置
        public void setIsolationLevel(String isolationLevel) {
            if ("DATABASE".equalsIgnoreCase(isolationLevel)) {
                this.isolationLevel = DataIsolationModel.DATABASE_PER_TENANT;
            } else if ("SCHEMA".equalsIgnoreCase(isolationLevel)) {
                this.isolationLevel = DataIsolationModel.SCHEMA_PER_TENANT;
            } else {
                this.isolationLevel = DataIsolationModel.SHARED_SCHEMA;
            }
        }

        public boolean isAutoRegister() {
            return autoRegister;
        }

        public void setAutoRegister(boolean autoRegister) {
            this.autoRegister = autoRegister;
        }

        public String getDefaultProduct() {
            return defaultProduct;
        }

        public void setDefaultProduct(String defaultProduct) {
            this.defaultProduct = defaultProduct;
        }

        public String getTenantIdGeneratorType() {
            return tenantIdGeneratorType;
        }

        public void setTenantIdGeneratorType(String tenantIdGeneratorType) {
            this.tenantIdGeneratorType = tenantIdGeneratorType;
        }
    }

    public static class Tenant {
        private String tablePrefix = "saas_";
        private String systemTenantId = "system";
        private int defaultExpireDays = 30;
        private String isolationTables = "training_record,performance_item,business_data";

        // getters and setters
        public String getTablePrefix() {
            return tablePrefix;
        }

        public void setTablePrefix(String tablePrefix) {
            this.tablePrefix = tablePrefix;
        }

        public String getSystemTenantId() {
            return systemTenantId;
        }

        public void setSystemTenantId(String systemTenantId) {
            this.systemTenantId = systemTenantId;
        }

        public int getDefaultExpireDays() {
            return defaultExpireDays;
        }

        public void setDefaultExpireDays(int defaultExpireDays) {
            this.defaultExpireDays = defaultExpireDays;
        }

        public String getIsolationTables() {
            return isolationTables;
        }

        public void setIsolationTables(String isolationTables) {
            this.isolationTables = isolationTables;
        }
    }

    public static class Performance {
        private boolean tenantInterceptor = true;
        private boolean cacheOptimization = true;
        private int batchOperationSize = 1000;
        private int maxConcurrentBatchOperations = 10;
        private int slowOperationThreshold = 1000;
        private int queryTimeout = 3000;
        private boolean enableHints = true;
        private int defaultPageSize = 1000;
        private int maxPageSize = 5000;

        // getters and setters
        public boolean isTenantInterceptor() {
            return tenantInterceptor;
        }

        public void setTenantInterceptor(boolean tenantInterceptor) {
            this.tenantInterceptor = tenantInterceptor;
        }

        public boolean isCacheOptimization() {
            return cacheOptimization;
        }

        public void setCacheOptimization(boolean cacheOptimization) {
            this.cacheOptimization = cacheOptimization;
        }

        public int getBatchOperationSize() {
            return batchOperationSize;
        }

        public void setBatchOperationSize(int batchOperationSize) {
            this.batchOperationSize = batchOperationSize;
        }

        public int getMaxConcurrentBatchOperations() {
            return maxConcurrentBatchOperations;
        }

        public void setMaxConcurrentBatchOperations(int maxConcurrentBatchOperations) {
            this.maxConcurrentBatchOperations = maxConcurrentBatchOperations;
        }

        public int getSlowOperationThreshold() {
            return slowOperationThreshold;
        }

        public void setSlowOperationThreshold(int slowOperationThreshold) {
            this.slowOperationThreshold = slowOperationThreshold;
        }

        public int getQueryTimeout() {
            return queryTimeout;
        }

        public void setQueryTimeout(int queryTimeout) {
            this.queryTimeout = queryTimeout;
        }

        public boolean isEnableHints() {
            return enableHints;
        }

        public void setEnableHints(boolean enableHints) {
            this.enableHints = enableHints;
        }

        public int getDefaultPageSize() {
            return defaultPageSize;
        }

        public void setDefaultPageSize(int defaultPageSize) {
            this.defaultPageSize = defaultPageSize;
        }

        public int getMaxPageSize() {
            return maxPageSize;
        }

        public void setMaxPageSize(int maxPageSize) {
            this.maxPageSize = maxPageSize;
        }
    }

    public static class Fallback {
        private boolean enabled = true;
        private int errorThreshold = 5;
        private int recoveryTimeout = 30000;
        private boolean fallbackToSingleTenant = true;

        // getters and setters
        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getErrorThreshold() {
            return errorThreshold;
        }

        public void setErrorThreshold(int errorThreshold) {
            this.errorThreshold = errorThreshold;
        }

        public int getRecoveryTimeout() {
            return recoveryTimeout;
        }

        public void setRecoveryTimeout(int recoveryTimeout) {
            this.recoveryTimeout = recoveryTimeout;
        }

        public boolean isFallbackToSingleTenant() {
            return fallbackToSingleTenant;
        }

        public void setFallbackToSingleTenant(boolean fallbackToSingleTenant) {
            this.fallbackToSingleTenant = fallbackToSingleTenant;
        }
    }

    public static class Isolation {
        private boolean strictMode = true;

        // getters and setters
        public boolean isStrictMode() {
            return strictMode;
        }

        public void setStrictMode(boolean strictMode) {
            this.strictMode = strictMode;
        }
    }

    public static class Monitoring {
        private int activeConnectionThreshold = 80;
        private int waitThreadThreshold = 10;
        private int errorCountThreshold = 5;
        private int slowSqlThreshold = 5000;
        private int collectionIntervalSeconds = 60;
        private int historyRetentionHours = 24;

        // getters and setters
        public int getActiveConnectionThreshold() {
            return activeConnectionThreshold;
        }

        public void setActiveConnectionThreshold(int activeConnectionThreshold) {
            this.activeConnectionThreshold = activeConnectionThreshold;
        }

        public int getWaitThreadThreshold() {
            return waitThreadThreshold;
        }

        public void setWaitThreadThreshold(int waitThreadThreshold) {
            this.waitThreadThreshold = waitThreadThreshold;
        }

        public int getErrorCountThreshold() {
            return errorCountThreshold;
        }

        public void setErrorCountThreshold(int errorCountThreshold) {
            this.errorCountThreshold = errorCountThreshold;
        }

        public int getSlowSqlThreshold() {
            return slowSqlThreshold;
        }

        public void setSlowSqlThreshold(int slowSqlThreshold) {
            this.slowSqlThreshold = slowSqlThreshold;
        }

        public int getCollectionIntervalSeconds() {
            return collectionIntervalSeconds;
        }

        public void setCollectionIntervalSeconds(int collectionIntervalSeconds) {
            this.collectionIntervalSeconds = collectionIntervalSeconds;
        }

        public int getHistoryRetentionHours() {
            return historyRetentionHours;
        }

        public void setHistoryRetentionHours(int historyRetentionHours) {
            this.historyRetentionHours = historyRetentionHours;
        }
    }
}
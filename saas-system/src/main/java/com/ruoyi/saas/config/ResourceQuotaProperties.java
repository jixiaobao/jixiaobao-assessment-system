package com.ruoyi.saas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

/**
 * 资源配额配置类
 */
@ConfigurationProperties(prefix = "saas.resource-quota")
@Data
public class ResourceQuotaProperties {
    private boolean enabled = false; // 资源配额功能开关，默认关闭
    private boolean coreMetricsOnly = true; // 是否仅启用核心指标
    private boolean strictMode = false; // 是否严格模式（超过配额时拒绝请求）
    private int warningThresholdPercent = 80; // 预警阈值百分比
    private boolean sendWarningNotifications = true; // 是否发送预警通知
    private boolean apiInterceptorEnabled = false; // API拦截器是否启用
    
    // 默认配额配置
    private DefaultQuotas defaultQuotas = new DefaultQuotas();
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public boolean isStrictMode() {
        return strictMode;
    }
    
    public void setStrictMode(boolean strictMode) {
        this.strictMode = strictMode;
    }
    
    public int getWarningThresholdPercent() {
        return warningThresholdPercent;
    }
    
    public void setWarningThresholdPercent(int warningThresholdPercent) {
        this.warningThresholdPercent = warningThresholdPercent;
    }
    
    public boolean isSendWarningNotifications() {
        return sendWarningNotifications;
    }
    
    public void setSendWarningNotifications(boolean sendWarningNotifications) {
        this.sendWarningNotifications = sendWarningNotifications;
    }
    
    public boolean isApiInterceptorEnabled() {
        return apiInterceptorEnabled;
    }
    
    public void setApiInterceptorEnabled(boolean apiInterceptorEnabled) {
        this.apiInterceptorEnabled = apiInterceptorEnabled;
    }
    
    public boolean isCoreMetricsOnly() {
        return coreMetricsOnly;
    }
    
    public void setCoreMetricsOnly(boolean coreMetricsOnly) {
        this.coreMetricsOnly = coreMetricsOnly;
    }
    
    public DefaultQuotas getDefaultQuotas() {
        return defaultQuotas;
    }
    
    public void setDefaultQuotas(DefaultQuotas defaultQuotas) {
        this.defaultQuotas = defaultQuotas;
    }
    
    public static class DefaultQuotas {
        public int apiCalls = 100000; // 默认API调用次数（提高默认值，减少对基础应用的影响）
        public int concurrentUsers = 50; // 默认并发用户数（提高默认值）
        public int cpuUsage = 100; // 默认CPU使用率100%（基础应用不限制）
        public int memoryUsage = Integer.MAX_VALUE; // 默认内存不限制
        public int storageUsage = Integer.MAX_VALUE; // 默认存储不限制
        public int dataRecords = Integer.MAX_VALUE; // 默认数据记录不限制
        public int attachmentSize = Integer.MAX_VALUE; // 默认附件大小不限制
        
        // 添加必要的getter和setter方法以支持@ConfigurationProperties绑定
        public int getApiCalls() {
            return apiCalls;
        }
        
        public void setApiCalls(int apiCalls) {
            this.apiCalls = apiCalls;
        }
        
        public int getConcurrentUsers() {
            return concurrentUsers;
        }
        
        public void setConcurrentUsers(int concurrentUsers) {
            this.concurrentUsers = concurrentUsers;
        }
        
        public int getCpuUsage() {
            return cpuUsage;
        }
        
        public void setCpuUsage(int cpuUsage) {
            this.cpuUsage = cpuUsage;
        }
        
        public int getMemoryUsage() {
            return memoryUsage;
        }
        
        public void setMemoryUsage(int memoryUsage) {
            this.memoryUsage = memoryUsage;
        }
        
        public int getStorageUsage() {
            return storageUsage;
        }
        
        public void setStorageUsage(int storageUsage) {
            this.storageUsage = storageUsage;
        }
    }
}
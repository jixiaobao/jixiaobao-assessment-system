package com.ruoyi.saas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 租户数据导出配置类
 * 管理数据导出的各种限制参数
 */
@Configuration
@ConfigurationProperties(prefix = "saas.export")
public class TenantDataExportConfig {

    /**
     * 最大导出数据量限制
     * 超过此限制的数据将被拒绝或建议使用批量导出
     */
    private long maxExportCount = 10000;

    /**
     * 导出文件有效期（小时）
     */
    private int fileExpireHours = 24;

    /**
     * 单个租户最大并发导出任务数
     */
    private int maxConcurrentTasksPerTenant = 3;

    /**
     * 导出文件最大大小（MB）
     */
    private int maxFileSizeMB = 100;

    /**
     * 批量导出任务队列大小
     */
    private int batchTaskQueueSize = 100;

    /**
     * 是否允许匿名导出
     */
    private boolean allowAnonymousExport = false;

    /**
     * 是否强制审计日志记录
     */
    private boolean enforceAuditLogging = true;

    /**
     * 导出频率限制（分钟）
     * 同一个租户在指定时间内最多允许的导出次数
     */
    private int rateLimitMinutes = 60;

    /**
     * 导出频率限制次数
     * 在rateLimitMinutes时间内最多允许的导出次数
     */
    private int rateLimitCount = 10;

    // getter and setter methods
    public long getMaxExportCount() {
        return maxExportCount;
    }

    public void setMaxExportCount(long maxExportCount) {
        this.maxExportCount = maxExportCount;
    }

    public int getFileExpireHours() {
        return fileExpireHours;
    }

    public void setFileExpireHours(int fileExpireHours) {
        this.fileExpireHours = fileExpireHours;
    }

    public int getMaxConcurrentTasksPerTenant() {
        return maxConcurrentTasksPerTenant;
    }

    public void setMaxConcurrentTasksPerTenant(int maxConcurrentTasksPerTenant) {
        this.maxConcurrentTasksPerTenant = maxConcurrentTasksPerTenant;
    }

    public int getMaxFileSizeMB() {
        return maxFileSizeMB;
    }

    public void setMaxFileSizeMB(int maxFileSizeMB) {
        this.maxFileSizeMB = maxFileSizeMB;
    }

    public int getBatchTaskQueueSize() {
        return batchTaskQueueSize;
    }

    public void setBatchTaskQueueSize(int batchTaskQueueSize) {
        this.batchTaskQueueSize = batchTaskQueueSize;
    }

    public boolean isAllowAnonymousExport() {
        return allowAnonymousExport;
    }

    public void setAllowAnonymousExport(boolean allowAnonymousExport) {
        this.allowAnonymousExport = allowAnonymousExport;
    }

    public boolean isEnforceAuditLogging() {
        return enforceAuditLogging;
    }

    public void setEnforceAuditLogging(boolean enforceAuditLogging) {
        this.enforceAuditLogging = enforceAuditLogging;
    }

    public int getRateLimitMinutes() {
        return rateLimitMinutes;
    }

    public void setRateLimitMinutes(int rateLimitMinutes) {
        this.rateLimitMinutes = rateLimitMinutes;
    }

    public int getRateLimitCount() {
        return rateLimitCount;
    }

    public void setRateLimitCount(int rateLimitCount) {
        this.rateLimitCount = rateLimitCount;
    }
}
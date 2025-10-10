package com.ruoyi.saas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 租户备份属性配置
 */
@ConfigurationProperties(prefix = "saas.backup")
public class TenantBackupProperties {
    private String basePath = "./saas-backups";
    private int maxRetentionDays = 90;
    private int maxConcurrentBackups = 5;
    private boolean encryptionEnabled = true;
    private String fileCompressionType = "zip";
    
    public String getBasePath() {
        return basePath;
    }
    
    public void setBasePath(String basePath) {
        this.basePath = basePath;
    }
    
    public int getMaxRetentionDays() {
        return maxRetentionDays;
    }
    
    public void setMaxRetentionDays(int maxRetentionDays) {
        this.maxRetentionDays = maxRetentionDays;
    }
    
    public int getMaxConcurrentBackups() {
        return maxConcurrentBackups;
    }
    
    public void setMaxConcurrentBackups(int maxConcurrentBackups) {
        this.maxConcurrentBackups = maxConcurrentBackups;
    }
    
    public boolean isEncryptionEnabled() {
        return encryptionEnabled;
    }
    
    public void setEncryptionEnabled(boolean encryptionEnabled) {
        this.encryptionEnabled = encryptionEnabled;
    }
    
    public String getFileCompressionType() {
        return fileCompressionType;
    }
    
    public void setFileCompressionType(String fileCompressionType) {
        this.fileCompressionType = fileCompressionType;
    }
}
package com.ruoyi.saas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 租户安全配置属性
 * 用于管理租户相关的安全配置
 * 
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "saas.security")
public class TenantSecurityProperties {
    
    /**
     * 是否启用租户登录
     */
    private boolean enabled = true;
    
    /**
     * 是否启用记住我功能
     */
    private boolean rememberMeEnabled = true;
    
    /**
     * 记住我令牌有效期（单位：秒）
     */
    private int rememberMeTokenValidity = 604800; // 7天
    
    /**
     * 登录失败最大尝试次数
     */
    private int maxLoginAttempts = 5;
    
    /**
     * 登录失败锁定时间（单位：秒）
     */
    private int lockTime = 1800; // 30分钟
    
    /**
     * 是否在登录页面显示租户ID输入框
     */
    private boolean showTenantInput = true;
    
    /**
     * 默认租户ID
     */
    private String defaultTenantId = "000000";
    
    /**
     * 是否允许使用用户名@租户ID格式登录
     */
    private boolean allowUsernameWithTenant = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isRememberMeEnabled() {
        return rememberMeEnabled;
    }

    public void setRememberMeEnabled(boolean rememberMeEnabled) {
        this.rememberMeEnabled = rememberMeEnabled;
    }

    public int getRememberMeTokenValidity() {
        return rememberMeTokenValidity;
    }

    public void setRememberMeTokenValidity(int rememberMeTokenValidity) {
        this.rememberMeTokenValidity = rememberMeTokenValidity;
    }

    public int getMaxLoginAttempts() {
        return maxLoginAttempts;
    }

    public void setMaxLoginAttempts(int maxLoginAttempts) {
        this.maxLoginAttempts = maxLoginAttempts;
    }

    public int getLockTime() {
        return lockTime;
    }

    public void setLockTime(int lockTime) {
        this.lockTime = lockTime;
    }

    public boolean isShowTenantInput() {
        return showTenantInput;
    }

    public void setShowTenantInput(boolean showTenantInput) {
        this.showTenantInput = showTenantInput;
    }

    public String getDefaultTenantId() {
        return defaultTenantId;
    }

    public void setDefaultTenantId(String defaultTenantId) {
        this.defaultTenantId = defaultTenantId;
    }

    public boolean isAllowUsernameWithTenant() {
        return allowUsernameWithTenant;
    }

    public void setAllowUsernameWithTenant(boolean allowUsernameWithTenant) {
        this.allowUsernameWithTenant = allowUsernameWithTenant;
    }
}
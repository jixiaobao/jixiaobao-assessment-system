package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.SaasTenantExtension;

/**
 * 通知服务接口
 * 提供租户相关的通知功能，如到期提醒、续费通知等
 */
public interface NotificationService {
    
    /**
     * 发送租户到期提醒
     * 当租户即将到期时，向租户管理员发送提醒通知
     * 
     * @param tenant 租户信息
     */
    void sendExpiryWarning(SaasTenantExtension tenant);
    
    /**
     * 发送租户过期通知
     * 当租户已经过期时，向租户管理员发送通知
     * 
     * @param tenant 租户信息
     */
    void sendExpiryNotification(SaasTenantExtension tenant);
    
    /**
     * 发送租户续费成功通知
     * 当租户成功续费后，向租户管理员发送通知
     * 
     * @param tenant 租户信息
     * @param extendedMonths 延长的月数
     * @param newExpiryDate 新的到期日期
     */
    void sendRenewalSuccessNotification(SaasTenantExtension tenant, int extendedMonths, String newExpiryDate);
    
    /**
     * 发送租户状态变更通知
     * 当租户状态发生变更时，向租户管理员发送通知
     * 
     * @param tenant 租户信息
     * @param oldStatus 旧状态
     * @param newStatus 新状态
     * @param reason 变更原因
     */
    void sendStatusChangeNotification(SaasTenantExtension tenant, String oldStatus, String newStatus, String reason);
}
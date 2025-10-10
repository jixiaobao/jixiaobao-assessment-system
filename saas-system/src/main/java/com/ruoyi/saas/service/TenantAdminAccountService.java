package com.ruoyi.saas.service;

/**
 * 租户管理员账户服务接口
 * 提供租户管理员账户创建和管理功能
 * 
 * @author ruoyi
 */
public interface TenantAdminAccountService {
    
    /**
     * 创建租户管理员账户
     * @param tenantId 租户ID
     * @param username 用户名
     * @param password 密码
     * @param email 邮箱
     * @param phone 手机号
     */
    void createTenantAdmin(String tenantId, String username, String password, String email, String phone);
    
    /**
     * 重置租户管理员密码
     * @param tenantId 租户ID
     * @param username 用户名
     * @param newPassword 新密码
     */
    void resetAdminPassword(String tenantId, String username, String newPassword);
}
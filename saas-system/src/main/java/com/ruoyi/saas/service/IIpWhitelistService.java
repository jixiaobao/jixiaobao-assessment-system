package com.ruoyi.saas.service;

/**
 * IP白名单服务接口
 * 管理租户级别的IP白名单
 */
public interface IIpWhitelistService {

    /**
     * 检查租户是否启用了IP白名单
     * @param tenantId 租户ID
     * @return 是否启用
     */
    boolean isEnabledForTenant(String tenantId);

    /**
     * 检查IP地址是否在租户的白名单中
     * @param tenantId 租户ID
     * @param clientIp 客户端IP地址
     * @return IP是否允许
     */
    boolean isIpAllowed(String tenantId, String clientIp);

    /**
     * 为租户添加IP到白名单
     * @param tenantId 租户ID
     * @param ipAddress IP地址
     */
    void addIpToWhitelist(String tenantId, String ipAddress);

    /**
     * 从租户白名单中移除IP
     * @param tenantId 租户ID
     * @param ipAddress IP地址
     */
    void removeIpFromWhitelist(String tenantId, String ipAddress);

    /**
     * 启用租户的IP白名单功能
     * @param tenantId 租户ID
     * @param enabled 是否启用
     */
    void setWhitelistEnabled(String tenantId, boolean enabled);
}
package com.ruoyi.saas.service;

/**
 * 登录尝试服务接口
 * 管理用户登录失败次数和账号锁定
 */
public interface ILoginAttemptService {

    /**
     * 检查是否超过最大登录尝试次数
     * @param tenantId 租户ID
     * @param username 用户名
     * @return 是否已超过最大尝试次数
     */
    boolean hasExceededMaxAttempts(String tenantId, String username);

    /**
     * 记录登录失败尝试
     * @param tenantId 租户ID
     * @param username 用户名
     * @param clientIp 客户端IP
     */
    void recordFailedAttempt(String tenantId, String username, String clientIp);

    /**
     * 重置登录尝试次数（登录成功后）
     * @param tenantId 租户ID
     * @param username 用户名
     */
    void resetAttempts(String tenantId, String username);

    /**
     * 获取租户的最大登录尝试次数
     * @param tenantId 租户ID
     * @return 最大尝试次数
     */
    int getMaxAttempts(String tenantId);
}
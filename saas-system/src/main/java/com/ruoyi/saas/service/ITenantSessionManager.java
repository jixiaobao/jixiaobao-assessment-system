package com.ruoyi.saas.service;

import com.ruoyi.saas.model.TenantSessionInfo;

/**
 * 租户会话管理器接口
 * 提供多租户环境下的会话管理功能
 */
public interface ITenantSessionManager {

    /**
     * 创建租户用户会话
     * @param user 用户对象
     * @param tenantId 租户ID
     * @return 会话ID
     */
    String createSession(Object user, String tenantId);

    /**
     * 验证会话有效性
     * @param sessionId 会话ID
     * @param tenantId 租户ID
     * @return 是否有效
     */
    boolean validateSession(String sessionId, String tenantId);

    /**
     * 销毁会话
     * @param sessionId 会话ID
     * @param tenantId 租户ID
     */
    void invalidateSession(String sessionId, String tenantId);

    /**
     * 获取会话信息
     * @param sessionId 会话ID
     * @param tenantId 租户ID
     * @return 会话信息对象
     */
    TenantSessionInfo getSessionInfo(String sessionId, String tenantId);
}
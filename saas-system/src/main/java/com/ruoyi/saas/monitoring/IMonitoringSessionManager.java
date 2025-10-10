package com.ruoyi.saas.monitoring;

import com.ruoyi.saas.model.TenantSessionInfo;
import java.util.List;

/**
 * 租户会话管理器接口
 * 负责管理和监控所有租户的会话信息
 */
public interface IMonitoringSessionManager {

    /**
     * 使所有会话失效
     * 在系统崩溃恢复时，需要重置所有会话以确保安全
     */
    void invalidateAllSessions();

    /**
     * 使指定租户的所有会话失效
     * @param tenantId 租户ID
     */
    void invalidateTenantSessions(Long tenantId);

    /**
     * 获取所有活动会话列表
     * @return 所有活动会话信息列表
     */
    List<TenantSessionInfo> getAllActiveSessions();

    /**
     * 获取指定租户的活动会话列表
     * @param tenantId 租户ID
     * @return 租户活动会话信息列表
     */
    List<TenantSessionInfo> getTenantActiveSessions(Long tenantId);

    /**
     * 将会话与租户关联
     * @param sessionId 会话ID
     * @param tenantId 租户ID
     */
    void associateSessionWithTenant(String sessionId, Long tenantId);

    /**
     * 移除会话与租户的关联
     * @param sessionId 会话ID
     */
    void removeSessionAssociation(String sessionId);

    /**
     * 获取会话数量统计
     * @return 会话数量统计信息
     */
    SessionStatistics getSessionStatistics();

    /**
     * 会话统计信息
     */
    interface SessionStatistics {
        /**
         * 获取总活动会话数
         */
        int getTotalActiveSessions();

        /**
         * 获取按租户分组的会话数量
         * @return 租户ID到会话数量的映射
         */
        java.util.Map<Long, Integer> getSessionsByTenant();

        /**
         * 获取最近5分钟内创建的会话数
         */
        int getRecentSessionCount();
    }
}
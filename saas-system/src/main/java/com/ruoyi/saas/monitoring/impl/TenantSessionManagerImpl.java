package com.ruoyi.saas.monitoring.impl;

import com.ruoyi.saas.monitoring.IMonitoringSessionManager;
import com.ruoyi.saas.model.TenantSessionInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 租户会话管理器实现类
 * 管理和监控所有租户的会话信息
 */
@Service
public class TenantSessionManagerImpl implements IMonitoringSessionManager {

    private static final Logger log = LoggerFactory.getLogger(TenantSessionManagerImpl.class);
    
    // 会话存储，使用ConcurrentHashMap保证线程安全
    private final Map<String, TenantSessionInfo> sessions = new ConcurrentHashMap<>();
    // 租户ID到会话列表的映射
    private final Map<Long, Set<String>> tenantSessions = new ConcurrentHashMap<>();
    // 会话创建时间记录
    private final Map<String, Long> sessionCreationTimes = new ConcurrentHashMap<>();

    @Override
    public void invalidateAllSessions() {
        log.info("使所有 {} 个会话失效", sessions.size());
        
        // 清除所有会话
        sessions.clear();
        tenantSessions.clear();
        sessionCreationTimes.clear();
        
        log.info("所有会话已成功失效");
    }

    @Override
    public void invalidateTenantSessions(Long tenantId) {
        Set<String> tenantSessionIds = tenantSessions.getOrDefault(tenantId, Collections.emptySet());
        log.info("使租户 {} 的 {} 个会话失效", tenantId, tenantSessionIds.size());
        
        // 移除该租户的所有会话
        for (String sessionId : tenantSessionIds) {
            sessions.remove(sessionId);
            sessionCreationTimes.remove(sessionId);
        }
        
        // 清除租户会话映射
        tenantSessions.remove(tenantId);
        
        log.info("租户 {} 的会话已成功失效", tenantId);
    }

    @Override
    public List<TenantSessionInfo> getAllActiveSessions() {
        return new ArrayList<>(sessions.values());
    }

    @Override
    public List<TenantSessionInfo> getTenantActiveSessions(Long tenantId) {
        Set<String> tenantSessionIds = tenantSessions.getOrDefault(tenantId, Collections.emptySet());
        List<TenantSessionInfo> tenantSessionsList = new ArrayList<>();
        
        for (String sessionId : tenantSessionIds) {
            TenantSessionInfo sessionInfo = sessions.get(sessionId);
            if (sessionInfo != null) {
                tenantSessionsList.add(sessionInfo);
            }
        }
        
        return tenantSessionsList;
    }

    @Override
    public void associateSessionWithTenant(String sessionId, Long tenantId) {
        // 获取或创建租户的会话集合
        tenantSessions.computeIfAbsent(tenantId, k -> ConcurrentHashMap.newKeySet())
                     .add(sessionId);
        
        // 记录会话创建时间
        sessionCreationTimes.put(sessionId, System.currentTimeMillis());
        
        log.debug("会话 {} 已关联到租户 {}", sessionId, tenantId);
    }

    @Override
    public void removeSessionAssociation(String sessionId) {
        // 查找会话所属的租户
        for (Map.Entry<Long, Set<String>> entry : tenantSessions.entrySet()) {
            if (entry.getValue().contains(sessionId)) {
                entry.getValue().remove(sessionId);
                
                // 如果租户没有会话了，移除映射
                if (entry.getValue().isEmpty()) {
                    tenantSessions.remove(entry.getKey());
                }
                
                break;
            }
        }
        
        // 移除会话信息和创建时间
        sessions.remove(sessionId);
        sessionCreationTimes.remove(sessionId);
        
        log.debug("会话 {} 关联已移除", sessionId);
    }

    @Override
    public SessionStatistics getSessionStatistics() {
        return new SessionStatisticsImpl();
    }

    /**
     * 会话统计信息实现类
     */
    private class SessionStatisticsImpl implements SessionStatistics {
        
        @Override
        public int getTotalActiveSessions() {
            return sessions.size();
        }

        @Override
        public Map<Long, Integer> getSessionsByTenant() {
            Map<Long, Integer> result = new HashMap<>();
            
            for (Map.Entry<Long, Set<String>> entry : tenantSessions.entrySet()) {
                result.put(entry.getKey(), entry.getValue().size());
            }
            
            return result;
        }

        @Override
        public int getRecentSessionCount() {
            long fiveMinutesAgo = System.currentTimeMillis() - 5 * 60 * 1000;
            int count = 0;
            
            for (Map.Entry<String, Long> entry : sessionCreationTimes.entrySet()) {
                if (entry.getValue() > fiveMinutesAgo) {
                    count++;
                }
            }
            
            return count;
        }
    }
    
    /**
     * 添加会话信息
     * 这是一个辅助方法，供其他组件调用
     */
    public void addSession(String sessionId, TenantSessionInfo sessionInfo) {
        sessions.put(sessionId, sessionInfo);
        // 修复类型转换问题：将String类型的tenantId转换为Long类型
        try {
            Long tenantId = Long.valueOf(sessionInfo.getTenantId());
            associateSessionWithTenant(sessionId, tenantId);
        } catch (NumberFormatException e) {
            log.error("租户ID格式错误，无法关联会话: {}", sessionInfo.getTenantId(), e);
        }
    }
    
    /**
     * 获取会话信息
     * @param sessionId 会话ID
     * @return 会话信息，如果不存在则返回null
     */
    public TenantSessionInfo getSession(String sessionId) {
        return sessions.get(sessionId);
    }
}
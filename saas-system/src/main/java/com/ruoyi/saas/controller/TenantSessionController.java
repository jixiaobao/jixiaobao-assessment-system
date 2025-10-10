package com.ruoyi.saas.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.model.TenantSessionInfo;
import com.ruoyi.saas.service.ITenantSessionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 租户会话管理控制器
 * 提供系统管理员管理所有租户会话的功能
 */
@RestController
@RequestMapping("/saas/session")
public class TenantSessionController extends BaseController {

    @Autowired(required = false)
    private ITenantSessionManager tenantSessionManager;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取所有活跃会话列表
     */
    @PreAuthorize("hasAnyAuthority('saas:session:list')")
    @GetMapping("/list")
    public AjaxResult list(@RequestParam(required = false) String tenantId) {
        try {
            List<TenantSessionInfo> sessions = getAllActiveSessions(tenantId);
            return AjaxResult.success(sessions);
        } catch (Exception e) {
            logger.error("获取会话列表失败", e);
            return AjaxResult.error("获取会话列表失败: " + e.getMessage());
        }
    }

    /**
     * 强制下线指定会话
     */
    @PreAuthorize("hasAnyAuthority('saas:session:forceOffline')")
    @Log(title = "租户会话管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/forceOffline")
    public AjaxResult forceOffline(@RequestParam String sessionId, @RequestParam String tenantId) {
        try {
            if (tenantSessionManager != null) {
                tenantSessionManager.invalidateSession(sessionId, tenantId);
                logger.info("强制下线会话: sessionId={}, tenantId={}", sessionId, tenantId);
                return AjaxResult.success("会话已强制下线");
            }
            return AjaxResult.error("会话管理器未配置");
        } catch (Exception e) {
            logger.error("强制下线会话失败", e);
            return AjaxResult.error("强制下线会话失败: " + e.getMessage());
        }
    }

    /**
     * 获取会话详情
     */
    @PreAuthorize("hasAnyAuthority('saas:session:query')")
    @GetMapping("/detail")
    public AjaxResult detail(@RequestParam String sessionId, @RequestParam String tenantId) {
        try {
            if (tenantSessionManager != null) {
                TenantSessionInfo sessionInfo = tenantSessionManager.getSessionInfo(sessionId, tenantId);
                if (sessionInfo != null) {
                    return AjaxResult.success(sessionInfo);
                }
                return AjaxResult.error("会话不存在或已过期");
            }
            return AjaxResult.error("会话管理器未配置");
        } catch (Exception e) {
            logger.error("获取会话详情失败", e);
            return AjaxResult.error("获取会话详情失败: " + e.getMessage());
        }
    }

    /**
     * 批量强制下线会话
     */
    @PreAuthorize("hasAnyAuthority('saas:session:batchForceOffline')")
    @Log(title = "租户会话管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/batchForceOffline")
    public AjaxResult batchForceOffline(@RequestBody List<Map<String, String>> sessions) {
        try {
            if (tenantSessionManager != null) {
                int successCount = 0;
                for (Map<String, String> session : sessions) {
                    String sessionId = session.get("sessionId");
                    String tenantId = session.get("tenantId");
                    if (StringUtils.isNotEmpty(sessionId) && StringUtils.isNotEmpty(tenantId)) {
                        tenantSessionManager.invalidateSession(sessionId, tenantId);
                        successCount++;
                        logger.info("批量强制下线会话: sessionId={}, tenantId={}", sessionId, tenantId);
                    }
                }
                return AjaxResult.success("成功下线 " + successCount + " 个会话");
            }
            return AjaxResult.error("会话管理器未配置");
        } catch (Exception e) {
            logger.error("批量强制下线会话失败", e);
            return AjaxResult.error("批量强制下线会话失败: " + e.getMessage());
        }
    }

    /**
     * 获取会话统计信息
     */
    @PreAuthorize("hasAnyAuthority('saas:session:stats')")
    @GetMapping("/stats")
    public AjaxResult stats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            List<TenantSessionInfo> sessions = getAllActiveSessions(null);
            
            // 总会话数
            stats.put("totalSessions", sessions.size());
            
            // 按租户统计会话数
            Map<String, Long> tenantStats = sessions.stream()
                    .collect(Collectors.groupingBy(TenantSessionInfo::getTenantId, Collectors.counting()));
            stats.put("tenantStats", tenantStats);
            
            // 按用户统计会话数
            Map<Long, Long> userStats = sessions.stream()
                    .collect(Collectors.groupingBy(TenantSessionInfo::getUserId, Collectors.counting()));
            stats.put("maxSessionsPerUser", userStats.values().stream().max(Long::compare).orElse(0L));
            
            return AjaxResult.success(stats);
        } catch (Exception e) {
            logger.error("获取会话统计失败", e);
            return AjaxResult.error("获取会话统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有活跃会话
     */
    private List<TenantSessionInfo> getAllActiveSessions(String tenantId) {
        List<TenantSessionInfo> sessions = new ArrayList<>();
        
        if (redisTemplate != null) {
            try {
                // 构建Redis键的模式
                String pattern = "tenant:session:" + (tenantId != null ? tenantId : "*") + ":*";
                Set<String> keys = redisTemplate.keys(pattern);
                
                if (keys != null && !keys.isEmpty()) {
                    for (String key : keys) {
                        Object result = redisTemplate.opsForValue().get(key);
                        if (result instanceof TenantSessionInfo) {
                            sessions.add((TenantSessionInfo) result);
                        }
                    }
                }
                
                // 按最后访问时间倒序排序
                sessions.sort(Comparator.comparing(TenantSessionInfo::getLastAccessTime).reversed());
            } catch (Exception e) {
                logger.error("从Redis获取活跃会话失败", e);
            }
        }
        
        return sessions;
    }
}
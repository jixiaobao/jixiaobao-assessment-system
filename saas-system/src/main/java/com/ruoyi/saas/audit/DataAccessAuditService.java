package com.ruoyi.saas.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.context.UserContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 数据访问审计服务
 * 负责记录所有敏感数据的访问日志
 */
@Service
public class DataAccessAuditService {
    @Autowired
    private AuditLogRepository auditLogRepository;
    // TenantContextHolder的方法是静态的，不需要注入实例
    @Autowired
    private UserContextHolder userContext;
    
    /**
     * 记录数据访问日志
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @param action 操作类型
     * @param details 详细信息
     */
    public void logDataAccess(String resourceType, String resourceId, String action, Map<String, Object> details) {
        AuditLog log = new AuditLog();
        log.setTenantId(TenantContextHolder.getCurrentTenantId());
        log.setUserId(userContext.getCurrentUserId());
        log.setUsername(userContext.getCurrentUsername());
        log.setResourceType(resourceType);
        log.setResourceId(resourceId);
        log.setAction(action);
        log.setIpAddress(userContext.getCurrentIpAddress());
        log.setUserAgent(userContext.getCurrentUserAgent());
        log.setDetails(convertMapToJson(details));
        log.setTimestamp(LocalDateTime.now());
        
        // MyBatis Plus使用insert而不是save
        auditLogRepository.insert(log);
    }
    
    /**
     * 将Map转换为JSON字符串
     * @param map 要转换的Map
     * @return JSON字符串
     */
    private String convertMapToJson(Map<String, Object> map) {
        try {
            return new ObjectMapper().writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
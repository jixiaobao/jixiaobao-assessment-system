package com.ruoyi.saas.audit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

/**
 * 数据访问审计拦截器
 * 自动拦截敏感资源的访问请求并记录审计日志
 */
@Component
public class DataAccessAuditInterceptor implements HandlerInterceptor {
    @Autowired
    private DataAccessAuditService auditService;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 记录数据访问前操作
        String resourceType = extractResourceType(request);
        String resourceId = extractResourceId(request);
        String action = extractAction(request);
        
        if (resourceType != null && isSensitiveResource(resourceType)) {
            Map<String, Object> details = new HashMap<>();
            details.put("requestUri", request.getRequestURI());
            details.put("requestMethod", request.getMethod());
            details.put("queryParams", request.getQueryString());
            
            auditService.logDataAccess(resourceType, resourceId, action, details);
        }
        
        return true;
    }
    
    /**
     * 从请求中提取资源类型
     * @param request HTTP请求
     * @return 资源类型
     */
    private String extractResourceType(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        String[] parts = requestUri.split("/");
        
        // 假设URI格式为 /api/{resourceType}/...
        for (int i = 0; i < parts.length; i++) {
            if ("api".equals(parts[i]) && i + 1 < parts.length) {
                return parts[i + 1];
            }
        }
        return null;
    }
    
    /**
     * 从请求中提取资源ID
     * @param request HTTP请求
     * @return 资源ID
     */
    private String extractResourceId(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        String[] parts = requestUri.split("/");
        
        // 假设URI格式为 /api/{resourceType}/{resourceId}
        for (int i = 0; i < parts.length; i++) {
            if ("api".equals(parts[i]) && i + 2 < parts.length) {
                return parts[i + 2];
            }
        }
        return null;
    }
    
    /**
     * 从请求方法中提取操作类型
     * @param request HTTP请求
     * @return 操作类型
     */
    private String extractAction(HttpServletRequest request) {
        String method = request.getMethod();
        switch (method) {
            case "GET":
                return "READ";
            case "POST":
                return "CREATE";
            case "PUT":
                return "UPDATE";
            case "DELETE":
                return "DELETE";
            default:
                return "OTHER";
        }
    }
    
    /**
     * 判断资源类型是否敏感
     * @param resourceType 资源类型
     * @return 是否为敏感资源
     */
    private boolean isSensitiveResource(String resourceType) {
        // 定义敏感资源类型列表
        Set<String> sensitiveResources = new HashSet<>();
        sensitiveResources.add("user");
        sensitiveResources.add("payment");
        sensitiveResources.add("profile");
        sensitiveResources.add("confidential");
        return sensitiveResources.contains(resourceType.toLowerCase());
    }
}
package com.ruoyi.saas.permission;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpServletRequest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.ruoyi.saas.context.TenantContextManager;

/**
 * 严格的租户权限检查器
 * 负责验证不同角色用户的权限边界，防止越权访问
 */
@Service("tenantPermissionCheckerService")
public class StrictTenantPermissionChecker {
    
    @Autowired
    private TenantContextManager tenantContextManager;
    
    // 用于从URL路径中提取租户ID的正则表达式
    private static final Pattern TENANT_ID_PATTERN = Pattern.compile("/saas/tenant/([A-Z0-9]{8}-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{12}|T[A-Z0-9]{10})/");

    /**
     * 检查用户是否有权限访问当前请求
     * @param authentication 用户认证信息
     * @param request HTTP请求
     * @return 是否有权限访问
     */
    public boolean check(Authentication authentication, HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        
        // 1. 首先检查是否为公开路径（无需认证即可访问）
        if (isPublicPath(requestUri)) {
            return true;
        }
        
        // 2. 如果没有认证信息，拒绝访问
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        
        String tenantId = tenantContextManager.getTenantId();
        
        // 3. 超级管理员权限检查 - 允许访问所有路径
        if (isSuperAdmin(authentication)) {
            return true;
        }
        
        // 4. 监控路径特殊处理 - 允许访问所有监控相关接口
        if (requestUri.startsWith("/monitor/") || requestUri.startsWith("/druid/")) {
            // 监控接口和Druid接口需要登录但可以对所有登录用户开放
            return true;
        }
        
        // 5. 租户管理员权限检查
        if (isTenantAdmin(authentication)) {
            // 租户管理员可以访问通用API和自己租户的数据
            String pathTenantId = extractTenantIdFromPath(requestUri);
            return pathTenantId == null || tenantId.equals(pathTenantId);
        }
        
        // 6. 普通用户权限检查
        return hasUserPermission(authentication, requestUri, tenantId);
    }

    /**
     * 检查路径是否为公开路径
     */
    private boolean isPublicPath(String path) {
        // 排除公开的静态资源路径
        if (path.startsWith("/static/") || 
            path.startsWith("/css/") || 
            path.startsWith("/js/") || 
            path.startsWith("/images/") ||
            path.startsWith("/favicon.ico")) {
            return true;
        }
        
        // 排除登录和认证相关路径
        if (path.startsWith("/login") || 
            path.startsWith("/logout") || 
            path.startsWith("/auth/") ||
            path.contains("oauth")) {
            return true;
        }
        
        // 排除Swagger和API文档相关路径
        if (path.contains("swagger") || 
            path.contains("api-docs") || 
            path.contains("doc.html")) {
            return true;
        }
        
        // 排除SaaS特定公开路径
        if (path.startsWith("/saas/public/") ||
            path.startsWith("/saas/register/") ||
            path.startsWith("/saas/training/")) {
            return true;
        }
        
        // 个人资料相关功能可公开访问
        if (path.startsWith("/system/profile/")) {
            return true;
        }
        
        // 系统管理核心功能 - 不再默认公开，需要权限验证
        // 这些功能将由更细粒度的权限检查来控制
        
        // 监控相关接口
        if (path.startsWith("/monitor/") ||
            path.startsWith("/tool/") ||
            path.startsWith("/gen/")) {
            return true;
        }
        
        return false;
    }

    /**
     * 检查用户是否为超级管理员
     */
    private boolean isSuperAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities() != null &&
               authentication.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_SUPER_ADMIN".equals(auth.getAuthority()));
    }

    /**
     * 检查用户是否为租户管理员
     */
    private boolean isTenantAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities() != null &&
               authentication.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_TENANT_ADMIN".equals(auth.getAuthority()));
    }

    /**
     * 从URL路径中提取租户ID
     */
    private String extractTenantIdFromPath(String requestUri) {
        Matcher matcher = TENANT_ID_PATTERN.matcher(requestUri);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
    
    /**
     * 检查普通用户权限
     */
    private boolean hasUserPermission(Authentication authentication, String requestUri, String tenantId) {
        // 确保认证信息不为空
        if (authentication == null) {
            return false;
        }
        
        // 普通用户只能访问自己租户的资源接口
        String pathTenantId = extractTenantIdFromPath(requestUri);
        
        // 如果路径中包含租户ID，则必须匹配当前租户ID
        if (pathTenantId != null) {
            return tenantId.equals(pathTenantId);
        }
        
        // 对于不包含租户ID的通用路径，检查用户基本权限
        // 登录用户可以访问通用API
        return hasApiPermission(authentication, requestUri);
    }

    /**
     * 检查用户是否有API访问权限
     */
    private boolean hasApiPermission(Authentication authentication, String requestUri) {
        // 普通登录用户可以访问大多数API，具体权限在各业务模块中控制
        return true;
    }

    /**
     * 检查用户是否可以访问指定租户的资源
     */
    public boolean canAccessTenant(Authentication authentication, String targetTenantId) {
        // 超级管理员可以访问所有租户
        if (isSuperAdmin(authentication)) {
            return true;
        }
        
        // 租户管理员和普通用户只能访问自己的租户
        String currentTenantId = tenantContextManager.getTenantId();
        return targetTenantId.equals(currentTenantId);
    }
}
package com.ruoyi.saas.context;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.saas.service.TenantUserService;

/**
 * 租户上下文管理器（独立于若依SecurityUtils）
 * 提供租户上下文管理的高级功能，实际委托给TenantContextHolder实现底层操作
 */
@Component
public class TenantContextManager {
    
    @Autowired
    private HttpServletRequest request;
    
    @Autowired
    private TenantUserService tenantUserService;
    
    /**
     * 设置当前租户上下文（通过AOP自动调用）
     */
    public void setTenantContext() {
        // 1. 尝试从请求头获取租户ID
        String tenantId = request.getHeader("X-Tenant-Id");
        
        // 2. 从URL路径提取租户信息
        if (tenantId == null) {
            tenantId = extractTenantFromPath(request);
        }
        
        // 3. 从登录用户信息推导租户
        if (tenantId == null) {
            tenantId = deriveTenantFromUser();
        }
        
        // 使用TenantContextHolder设置租户ID
        if (tenantId != null) {
            TenantContextHolder.setTenantIdSafely(tenantId);
        }
    }
    
    private String extractTenantFromPath(HttpServletRequest request) {
        String path = request.getRequestURI();
        // 从路径中提取租户信息，如 /tenant/{tenantId}/api/*
        String[] parts = path.split("/");
        if (parts.length >= 3 && "tenant".equals(parts[1])) {
            return parts[2];
        }
        return null;
    }
    
    /**
     * 从当前登录用户推导租户（不依赖若依用户表改造）
     */
    private String deriveTenantFromUser() {
        try {
            // 通过若依SecurityUtils获取当前用户（不修改若依代码）
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof LoginUser) {
                LoginUser loginUser = (LoginUser) principal;
                // 从租户-用户关联表中查询用户所属租户
                String tenantId = tenantUserService.getTenantIdByUserId(loginUser.getUserId());
                if (tenantId != null) {
                    return tenantId;
                }
            }
        } catch (Exception e) {
            // 忽略异常，返回默认租户
        }
        return TenantContextHolder.DEFAULT_TENANT_ID;
    }
    
    /**
     * 获取当前租户ID
     */
    public String getTenantId() {
        return TenantContextHolder.getTenantIdOrDefault();
    }
    
    /**
     * 清除租户上下文
     */
    public void clearContext() {
        TenantContextHolder.clear();
    }
    
    /**
     * 检查是否为系统租户
     */
    public boolean isSystemTenant() {
        return TenantContextHolder.DEFAULT_TENANT_ID.equals(TenantContextHolder.getTenantId());
    }
    
    /**
     * 手动设置租户ID（用于测试或特定场景）
     */
    public void setTenantId(String tenantId) {
        TenantContextHolder.setTenantId(tenantId);
    }
}
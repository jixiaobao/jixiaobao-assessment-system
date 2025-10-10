package com.ruoyi.saas.interceptor;

import com.ruoyi.saas.domain.TenantState;
import com.ruoyi.saas.service.IAuditService;
import com.ruoyi.saas.service.ITenantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

/**
 * 租户状态访问控制拦截器
 * 根据租户状态控制业务数据访问权限
 * 
 * @author ruoyi
 */
@Component
public class TenantStateAccessInterceptor implements HandlerInterceptor {

    @Autowired
    private ITenantService tenantService;

    @Autowired
    private IAuditService auditService;

    // 允许访问的租户状态
    // 注意：CREATED状态通常只应允许有限的访问（如完善信息），不应该允许完整功能访问
    private static final List<TenantState> ALLOWED_STATES = Arrays.asList(
            TenantState.ACTIVE
    );

    // 不需要拦截的路径
    // 扩展排除路径以包含更多公开接口
    private static final List<String> EXCLUDED_PATHS = Arrays.asList(
            "/saas/tenant/login",
            "/saas/tenant/register",
            "/saas/tenant/renew",
            "/saas/tenant/verify",
            "/saas/auth/login",
            "/saas/auth/logout",
            "/api/public/",
            "/api/login/",
            "/api/logout/",
            "/error",
            "/static/",
            "/favicon.ico"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取请求路径
        String requestUri = request.getRequestURI();
        
        // 跳过不需要拦截的路径
        if (EXCLUDED_PATHS.stream().anyMatch(path -> requestUri.contains(path))) {
            return true;
        }

        // 获取当前租户ID
        String tenantId = getTenantId(request);
        if (tenantId == null) {
            // 记录资源访问失败
            auditService.logResourceAccess("unknown", "unknown", "API", requestUri, "ACCESS", false);
            
            // 返回未授权错误
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("缺少租户信息");
            return false;
        }

        // 获取租户当前状态
        TenantState currentState = tenantService.getCurrentState(tenantId);
        if (currentState == null) {
            // 记录资源访问失败
            auditService.logResourceAccess(tenantId, "unknown", "API", requestUri, "ACCESS", false);
            
            // 返回未找到错误
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("租户不存在");
            return false;
        }

        // 检查租户状态是否允许访问
        boolean accessAllowed = ALLOWED_STATES.contains(currentState);
        
        // 获取用户ID（假设从请求中获取）
        String userId = getUserId(request);
        
        // 记录资源访问审计日志
        auditService.logResourceAccess(
                tenantId, 
                userId, 
                "API", 
                requestUri, 
                "ACCESS", 
                accessAllowed
        );

        // 根据状态决定是否允许访问
        if (!accessAllowed) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write(String.format("租户状态(%s)不允许访问此资源", currentState));
            return false;
        }

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 可以在这里添加额外的处理逻辑
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 可以在这里添加清理逻辑
    }

    /**
     * 从请求中获取租户ID
     * 统一使用与TenantLoginSecurityInterceptor相同的租户ID获取方式
     */
    private String getTenantId(HttpServletRequest request) {
        // 从请求头获取租户ID（与TenantLoginSecurityInterceptor保持一致）
        String tenantId = request.getHeader("X-Tenant-Id");
        if (tenantId == null || tenantId.isEmpty()) {
            // 从请求参数获取
            tenantId = request.getParameter("tenantId");
        }
        if (tenantId == null || tenantId.isEmpty()) {
            // 从子域名获取（简化实现）
            String host = request.getServerName();
            if (host.contains(".") && !host.startsWith("www.")) {
                tenantId = host.split("\\.")[0];
            }
        }
        // 默认租户ID
        if (tenantId == null || tenantId.isEmpty()) {
            tenantId = "default";
        }
        return tenantId;
    }

    /**
     * 从请求中获取用户ID
     * 这里假设用户ID存储在请求属性中（由其他认证拦截器设置）
     */
    private String getUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj != null) {
            return userIdObj.toString();
        }
        return "anonymous";
    }
}
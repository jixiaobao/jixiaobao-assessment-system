package com.ruoyi.saas.filter;

import com.ruoyi.saas.permission.StrictTenantPermissionChecker;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 租户权限过滤器
 * 负责在请求处理前验证用户是否有权限访问当前资源
 * 确保不同角色的权限边界清晰
 */
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true", matchIfMissing = false)
@Order(100) // 确保在租户上下文过滤器之后执行，但在其他业务过滤器之前
public class TenantPermissionFilter extends OncePerRequestFilter {

    private final StrictTenantPermissionChecker permissionChecker;

    public TenantPermissionFilter(StrictTenantPermissionChecker permissionChecker) {
        this.permissionChecker = permissionChecker;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, 
                                  @NonNull HttpServletResponse response, 
                                  @NonNull FilterChain filterChain) throws ServletException, IOException {
        // 获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String requestUri = request.getRequestURI();

        // 对于公开路径，直接跳过权限检查
        if (shouldSkipPermissionCheck(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 执行权限检查
            if (!permissionChecker.check(authentication, request)) {
                // 如果没有权限，返回403 Forbidden
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":403,\"msg\":\"权限不足，无法访问该资源\"}");
                return;
            }

            // 权限验证通过，继续处理请求
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            // 处理异常情况
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":500,\"msg\":\"权限检查过程中发生异常\"}");
        }
    }

    /**
     * 判断是否跳过权限检查
     */
    private boolean shouldSkipPermissionCheck(String requestUri) {
        // 跳过公开路径的权限检查，但不包括培训路径（需要租户隔离）
        return requestUri.startsWith("/public/") || 
               requestUri.startsWith("/login") ||
               requestUri.startsWith("/error") ||
               requestUri.contains("swagger") ||
               requestUri.contains("api-docs") ||
               requestUri.contains("actuator") ||
               requestUri.startsWith("/static/") ||
               requestUri.startsWith("/css/") ||
               requestUri.startsWith("/js/") ||
               requestUri.startsWith("/images/") ||
               requestUri.equals("/favicon.ico");
    }
}
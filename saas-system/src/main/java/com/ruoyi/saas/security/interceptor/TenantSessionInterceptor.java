package com.ruoyi.saas.security.interceptor;

import com.ruoyi.saas.service.ITenantSessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 租户会话拦截器
 * 负责拦截请求并验证租户会话的有效性
 */
@Component
public class TenantSessionInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(TenantSessionInterceptor.class);

    @Autowired(required = false)
    private ITenantSessionManager tenantSessionManager;

    // 会话ID请求头
    private static final String SESSION_ID_HEADER = "X-Tenant-Session-Id";

    // 租户ID请求头
    private static final String TENANT_ID_HEADER = "X-Tenant-Id";

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取会话ID和租户ID
        String sessionId = getSessionId(request);
        String tenantId = getTenantId(request);

        // 如果没有会话ID或租户ID，允许请求继续（可能是登录请求或公开API）
        if (sessionId == null || tenantId == null) {
            return true;
        }

        // 如果没有配置会话管理器，允许请求继续
        if (tenantSessionManager == null) {
            log.warn("租户会话管理器未配置，跳过会话验证");
            return true;
        }

        // 验证会话有效性
        boolean isValid = tenantSessionManager.validateSession(sessionId, tenantId);
        if (!isValid) {
            log.warn("无效的租户会话: sessionId={}, tenantId={}", sessionId, tenantId);
            sendSessionInvalidResponse(response);
            return false;
        }

        log.debug("租户会话验证通过: sessionId={}, tenantId={}", sessionId, tenantId);
        return true;
    }

    /**
     * 从请求中获取会话ID
     */
    private String getSessionId(HttpServletRequest request) {
        // 优先从请求头获取
        String sessionId = request.getHeader(SESSION_ID_HEADER);
        if (sessionId != null) {
            return sessionId;
        }

        // 从Cookie获取
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (SESSION_ID_HEADER.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 从请求参数获取
        return request.getParameter(SESSION_ID_HEADER);
    }

    /**
     * 从请求中获取租户ID
     */
    private String getTenantId(HttpServletRequest request) {
        // 优先从请求头获取
        String tenantId = request.getHeader(TENANT_ID_HEADER);
        if (tenantId != null) {
            return tenantId;
        }

        // 从Cookie获取
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (TENANT_ID_HEADER.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 从请求参数获取
        return request.getParameter(TENANT_ID_HEADER);
    }

    /**
     * 发送会话无效响应
     */
    private void sendSessionInvalidResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\": 401, \"msg\": \"会话已失效，请重新登录\"}");
        response.getWriter().flush();
    }
}
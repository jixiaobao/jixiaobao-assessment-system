package com.ruoyi.saas.security.interceptor;

import com.ruoyi.saas.domain.TenantState;
import com.ruoyi.saas.exception.AccountLockedException;
import com.ruoyi.saas.exception.IpNotAllowedException;
import com.ruoyi.saas.exception.TenantNotActiveException;
import com.ruoyi.saas.service.IAlertService;
import com.ruoyi.saas.service.IAnomalyDetectionService;
import com.ruoyi.saas.service.IIpWhitelistService;
import com.ruoyi.saas.service.ILoginAttemptService;
import com.ruoyi.saas.service.ITenantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 租户登录安全拦截器
 * 实现多租户环境下的登录安全增强功能
 */
@Component
public class TenantLoginSecurityInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(TenantLoginSecurityInterceptor.class);

    @Autowired
    private ITenantService tenantService;

    @Autowired
    private ILoginAttemptService loginAttemptService;

    @Autowired
    private IIpWhitelistService ipWhitelistService;

    @Autowired
    private IAnomalyDetectionService anomalyDetectionService;

    @Autowired
    private IAlertService alertService;

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只对登录请求进行拦截处理
        String requestUri = request.getRequestURI();
        if (!isLoginRequest(requestUri)) {
            return true;
        }
        
        log.debug("开始租户登录安全检查");

        // 获取租户ID
        String tenantId = getTenantId(request);
        log.debug("检测到的租户ID: {}", tenantId);

        // 验证租户状态
        TenantState currentState = tenantService.getCurrentState(tenantId);
        if (currentState == null || currentState != TenantState.ACTIVE) {
            String errorMessage = "租户账号未激活或已被禁用";
            
            // 只有当currentState不为null时才执行switch逻辑
            if (currentState != null) {
                switch (currentState) {
                    case CREATED:
                        errorMessage = "租户账户已创建，请等待审核或激活";
                        break;
                    case ACTIVE:
                        // ACTIVE状态不会执行到这里，因为在switch前已经有条件判断
                        break;
                    case SUSPENDED:
                        errorMessage = "租户账户已被暂停，请联系管理员";
                        break;
                    case EXPIRED:
                        errorMessage = "租户账户已过期，请续费后重新登录";
                        break;
                    case ARCHIVED:
                        errorMessage = "租户账户已归档，无法登录";
                        break;
                    case REJECTED:
                        errorMessage = "租户注册申请未通过审核";
                        break;
                }
            }
            
            log.warn("租户账号未激活或已被禁用: {}, 状态: {}", tenantId, currentState);
            throw new TenantNotActiveException(errorMessage);
        }

        // 获取用户名
        String username = request.getParameter("username");
        String clientIp = getClientIp(request);
        log.debug("登录请求: 租户ID={}, 用户名={}, IP={}", tenantId, username, clientIp);

        // 检查登录失败次数
        if (username != null && loginAttemptService.hasExceededMaxAttempts(tenantId, username)) {
            log.warn("登录失败次数过多，账号已临时锁定: 租户ID={}, 用户名={}", tenantId, username);
            alertService.sendAccountLockedAlert(tenantId, username);
            throw new AccountLockedException("登录失败次数过多，账号已临时锁定");
        }

        // 检查IP白名单（如果租户配置了）
        if (ipWhitelistService.isEnabledForTenant(tenantId) && !ipWhitelistService.isIpAllowed(tenantId, clientIp)) {
            log.warn("当前IP地址不允许登录该租户账号: 租户ID={}, IP={}", tenantId, clientIp);
            alertService.sendIpDeniedAlert(tenantId, username, clientIp);
            throw new IpNotAllowedException("当前IP地址不允许登录该租户账号");
        }

        // 检查异常登录模式
        if (username != null && anomalyDetectionService.detectLoginAnomaly(tenantId, username, clientIp)) {
            // 记录但允许继续，由后续逻辑决定是否阻止
            log.warn("检测到异常登录行为: 租户ID={}, 用户名={}, IP={}", tenantId, username, clientIp);
            alertService.sendLoginAnomalyAlert(tenantId, username, clientIp);
        }

        log.debug("租户登录安全检查通过: 租户ID={}, 用户名={}", tenantId, username);
        return true;
    }

    /**
     * 判断是否为登录请求
     */
    private boolean isLoginRequest(String requestUri) {
        return requestUri != null && (requestUri.contains("/login") || requestUri.contains("/auth") || requestUri.contains("/signin"));
    }

    /**
     * 获取租户ID
     * 从请求中提取租户标识，这里使用了简化的实现
     */
    private String getTenantId(HttpServletRequest request) {
        // 从请求头获取租户ID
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
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 处理多个IP的情况，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
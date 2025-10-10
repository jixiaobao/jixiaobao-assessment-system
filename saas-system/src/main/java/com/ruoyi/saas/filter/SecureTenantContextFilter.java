package com.ruoyi.saas.filter;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.error.TenantContextErrorHandler;
import com.ruoyi.saas.exception.TenantInactiveException;
import com.ruoyi.saas.exception.TenantValidationException; // 使用已有的异常类代替TenantAccessDeniedException
import org.springframework.beans.factory.annotation.Autowired;
import com.ruoyi.saas.service.ITenantService;
import com.ruoyi.saas.service.TenantUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 安全租户上下文过滤器
 * 负责提取、验证租户ID并设置到TenantContextHolder中
 * 确保在请求开始时设置租户ID，在请求结束时清理，防止线程池复用导致的数据混淆
 */
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true", matchIfMissing = false)
@Order(Ordered.HIGHEST_PRECEDENCE)
@Component
public class SecureTenantContextFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(SecureTenantContextFilter.class);
    
    @Autowired
    private TenantContextErrorHandler tenantContextErrorHandler;
    
    // 租户ID提取源
    private static final String HEADER_TENANT_ID = "X-Tenant-ID";
    private static final String HEADER_TENANT_ID_ALT = "Tenant-ID"; // 备用Header名称
    private static final String PARAM_TENANT_ID = "tenantId";
    private static final String SESSION_TENANT_ID = "tenantId";
    
    // 租户ID验证正则表达式
    private static final Pattern TENANT_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{1,50}$");
    
    // 敏感路径列表，这些路径需要更严格的租户验证
    private static final Set<String> SENSITIVE_PATHS = new HashSet<>(Arrays.asList(
        "/api/admin", 
        "/system", 
        "/monitor"
    ));

    private final ITenantService tenantService;
    private final TenantUserService tenantUserService;

    public SecureTenantContextFilter(ITenantService tenantService, TenantUserService tenantUserService) {
        this.tenantService = tenantService;
        this.tenantUserService = tenantUserService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, 
                                  @NonNull HttpServletResponse response, 
                                  @NonNull FilterChain filterChain) throws ServletException, IOException {
        String tenantId = null;
        String originalRequestUri = request.getRequestURI();
        
        try {
            // 1. 提取租户标识（从Header、参数或Session）
            tenantId = extractTenantId(request);
            
            // 2. 验证租户ID
            tenantId = validateAndSanitizeTenantId(tenantId, request);
            
            // 3. 安全检查：对敏感路径进行额外验证
            if (isSensitivePath(originalRequestUri)) {
                performSensitivePathChecks(tenantId, request);
            }
            
            // 4. 设置租户上下文
            TenantContextHolder.setTenantId(tenantId);
            
            if (log.isDebugEnabled()) {
                log.debug("为请求[{}]设置租户ID: {}", originalRequestUri, tenantId);
            }
            
            // 5. 执行过滤链
            filterChain.doFilter(request, response);
        } catch (IllegalArgumentException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "无效的租户ID格式: " + e.getMessage());
                return;
            } catch (TenantValidationException e) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "租户访问被拒绝: " + e.getMessage());
                return;
            } catch (SecurityException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "租户验证失败: " + e.getMessage());
                return;
            } catch (Exception e) {
                // 异常处理：记录详细日志并传递异常
                log.error("租户上下文处理异常 [{}]: {}", originalRequestUri, e.getMessage(), e);
                // 使用错误处理器处理租户上下文异常
                boolean isFallbackMode = tenantContextErrorHandler.handleTenantContextError(e);
                if (isFallbackMode) {
                    log.warn("系统已进入回退模式，继续处理请求");
                    // 回退模式下，允许请求继续，但不设置租户ID
                    filterChain.doFilter(request, response);
                    return;
                }
                throw e; // 非回退模式下重新抛出异常
            } finally {
            // 确保无论请求处理是否成功，都清理租户上下文
            // 防止线程池复用导致的上下文污染
            TenantContextHolder.clearTenantId();
            if (log.isDebugEnabled()) {
                log.debug("清理请求[{}]的租户上下文", originalRequestUri);
            }
        }
    }

    /**
     * 从请求中提取租户ID
     * 优先级：标准Header > 备用Header > 请求参数 > Session
     * @param request HTTP请求
     * @return 租户ID
     */
    private String extractTenantId(@NonNull HttpServletRequest request) {
        // 1. 从标准Header中提取
        String tenantId = request.getHeader(HEADER_TENANT_ID);
        if (isValidTenantIdFormat(tenantId)) {
            log.trace("从Header [{}] 提取租户ID", HEADER_TENANT_ID);
            return tenantId.trim();
        }

        // 2. 从备用Header中提取
        tenantId = request.getHeader(HEADER_TENANT_ID_ALT);
        if (isValidTenantIdFormat(tenantId)) {
            log.trace("从备用Header [{}] 提取租户ID", HEADER_TENANT_ID_ALT);
            return tenantId.trim();
        }

        // 3. 从请求参数中提取
        tenantId = request.getParameter(PARAM_TENANT_ID);
        if (isValidTenantIdFormat(tenantId)) {
            log.trace("从请求参数 [{}] 提取租户ID", PARAM_TENANT_ID);
            return tenantId.trim();
        }

        // 4. 从Session中提取
        if (request.getSession(false) != null) {
            Object sessionTenantId = request.getSession().getAttribute(SESSION_TENANT_ID);
            if (sessionTenantId instanceof String && isValidTenantIdFormat((String) sessionTenantId)) {
                log.trace("从Session提取租户ID");
                return ((String) sessionTenantId).trim();
            }
        }

        log.trace("未从请求中提取到租户ID");
        return null;
    }

    /**
     * 验证并清理租户ID
     * @param tenantId 原始租户ID
     * @param request HTTP请求
     * @return 验证通过的租户ID
     */
    private String validateAndSanitizeTenantId(String tenantId, HttpServletRequest request) {
        // 1. 如果租户ID为空，先尝试从当前登录用户推导租户ID
        if (!isValidTenantIdFormat(tenantId)) {
            String derivedTenantId = deriveTenantFromUser();
            if (isValidTenantIdFormat(derivedTenantId)) {
                tenantId = derivedTenantId;
                log.info("从用户-租户关联表推导的租户ID: {}", tenantId);
            } else {
                // 如果无法从用户推导，使用默认租户ID
                tenantId = "master";
                log.info("未提供有效租户ID且无法从用户推导，使用默认租户: {}", tenantId);
            }
        }
        
        // 2. 验证租户ID格式
        if (!TENANT_ID_PATTERN.matcher(tenantId).matches()) {
            throw new SecurityException("非法的租户ID格式: " + tenantId);
        }
        
        // 3. 验证租户是否存在且活跃
        if (!tenantService.isTenantActive(tenantId)) {
            throw new TenantInactiveException("租户已被停用或不存在: " + tenantId);
        }
        
        return tenantId;
    }
    
    /**
     * 从当前登录用户推导租户（不依赖若依用户表改造）
     * 通过租户-用户关联表查询用户所属的租户
     * @return 租户ID，如果无法推导则返回null
     */
    private String deriveTenantFromUser() {
        try {
            // 通过SecurityContext获取当前用户（不修改若依代码）
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() && !(authentication.getPrincipal() instanceof String)) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof LoginUser) {
                    LoginUser loginUser = (LoginUser) principal;
                    Long userId = loginUser.getUser().getUserId();
                    
                    // 查询租户关联表获取租户ID
                    String tenantId = tenantUserService.getTenantIdByUserId(userId);
                    if (isValidTenantIdFormat(tenantId)) {
                        log.debug("成功从用户ID[{}]推导租户ID: {}", userId, tenantId);
                        return tenantId;
                    }
                }
            }
        } catch (Exception e) {
            // 忽略异常，返回null表示无法推导
            log.warn("从用户推导租户ID时发生异常: {}", e.getMessage());
        }
        log.debug("无法从用户推导租户ID");
        return null;
    }

    /**
     * 对敏感路径进行额外的安全检查
     * @param tenantId 租户ID
     * @param request HTTP请求
     */
    private void performSensitivePathChecks(String tenantId, HttpServletRequest request) {
        // 此处可以添加额外的安全检查逻辑
        // 例如：IP白名单检查、访问频率限制等
        log.trace("对敏感路径执行额外安全检查，租户ID: {}", tenantId);
    }

    /**
     * 检查路径是否为敏感路径
     * @param path 请求路径
     * @return 是否为敏感路径
     */
    private boolean isSensitivePath(String path) {
        return SENSITIVE_PATHS.stream().anyMatch(path::startsWith);
    }

    /**
     * 检查租户ID格式是否有效
     * @param tenantId 租户ID
     * @return 是否有效
     */
    private boolean isValidTenantIdFormat(String tenantId) {
        return StringUtils.hasText(tenantId) && tenantId.trim().length() > 0;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) throws ServletException {
        // 排除不需要租户验证的路径
        String path = request.getRequestURI();
        
        // 基本排除路径
        if (path.startsWith("/error") || 
            path.startsWith("/swagger") ||
            path.startsWith("/v2/api-docs") ||
            path.startsWith("/webjars/") ||
            path.startsWith("/favicon.ico") ||
            path.startsWith("/druid/") ||
            path.startsWith("/actuator/") ||
            path.equals("/") ||
            path.equals("/index.html")) {
            return true;
        }
        
        // 登录相关路径特殊处理
        if (path.startsWith("/login") || path.startsWith("/logout") || path.startsWith("/captcha") || path.startsWith("/register")) {
            return true;
        }
        
        return false;
    }
}
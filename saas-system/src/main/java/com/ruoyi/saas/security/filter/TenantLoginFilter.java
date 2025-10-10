package com.ruoyi.saas.security.filter;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.common.utils.StringUtils;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 租户登录过滤器
 * 扩展UsernamePasswordAuthenticationFilter以支持租户ID提取和验证
 * 
 * @author ruoyi
 */
public class TenantLoginFilter extends UsernamePasswordAuthenticationFilter {
    
    // 租户ID参数名
    private static final String TENANT_ID_PARAMETER = "tenantId";
    
    // 用户名中可能包含租户ID的正则表达式 (如: admin@tenant123)
    private static final Pattern TENANT_PATTERN = Pattern.compile("^(.*?)@([^@]+)$");
    
    public TenantLoginFilter() {
        // 设置登录请求路径，与原系统保持一致
        setRequiresAuthenticationRequestMatcher(new AntPathRequestMatcher("/login", "POST"));
    }
    
    /**
     * 尝试多种方式提取租户ID:
     * 1. 从请求参数中获取
     * 2. 从请求头中获取
     * 3. 从Cookie中获取
     * 4. 从用户名中提取(如: admin@tenant123)
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        
        // 1. 从请求参数获取租户ID
        String tenantId = request.getParameter(TENANT_ID_PARAMETER);
        
        // 2. 如果参数中没有，尝试从请求头获取
        if (tenantId == null) {
            tenantId = request.getHeader("X-Tenant-Id");
        }
        
        // 3. 如果请求头中没有，尝试从Cookie获取
        if (tenantId == null) {
            tenantId = getTenantIdFromCookie(request);
        }
        
        // 获取用户名
        String username = obtainUsername(request);
        
        // 4. 如果用户名中包含租户信息，尝试提取
        if (tenantId == null && username != null && username.contains("@")) {
            Matcher matcher = TENANT_PATTERN.matcher(username);
            if (matcher.matches()) {
                username = matcher.group(1); // 提取用户名部分
                tenantId = matcher.group(2); // 提取租户ID部分
            }
        }
        
        // 设置租户上下文
        if (tenantId != null) {
            TenantContextHolder.setTenantId(tenantId);
        }
        
        // 调用父类方法，使用处理后的用户名进行认证
        // 注意：这里我们修改了obtainUsername方法的返回值
        request.setAttribute(TENANT_ID_PARAMETER, tenantId); // 保存租户ID到请求属性中
        return super.attemptAuthentication(request, response);
    }
    
    /**
     * 从Cookie中获取租户ID
     */
    private String getTenantIdFromCookie(HttpServletRequest request) {
        String cookie = request.getHeader("Cookie");
        if (StringUtils.isNotEmpty(cookie)) {
            String[] cookieParts = cookie.split("; ");
            for (String part : cookieParts) {
                if (part.startsWith("tenantId=")) {
                    return part.substring(9); // 移除"tenantId="前缀
                }
            }
        }
        return null;
    }
    
    /**
     * 重写获取用户名的方法，在需要时返回处理后的用户名
     */
    @Override
    protected String obtainUsername(HttpServletRequest request) {
        String username = super.obtainUsername(request);
        // 检查是否需要从用户名中提取租户信息
        if (username != null && username.contains("@")) {
            Matcher matcher = TENANT_PATTERN.matcher(username);
            if (matcher.matches()) {
                return matcher.group(1); // 只返回用户名部分
            }
        }
        return username;
    }
    
    /**
     * 认证成功后的处理
     */
    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain, Authentication authResult) throws IOException, ServletException {
        // 认证成功后，确保租户上下文仍然可用
        String tenantId = (String) request.getAttribute(TENANT_ID_PARAMETER);
        if (tenantId != null) {
            TenantContextHolder.setTenantId(tenantId);
        }
        
        // 调用父类方法继续处理
        super.successfulAuthentication(request, response, chain, authResult);
    }
    
    /**
     * 认证失败后的处理
     */
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException failed) throws IOException, ServletException {
        // 无论成功失败，都应该清除租户上下文
        TenantContextHolder.clearTenantId();
        
        // 调用父类方法继续处理
        super.unsuccessfulAuthentication(request, response, failed);
    }
}
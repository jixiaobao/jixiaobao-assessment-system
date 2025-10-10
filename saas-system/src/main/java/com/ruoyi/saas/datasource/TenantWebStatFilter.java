package com.ruoyi.saas.datasource;

import com.alibaba.druid.support.http.WebStatFilter;
import com.ruoyi.saas.context.TenantContextHolder;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 租户感知的Web统计过滤器
 * 为多租户环境提供隔离的Web-JDBC关联监控
 * 
 * @author ruoyi
 */
public class TenantWebStatFilter extends WebStatFilter {

    private static final Logger log = LoggerFactory.getLogger(TenantWebStatFilter.class);
    private static final String TENANT_ID_SESSION_KEY = "current_monitor_tenant_id";
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        // 保存原始租户ID
        String originalTenantId = TenantContextHolder.getTenantId();
        
        try {
            // 从请求参数或会话中获取租户ID
            String tenantId = resolveTenantId(httpRequest);
            
            if (StringUtils.isNotEmpty(tenantId)) {
                // 设置租户上下文
                TenantContextHolder.setTenantId(tenantId);
                // 保存到会话中
                HttpSession session = httpRequest.getSession(false);
                if (session != null) {
                    session.setAttribute(TENANT_ID_SESSION_KEY, tenantId);
                }
                
                log.debug("监控请求设置租户ID: {}", tenantId);
            }
            
            // 执行原始过滤逻辑
            super.doFilter(request, response, chain);
            
        } finally {
            // 恢复原始租户ID
            if (originalTenantId != null) {
                TenantContextHolder.setTenantId(originalTenantId);
            } else {
                TenantContextHolder.clearTenantId();
            }
        }
    }
    
    /**
     * 解析请求中的租户ID
     * 优先级：请求参数 > 会话 > 当前上下文
     */
    private String resolveTenantId(HttpServletRequest request) {
        // 1. 从请求参数获取
        String tenantId = request.getParameter("tenantId");
        if (StringUtils.isNotEmpty(tenantId)) {
            return tenantId;
        }
        
        // 2. 从会话获取
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object sessionTenantId = session.getAttribute(TENANT_ID_SESSION_KEY);
            if (sessionTenantId instanceof String && StringUtils.isNotEmpty((String) sessionTenantId)) {
                return (String) sessionTenantId;
            }
        }
        
        // 3. 返回当前上下文的租户ID
        return TenantContextHolder.getTenantId();
    }
    
    /**
     * 重写isExclusion方法，确保租户相关请求被正确处理
     */
    @Override
    public boolean isExclusion(String url) {
        // 对于Druid监控相关请求，不进行排除
        if (url.contains("/druid/")) {
            return false; // 不排除Druid监控请求
        }
        
        // 使用默认的排除逻辑
        return super.isExclusion(url);
    }
}
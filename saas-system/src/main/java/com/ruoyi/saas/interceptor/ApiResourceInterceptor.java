package com.ruoyi.saas.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.domain.AjaxResult;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.monitoring.AdvancedTenantQuotaManager;

/**
 * API资源拦截器 - 轻量级设计，支持按需功能
 * 用于跟踪API调用次数和检查资源配额
 */
@Component
@ConditionalOnProperty(name = "saas.resource-quota.enabled", havingValue = "true")
public class ApiResourceInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(ApiResourceInterceptor.class);
    
    private final AdvancedTenantQuotaManager advancedTenantQuotaManager;
    
    public ApiResourceInterceptor() {
        // 空构造器，用于组件扫描
        this.advancedTenantQuotaManager = null;
    }
    
    @Autowired
    public ApiResourceInterceptor(AdvancedTenantQuotaManager advancedTenantQuotaManager) {
        this.advancedTenantQuotaManager = advancedTenantQuotaManager;
    }
    
    /**
     * 请求前置处理
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取当前租户ID
        String tenantId = TenantContextHolder.getTenantId();
        
        // 跳过内部系统请求
        if (isInternalRequest(request) || tenantId == null) {
            return true;
        }
        
        try {
            // 增加API调用计数并检查资源限制
            boolean allowed = advancedTenantQuotaManager.incrementAndCheckLimit(tenantId, "api-calls");
            
            if (!allowed) {
                // 如果资源限制不允许，返回429错误
                log.warn("租户 {} 的API请求已被拒绝：资源配额超限", tenantId);
                
                // 返回配额超限错误信息
                AjaxResult errorResult = AjaxResult.error("请求过于频繁，请稍后再试");
                response.setContentType("application/json;charset=utf-8");
                response.getWriter().write(new ObjectMapper().writeValueAsString(errorResult));
                
                return false;
            }
            
        } catch (Exception e) {
            // 配额检查异常不应影响正常请求
            log.error("租户资源检查异常", e);
        }
        
        return true;
    }
    
    /**
     * 请求后置处理 - 可选：这里可以添加请求完成后的资源使用统计
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, 
                          Object handler, ModelAndView modelAndView) throws Exception {
        // 不做任何处理，避免不必要的性能开销
    }
    
    /**
     * 请求完成后处理 - 可选：用于清理资源或记录请求完成情况
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                               Object handler, Exception ex) throws Exception {
        // 不做任何处理，避免不必要的性能开销
    }
    
    /**
     * 判断是否为内部系统请求
     */
    private boolean isInternalRequest(HttpServletRequest request) {
        // 跳过静态资源
        String requestURI = request.getRequestURI();
        if (requestURI.startsWith("/static/") || 
            requestURI.startsWith("/swagger-ui/") || 
            requestURI.startsWith("/api-docs/") || 
            requestURI.startsWith("/doc.html") ||
            requestURI.startsWith("/favicon.ico")) {
            return true;
        }
        
        // 跳过内部管理API
        if (requestURI.startsWith("/admin/") || 
            requestURI.startsWith("/system/") ||
            requestURI.startsWith("/monitor/") ||
            requestURI.startsWith("/tool/") ||
            requestURI.startsWith("/saas/admin/") ||
            requestURI.startsWith("/saas/quota/")) {
            return true;
        }
        
        return false;
    }
}
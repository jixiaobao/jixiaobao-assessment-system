package com.ruoyi.saas.config;

import com.ruoyi.saas.interceptor.TenantStateAccessInterceptor;
import com.ruoyi.saas.security.interceptor.TenantLoginSecurityInterceptor;
import com.ruoyi.saas.security.interceptor.TenantSessionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

/**
 * 租户Web配置
 * 配置租户相关的拦截器
 */
@Configuration
public class TenantWebMvcConfigurer extends WebMvcConfigurationSupport {

    @Autowired
    private TenantLoginSecurityInterceptor tenantLoginSecurityInterceptor;
    
    @Autowired
    private TenantSessionInterceptor tenantSessionInterceptor;
    
    @Autowired
    private TenantStateAccessInterceptor tenantStateAccessInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册租户登录安全拦截器
        registry.addInterceptor(tenantLoginSecurityInterceptor)
                // 拦截所有请求
                .addPathPatterns("/**")
                // 排除不需要拦截的路径
                .excludePathPatterns("/static/**", "/favicon.ico", "/error");
        
        // 添加租户会话拦截器 - 拦截所有API请求，但排除公开路径
        registry.addInterceptor(tenantSessionInterceptor)
                .addPathPatterns("/api/**", "/saas/**")
                .excludePathPatterns(
                    "/error", 
                    "/saas/auth/login", 
                    "/saas/auth/logout", 
                    "/saas/tenant/register",
                    "/api/public/**",
                    "/api/login/**",
                    "/api/logout/**"
                );
        
        // 添加租户状态访问控制拦截器 - 根据租户状态控制资源访问
        registry.addInterceptor(tenantStateAccessInterceptor)
                .addPathPatterns("/api/**", "/saas/**")
                .excludePathPatterns(
                    "/error",
                    "/saas/auth/login",
                    "/saas/auth/logout",
                    "/saas/tenant/register",
                    "/saas/tenant/renew",
                    "/saas/tenant/verify",
                    "/api/public/**",
                    "/api/login/**",
                    "/api/logout/**"
                );
    }
}
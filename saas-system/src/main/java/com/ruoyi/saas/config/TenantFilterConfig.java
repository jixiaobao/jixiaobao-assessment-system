package com.ruoyi.saas.config;

import com.ruoyi.saas.filter.SecureTenantContextFilter;
import com.ruoyi.saas.filter.TenantPermissionFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 租户过滤器配置类
 * 用于注册和配置租户相关过滤器
 */
@Configuration
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true", matchIfMissing = false)
public class TenantFilterConfig {
    
    @Bean
    @ConditionalOnProperty(name = "saas.enabled", havingValue = "true")
    public FilterRegistrationBean<SecureTenantContextFilter> tenantContextFilterRegistration(SecureTenantContextFilter secureTenantContextFilter) {
        FilterRegistrationBean<SecureTenantContextFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(secureTenantContextFilter);
        registration.setName("tenantContextFilter");
        registration.setOrder(1);
        registration.addUrlPatterns("/*");
        registration.setAsyncSupported(true);
        return registration;
    }
    
    @Bean
    public FilterRegistrationBean<TenantPermissionFilter> tenantPermissionFilterRegistration(TenantPermissionFilter tenantPermissionFilter) {
        FilterRegistrationBean<TenantPermissionFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(tenantPermissionFilter);
        registration.setName("tenantPermissionFilter");
        registration.setOrder(100);
        registration.addUrlPatterns("/*");
        registration.setAsyncSupported(true);
        return registration;
    }
}
package com.ruoyi.saas.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.ruoyi.saas.context.TenantContextManager;
import com.ruoyi.saas.permission.NonIntrusiveTenantInterceptor;

/**
 * SaaS多租户自动配置类
 * 实现条件化Bean加载，支持功能开关
 *
 * @author ruoyi
 */
@Configuration
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true")
@Import(GradualSaasEnableConfig.class)
public class SaasAutoConfiguration {
    
    /**
     * 创建租户上下文管理器
     * 完全独立的租户上下文管理器，不依赖若依SecurityUtils的修改
     * 当没有其他实现时才创建
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
    public TenantContextManager tenantContextManager() {
        return new TenantContextManager();
    }
    
    /**
     * 创建非侵入式租户拦截器
     * 用于SQL拦截和租户数据隔离
     */
    @Bean
    @ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
    public NonIntrusiveTenantInterceptor tenantInterceptor() {
        return new NonIntrusiveTenantInterceptor();
    }
    
    // tenantContextFilter已在GradualSaasEnableConfig中定义，避免重复注册
}
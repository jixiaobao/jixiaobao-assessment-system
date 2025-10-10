package com.ruoyi.saas.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

import com.ruoyi.saas.mapper.TenantQuotaMapper;
import com.ruoyi.saas.interceptor.ApiResourceInterceptor;
import com.ruoyi.saas.monitoring.AdvancedTenantQuotaManager;

/**
 * 高级租户配额管理器配置类
 */
@Configuration
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true")
public class TenantQuotaConfig {
    
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(name = "saas.resource-quota.enabled", havingValue = "true")
    public ResourceQuotaProperties resourceQuotaProperties() {
        return new ResourceQuotaProperties();
    }
    
    @Bean
    @ConditionalOnProperty(name = "saas.resource-quota.enabled", havingValue = "true")
    public AdvancedTenantQuotaManager advancedTenantQuotaManager(
            ResourceQuotaProperties properties,
            RedisTemplate<String, Integer> redisTemplate,
            TenantQuotaMapper tenantQuotaMapper) {
        return new AdvancedTenantQuotaManager(properties, redisTemplate, tenantQuotaMapper);
    }
    
    /**
     * 配置API资源拦截器（通过自动装配）
     */
    @Bean
    @ConditionalOnProperty(name = {"saas.resource-quota.enabled", "saas.resource-quota.api-interceptor-enabled"},
            havingValue = "true")
    public ApiResourceInterceptor apiResourceInterceptor() {
        return new ApiResourceInterceptor();
    }
}
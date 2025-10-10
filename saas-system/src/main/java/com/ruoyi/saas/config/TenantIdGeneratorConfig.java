package com.ruoyi.saas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ruoyi.saas.generator.SimpleTenantIdGenerator;
import com.ruoyi.saas.generator.SecureTenantIdGenerator;
import com.ruoyi.saas.generator.TenantIdGenerator;

/**
 * 租户ID生成器工厂
 * 支持配置选择不同的租户ID生成策略
 * 根据配置文件中的saas.multi-tenant.tenant-id-generator-type属性选择生成器类型
 * 
 * @author ruoyi
 */
@Configuration
public class TenantIdGeneratorConfig {
    
    @Value("${saas.multi-tenant.tenant-id-generator-type:SIMPLE}")
    private String generatorType;
    
    /**
     * 注册租户ID生成器Bean
     * 如果容器中已有TenantIdGenerator的Bean，则不创建新的
     * @return 租户ID生成器实例
     */
    @Bean
    @ConditionalOnMissingBean
    public TenantIdGenerator tenantIdGenerator() {
        if ("SECURE".equalsIgnoreCase(generatorType)) {
            return new SecureTenantIdGenerator();
        } else {
            return new SimpleTenantIdGenerator();
        }
    }
}
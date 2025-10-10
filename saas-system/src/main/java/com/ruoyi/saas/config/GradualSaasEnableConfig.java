package com.ruoyi.saas.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.ruoyi.saas.filter.SecureTenantContextFilter;
import com.ruoyi.saas.service.TenantRegisterService;
import com.ruoyi.saas.monitoring.TenantMonitoringService;
import com.ruoyi.saas.monitoring.TenantDataComplianceMonitor;
import com.ruoyi.saas.monitoring.TenantFeatureFallback;

/**
 * 渐进式多租户功能启用配置
 * 支持分阶段引入多租户功能，降低实施风险
 *
 * @author ruoyi
 */
@Configuration
@Import({TenantSecurityConfig.class})
public class GradualSaasEnableConfig {
    
    /**
     * 第一阶段：只启用注册和基础隔离（必须）
     * 创建租户注册服务
     */
    @Bean
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 1")
    public TenantRegisterService tenantRegisterService() {
        return new TenantRegisterService();
    }
    
    /**
     * 创建租户上下文过滤器
     * 用于在请求处理前设置租户上下文
     */
    @Bean
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 1")
    public SecureTenantContextFilter tenantContextFilter() {
        return null; // 已经通过@Component自动注册，这里不再手动创建
    }
    
    /**
     * 第二阶段：启用监控功能
     * 创建租户监控服务
     */
    @Bean
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 2")
    public TenantMonitoringService monitoringService() {
        return new TenantMonitoringService();
    }
    
    /**
     * 第三阶段：启用完整功能
     * 创建租户数据合规服务
     */
    @Bean
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 3")
    public TenantDataComplianceMonitor complianceMonitor() {
        return new TenantDataComplianceMonitor();
    }
    
    /**
     * 创建租户功能回退服务
     */
    @Bean
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 3")
    public TenantFeatureFallback featureFallback() {
        return new TenantFeatureFallback();
    }
}
package com.ruoyi.saas.config;

/**
 * SaaS多租户功能配置类
 * 根据saas.enabled属性控制多租户功能的启用状态
 */
// 暂时注释掉Configuration注解以禁用此类
//@Configuration
//@ConditionalOnProperty(name = "spring.saas.enabled", havingValue = "true", matchIfMissing = false)
//@Import({
    // 导入租户监控配置
    //TenantMonitoringConfig.class
//})
public class SaasConfig {
    // 主要用于条件化导入其他多租户配置
    // 当spring.saas.enabled=true时，自动启用所有SaaS相关功能

    /**
     * 创建安全租户上下文过滤器实例
     * 注意：已在TenantFilterConfig中定义，这里注释掉以避免bean重复定义
     * @return 安全租户上下文过滤器
     */
    /*
    @Bean
    public SecureTenantContextFilter secureTenantContextFilter() {
        return new SecureTenantContextFilter(tenantService);
    }
    */
}
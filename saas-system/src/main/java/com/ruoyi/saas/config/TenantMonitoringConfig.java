package com.ruoyi.saas.config;

/**
 * 租户监控配置类
 * 用于配置租户级别的监控功能，包括连接池监控和指标收集
 * 
 * @author ruoyi
 */
// 暂时注释掉注解以禁用此类
//@Configuration
//@EnableScheduling
//@ConditionalOnExpression("${spring.saas.enabled:true} && ${spring.saas.monitor-enabled:true}")
public class TenantMonitoringConfig {

    /**
     * 配置租户监控的核心组件
     * 此方法可以用于配置和定制监控行为
     */
    //@Bean
    public String tenantMonitoringInit() {
        // 初始化监控配置
        return "tenant-monitoring-initialized";
    }
}
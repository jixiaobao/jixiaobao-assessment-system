package com.ruoyi.saas.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 租户生命周期任务配置类
 * 配置租户生命周期相关的定时任务
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(prefix = "saas.tenant.lifecycle", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TenantLifecycleTaskConfig {
    
    // 此配置类主要用于启用@Scheduled注解的定时任务
    // 具体的定时任务实现已在SaaSTenantLifecycleManager中定义
    
    /**
     * 配置说明：
     * 1. 启用租户生命周期管理功能
     * 2. 支持通过配置文件控制功能开关
     * 3. 默认为启用状态
     * 
     * 可在application.yml中进行如下配置：
     * saas:
     *   tenant:
     *     lifecycle:
     *       enabled: true  # 启用租户生命周期管理
     *       check-cron: 0 0 9 * * ?  # 每天上午9点执行检查
     */
}
package com.ruoyi.saas.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import com.ruoyi.quartz.service.ISysJobService;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.service.impl.TenantAwareSysJobServiceImpl;

/**
 * 租户感知的Quartz配置
 * 扩展原有Quartz配置，添加租户隔离支持
 */
@Configuration
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true", matchIfMissing = true)
@Order(101)
public class TenantQuartzConfig {

    /**
     * 注册租户感知的任务服务，覆盖默认的任务服务
     */
    @Bean(name = "sysJobService")
    public ISysJobService tenantAwareSysJobService() {
        // 初始化时设置默认租户
        try {
            TenantContextHolder.setTenantId(TenantContextHolder.DEFAULT_TENANT_ID);
            // 创建租户感知的任务服务
            // scheduler通过@Autowired自动注入到TenantAwareSysJobServiceImpl中
            return new TenantAwareSysJobServiceImpl();
        } finally {
            TenantContextHolder.clear();
        }
    }
}
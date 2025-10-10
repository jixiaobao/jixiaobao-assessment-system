package com.ruoyi.saas.query;

import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.query.impl.DefaultTenantQueryOptimizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 租户查询优化配置类
 * 配置租户查询优化相关的Bean
 * 
 * @author ruoyi
 */
@Configuration
@EnableConfigurationProperties(SaasProperties.class)
public class TenantQueryConfig {

    @Autowired
    private SaasProperties saasProperties;
    
    /**
     * 注册租户查询优化器
     * 
     * @return TenantQueryOptimizer实例
     */
    @Bean
    public TenantQueryOptimizer tenantQueryOptimizer() {
        DefaultTenantQueryOptimizer optimizer = new DefaultTenantQueryOptimizer();
        // 设置性能配置
        optimizer.setPerformanceProperties(saasProperties.getPerformance());
        return optimizer;
    }
}
package com.ruoyi.saas.batch;

import com.ruoyi.saas.batch.impl.DefaultTenantBatchOptimizer;
import com.ruoyi.saas.config.SaasProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 租户批量操作配置类
 * 配置租户批量操作优化相关的Bean
 * 
 * @author ruoyi
 */
@Configuration
@EnableConfigurationProperties(SaasProperties.class)
public class TenantBatchConfig {

    @Autowired
    private SaasProperties saasProperties;
    
    /**
     * 注册租户批量操作优化器
     * 
     * @return TenantBatchOptimizer实例
     */
    @Bean
    public TenantBatchOptimizer tenantBatchOptimizer() {
        DefaultTenantBatchOptimizer optimizer = new DefaultTenantBatchOptimizer();
        // 设置性能配置
        optimizer.setPerformanceProperties(saasProperties.getPerformance());
        return optimizer;
    }
}
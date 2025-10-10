package com.ruoyi.saas.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * 空的TenantConfig类
 * 用于解决启动问题
 */
@Configuration
@ConditionalOnProperty(name = "spring.saas.enabled", havingValue = "true", matchIfMissing = false)
public class TenantConfig {
    // 空实现，不包含任何方法
}
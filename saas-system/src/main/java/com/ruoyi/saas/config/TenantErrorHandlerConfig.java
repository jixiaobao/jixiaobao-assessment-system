package com.ruoyi.saas.config;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.error.TenantContextErrorHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true", matchIfMissing = false)
public class TenantErrorHandlerConfig {
    
    private static final Logger log = LoggerFactory.getLogger(TenantErrorHandlerConfig.class);
    
    private AtomicInteger errorCount = new AtomicInteger(0);
    private AtomicBoolean fallbackMode = new AtomicBoolean(false);
    // 默认错误阈值和恢复时间
    private static final int DEFAULT_ERROR_THRESHOLD = 5;
    private static final long DEFAULT_RECOVERY_TIMEOUT = 60000; // 60秒
    
    @Bean
    public TenantContextErrorHandler tenantContextErrorHandler() {
        return new TenantContextErrorHandler() {
            @Override
            public boolean handleTenantContextError(Exception e) {
                log.error("租户上下文错误: {}", e.getMessage());
                
                // 增加错误计数
                int currentCount = errorCount.incrementAndGet();
                
                // 检查是否达到错误阈值
                if (currentCount >= DEFAULT_ERROR_THRESHOLD) {
                    fallbackMode.set(true);
                    log.warn("达到错误阈值，进入租户降级模式");
                    
                    // 回退到单租户模式（默认启用）
                    TenantContextHolder.clearTenantId();
                    log.warn("已回退到单租户模式，请检查系统配置");
                }
                
                // 重置错误计数的时机
                if (currentCount % DEFAULT_ERROR_THRESHOLD == 0) {
                    resetErrorCountWithDelay();
                }
                
                return fallbackMode.get();
            }
            
            @Override
            public boolean isFallbackMode() {
                return fallbackMode.get();
            }
            
            private void resetErrorCountWithDelay() {
                new Thread(() -> {
                    try {
                        Thread.sleep(DEFAULT_RECOVERY_TIMEOUT);
                        errorCount.set(0);
                        if (fallbackMode.get()) {
                            log.info("尝试恢复正常模式");
                            fallbackMode.set(false);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            }
        };
    }
    
    // 移除重复的TenantFeatureFallback Bean定义，使用已有的@Component实现
    // TenantFeatureFallback已在com.ruoyi.saas.monitoring包中作为@Component实现
}
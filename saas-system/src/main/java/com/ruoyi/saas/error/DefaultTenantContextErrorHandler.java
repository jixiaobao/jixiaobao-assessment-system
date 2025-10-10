package com.ruoyi.saas.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import com.ruoyi.saas.context.TenantContextHolder;

/**
 * 默认的租户上下文错误处理器实现
 */
@Component
public class DefaultTenantContextErrorHandler implements TenantContextErrorHandler {
    
    private static final Logger log = LoggerFactory.getLogger(DefaultTenantContextErrorHandler.class);
    
    @Value("${saas.fallback.error-threshold:5}")
    private int errorThreshold;
    
    @Value("${saas.fallback.fallback-to-single-tenant:false}")
    private boolean fallbackToSingleTenant;
    
    private AtomicInteger errorCount = new AtomicInteger(0);
    private AtomicBoolean fallbackMode = new AtomicBoolean(false);
    
    @Override
    public boolean handleTenantContextError(Exception e) {
        log.error("租户上下文错误: {}", e.getMessage());
        
        // 增加错误计数
        int currentCount = errorCount.incrementAndGet();
        
        // 检查是否达到错误阈值
        if (currentCount >= errorThreshold) {
            fallbackMode.set(true);
            log.warn("达到错误阈值，进入租户降级模式");
            
            if (fallbackToSingleTenant) {
                // 回退到单租户模式
                TenantContextHolder.clear();
                log.warn("已回退到单租户模式，请检查系统配置");
            }
        }
        
        // 30秒后重置错误计数
        if (currentCount % errorThreshold == 0) {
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
                Thread.sleep(30000);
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
}
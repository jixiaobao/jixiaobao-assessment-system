package com.ruoyi.saas.context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

/**
 * 租户感知的线程池执行器
 * 确保在多线程环境下正确传递和清理租户上下文
 */
public class TenantAwareThreadPoolTaskExecutor extends ThreadPoolTaskExecutor {

    private static final Logger log = LoggerFactory.getLogger(TenantAwareThreadPoolTaskExecutor.class);

    @Override
    public void execute(Runnable task) {
        // 获取当前线程的租户上下文
        final String tenantId = TenantContextHolder.getCurrentTenantId();
        
        if (log.isDebugEnabled()) {
            log.debug("准备执行任务，捕获当前线程租户ID: {}", tenantId);
        }
        
        // 包装任务，确保在子线程中也能保持租户上下文
        super.execute(() -> {
            try {
                // 设置租户上下文到子线程
                if (tenantId != null) {
                    TenantContextHolder.setTenantId(tenantId);
                    if (log.isDebugEnabled()) {
                        log.debug("子线程已设置租户ID: {}", tenantId);
                    }
                }
                // 执行原始任务
                task.run();
            } catch (Exception e) {
                log.error("执行租户感知任务时发生异常: {}", e.getMessage(), e);
                throw e;
            } finally {
                // 任务完成后清理租户上下文，防止内存泄漏
                TenantContextHolder.clear();
                if (log.isDebugEnabled()) {
                    log.debug("子线程租户上下文已清理");
                }
            }
        });
    }

    @Override
    public <T> Future<T> submit(Callable<T> task) {
        // 获取当前线程的租户上下文
        final String tenantId = TenantContextHolder.getCurrentTenantId();
        
        if (log.isDebugEnabled()) {
            log.debug("准备提交Callable任务，捕获当前线程租户ID: {}", tenantId);
        }
        
        // 包装Callable任务
        Callable<T> tenantAwareTask = () -> {
            try {
                // 设置租户上下文到子线程
                if (tenantId != null) {
                    TenantContextHolder.setTenantId(tenantId);
                    if (log.isDebugEnabled()) {
                        log.debug("Callable子线程已设置租户ID: {}", tenantId);
                    }
                }
                // 执行原始任务
                return task.call();
            } catch (Exception e) {
                log.error("执行租户感知Callable任务时发生异常: {}", e.getMessage(), e);
                throw e;
            } finally {
                // 任务完成后清理租户上下文
                TenantContextHolder.clear();
                if (log.isDebugEnabled()) {
                    log.debug("Callable子线程租户上下文已清理");
                }
            }
        };
        
        return super.submit(tenantAwareTask);
    }

    @Override
    public Future<?> submit(Runnable task) {
        // 获取当前线程的租户上下文
        final String tenantId = TenantContextHolder.getCurrentTenantId();
        
        if (log.isDebugEnabled()) {
            log.debug("准备提交Runnable任务，捕获当前线程租户ID: {}", tenantId);
        }
        
        // 包装Runnable任务
        Runnable tenantAwareTask = () -> {
            try {
                // 设置租户上下文到子线程
                if (tenantId != null) {
                    TenantContextHolder.setTenantId(tenantId);
                    if (log.isDebugEnabled()) {
                        log.debug("Runnable子线程已设置租户ID: {}", tenantId);
                    }
                }
                // 执行原始任务
                task.run();
            } catch (Exception e) {
                log.error("执行租户感知Runnable任务时发生异常: {}", e.getMessage(), e);
                throw e;
            } finally {
                // 任务完成后清理租户上下文
                TenantContextHolder.clear();
                if (log.isDebugEnabled()) {
                    log.debug("Runnable子线程租户上下文已清理");
                }
            }
        };
        
        return super.submit(tenantAwareTask);
    }
}
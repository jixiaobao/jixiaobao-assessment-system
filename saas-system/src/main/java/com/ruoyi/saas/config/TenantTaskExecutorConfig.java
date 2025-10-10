package com.ruoyi.saas.config;

import com.ruoyi.saas.context.TenantAwareThreadPoolTaskExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 租户感知的任务执行器配置
 * 将TenantAwareThreadPoolTaskExecutor配置为Spring默认的任务执行器
 * 确保在异步任务中正确传递和清理租户上下文
 */
@Configuration
@EnableAsync
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true", matchIfMissing = true)
public class TenantTaskExecutorConfig {

    private static final Logger log = LoggerFactory.getLogger(TenantTaskExecutorConfig.class);

    /**
     * 创建租户感知的任务执行器
     * 使用@Primary确保这是Spring容器中优先使用的任务执行器
     * @return 租户感知的线程池任务执行器
     */
    @Bean(name = "taskExecutor")
    @Primary
    public TaskExecutor tenantAwareTaskExecutor() {
        log.info("配置租户感知的任务执行器作为默认执行器");
        
        TenantAwareThreadPoolTaskExecutor executor = new TenantAwareThreadPoolTaskExecutor();
        
        // 核心线程数
        executor.setCorePoolSize(10);
        // 最大线程数
        executor.setMaxPoolSize(50);
        // 队列容量
        executor.setQueueCapacity(100);
        // 线程名称前缀
        executor.setThreadNamePrefix("tenant-aware-");
        // 线程存活时间（秒）
        executor.setKeepAliveSeconds(60);
        // 是否允许核心线程超时
        executor.setAllowCoreThreadTimeOut(true);
        
        // 初始化执行器
        executor.initialize();
        
        return executor;
    }

    /**
     * 创建租户感知的异步任务执行器（专门用于异步方法）
     * @return 租户感知的线程池任务执行器
     */
    @Bean(name = "asyncTenantTaskExecutor")
    public ThreadPoolTaskExecutor asyncTenantTaskExecutor() {
        log.info("配置租户感知的异步任务执行器");
        
        TenantAwareThreadPoolTaskExecutor executor = new TenantAwareThreadPoolTaskExecutor();
        
        // 配置参数
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("async-tenant-");
        executor.setKeepAliveSeconds(30);
        
        // 初始化执行器
        executor.initialize();
        
        return executor;
    }

    /**
     * 创建一个用于批处理的租户感知任务执行器
     * @return 租户感知的线程池任务执行器
     */
    @Bean(name = "batchTenantTaskExecutor")
    public ThreadPoolTaskExecutor batchTenantTaskExecutor() {
        log.info("配置租户感知的批处理任务执行器");
        
        TenantAwareThreadPoolTaskExecutor executor = new TenantAwareThreadPoolTaskExecutor();
        
        // 批处理任务通常需要更多的线程但较小的队列
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(100);
        executor.setQueueCapacity(20);
        executor.setThreadNamePrefix("batch-tenant-");
        executor.setKeepAliveSeconds(120);
        
        // 初始化执行器
        executor.initialize();
        
        return executor;
    }
}
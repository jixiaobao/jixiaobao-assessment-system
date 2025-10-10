package com.ruoyi.saas.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.io.File;

/**
 * 租户备份配置类
 * 配置备份相关的Bean和参数设置
 */
@Configuration
@EnableConfigurationProperties(TenantBackupProperties.class)
public class TenantBackupConfig {
    
    @Bean(name = "backupTaskExecutor")
    public ThreadPoolTaskExecutor backupTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("backup-task-");
        executor.setRejectedExecutionHandler((r, executor1) -> {
            throw new RuntimeException("Backup task rejected: too many concurrent backups");
        });
        executor.initialize();
        return executor;
    }
    
    /**
     * 初始化备份目录
     */
    @Bean
    public boolean initializeBackupDirectory(TenantBackupProperties properties) {
        String basePath = properties.getBasePath();
        File dir = new File(basePath);
        if (!dir.exists()) {
            return dir.mkdirs();
        }
        return true;
    }
}
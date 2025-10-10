package com.ruoyi.saas.quartz;

import com.ruoyi.saas.compliance.BackupPolicy;
import com.ruoyi.saas.compliance.BackupPolicyRepository;
import com.ruoyi.saas.service.ITenantBackupService;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Collections;
import java.util.Optional;

/**
 * 租户自动备份定时任务
 * 定期检查需要备份的租户并执行备份操作
 */
public class TenantAutoBackupJob extends QuartzJobBean {
    private static final Logger logger = LoggerFactory.getLogger(TenantAutoBackupJob.class);
    
    @Autowired
    private ITenantBackupService backupService;
    
    @Autowired
    private BackupPolicyRepository policyRepository;
    
    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        logger.info("Starting tenant auto backup job");
        
        try {
            // 获取所有租户的备份策略
            // 注意：这里需要根据实际的Repository实现来获取所有需要备份的租户
            // 为了演示，我们假设有一个方法可以获取所有需要备份的租户ID
            List<String> tenantIds = getAllTenantsWithBackupEnabled();
            
            for (String tenantId : tenantIds) {
                try {
                    // 获取租户的备份策略
                    Optional<BackupPolicy> policyOpt = policyRepository.getPolicyByTenantId(tenantId);
                    if (policyOpt.isPresent()) {
                        BackupPolicy policy = policyOpt.get();
                        
                        // 检查是否需要执行备份
                        if (policy.isEnabled() && shouldPerformBackup(policy)) {
                            logger.info("Performing auto backup for tenant: {}", tenantId);
                            backupService.performAutoBackup(tenantId);
                        }
                    }
                } catch (Exception e) {
                    logger.error("Failed to process auto backup for tenant: {}", tenantId, e);
                }
            }
            
            // 清理过期备份
            logger.info("Cleaning up expired backups");
            int cleanedCount = backupService.cleanupExpiredBackups();
            logger.info("Cleaned up {} expired backups", cleanedCount);
            
        } catch (Exception e) {
            logger.error("Auto backup job failed", e);
            throw new JobExecutionException("Auto backup job failed", e);
        }
        
        logger.info("Tenant auto backup job completed");
    }
    
    /**
     * 判断是否应该执行备份
     */
    private boolean shouldPerformBackup(BackupPolicy policy) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextBackupTime = policy.getNextBackupTime();
        
        return nextBackupTime != null && now.isAfter(nextBackupTime);
    }
    
    /**
     * 获取所有启用了备份的租户ID
     * 注意：在实际实现中，应该从租户管理服务或数据库中获取
     */
    private List<String> getAllTenantsWithBackupEnabled() {
        // 应该从租户管理服务或数据库中获取
        // 注意：这是临时实现，仅为了代码不抛出异常
        logger.warn("Temporary placeholder implementation for getAllTenantsWithBackupEnabled - should be implemented with real tenant data source");
        // 在实际生产环境中，需要查询租户管理服务获取所有已启用备份的租户ID
        return Collections.emptyList();
    }
}
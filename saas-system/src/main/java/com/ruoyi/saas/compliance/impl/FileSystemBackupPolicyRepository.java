package com.ruoyi.saas.compliance.impl;

import com.ruoyi.saas.compliance.BackupPolicy;
import com.ruoyi.saas.compliance.BackupPolicyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 文件系统备份策略仓库实现
 * 基于内存的简单实现，用于演示目的
 */
@Repository
public class FileSystemBackupPolicyRepository implements BackupPolicyRepository {
    private static final Logger logger = LoggerFactory.getLogger(FileSystemBackupPolicyRepository.class);
    
    // 使用内存存储备份策略（实际应用中应使用数据库）
    private final Map<String, BackupPolicy> policies = new ConcurrentHashMap<>();
    private final Map<String, String> tenantPolicyMap = new ConcurrentHashMap<>(); // tenantId -> policyId
    
    @Override
    public boolean savePolicy(BackupPolicy policy) {
        try {
            if (policy.getId() == null) {
                policy.setId(UUID.randomUUID().toString());
            }
            
            policies.put(policy.getId(), policy);
            tenantPolicyMap.put(policy.getTenantId(), policy.getId());
            
            logger.info("Saved backup policy for tenant: {}", policy.getTenantId());
            return true;
        } catch (Exception e) {
            logger.error("Failed to save backup policy", e);
            return false;
        }
    }
    
    @Override
    public boolean updatePolicy(BackupPolicy policy) {
        if (!policies.containsKey(policy.getId())) {
            logger.warn("Backup policy not found for update: {}", policy.getId());
            return false;
        }
        
        try {
            policies.put(policy.getId(), policy);
            tenantPolicyMap.put(policy.getTenantId(), policy.getId());
            
            logger.info("Updated backup policy for tenant: {}", policy.getTenantId());
            return true;
        } catch (Exception e) {
            logger.error("Failed to update backup policy", e);
            return false;
        }
    }
    
    @Override
    public Optional<BackupPolicy> getPolicyByTenantId(String tenantId) {
        String policyId = tenantPolicyMap.get(tenantId);
        if (policyId != null) {
            return Optional.ofNullable(policies.get(policyId));
        }
        return Optional.empty();
    }
    
    @Override
    public boolean deletePolicyByTenantId(String tenantId) {
        String policyId = tenantPolicyMap.remove(tenantId);
        if (policyId != null && policies.remove(policyId) != null) {
            logger.info("Deleted backup policy for tenant: {}", tenantId);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean updateNextBackupTime(String tenantId, LocalDateTime nextBackupTime) {
        Optional<BackupPolicy> policyOpt = getPolicyByTenantId(tenantId);
        if (policyOpt.isPresent()) {
            BackupPolicy policy = policyOpt.get();
            policy.setNextBackupTime(nextBackupTime);
            return updatePolicy(policy);
        }
        return false;
    }
    
    @Override
    public boolean enablePolicy(String tenantId, boolean enabled) {
        Optional<BackupPolicy> policyOpt = getPolicyByTenantId(tenantId);
        if (policyOpt.isPresent()) {
            BackupPolicy policy = policyOpt.get();
            policy.setEnabled(enabled);
            return updatePolicy(policy);
        }
        return false;
    }
}
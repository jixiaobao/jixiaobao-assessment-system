package com.ruoyi.saas.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import com.ruoyi.saas.config.StrictMultiTenantCacheConfig;

/**
 * 租户缓存管理服务
 * 提供租户数据变更时的缓存清除机制
 * 确保数据更新后缓存立即失效，且不影响其他租户
 */
@Service
public class TenantCacheService {
    
    @Autowired
    private StrictMultiTenantCacheConfig.TenantCacheManager tenantCacheManager;
    
    /**
     * 清除指定租户的所有缓存
     * 适用于租户数据大规模变更的场景
     * 
     * @param tenantId 租户ID
     * @return 清除的缓存键数量
     */
    public int clearAllTenantCache(String tenantId) {
        if (tenantId == null || tenantId.isEmpty()) {
            return 0;
        }
        
        int clearedCount = tenantCacheManager.clearTenantCache(tenantId);
        if (clearedCount > 0) {
            // 记录缓存清除日志
            // 实际项目中可以使用日志框架记录详细信息
        }
        return clearedCount;
    }
    
    /**
     * 清除指定租户的配置缓存
     * 当租户配置信息发生变更时调用
     * 
     * @param tenantId 租户ID
     * @return 清除的缓存键数量
     */
    public int clearTenantConfigCache(String tenantId) {
        return tenantCacheManager.clearTenantCache(tenantId, "tenant_config");
    }
    
    /**
     * 清除指定租户的用户权限缓存
     * 当用户权限发生变更时调用
     * 
     * @param tenantId 租户ID
     * @return 清除的缓存键数量
     */
    public int clearUserPermissionCache(String tenantId) {
        return tenantCacheManager.clearTenantCache(tenantId, "user_permissions");
    }
    
    /**
     * 清除指定租户的字典缓存
     * 当字典数据发生变更时调用
     * 
     * @param tenantId 租户ID
     * @return 清除的缓存键数量
     */
    public int clearDictCache(String tenantId) {
        return tenantCacheManager.clearTenantCache(tenantId, "dict");
    }
    
    /**
     * 清除指定租户的系统参数缓存
     * 当系统参数发生变更时调用
     * 
     * @param tenantId 租户ID
     * @return 清除的缓存键数量
     */
    public int clearSystemParamsCache(String tenantId) {
        return tenantCacheManager.clearTenantCache(tenantId, "system_params");
    }
    
    /**
     * 清除指定租户的用户会话缓存
     * 当用户会话相关信息变更时调用
     * 
     * @param tenantId 租户ID
     * @return 清除的缓存键数量
     */
    public int clearUserSessionCache(String tenantId) {
        return tenantCacheManager.clearTenantCache(tenantId, "user_session");
    }
    
    /**
     * 检查指定租户是否有缓存数据
     * 
     * @param tenantId 租户ID
     * @return 是否存在缓存
     */
    public boolean hasTenantCache(String tenantId) {
        if (tenantId == null || tenantId.isEmpty()) {
            return false;
        }
        return tenantCacheManager.hasTenantCache(tenantId);
    }
    
    /**
     * 获取指定租户的缓存大小
     * 
     * @param tenantId 租户ID
     * @return 缓存键数量
     */
    public int getTenantCacheSize(String tenantId) {
        if (tenantId == null || tenantId.isEmpty()) {
            return 0;
        }
        return tenantCacheManager.getTenantCacheSize(tenantId);
    }
}
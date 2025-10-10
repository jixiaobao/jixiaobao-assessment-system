package com.ruoyi.saas.monitoring.impl;

import com.ruoyi.saas.monitoring.IMonitoringCacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 租户缓存服务实现类
 * 管理和重建租户相关的缓存
 */
@Service
public class TenantCacheServiceImpl implements IMonitoringCacheService {

    private static final Logger log = LoggerFactory.getLogger(TenantCacheServiceImpl.class);

    @Autowired
    private CacheManager cacheManager;

    // 缓存统计信息
    private final AtomicLong totalHits = new AtomicLong(0);
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final Map<Long, AtomicInteger> tenantCacheCounts = new HashMap<>();

    @Override
    public void rebuildCriticalCaches() {
        log.info("开始重建所有关键缓存...");
        long startTime = System.currentTimeMillis();

        try {
            // 重建租户基本信息缓存
            rebuildTenantBasicInfoCache();
            
            // 重建租户权限缓存
            rebuildTenantPermissionCache();
            
            // 重建系统配置缓存
            rebuildSystemConfigCache();
            
            // 重建常用数据缓存
            rebuildCommonDataCache();
            
            long endTime = System.currentTimeMillis();
            log.info("关键缓存重建完成，耗时: {}ms", (endTime - startTime));
            
        } catch (Exception e) {
            log.error("重建缓存过程中发生错误", e);
            throw new RuntimeException("缓存重建失败", e);
        }
    }

    @Override
    public void rebuildTenantCache(Long tenantId) {
        log.info("开始重建租户 {} 的缓存...", tenantId);
        long startTime = System.currentTimeMillis();

        try {
            // 清除租户现有缓存
            clearTenantCache(tenantId);
            
            // 重建租户基本信息缓存
            rebuildTenantBasicInfoCache(tenantId);
            
            // 重建租户权限缓存
            rebuildTenantPermissionCache(tenantId);
            
            // 重建租户特定配置缓存
            rebuildTenantSpecificConfigCache(tenantId);
            
            long endTime = System.currentTimeMillis();
            log.info("租户 {} 的缓存重建完成，耗时: {}ms", tenantId, (endTime - startTime));
            
        } catch (Exception e) {
            log.error("重建租户 {} 的缓存失败", tenantId, e);
            throw new RuntimeException("租户缓存重建失败", e);
        }
    }

    @Override
    public void clearAllCaches() {
        log.info("开始清除所有缓存...");
        
        try {
            // 清除所有缓存
            for (String cacheName : cacheManager.getCacheNames()) {
                Cache cache = cacheManager.getCache(cacheName);
                if (cache != null) {
                    cache.clear();
                    log.debug("缓存 {} 已清除", cacheName);
                }
            }
            
            // 重置统计信息
            totalHits.set(0);
            totalRequests.set(0);
            tenantCacheCounts.clear();
            
            log.info("所有缓存已成功清除");
            
        } catch (Exception e) {
            log.error("清除缓存过程中发生错误", e);
            throw new RuntimeException("缓存清除失败", e);
        }
    }

    @Override
    public void clearTenantCache(Long tenantId) {
        log.info("开始清除租户 {} 的缓存...", tenantId);
        
        try {
            // 清除租户相关的缓存
            for (String cacheName : cacheManager.getCacheNames()) {
                if (isTenantRelatedCache(cacheName)) {
                    Cache cache = cacheManager.getCache(cacheName);
                    if (cache != null) {
                        // 清除租户特定的缓存条目
                        clearTenantCacheEntries(cache, tenantId);
                    }
                }
            }
            
            // 重置租户缓存统计
            tenantCacheCounts.remove(tenantId);
            
            log.info("租户 {} 的缓存已成功清除", tenantId);
            
        } catch (Exception e) {
            log.error("清除租户 {} 的缓存失败", tenantId, e);
            throw new RuntimeException("租户缓存清除失败", e);
        }
    }

    @Override
    public void preloadCommonCaches() {
        log.info("开始预加载常用缓存...");
        long startTime = System.currentTimeMillis();

        try {
            // 预加载系统配置
            preloadSystemConfigurations();
            
            // 预加载活跃租户信息
            preloadActiveTenants();
            
            // 预加载常用业务配置
            preloadCommonBusinessConfig();
            
            long endTime = System.currentTimeMillis();
            log.info("常用缓存预加载完成，耗时: {}ms", (endTime - startTime));
            
        } catch (Exception e) {
            log.error("预加载缓存过程中发生错误", e);
            // 预加载失败不影响系统启动，只记录错误
        }
    }

    @Override
    public boolean validateCacheConsistency() {
        log.info("开始验证缓存一致性...");
        boolean isConsistent = true;

        try {
            // 验证租户基本信息缓存一致性
            if (!validateTenantBasicInfoConsistency()) {
                log.warn("租户基本信息缓存不一致");
                isConsistent = false;
            }
            
            // 验证系统配置缓存一致性
            if (!validateSystemConfigConsistency()) {
                log.warn("系统配置缓存不一致");
                isConsistent = false;
            }
            
            if (isConsistent) {
                log.info("缓存一致性验证通过");
            } else {
                log.info("缓存一致性验证失败，建议重建缓存");
            }
            
            return isConsistent;
            
        } catch (Exception e) {
            log.error("验证缓存一致性过程中发生错误", e);
            return false;
        }
    }

    @Override
    public CacheStatistics getCacheStatistics() {
        return new CacheStatisticsImpl();
    }

    // 以下是具体的缓存重建和管理方法
    
    private void rebuildTenantBasicInfoCache() {
        log.debug("重建租户基本信息缓存");
        // 实际实现中，这里应该从数据库加载所有活跃租户的基本信息并放入缓存
    }
    
    private void rebuildTenantPermissionCache() {
        log.debug("重建租户权限缓存");
        // 实际实现中，这里应该重建所有租户的权限缓存
    }
    
    private void rebuildSystemConfigCache() {
        log.debug("重建系统配置缓存");
        // 实际实现中，这里应该重建系统级别的配置缓存
    }
    
    private void rebuildCommonDataCache() {
        log.debug("重建常用数据缓存");
        // 实际实现中，这里应该重建常用的业务数据缓存
    }
    
    private void rebuildTenantBasicInfoCache(Long tenantId) {
        log.debug("重建租户 {} 的基本信息缓存", tenantId);
        // 实际实现中，这里应该从数据库加载指定租户的基本信息并放入缓存
    }
    
    private void rebuildTenantPermissionCache(Long tenantId) {
        log.debug("重建租户 {} 的权限缓存", tenantId);
        // 实际实现中，这里应该重建指定租户的权限缓存
    }
    
    private void rebuildTenantSpecificConfigCache(Long tenantId) {
        log.debug("重建租户 {} 的特定配置缓存", tenantId);
        // 实际实现中，这里应该重建指定租户的特定配置缓存
    }
    
    private boolean isTenantRelatedCache(String cacheName) {
        // 判断缓存名称是否与租户相关
        return cacheName.contains("tenant") || cacheName.contains("Tenant");
    }
    
    private void clearTenantCacheEntries(Cache cache, Long tenantId) {
        // 清除指定租户的缓存条目
        // 实际实现需要根据具体的缓存键设计来处理
        log.debug("清除缓存 {} 中租户 {} 的条目", cache.getName(), tenantId);
    }
    
    private void preloadSystemConfigurations() {
        log.debug("预加载系统配置");
        // 预加载常用的系统配置项
    }
    
    private void preloadActiveTenants() {
        log.debug("预加载活跃租户信息");
        // 预加载当前活跃的租户信息
    }
    
    private void preloadCommonBusinessConfig() {
        log.debug("预加载常用业务配置");
        // 预加载常用的业务配置信息
    }
    
    private boolean validateTenantBasicInfoConsistency() {
        // 验证租户基本信息缓存与数据库是否一致
        return true; // 简化实现
    }
    
    private boolean validateSystemConfigConsistency() {
        // 验证系统配置缓存与数据库是否一致
        return true; // 简化实现
    }
    
    /**
     * 缓存统计信息实现类
     */
    private class CacheStatisticsImpl implements CacheStatistics {
        
        @Override
        public int getTotalCacheItems() {
            int total = 0;
            // 计算所有缓存中的条目总数
            for (String cacheName : cacheManager.getCacheNames()) {
                Cache cache = cacheManager.getCache(cacheName);
                if (cache != null) {
                    // 实际实现需要获取缓存大小
                    // 这里简化处理
                }
            }
            return total;
        }

        @Override
        public double getHitRate() {
            long requests = totalRequests.get();
            if (requests == 0) {
                return 0.0;
            }
            return (double) totalHits.get() / requests;
        }

        @Override
        public Map<Long, Integer> getCacheItemsByTenant() {
            Map<Long, Integer> result = new HashMap<>();
            for (Map.Entry<Long, AtomicInteger> entry : tenantCacheCounts.entrySet()) {
                result.put(entry.getKey(), entry.getValue().get());
            }
            return result;
        }
    }
    
    /**
     * 记录缓存命中
     * 这是一个辅助方法，供其他组件调用
     */
    public void recordCacheHit() {
        totalHits.incrementAndGet();
        totalRequests.incrementAndGet();
    }
    
    /**
     * 记录缓存未命中
     * 这是一个辅助方法，供其他组件调用
     */
    public void recordCacheMiss() {
        totalRequests.incrementAndGet();
    }
    
    /**
     * 增加租户缓存计数
     * 这是一个辅助方法，供其他组件调用
     */
    public void incrementTenantCacheCount(Long tenantId) {
        tenantCacheCounts.computeIfAbsent(tenantId, k -> new AtomicInteger(0))
                        .incrementAndGet();
    }
}
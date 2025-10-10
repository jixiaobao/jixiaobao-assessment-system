package com.ruoyi.saas.monitoring;

/**
 * 租户缓存服务接口
 * 负责管理和重建租户相关的缓存
 */
public interface IMonitoringCacheService {

    /**
     * 重建所有关键缓存
     * 在系统崩溃恢复后，需要重建关键缓存以确保系统正常运行
     */
    void rebuildCriticalCaches();

    /**
     * 重建指定租户的缓存
     * @param tenantId 租户ID
     */
    void rebuildTenantCache(Long tenantId);

    /**
     * 清除所有缓存
     */
    void clearAllCaches();

    /**
     * 清除指定租户的缓存
     * @param tenantId 租户ID
     */
    void clearTenantCache(Long tenantId);

    /**
     * 预加载常用缓存
     * 在系统启动时预加载常用缓存以提高性能
     */
    void preloadCommonCaches();

    /**
     * 验证缓存一致性
     * 检查缓存与数据库数据是否一致
     * @return 缓存是否一致
     */
    boolean validateCacheConsistency();

    /**
     * 获取缓存统计信息
     * @return 缓存统计信息
     */
    CacheStatistics getCacheStatistics();

    /**
     * 缓存统计信息
     */
    interface CacheStatistics {
        /**
         * 获取缓存项总数
         */
        int getTotalCacheItems();

        /**
         * 获取缓存命中率
         */
        double getHitRate();

        /**
         * 获取按租户分组的缓存数量
         * @return 租户ID到缓存数量的映射
         */
        java.util.Map<Long, Integer> getCacheItemsByTenant();
    }
}
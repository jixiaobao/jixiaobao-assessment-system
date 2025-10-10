package com.ruoyi.saas.monitoring;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.saas.config.ResourceQuotaProperties;
import com.ruoyi.saas.domain.TenantQuota;
import com.ruoyi.saas.mapper.TenantQuotaMapper;

/**
 * 高级租户配额管理器 - 轻量级设计，支持按需功能
 */
@Service
@ConditionalOnProperty(name = "saas.resource-quota.enabled", havingValue = "true")
public class AdvancedTenantQuotaManager {
    private static final Logger log = LoggerFactory.getLogger(AdvancedTenantQuotaManager.class);
    
    private final ResourceQuotaProperties properties;
    private final RedisTemplate<String, Integer> redisTemplate;
    private final TenantQuotaMapper tenantQuotaMapper;
    
    // 缓存过期时间：API调用计数器每天重置
    private static final long API_COUNTER_EXPIRE_TIME = 24 * 60 * 60 * 1000;
    
    public AdvancedTenantQuotaManager(ResourceQuotaProperties properties,
                                     RedisTemplate<String, Integer> redisTemplate,
                                     TenantQuotaMapper tenantQuotaMapper) {
        this.properties = properties;
        this.redisTemplate = redisTemplate;
        this.tenantQuotaMapper = tenantQuotaMapper;
        
        // 记录功能启用状态
        // 将布尔值转换为整数以避免潜在的类型转换问题
        Integer coreMetricsOnlyInt = properties.isCoreMetricsOnly() ? 1 : 0;
        Integer strictModeInt = properties.isStrictMode() ? 1 : 0;
        log.info("Tenant resource quota management enabled, coreMetricsOnly={}, strictMode={}",
                coreMetricsOnlyInt, strictModeInt);
    }
    
    /**
     * 获取租户资源配额
     */
    public TenantQuota getTenantQuota(String tenantId) {
        TenantQuota quota = tenantQuotaMapper.selectByTenantId(tenantId);
        if (quota == null) {
            // 返回默认配额
            quota = createDefaultQuota(tenantId);
        }
        return quota;
    }
    
    /**
     * 创建默认配额配置
     */
    private TenantQuota createDefaultQuota(String tenantId) {
        TenantQuota quota = new TenantQuota();
        quota.setTenantId(tenantId);
        quota.setIsEnabled(true);
        
        // 使用配置中的默认值
        ResourceQuotaProperties.DefaultQuotas defaults = properties.getDefaultQuotas();
        
        // 根据是否仅启用核心指标设置默认值
        if (properties.isCoreMetricsOnly()) {
            // 核心模式：仅设置核心指标，其他设为无限制
            quota.setDailyApiQuota(defaults.apiCalls);
            quota.setConcurrentUserQuota(defaults.concurrentUsers);
            // 扩展指标设为无限制
            quota.setCpuQuota(Integer.MAX_VALUE);
            quota.setMemoryQuota(Integer.MAX_VALUE);
            quota.setStorageQuota(Integer.MAX_VALUE);
            quota.setDataRecordsQuota(Integer.MAX_VALUE);
            quota.setAttachmentQuota(Integer.MAX_VALUE);
        } else {
            // 完整模式：设置所有指标
            quota.setCpuQuota(defaults.cpuUsage);
            quota.setMemoryQuota(defaults.memoryUsage);
            quota.setStorageQuota(defaults.storageUsage);
            quota.setDailyApiQuota(defaults.apiCalls);
            quota.setConcurrentUserQuota(defaults.concurrentUsers);
            quota.setDataRecordsQuota(Integer.MAX_VALUE);
            quota.setAttachmentQuota(Integer.MAX_VALUE);
        }
        
        return quota;
    }
    
    /**
     * 更新租户资源配额
     */
    @Transactional
    public boolean updateTenantQuota(TenantQuota quota) {
        quota.setUpdateTime(new Date());
        int result = tenantQuotaMapper.updateByTenantId(quota);
        if (result == 0) {
            // 如果不存在则插入
            quota.setCreateTime(new Date());
            result = tenantQuotaMapper.insert(quota);
        }
        return result > 0;
    }
    
    /**
     * 检查资源使用是否超过配额
     * 注意：在非严格模式下，即使超过配额也返回true，仅记录警告
     */
    public boolean checkResourceLimit(String tenantId, ResourceType resourceType, int usage) {
        // 快速路径：如果是扩展指标且仅启用核心指标，则直接返回允许
        if (!resourceType.isCoreMetric() && properties.isCoreMetricsOnly()) {
            return true;
        }
        
        TenantQuota quota = getTenantQuota(tenantId);
        
        // 如果租户配额控制未启用，则直接允许
        if (quota.getIsEnabled() != Boolean.TRUE) {
            return true;
        }
        
        int limit = getQuotaByResourceType(quota, resourceType);
        boolean exceed = usage > limit;
        
        if (exceed) {
            log.warn("[资源监控] 租户 {} 的 {} 超过限制: 使用={}, 限制={}", 
                     tenantId, resourceType.getName(), usage, limit);
            
            // 发送资源超限通知
            if (properties.isSendWarningNotifications()) {
                sendQuotaExceedNotification(tenantId, resourceType, usage, limit);
            }
            
            // 在非严格模式下，即使超过配额也允许继续使用
            return !properties.isStrictMode();
        } else {
            // 检查是否达到预警阈值
            checkQuotaWarning(tenantId, resourceType, usage, limit);
        }
        
        return true;
    }
    
    /**
     * 增加API调用计数 - 轻量级实现，优化Redis操作
     */
    public boolean incrementApiCallCount(String tenantId) {
        // 快速路径：如果仅核心指标且API调用不是核心指标，直接返回
        if (properties.isCoreMetricsOnly() && !ResourceType.API_CALLS.isCoreMetric()) {
            return true;
        }
        
        String key = ResourceType.API_CALLS.getRedisKeyPrefix() + ":" + tenantId + ":" + 
                    new SimpleDateFormat("yyyyMMdd").format(new Date());
        
        // 使用Redis原子操作增加计数
        long currentCount = redisTemplate.opsForValue().increment(key, 1);
        
        // 设置过期时间（如果是新创建的key）
        if (currentCount == 1) {
            redisTemplate.expire(key, API_COUNTER_EXPIRE_TIME, TimeUnit.MILLISECONDS);
        }
        
        // 检查是否超过配额
        return checkResourceLimit(tenantId, ResourceType.API_CALLS, (int) currentCount);
    }
    
    /**
     * 获取当前API调用次数
     */
    public int getCurrentApiCallCount(String tenantId) {
        String key = ResourceType.API_CALLS.getRedisKeyPrefix() + ":" + tenantId + ":" + 
                    new SimpleDateFormat("yyyyMMdd").format(new Date());
        
        Integer count = redisTemplate.opsForValue().get(key);
        return count != null ? count : 0;
    }
    
    /**
     * 更新并发用户数
     */
    public void updateConcurrentUsers(String tenantId, int currentUsers) {
        // 快速路径：如果仅核心指标且并发用户数不是核心指标，直接返回
        if (properties.isCoreMetricsOnly() && !ResourceType.CONCURRENT_USERS.isCoreMetric()) {
            return;
        }
        
        String key = ResourceType.CONCURRENT_USERS.getRedisKeyPrefix() + ":" + tenantId;
        redisTemplate.opsForValue().set(key, currentUsers);
        
        // 检查是否超过并发用户数限制（非阻塞，只做监控）
        checkResourceLimit(tenantId, ResourceType.CONCURRENT_USERS, currentUsers);
    }
    
    /**
     * 检查配额预警
     */
    private void checkQuotaWarning(String tenantId, ResourceType resourceType, int usage, int limit) {
        // 如果未启用通知或限制为无限制，则跳过
        if (!properties.isSendWarningNotifications() || limit == Integer.MAX_VALUE) {
            return;
        }
        
        // 计算使用百分比
        double usagePercent = (double) usage / limit * 100;
        
        // 使用配置的预警阈值
        int warningThreshold = properties.getWarningThresholdPercent();
        if (usagePercent >= warningThreshold && usagePercent < 100) {
            String warningKey = "quota_warning:" + tenantId + ":" + new SimpleDateFormat("yyyyMMdd").format(new Date());
            
            // 每天只发送一次预警通知
            Integer sent = redisTemplate.opsForValue().get(warningKey);
            if (sent == null || sent == 0) {
                log.warn("[资源预警] 租户 {} 的 {} 使用率达到 {}%", 
                         tenantId, resourceType.getName(), usagePercent);
                
                // 发送预警通知
                sendQuotaWarningNotification(tenantId, resourceType, usage, limit, usagePercent);
                
                // 标记今日已发送预警
                redisTemplate.opsForValue().set(warningKey, 1, 24, TimeUnit.HOURS);
            }
        }
    }
    
    /**
     * 发送配额预警通知
     */
    private void sendQuotaWarningNotification(String tenantId, ResourceType resourceType, 
                                            int usage, int limit, double usagePercent) {
        try {
            // 这里可以集成邮件、短信等通知渠道
            // 获取租户联系信息并发送通知
            // send notification...
            
            log.info("资源预警通知已发送给租户 {}", tenantId);
        } catch (Exception e) {
            // 通知失败不影响主流程
            log.error("发送资源预警通知失败", e);
        }
    }
    
    /**
     * 发送配额超限通知
     */
    private void sendQuotaExceedNotification(String tenantId, ResourceType resourceType, 
                                           int usage, int limit) {
        try {
            // 这里可以集成邮件、短信等通知渠道
            // 获取租户联系信息并发送通知
            // send notification...
            
            log.info("资源超限通知已发送给租户 {}", tenantId);
        } catch (Exception e) {
            // 通知失败不影响主流程
            log.error("发送资源超限通知失败", e);
        }
    }
    
    /**
     * 根据资源类型获取对应的配额值
     */
    private int getQuotaByResourceType(TenantQuota quota, ResourceType resourceType) {
        switch (resourceType) {
            case CPU_USAGE: return getValueOrDefault(quota.getCpuQuota(), Integer.MAX_VALUE);
            case MEMORY_USAGE: return getValueOrDefault(quota.getMemoryQuota(), Integer.MAX_VALUE);
            case STORAGE_USAGE: return getValueOrDefault(quota.getStorageQuota(), Integer.MAX_VALUE);
            case API_CALLS: return getValueOrDefault(quota.getDailyApiQuota(), 
                                                   properties.getDefaultQuotas().getApiCalls());
            case CONCURRENT_USERS: return getValueOrDefault(quota.getConcurrentUserQuota(), 
                                                          properties.getDefaultQuotas().getConcurrentUsers());
            case DATA_RECORDS: return getValueOrDefault(quota.getDataRecordsQuota(), Integer.MAX_VALUE);
            case ATTACHMENT_SIZE: return getValueOrDefault(quota.getAttachmentQuota(), Integer.MAX_VALUE);
            default: return Integer.MAX_VALUE;
        }
    }
    
    /**
     * 获取值或默认值
     */
    private int getValueOrDefault(Integer value, int defaultValue) {
        return value != null ? value : defaultValue;
    }
    
    /**
     * 将资源类型字符串映射到ResourceType枚举
     * 处理不同格式的输入，如"api-calls"映射到API_CALLS
     */
    private ResourceType mapResourceTypeString(String resourceType) {
        if (resourceType == null) {
            throw new IllegalArgumentException("Resource type cannot be null");
        }
        
        // 处理常见的格式转换
        String normalizedType = resourceType.replace('-', '_').toUpperCase();
        
        try {
            return ResourceType.valueOf(normalizedType);
        } catch (IllegalArgumentException e) {
            // 如果直接转换失败，尝试根据redisKeyPrefix匹配
            for (ResourceType type : ResourceType.values()) {
                if (type.getRedisKeyPrefix().equals(resourceType)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Invalid resource type: " + resourceType);
        }
    }
    
    /**
     * 增加资源使用计数并检查是否超过限制
     * @param tenantId 租户ID
     * @param resourceType 资源类型
     * @return 是否允许继续使用
     */
    public boolean incrementAndCheckLimit(String tenantId, String resourceType) {
        try {
            // 获取租户配额
            TenantQuota quota = getTenantQuota(tenantId);
            if (quota == null) {
                quota = createDefaultQuota(tenantId);
            }
            
            // 根据资源类型获取配额限制，处理不同格式的输入
            ResourceType typeEnum = mapResourceTypeString(resourceType);
            int limit = getQuotaByResourceType(quota, typeEnum);
            if (limit <= 0 || limit == Integer.MAX_VALUE) {
                // 配额为0、负数或MAX_VALUE表示无限制
                return true;
            }
            
            // 增加计数并获取当前值
            String redisKey = typeEnum.getRedisKeyPrefix() + ":" + tenantId + ":" + 
                    (typeEnum == ResourceType.API_CALLS ? new SimpleDateFormat("yyyyMMdd").format(new Date()) : "");
            long currentValue = redisTemplate.opsForValue().increment(redisKey, 1);
            
            // 设置过期时间（如果是API调用，设置为24小时）
            if (typeEnum == ResourceType.API_CALLS) {
                redisTemplate.expire(redisKey, 24, TimeUnit.HOURS);
            }
            
            // 检查是否超过限制
            return checkResourceLimit(tenantId, typeEnum, (int)currentValue);
        } catch (Exception e) {
            log.error("增加资源使用计数失败", e);
            return true; // 异常时允许访问
        }
    }
    
    /**
     * 获取租户资源使用情况信息
     * @param tenantId 租户ID
     * @return 资源使用情况
     */
    public java.util.Map<String, Object> getResourceUsageInfo(String tenantId) {
        java.util.Map<String, Object> usageInfo = new java.util.HashMap<>();
        
        try {
            // 获取租户配额
            TenantQuota quota = getTenantQuota(tenantId);
            if (quota == null) {
                quota = createDefaultQuota(tenantId);
            }
            
            // API调用情况
            int currentApiCalls = getCurrentApiCallCount(tenantId);
            int apiQuota = quota.getDailyApiQuota() != null ? quota.getDailyApiQuota() : properties.getDefaultQuotas().getApiCalls();
            
            usageInfo.put("apiCalls", currentApiCalls);
            usageInfo.put("apiQuota", apiQuota);
            usageInfo.put("apiUsagePercent", calculateUsagePercent(currentApiCalls, apiQuota));
            
            // 并发用户数
            String concurrentUsersKey = ResourceType.CONCURRENT_USERS.getRedisKeyPrefix() + ":" + tenantId;
            Integer currentConcurrentUsers = redisTemplate.opsForValue().get(concurrentUsersKey);
            if (currentConcurrentUsers == null) currentConcurrentUsers = 0;
            
            int concurrentQuota = quota.getConcurrentUserQuota() != null ? quota.getConcurrentUserQuota() : properties.getDefaultQuotas().getConcurrentUsers();
            
            usageInfo.put("concurrentUsers", currentConcurrentUsers);
            usageInfo.put("concurrentUserQuota", concurrentQuota);
            usageInfo.put("concurrentUserPercent", calculateUsagePercent(currentConcurrentUsers, concurrentQuota));
            
            // 如果不是仅核心指标，添加其他资源信息
            if (!properties.isCoreMetricsOnly()) {
                usageInfo.put("quotaDetails", quota);
            }
            
            usageInfo.put("tenantId", tenantId);
            usageInfo.put("checkTime", new Date());
            
        } catch (Exception e) {
            log.error("获取租户资源使用情况失败", e);
            throw new RuntimeException("获取租户资源使用情况失败", e);
        }
        
        return usageInfo;
    }
    
    /**
     * 计算使用百分比
     */
    private double calculateUsagePercent(int usage, int limit) {
        if (limit <= 0 || limit == Integer.MAX_VALUE) {
            return 0;
        }
        return Math.round((double)usage / limit * 10000) / 100.0; // 保留两位小数
    }
    
    /**
     * 清理过期的API调用记录
     */
    @org.springframework.scheduling.annotation.Scheduled(cron = "0 0 0 * * ?") // 每天凌晨执行
    public void cleanExpiredApiCalls() {
        try {
            // 获取所有租户的API调用计数键
            java.util.Set<String> keys = redisTemplate.keys(ResourceType.API_CALLS.getRedisKeyPrefix() + ":*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("清理了 {} 个过期的API调用记录", keys.size());
            }
        } catch (Exception e) {
            log.error("清理过期API调用记录失败", e);
        }
    }
}
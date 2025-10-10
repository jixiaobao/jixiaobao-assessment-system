package com.ruoyi.saas.monitoring;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 资源类型枚举 - 区分核心指标和扩展指标
 */
public enum ResourceType {
    // 核心指标 - 基础应用推荐使用
    API_CALLS("API调用次数", "次/天", "api_calls", true),
    CONCURRENT_USERS("并发用户数", "人", "concurrent_users", true),
    
    // 扩展指标 - 高级应用按需启用
    CPU_USAGE("CPU使用率", "百分比", "cpu_usage", false),
    MEMORY_USAGE("内存使用", "MB", "memory_usage", false),
    STORAGE_USAGE("存储空间", "MB", "storage_usage", false),
    DATA_RECORDS("数据记录数", "条", "data_records", false),
    ATTACHMENT_SIZE("附件总大小", "MB", "attachment_size", false);
    
    private final String name;
    private final String unit;
    private final String redisKeyPrefix;
    private final boolean isCoreMetric; // 是否为核心指标
    
    ResourceType(String name, String unit, String redisKeyPrefix, boolean isCoreMetric) {
        this.name = name;
        this.unit = unit;
        this.redisKeyPrefix = redisKeyPrefix;
        this.isCoreMetric = isCoreMetric;
    }
    
    // Getters
    public String getName() { return name; }
    public String getUnit() { return unit; }
    public String getRedisKeyPrefix() { return redisKeyPrefix; }
    public boolean isCoreMetric() { return isCoreMetric; }
    
    // 获取所有核心指标
    public static List<ResourceType> getCoreMetrics() {
        return Arrays.stream(values())
                    .filter(ResourceType::isCoreMetric)
                    .collect(Collectors.toList());
    }
}
package com.ruoyi.saas.model;

/**
 * 数据隔离模型枚举
 * 定义SaaS多租户系统中支持的数据隔离级别
 * 
 * @author ruoyi
 */
public enum DataIsolationModel {
    
    /**
     * 共享表模型
     * 所有租户共享同一个数据库和相同的表结构，通过tenant_id字段区分不同租户的数据
     * 优点：成本低，维护简单，扩展性好
     * 缺点：隔离性较差，可能存在跨租户数据泄露风险
     */
    SHARED_SCHEMA("SHARED_SCHEMA", "共享表模型", "所有租户共享同一个数据库和相同的表结构，通过tenant_id字段区分不同租户的数据"),
    
    /**
     * 独立Schema模型
     * 每个租户使用独立的数据库Schema，但共享同一个数据库实例
     * 优点：隔离性较好，一个租户的数据不会影响其他租户，维护相对简单
     * 缺点：数据库实例资源共享，可能存在资源竞争
     */
    SCHEMA_PER_TENANT("SCHEMA_PER_TENANT", "独立Schema模型", "每个租户使用独立的数据库Schema，但共享同一个数据库实例"),
    
    /**
     * 独立数据库模型
     * 每个租户拥有完全独立的数据库实例
     * 优点：隔离性最好，安全性高，资源隔离充分，便于单独备份和恢复
     * 缺点：成本最高，维护复杂，扩展性受数据库实例数量限制
     */
    DATABASE_PER_TENANT("DATABASE_PER_TENANT", "独立数据库模型", "每个租户拥有完全独立的数据库实例");
    
    private final String code;
    private final String name;
    private final String description;
    
    DataIsolationModel(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据code获取枚举值
     * @param code 代码
     * @return 对应的枚举值，如果不存在则返回null
     */
    public static DataIsolationModel getByCode(String code) {
        for (DataIsolationModel model : values()) {
            if (model.code.equals(code)) {
                return model;
            }
        }
        return null;
    }
    
    /**
     * 获取推荐的默认隔离模型
     * @return 默认隔离模型
     */
    public static DataIsolationModel getDefault() {
        return SHARED_SCHEMA;
    }
}
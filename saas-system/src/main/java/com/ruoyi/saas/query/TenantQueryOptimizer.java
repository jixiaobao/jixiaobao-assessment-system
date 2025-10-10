package com.ruoyi.saas.query;

import com.ruoyi.saas.config.SaasProperties;
import org.apache.ibatis.mapping.BoundSql;

/**
 * 租户查询优化器接口
 * 负责在多租户场景下优化SQL查询，提高查询性能
 * 
 * @author ruoyi
 */
public interface TenantQueryOptimizer {
    
    /**
     * 优化查询SQL
     * 
     * @param originalSql 原始SQL
     * @param tenantId 租户ID
     * @return 优化后的SQL
     */
    String optimizeQuery(String originalSql, String tenantId);
    
    /**
     * 检查并应用查询超时设置
     * 
     * @param boundSql BoundSql对象
     * @return 是否成功应用超时设置
     */
    boolean applyQueryTimeout(BoundSql boundSql);
    
    /**
     * 检查查询是否需要分页优化
     * 
     * @param sql SQL语句
     * @return 是否需要分页优化
     */
    boolean needsPaginationOptimization(String sql);
    
    /**
     * 优化分页查询
     * 
     * @param sql SQL语句
     * @param offset 偏移量
     * @param limit 限制数量
     * @param tenantId 租户ID
     * @return 优化后的分页SQL
     */
    String optimizePagination(String sql, int offset, int limit, String tenantId);
    
    /**
     * 设置性能配置
     * 
     * @param properties SaasProperties配置
     */
    void setPerformanceProperties(SaasProperties.Performance properties);
}
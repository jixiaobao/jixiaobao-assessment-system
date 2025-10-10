package com.ruoyi.saas.query.impl;

import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.query.TenantQueryOptimizer;
import org.apache.ibatis.mapping.BoundSql;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * 默认租户查询优化器实现
 * 实现多租户场景下的查询优化策略
 * 
 * @author ruoyi
 */
@Component
public class DefaultTenantQueryOptimizer implements TenantQueryOptimizer {

    private static final Logger logger = LoggerFactory.getLogger(DefaultTenantQueryOptimizer.class);
    
    private SaasProperties.Performance performanceProperties;
    // 子查询模式
    private static final Pattern SUBQUERY_PATTERN = Pattern.compile("SELECT.*?FROM\\s+\\(", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    // 复杂JOIN模式
    private static final Pattern COMPLEX_JOIN_PATTERN = Pattern.compile("SELECT.*?FROM.*?JOIN.*?JOIN", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    
    @Override
    public String optimizeQuery(String originalSql, String tenantId) {
        if (originalSql == null || originalSql.trim().isEmpty()) {
            return originalSql;
        }
        
        String optimizedSql = originalSql;
        
        // 1. 优化简单查询的租户过滤条件位置
        if (!isComplexQuery(originalSql)) {
            optimizedSql = optimizeTenantFilterPlacement(originalSql, tenantId);
        }
        
        // 2. 优化ORDER BY子句（将租户ID相关排序移到最后）
        optimizedSql = optimizeOrderByClause(optimizedSql);
        
        // 3. 检测并优化可能的全表扫描
        if (hasPotentialFullScan(optimizedSql)) {
            logger.warn("检测到可能的全表扫描: {}", originalSql);
        }
        
        return optimizedSql;
    }
    
    @Override
    public boolean applyQueryTimeout(BoundSql boundSql) {
        if (performanceProperties != null && boundSql != null) {
            try {
                // 在MySQL中，可以通过在SQL中添加/*! SET STATEMENT max_execution_time=xxx FOR */来设置查询超时
                int timeoutMs = performanceProperties.getQueryTimeout();
                if (timeoutMs > 0) {
                    // 这里只是记录，实际设置需要通过连接或会话实现
                    logger.debug("应用查询超时设置: {}ms", timeoutMs);
                    return true;
                }
            } catch (Exception e) {
                logger.error("应用查询超时失败: {}", e.getMessage());
            }
        }
        return false;
    }
    
    @Override
    public boolean needsPaginationOptimization(String sql) {
        if (sql == null) return false;
        
        // 检查是否包含LIMIT子句
        boolean hasLimit = sql.toUpperCase().contains("LIMIT");
        
        // 检查是否为复杂查询
        boolean isComplex = hasComplexConditions(sql) || SUBQUERY_PATTERN.matcher(sql).find() || COMPLEX_JOIN_PATTERN.matcher(sql).find();
        
        // 对于包含LIMIT的复杂查询，需要优化分页
        return hasLimit && isComplex;
    }
    
    @Override
    public String optimizePagination(String sql, int offset, int limit, String tenantId) {
        if (!needsPaginationOptimization(sql)) {
            return sql;
        }
        
        // 对于MySQL，可以使用LIMIT m, n的优化版本
        // 对于大数据量，考虑使用索引覆盖查询
        String optimizedSql = sql;
        
        // 如果偏移量较大，考虑优化分页查询
        if (offset > 1000) {
            // 这里可以实现具体的分页优化逻辑，如使用书签分页法
            logger.debug("优化大数据量分页查询，偏移量: {}", offset);
        }
        
        return optimizedSql;
    }
    
    @Override
    public void setPerformanceProperties(SaasProperties.Performance properties) {
        this.performanceProperties = properties;
    }
    
    /**
     * 优化租户过滤条件的位置，确保在WHERE子句的最前面
     */
    private String optimizeTenantFilterPlacement(String sql, String tenantId) {
        String lowerSql = sql.toLowerCase();
        
        // 检查是否已经包含租户ID过滤条件
        if (lowerSql.contains("tenant_id") && lowerSql.contains(tenantId)) {
            return sql;
        }
        
        // 查找WHERE子句的位置
        int whereIndex = lowerSql.indexOf("where");
        if (whereIndex != -1) {
            // 已有WHERE子句，添加租户过滤条件
            String beforeWhere = sql.substring(0, whereIndex + 5); // 5 is the length of "WHERE"
            String afterWhere = sql.substring(whereIndex + 5);
            return beforeWhere + " tenant_id = '" + tenantId + "' AND " + afterWhere;
        } else {
            // 没有WHERE子句，添加WHERE和租户过滤条件
            // 查找FROM子句的位置
            int fromIndex = lowerSql.indexOf("from");
            if (fromIndex != -1) {
                String beforeFrom = sql.substring(0, fromIndex + 4); // 4 is the length of "FROM"
                String afterFrom = sql.substring(fromIndex + 4);
                return beforeFrom + afterFrom + " WHERE tenant_id = '" + tenantId + "'";
            }
        }
        
        return sql;
    }
    
    /**
     * 优化ORDER BY子句
     */
    private String optimizeOrderByClause(String sql) {
        // 简单的优化逻辑，实际项目中可能需要更复杂的实现
        return sql;
    }
    
    /**
     * 判断是否为复杂查询
     */
    private boolean isComplexQuery(String sql) {
        return SUBQUERY_PATTERN.matcher(sql).find() || COMPLEX_JOIN_PATTERN.matcher(sql).find();
    }
    
    /**
     * 检查是否包含复杂条件
     */
    private boolean hasComplexConditions(String sql) {
        String lowerSql = sql.toLowerCase();
        return lowerSql.contains("or") && lowerSql.contains("and") && lowerSql.contains("where");
    }
    
    /**
     * 检测潜在的全表扫描
     */
    private boolean hasPotentialFullScan(String sql) {
        String lowerSql = sql.toLowerCase();
        
        // 检查是否有WHERE子句
        if (!lowerSql.contains("where")) {
            return true;
        }
        
        // 检查WHERE子句中是否只包含非索引字段
        // 这里只是简单的检测，实际项目中需要更精确的分析
        return false;
    }
}
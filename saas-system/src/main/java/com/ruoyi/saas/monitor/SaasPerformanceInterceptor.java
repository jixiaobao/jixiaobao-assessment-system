package com.ruoyi.saas.monitor;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.context.TenantAwareThreadPoolTaskExecutor;
import com.ruoyi.saas.domain.SaasPerformanceStats;
import com.ruoyi.saas.service.ISaasPerformanceStatsService;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Properties;

/**
 * SaaS性能监控拦截器
 * 用于监控SQL查询性能并记录到性能监控表
 * 
 * @author ruoyi
 */
@Component
@Intercepts({
        @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
public class SaasPerformanceInterceptor implements Interceptor {

    private static final Logger logger = LoggerFactory.getLogger(SaasPerformanceInterceptor.class);
    
    @Autowired
    private SaasProperties saasProperties;

    @Override
    public Object intercept(Invocation invocation) throws Throwable
    {
        // 获取MappedStatement
        MappedStatement mappedStatement = (MappedStatement) invocation.getArgs()[0];
        BoundSql boundSql = mappedStatement.getBoundSql(invocation.getArgs()[1]);
        String sql = boundSql.getSql();
        SqlCommandType sqlCommandType = mappedStatement.getSqlCommandType();
        String queryType = sqlCommandType.name();

        // 记录执行时间
        long startTime = System.currentTimeMillis();
        Object result = null;
        try
        {
            // 执行原始方法
            result = invocation.proceed();
            return result;
        } finally {
            // 计算执行时间
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 获取租户ID
            String tenantId = getCurrentTenantId();
            
            // 获取慢查询阈值（从配置中读取，默认为5000ms，与Monitoring类默认值保持一致）
            int slowQueryThreshold = saasProperties.getMonitoring() != null ? 
                saasProperties.getMonitoring().getSlowSqlThreshold() : 5000;
                
            // 只有非空租户ID且是慢查询或涉及租户表的查询才记录
            if (StringUtils.isNotBlank(tenantId) && 
                (executionTime > slowQueryThreshold || isTenantRelatedTable(sql))) {
                
                // 记录性能信息
                recordPerformanceStats(tenantId, queryType, executionTime, getResultCount(result));
            }
        }
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // 可以通过配置文件设置属性
    }

    /**
     * 获取当前租户ID
     */
    private String getCurrentTenantId() {
        // 使用TenantContextHolder获取当前租户ID，这是系统中规范的多租户实现方式
        try {
            // 优先使用getTenantId()获取当前租户ID，如果未设置则返回null
            String tenantId = com.ruoyi.saas.context.TenantContextHolder.getTenantId();
            if (StringUtils.isNotBlank(tenantId)) {
                return tenantId;
            }
            // 如果未设置租户ID，使用getTenantIdOrDefault()获取默认租户ID
            return com.ruoyi.saas.context.TenantContextHolder.getTenantIdOrDefault();
        } catch (Exception e) {
            // 降级处理：如果获取失败，记录错误并返回默认值
            logger.debug("获取租户ID失败: {}", e.getMessage());
            return com.ruoyi.saas.context.TenantContextHolder.DEFAULT_TENANT_ID;
        }
    }

    /**
     * 判断是否为租户相关表的查询
     * 使用简单可靠的字符串匹配方式，避免复杂正则表达式带来的转义问题
     */
    private boolean isTenantRelatedTable(String sql) {
        // 转换为小写以进行大小写不敏感的匹配
        String lowerSql = sql.toLowerCase();
        
        // 定义需要匹配的表名
        String[] tenantTables = {
            "saas_",      // 所有saas_开头的表
            "sys_user",   // 用户表
            "sys_dept",   // 部门表
            "sys_role",   // 角色表
            "sys_menu"    // 菜单表
        };
        
        // 确保匹配的是表名而不是其他文本（简单方法：确保表名前后有空格或特殊字符）
        for (String table : tenantTables) {
            // 查找表名在SQL中的位置
            int index = lowerSql.indexOf(table);
            while (index != -1) {
                // 检查表名前面的字符是否是有效的表名边界（空格、逗号、括号等）
                boolean validPrev = index == 0 || 
                                   Character.isWhitespace(lowerSql.charAt(index - 1)) || 
                                   ",.([]{}=<>!\":'\")".indexOf(lowerSql.charAt(index - 1)) != -1;
                
                // 检查表名后面的字符是否是有效的表名边界（空格、逗号、括号等）
                boolean validNext = index + table.length() == lowerSql.length() || 
                                   Character.isWhitespace(lowerSql.charAt(index + table.length())) || 
                                   ",.([]{}=<>!\":'\")".indexOf(lowerSql.charAt(index + table.length())) != -1;
                
                // 如果前后都是有效的边界，则找到了表名
                if (validPrev && validNext) {
                    return true;
                }
                
                // 继续查找下一个匹配位置
                index = lowerSql.indexOf(table, index + 1);
            }
        }
        
        return false;
    }

    /**
     * 获取结果数量
     */
    private int getResultCount(Object result) {
        if (result == null) {
            return 0;
        }
        if (result instanceof java.util.List) {
            return ((java.util.List<?>) result).size();
        }
        if (result instanceof Number) {
            return ((Number) result).intValue();
        }
        return 1;
    }

    /**
     * 记录性能统计信息
     */
    private void recordPerformanceStats(String tenantId, String queryType, long executionTime, int recordCount) {
        try {
            ISaasPerformanceStatsService statsService = SpringUtils.getBean(ISaasPerformanceStatsService.class);
            SaasPerformanceStats stats = new SaasPerformanceStats();
            stats.setTenantId(tenantId);
            stats.setQueryType(queryType);
            stats.setExecutionTime((int) executionTime);
            stats.setRecordCount(recordCount);
            
            // 异步保存性能统计信息，避免影响主业务
            // 使用TenantAwareThreadPoolTaskExecutor确保租户上下文正确传播
            TenantAwareThreadPoolTaskExecutor taskExecutor = SpringUtils.getBean(TenantAwareThreadPoolTaskExecutor.class);
            if (taskExecutor != null) {
                taskExecutor.execute(() -> statsService.insertSaasPerformanceStats(stats));
            } else {
                // 降级处理：使用默认线程池
                SpringUtils.getBean(org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor.class)
                        .execute(() -> statsService.insertSaasPerformanceStats(stats));
            }
        } catch (Exception e) {
            // 记录性能统计失败不影响主业务
            logger.debug("记录性能统计失败: {}", e.getMessage(), e);
        }
    }
}
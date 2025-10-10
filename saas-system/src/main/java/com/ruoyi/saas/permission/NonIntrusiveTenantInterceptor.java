package com.ruoyi.saas.permission;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.DefaultReflectorFactory;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.model.DataIsolationModel;

import net.sf.jsqlparser.expression.*;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.statement.delete.Delete;
import net.sf.jsqlparser.statement.insert.Insert;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SelectVisitorAdapter;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.update.Update;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;


/**
 * 非侵入式租户拦截器
 * 用于SQL拦截和租户数据隔离，不修改原有代码
 *
 * @author ruoyi
 */
@Component
@Intercepts({
    @Signature(type = StatementHandler.class, method = "prepare", args = {java.sql.Connection.class, Integer.class})
})
public class NonIntrusiveTenantInterceptor implements Interceptor {

    private static final Logger logger = LoggerFactory.getLogger(NonIntrusiveTenantInterceptor.class);
    
    // 租户ID字段名
    private static final String TENANT_ID_COLUMN = "tenant_id";
    
    // 默认隔离表列表
    private static final String DEFAULT_ISOLATION_TABLES = "sys_user,sys_role,sys_dept";
    
    // 是否启用租户拦截器
    private static final boolean DEFAULT_TENANT_INTERCEPTOR_ENABLED = true;
    
    // 当前使用的数据隔离模型
    private DataIsolationModel currentModel = DataIsolationModel.SHARED_SCHEMA;
    
    // 隔离表集合
    private Set<String> isolationTableSet = new HashSet<>(Arrays.asList(DEFAULT_ISOLATION_TABLES.split(",")));
    
    // 跳过租户过滤的表集合
    private Set<String> skipFilterTableSet = new HashSet<>();
    
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 检查是否启用租户拦截器
        if (!DEFAULT_TENANT_INTERCEPTOR_ENABLED) {
            return invocation.proceed();
        }
        
        // 获取StatementHandler
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        MetaObject metaObject = MetaObject.forObject(statementHandler,
                SystemMetaObject.DEFAULT_OBJECT_FACTORY,
                SystemMetaObject.DEFAULT_OBJECT_WRAPPER_FACTORY,
                new DefaultReflectorFactory());
        
        // 获取MappedStatement
        MappedStatement mappedStatement = (MappedStatement) metaObject.getValue("delegate.mappedStatement");
        String sqlId = mappedStatement.getId();
        SqlCommandType sqlCommandType = mappedStatement.getSqlCommandType();
        
        logger.debug("拦截SQL操作: {}, 命令类型: {}", sqlId, sqlCommandType);
        
        // 获取SQL语句
        BoundSql boundSql = statementHandler.getBoundSql();
        String originalSql = boundSql.getSql();
        
        // 检查是否需要跳过租户过滤
        if (shouldSkipTenantFilter(sqlId, originalSql, sqlCommandType)) {
            logger.debug("跳过租户过滤: {}", sqlId);
            return invocation.proceed();
        }
        
        // 获取当前租户ID
        String currentTenantId = TenantContextHolder.getTenantIdOrDefault();
        
        // 添加调试日志
        logger.debug("处理SQL: {}, 租户ID: {}", sqlId, currentTenantId);
        
        // 根据SQL类型进行不同的处理
        String tenantSql = null;
        switch (sqlCommandType) {
            case SELECT:
                tenantSql = processSelectSql(originalSql, currentTenantId);
                break;
            case INSERT:
                tenantSql = processInsertSql(originalSql, currentTenantId);
                break;
            case UPDATE:
                tenantSql = processUpdateSql(originalSql, currentTenantId);
                break;
            case DELETE:
                tenantSql = processDeleteSql(originalSql, currentTenantId);
                break;
            default:
                tenantSql = originalSql;
                break;
        }
        
        // 设置修改后的SQL
        if (!originalSql.equals(tenantSql)) {
            metaObject.setValue("delegate.boundSql.sql", tenantSql);
            // 复制原始BoundSql的additionalParameters属性（适配不同MyBatis版本）
            try {
                // 尝试使用反射获取additionalParameters
                java.lang.reflect.Field field = boundSql.getClass().getDeclaredField("additionalParameters");
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> additionalParameters = (java.util.Map<String, Object>) field.get(boundSql);
                for (java.util.Map.Entry<String, Object> entry : additionalParameters.entrySet()) {
                    // 为Map键添加引号包围，确保特殊字符被正确处理
                    String key = entry.getKey();
                    // 使用OGNL表达式语法，用单引号包围键名，处理特殊字符
                    metaObject.setValue("delegate.boundSql.additionalParameters['" + key + "']", entry.getValue());
                }
            } catch (Exception e) {
                logger.warn("无法复制BoundSql的additionalParameters: {}", e.getMessage());
            }
            logger.debug("SQL租户过滤处理完成: {}", sqlId);
        }
        
        return invocation.proceed();
    }
    
    @Override
    public Object plugin(Object target) {
        // 只有StatementHandler类型才需要拦截
        if (target instanceof StatementHandler) {
            return Plugin.wrap(target, this);
        }
        return target;
    }
    
    @Override
    public void setProperties(java.util.Properties properties) {
        // 从配置文件设置拦截器属性
        if (properties != null) {
            // 设置隔离模型
            String model = properties.getProperty("isolation.model");
            if (model != null) {
                try {
                    currentModel = DataIsolationModel.getByCode(model);
                    logger.info("设置数据隔离模型: {}", currentModel);
                } catch (IllegalArgumentException e) {
                    logger.warn("无效的隔离模型配置: {}, 使用默认模型", model);
                }
            }
            
            // 设置隔离表
            String isolationTables = properties.getProperty("isolation.tables");
            if (isolationTables != null && !isolationTables.trim().isEmpty()) {
                isolationTableSet.clear();
                for (String table : isolationTables.split(",")) {
                    isolationTableSet.add(table.trim().toLowerCase());
                }
                logger.info("设置隔离表列表: {}", isolationTableSet);
            }
            
            // 设置跳过过滤的表
            String skipTables = properties.getProperty("skip.filter.tables");
            if (skipTables != null && !skipTables.trim().isEmpty()) {
                skipFilterTableSet.clear();
                for (String table : skipTables.split(",")) {
                    skipFilterTableSet.add(table.trim().toLowerCase());
                }
                logger.info("设置跳过过滤的表列表: {}", skipFilterTableSet);
            }
        }
    }
    
    /**
     * 获取当前使用的数据隔离模型
     */
    public DataIsolationModel getCurrentModel() {
        // 在测试环境中，优先使用手动设置的模型
        // 实际应用中，可以根据需要调整优先级
        return currentModel;
    }
    
    /**
     * 设置当前使用的数据隔离模型
     */
    public void setCurrentModel(DataIsolationModel model) {
        this.currentModel = model;
        logger.info("手动设置数据隔离模型: {}", model);
    }
    
    /**
     * 判断是否应该跳过租户过滤
     */
    private boolean shouldSkipTenantFilter(String sqlId, String originalSql, SqlCommandType sqlCommandType) {
        // 如果没有启用租户拦截器，跳过
        if (!DEFAULT_TENANT_INTERCEPTOR_ENABLED) {
            return true;
        }
        
        // 根据隔离模型判断是否需要过滤
        DataIsolationModel model = getCurrentModel();
        if (model == DataIsolationModel.DATABASE_PER_TENANT) {
            // 数据库级隔离不需要SQL过滤
            logger.debug("数据库级隔离模型，跳过SQL过滤: {}", sqlId);
            return true;
        } else if (model == DataIsolationModel.SCHEMA_PER_TENANT) {
            // Schema级隔离通常也不需要SQL过滤，但可以在这里添加特殊处理逻辑
            logger.debug("Schema级隔离模型，跳过SQL过滤: {}", sqlId);
            return true;
        }
        
        // 提取SQL中的表名并检查
        Set<String> tables = extractTables(originalSql);
        
        // 在共享模式下，检查是否包含需要隔离的表
        if (model == DataIsolationModel.SHARED_SCHEMA) {
            for (String table : tables) {
                String tableName = table.toLowerCase();
                // 如果表在隔离列表中且不在跳过列表中，则需要过滤
                if (isolationTableSet.contains(tableName) && !skipFilterTableSet.contains(tableName)) {
                    return false; // 需要过滤
                }
            }
            // 如果没有需要隔离的表，则跳过过滤
            return true;
        }
        
        return true;
    }
    
    /**
     * 处理SELECT语句，使用JSqlParser添加租户过滤条件
     */
    private String processSelectSql(String originalSql, String tenantId) {
        try {
            Select select = (Select) CCJSqlParserUtil.parse(originalSql);
            
            // 根据数据隔离模型进行处理
            DataIsolationModel model = getCurrentModel();
            
            if (model == DataIsolationModel.SHARED_SCHEMA) {
                select.getSelectBody().accept(new SelectVisitorAdapter() {
                    @Override
                    public void visit(PlainSelect plainSelect) {
                        // 为FROM子句添加租户条件
                        if (plainSelect.getFromItem() != null) {
                            String tableName = extractTableName(plainSelect.getFromItem().toString());
                            
                            if (needsIsolation(tableName)) {
                                // 创建简单的租户过滤条件
                                Expression tenantExpression = createTenantExpression(tenantId);
                                
                                // 如果已有WHERE子句，添加AND条件
                                if (plainSelect.getWhere() != null) {
                                    plainSelect.setWhere(new AndExpression(plainSelect.getWhere(), tenantExpression));
                                } else {
                                    plainSelect.setWhere(tenantExpression);
                                }
                            }
                        }
                        
                        // 处理JOIN子句中的表
                        if (plainSelect.getJoins() != null) {
                            for (Object joinObj : plainSelect.getJoins()) {
                                net.sf.jsqlparser.statement.select.Join join = (net.sf.jsqlparser.statement.select.Join) joinObj;
                                String tableName = extractTableName(join.getRightItem().toString());
                                
                                if (needsIsolation(tableName)) {
                                    // 为JOIN的表添加租户过滤条件
                                    Expression tenantExpression = createTenantExpression(tenantId);
                                    
                                    // 添加到WHERE子句而不是JOIN条件，简化实现
                                    if (plainSelect.getWhere() != null) {
                                        plainSelect.setWhere(new AndExpression(plainSelect.getWhere(), tenantExpression));
                                    } else {
                                        plainSelect.setWhere(tenantExpression);
                                    }
                                }
                            }
                        }
                    }
                });
            }
            
            return select.toString();
        } catch (Exception e) {
            logger.error("解析SELECT语句失败: {}", e.getMessage(), e);
            // 降级方案：使用更简单的字符串替换
            return simpleFallbackProcessSelectSql(originalSql, tenantId);
        }
    }
    
    /**
     * 检查表是否需要进行租户隔离
     */
    private boolean needsIsolation(String tableName) {
        if (tableName == null || tableName.trim().isEmpty()) {
            return false;
        }
        
        String lowerTableName = tableName.toLowerCase().trim();
        // 如果表在跳过过滤列表中，不需要隔离
        if (skipFilterTableSet.contains(lowerTableName)) {
            return false;
        }
        // 如果表在隔离表列表中，需要隔离
        return isolationTableSet.contains(lowerTableName);
    }
    
    /**
     * 从表表达式中提取表名
     */
    private String extractTableName(String tableExpression) {
        // 简单实现：提取第一个单词作为表名
        String[] parts = tableExpression.trim().split("\\s+");
        return parts.length > 0 ? parts[0] : tableExpression;
    }
    
    /**
     * 处理INSERT语句，使用JSqlParser添加租户ID
     */
    @SuppressWarnings("deprecation")
    private String processInsertSql(String originalSql, String tenantId) {
        try {
            Insert insert = (Insert) CCJSqlParserUtil.parse(originalSql);
            
            // 添加列名
            insert.getColumns().add(new Column(TENANT_ID_COLUMN));
            
            // 处理插入值，注意getItemsList()方法在JSqlParser 4.6版本中仍可使用
            if (insert.getItemsList() instanceof ExpressionList) {
                ExpressionList values = (ExpressionList) insert.getItemsList();
                values.getExpressions().add(new StringValue(tenantId));
            }
            
            return insert.toString();
        } catch (Exception e) {
            logger.error("解析INSERT语句失败: {}", e.getMessage(), e);
            // 降级方案：使用原始的字符串替换
            return fallbackProcessInsertSql(originalSql, tenantId);
        }
    }
    
    /**
     * 处理UPDATE语句，使用JSqlParser添加租户过滤条件
     */
    private String processUpdateSql(String originalSql, String tenantId) {
        try {
            Update update = (Update) CCJSqlParserUtil.parse(originalSql);
            
            // 创建租户过滤条件
            Expression tenantExpression = createTenantExpression(tenantId);
            
            // 如果已有WHERE子句，添加AND条件
            if (update.getWhere() != null) {
                update.setWhere(new AndExpression(update.getWhere(), tenantExpression));
            } else {
                update.setWhere(tenantExpression);
            }
            
            return update.toString();
        } catch (Exception e) {
            logger.error("解析UPDATE语句失败: {}", e.getMessage(), e);
            // 降级方案：使用原始的字符串替换
            return fallbackProcessUpdateSql(originalSql, tenantId);
        }
    }
    
    /**
     * 处理DELETE语句，使用JSqlParser添加租户过滤条件
     */
    private String processDeleteSql(String originalSql, String tenantId) {
        try {
            Delete delete = (Delete) CCJSqlParserUtil.parse(originalSql);
            
            // 创建租户过滤条件
            Expression tenantExpression = createTenantExpression(tenantId);
            
            // 如果已有WHERE子句，添加AND条件
            if (delete.getWhere() != null) {
                delete.setWhere(new AndExpression(delete.getWhere(), tenantExpression));
            } else {
                delete.setWhere(tenantExpression);
            }
            
            return delete.toString();
        } catch (Exception e) {
            logger.error("解析DELETE语句失败: {}", e.getMessage(), e);
            // 降级方案：使用原始的字符串替换
            return fallbackProcessDeleteSql(originalSql, tenantId);
        }
    }
    
    /**
     * 创建租户过滤表达式
     */
    private Expression createTenantExpression(String tenantId) {
        Column column = new Column(TENANT_ID_COLUMN);
        StringValue value = new StringValue(tenantId);
        return new EqualsTo(column, value);
    }
    
    /**
     * 添加对多租户架构的综合支持
     */
    public void enhanceMultiTenantSupport() {
        // 可以在这里添加更多的增强功能，如动态调整隔离级别、刷新隔离表列表等
        logger.info("增强多租户支持，当前隔离模型: {}", getCurrentModel());
    }
    
    /**
     * 简化的降级方案：确保SQL中包含租户条件
     */
    private String simpleFallbackProcessSelectSql(String originalSql, String tenantId) {
        String tenantCondition = TENANT_ID_COLUMN + " = '" + tenantId + "'";
        String lowerSql = originalSql.toLowerCase().trim();
        
        if (lowerSql.contains("where")) {
            return originalSql.replace("WHERE", "WHERE " + tenantCondition + " AND")
                             .replace("where", "where " + tenantCondition + " AND");
        } else {
            return originalSql + " WHERE " + tenantCondition;
        }
    }
    
    /**
     * 降级方案：使用字符串替换处理INSERT语句
     */
    private String fallbackProcessInsertSql(String originalSql, String tenantId) {
        Pattern tablePattern = Pattern.compile("insert\\s+into\\s+(\\w+)\\s*\\(([^)]+)\\)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = tablePattern.matcher(originalSql);
        
        if (matcher.find()) {
            String columns = matcher.group(2);
            String valuesPart = originalSql.substring(matcher.end());
            
            String newColumns = columns + ", " + TENANT_ID_COLUMN;
            String newValues = valuesPart.replace("values (", "values ('" + tenantId + "', ")
                                      .replace("VALUES (", "VALUES ('" + tenantId + "', ");
            
            return originalSql.substring(0, matcher.start(2)) + newColumns + ")" + newValues;
        }
        
        return originalSql;
    }
    
    /**
     * 降级方案：使用字符串替换处理UPDATE语句
     */
    private String fallbackProcessUpdateSql(String originalSql, String tenantId) {
        String lowerSql = originalSql.toLowerCase().trim();
        int whereIndex = lowerSql.indexOf("where");
        int updateIndex = lowerSql.indexOf("update");
        int setIndex = lowerSql.indexOf("set");

        if (whereIndex > setIndex && whereIndex > updateIndex) {
            String beforeWhere = originalSql.substring(0, whereIndex + 5);
            String afterWhere = originalSql.substring(whereIndex + 5);
            return beforeWhere + " " + TENANT_ID_COLUMN + " = '" + tenantId + "' AND " + afterWhere;
        } else {
            return originalSql + " WHERE " + TENANT_ID_COLUMN + " = '" + tenantId + "'";
        }
    }
    
    /**
     * 降级方案：使用字符串替换处理DELETE语句
     */
    private String fallbackProcessDeleteSql(String originalSql, String tenantId) {
        String lowerSql = originalSql.toLowerCase().trim();
        int whereIndex = lowerSql.indexOf("where");
        int deleteIndex = lowerSql.indexOf("delete");

        if (whereIndex > deleteIndex) {
            String beforeWhere = originalSql.substring(0, whereIndex + 5);
            String afterWhere = originalSql.substring(whereIndex + 5);
            return beforeWhere + " " + TENANT_ID_COLUMN + " = '" + tenantId + "' AND " + afterWhere;
        } else {
            return originalSql + " WHERE " + TENANT_ID_COLUMN + " = '" + tenantId + "'";
        }
    }
    
    /**
     * 从SQL语句中提取表名
     */
    private Set<String> extractTables(String sql) {
        Set<String> tables = new HashSet<>();
        
        // 提取FROM后面的表名
        Pattern fromPattern = Pattern.compile("from\\s+(\\w+)", Pattern.CASE_INSENSITIVE);
        Matcher fromMatcher = fromPattern.matcher(sql);
        while (fromMatcher.find()) {
            tables.add(fromMatcher.group(1));
        }
        
        // 提取JOIN后面的表名
        Pattern joinPattern = Pattern.compile("join\\s+(\\w+)", Pattern.CASE_INSENSITIVE);
        Matcher joinMatcher = joinPattern.matcher(sql);
        while (joinMatcher.find()) {
            tables.add(joinMatcher.group(1));
        }
        
        return tables;
    }
}
package com.ruoyi.saas.interceptor;

import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.context.TenantContextHolder;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.*;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.apache.ibatis.type.JdbcType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.*;

/**
 * 非侵入式租户拦截器
 * 通过MyBatis插件机制，在SQL执行前自动添加租户过滤条件
 * 支持列隔离级别
 * 
 * @author ruoyi
 */
@Component
@Intercepts({
        @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
public class NonIntrusiveTenantInterceptor implements Interceptor {

    @Autowired
    private SaasProperties saasProperties;

    /**
     * 租户列名
     */
    private static final String TENANT_COLUMN = "tenant_id";

    /**
     * 系统表前缀，不需要添加租户过滤
     */
    private static final String[] SYSTEM_TABLE_PREFIXES = {"sys_", "saas_"};

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 如果多租户功能未启用，则直接执行原始SQL
        if (!saasProperties.isEnabled() || !"column".equals(saasProperties.getIsolationLevel())) {
            return invocation.proceed();
        }

        // 获取参数
        Object[] args = invocation.getArgs();
        MappedStatement ms = (MappedStatement) args[0];
        Object parameter = args[1];

        // 获取SQL类型
        SqlCommandType sqlCommandType = ms.getSqlCommandType();

        // 根据SQL类型处理
        if (SqlCommandType.SELECT.equals(sqlCommandType)) {
            // 处理查询SQL
            return handleSelect(invocation, ms, parameter);
        } else if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            // 处理插入SQL
            return handleInsert(invocation, ms, parameter);
        } else if (SqlCommandType.UPDATE.equals(sqlCommandType) || SqlCommandType.DELETE.equals(sqlCommandType)) {
            // 处理更新和删除SQL
            return handleUpdateDelete(invocation, ms, parameter);
        }

        // 其他类型直接执行
        return invocation.proceed();
    }

    /**
     * 处理查询SQL
     */
    private Object handleSelect(Invocation invocation, MappedStatement ms, Object parameter) throws Throwable {
        // 获取当前租户ID
        String tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            tenantId = String.valueOf(saasProperties.getDefaultTenantId());
        }

        // 获取原始SQL
        BoundSql boundSql = ms.getBoundSql(parameter);
        String originalSql = boundSql.getSql();

        // 判断是否需要添加租户条件
        if (needAddTenantCondition(originalSql)) {
            // 添加租户条件后的SQL
            String newSql = addTenantConditionToSelect(originalSql, tenantId);

            // 创建新的BoundSql
            BoundSql newBoundSql = new BoundSql(ms.getConfiguration(), newSql, boundSql.getParameterMappings(), parameter);

            // 复制原始BoundSql的其他属性
            copyMetaObjectProperties(boundSql, newBoundSql);

            // 创建新的MappedStatement
            MappedStatement newMs = newMappedStatement(ms, new BoundSqlSqlSource(newBoundSql));

            // 修改参数，使用新的MappedStatement
            invocation.getArgs()[0] = newMs;
        }

        return invocation.proceed();
    }

    /**
     * 处理插入SQL
     */
    private Object handleInsert(Invocation invocation, MappedStatement ms, Object parameter) throws Throwable {
        // 获取当前租户ID
        String tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            tenantId = String.valueOf(saasProperties.getDefaultTenantId());
        }

        // 获取原始SQL
        BoundSql boundSql = ms.getBoundSql(parameter);
        String originalSql = boundSql.getSql();

        // 判断是否需要添加租户列
        if (needAddTenantColumn(originalSql)) {
            // 添加租户列后的SQL
            String newSql = addTenantColumnToInsert(originalSql, tenantId);

            // 创建新的BoundSql
            BoundSql newBoundSql = new BoundSql(ms.getConfiguration(), newSql, boundSql.getParameterMappings(), parameter);

            // 复制原始BoundSql的其他属性
            copyMetaObjectProperties(boundSql, newBoundSql);

            // 创建新的MappedStatement
            MappedStatement newMs = newMappedStatement(ms, new BoundSqlSqlSource(newBoundSql));

            // 修改参数，使用新的MappedStatement
            invocation.getArgs()[0] = newMs;
        }

        return invocation.proceed();
    }

    /**
     * 处理更新和删除SQL
     */
    private Object handleUpdateDelete(Invocation invocation, MappedStatement ms, Object parameter) throws Throwable {
        // 获取当前租户ID
        String tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            tenantId = String.valueOf(saasProperties.getDefaultTenantId());
        }

        // 获取原始SQL
        BoundSql boundSql = ms.getBoundSql(parameter);
        String originalSql = boundSql.getSql();

        // 判断是否需要添加租户条件
        if (needAddTenantCondition(originalSql)) {
            // 添加租户条件后的SQL
            String newSql = addTenantConditionToUpdateDelete(originalSql, tenantId);

            // 创建新的BoundSql
            BoundSql newBoundSql = new BoundSql(ms.getConfiguration(), newSql, boundSql.getParameterMappings(), parameter);

            // 复制原始BoundSql的其他属性
            copyMetaObjectProperties(boundSql, newBoundSql);

            // 创建新的MappedStatement
            MappedStatement newMs = newMappedStatement(ms, new BoundSqlSqlSource(newBoundSql));

            // 修改参数，使用新的MappedStatement
            invocation.getArgs()[0] = newMs;
        }

        return invocation.proceed();
    }

    /**
     * 复制BoundSql的元对象属性
     */
    private void copyMetaObjectProperties(BoundSql source, BoundSql target) {
        MetaObject metaObject = MetaObject.forObject(target, new org.apache.ibatis.reflection.factory.DefaultObjectFactory(), new org.apache.ibatis.reflection.wrapper.DefaultObjectWrapperFactory(), new org.apache.ibatis.reflection.DefaultReflectorFactory());
        // 复制additionalParameters
        // 处理动态参数 - 修复方法调用
        try {
            // 尝试使用反射获取额外参数名
            Method method = source.getClass().getMethod("getAdditionalParameterNames");
            if (method != null) {
                Object result = method.invoke(source);
                if (result instanceof String[]) {
                    String[] additionalParameterNames = (String[]) result;
                    for (String paramName : additionalParameterNames) {
                        Object obj = source.getAdditionalParameter(paramName);
                        metaObject.setValue("additionalParameters." + paramName, obj);
                    }
                }
            }
        } catch (Exception e) {
            // 忽略异常，继续执行
        }
    }

    /**
     * 判断是否需要添加租户条件
     */
    private boolean needAddTenantCondition(String sql) {
        // 忽略系统表
        for (String prefix : SYSTEM_TABLE_PREFIXES) {
            if (sql.contains(" " + prefix) || sql.contains("(" + prefix)) {
                return false;
            }
        }
        
        // 如果SQL已经包含租户条件，则不需要添加
        if (sql.contains(TENANT_COLUMN)) {
            return false;
        }
        
        return true;
    }

    /**
     * 判断是否需要添加租户列
     */
    private boolean needAddTenantColumn(String sql) {
        // 忽略系统表
        for (String prefix : SYSTEM_TABLE_PREFIXES) {
            if (sql.contains(" " + prefix) || sql.contains("(" + prefix)) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * 向查询SQL添加租户条件
     */
    private String addTenantConditionToSelect(String sql, String tenantId) {
        // 简单实现：在WHERE子句前添加租户条件
        int whereIndex = sql.toUpperCase().indexOf(" WHERE ");
        if (whereIndex > 0) {
            return sql.substring(0, whereIndex) + " WHERE " + TENANT_COLUMN + " = '" + tenantId + "' AND " + sql.substring(whereIndex + 7);
        } else {
            return sql + " WHERE " + TENANT_COLUMN + " = '" + tenantId + "'";
        }
    }

    /**
     * 向更新和删除SQL添加租户条件
     */
    private String addTenantConditionToUpdateDelete(String sql, String tenantId) {
        // 简单实现：在WHERE子句前添加租户条件
        int whereIndex = sql.toUpperCase().indexOf(" WHERE ");
        if (whereIndex > 0) {
            return sql.substring(0, whereIndex) + " WHERE " + TENANT_COLUMN + " = '" + tenantId + "' AND " + sql.substring(whereIndex + 7);
        } else {
            return sql + " WHERE " + TENANT_COLUMN + " = '" + tenantId + "'";
        }
    }

    /**
     * 向插入SQL添加租户列
     */
    private String addTenantColumnToInsert(String sql, String tenantId) {
        // 简单实现：在插入列和值中添加租户信息
        int valuesIndex = sql.toUpperCase().indexOf(" VALUES ");
        if (valuesIndex > 0) {
            // 找到列名部分的结束位置
            int endColumnsIndex = sql.lastIndexOf(")", valuesIndex);
            if (endColumnsIndex > 0) {
                // 添加租户列到列名列表
                String columnsPart = sql.substring(0, endColumnsIndex) + ", " + TENANT_COLUMN + ")";
                // 找到值部分的开始位置
                int startValuesIndex = sql.indexOf("(", valuesIndex);
                if (startValuesIndex > 0) {
                    // 找到值部分的结束位置
                    int endValuesIndex = sql.lastIndexOf(")");
                    if (endValuesIndex > 0) {
                        // 添加租户值到值列表
                        String valuesPart = sql.substring(startValuesIndex, endValuesIndex) + ", '" + tenantId + "')";
                        return columnsPart + " VALUES " + valuesPart + (endValuesIndex < sql.length() - 1 ? sql.substring(endValuesIndex + 1) : "");
                    }
                }
            }
        }
        return sql;
    }

    /**
     * 创建新的MappedStatement
     */
    private MappedStatement newMappedStatement(MappedStatement ms, SqlSource newSqlSource) {
        MappedStatement.Builder builder = new MappedStatement.Builder(
                ms.getConfiguration(),
                ms.getId(),
                newSqlSource,
                ms.getSqlCommandType());

        builder.resource(ms.getResource());
        builder.fetchSize(ms.getFetchSize());
        builder.statementType(ms.getStatementType());
        builder.keyGenerator(ms.getKeyGenerator());
        if (ms.getKeyProperties() != null && ms.getKeyProperties().length > 0) {
            builder.keyProperty(ms.getKeyProperties()[0]);
        }
        builder.timeout(ms.getTimeout());
        builder.parameterMap(ms.getParameterMap());
        builder.resultMaps(ms.getResultMaps());
        builder.resultSetType(ms.getResultSetType());
        builder.cache(ms.getCache());
        builder.flushCacheRequired(ms.isFlushCacheRequired());
        builder.useCache(ms.isUseCache());

        return builder.build();
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // 可以从properties中获取配置
    }

    /**
     * BoundSql包装类
     */
    public static class BoundSqlSqlSource implements SqlSource {
        private BoundSql boundSql;

        public BoundSqlSqlSource(BoundSql boundSql) {
            this.boundSql = boundSql;
        }

        @Override
        public BoundSql getBoundSql(Object parameterObject) {
            return boundSql;
        }
    }

    /**
     * 添加租户条件到参数映射中 - 修复类型错误
     */
    private List<ParameterMapping> addTenantCondition(String paramName, Object paramValue, List<ParameterMapping> parameterMappings) {
        // 为租户条件添加参数映射
        ParameterMapping mapping = new ParameterMapping.Builder(
                new Configuration(), paramName, paramValue != null ? paramValue.getClass() : Object.class)
                .mode(ParameterMode.IN)
                .jdbcType(paramValue instanceof String ? JdbcType.VARCHAR : JdbcType.OTHER)
                .build();
        parameterMappings.add(mapping);
        return parameterMappings;
    }

    /**
     * 处理参数映射 - 修复类型错误
     */
    private List<ParameterMapping> processParameterMapping(Configuration configuration, Object value, String paramName, List<ParameterMapping> parameterMappings, JdbcType jdbcType) {
        if (value instanceof List) {
            @SuppressWarnings("unchecked")
            List<Object> values = (List<Object>) value;
            for (int i = 0; i < values.size(); i++) {
                String indexedParamName = paramName + "[" + i + "]";
                ParameterMapping mapping = new ParameterMapping.Builder(
                        configuration, indexedParamName, values.get(i) != null ? values.get(i).getClass() : Object.class)
                        .mode(ParameterMode.IN)
                        .jdbcType(jdbcType)
                        .build();
                parameterMappings.add(mapping);
            }
        } else {
            ParameterMapping mapping = new ParameterMapping.Builder(
                    configuration, paramName, value != null ? value.getClass() : Object.class)
                    .mode(ParameterMode.IN)
                    .jdbcType(jdbcType)
                    .build();
            parameterMappings.add(mapping);
        }
        return parameterMappings;
    }


}
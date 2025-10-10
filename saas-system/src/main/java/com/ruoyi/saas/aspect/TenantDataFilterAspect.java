package com.ruoyi.saas.aspect;

import com.ruoyi.saas.annotation.TenantDataFilter;
import com.ruoyi.saas.context.TenantContextManager;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * 租户数据过滤切面
 * 实现非侵入式的租户隔离
 * 
 * @author ruoyi
 */
@Aspect
@Component
public class TenantDataFilterAspect {

    private static final Logger logger = LoggerFactory.getLogger(TenantDataFilterAspect.class);

    @Autowired
    private TenantContextManager tenantContextManager;

    /**
     * 定义切点 - 拦截带TenantDataFilter注解的方法
     */
    @Pointcut("@annotation(com.ruoyi.saas.annotation.TenantDataFilter)")
    public void tenantDataFilterPointCut() {}

    // 已移除对公告服务的特定拦截，避免依赖system模块

    /**
     * 环绕通知，处理租户数据过滤
     */
    @Around("tenantDataFilterPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        String methodName = method.getName();

        // 检查方法上的TenantDataFilter注解
        TenantDataFilter annotation = AnnotationUtils.findAnnotation(method, TenantDataFilter.class);
        
        // 如果有注解且设置为忽略，则直接执行原方法
        if (annotation != null && annotation.ignore()) {
            return point.proceed();
        }

        // 获取当前租户ID
        String tenantId = tenantContextManager.getTenantId();
        logger.debug("处理租户数据过滤，方法: {}, 租户ID: {}", methodName, tenantId);

        // 处理不同类型的方法
        if (methodName.startsWith("insert") || methodName.startsWith("add")) {
            // 处理插入方法 - 设置租户ID
            return handleInsertMethod(point, tenantId);
        } else if (methodName.startsWith("update") || methodName.startsWith("mark")) {
            // 处理更新方法 - 增强参数以包含租户过滤
            return handleUpdateMethod(point, tenantId);
        } else if (methodName.startsWith("select") || methodName.startsWith("count")) {
            // 处理查询方法 - 增强结果以进行租户过滤
            return handleQueryMethod(point, tenantId);
        }

        // 其他方法直接执行
        return point.proceed();
    }

    /**
     * 处理插入方法，自动设置租户ID
     */
    private Object handleInsertMethod(ProceedingJoinPoint point, String tenantId) throws Throwable {
        Object[] args = point.getArgs();
        
        for (int i = 0; i < args.length; i++) {
            if (args[i] != null) {
                // 使用反射设置tenantId属性到参数对象中
                try {
                    Field tenantIdField = args[i].getClass().getDeclaredField("tenantId");
                    if (tenantIdField != null) {
                        tenantIdField.setAccessible(true);
                        Object currentValue = tenantIdField.get(args[i]);
                        // 只有当租户ID为null时才设置，允许显式设置租户ID的场景
                        if (currentValue == null) {
                            tenantIdField.set(args[i], tenantId);
                            logger.debug("为对象设置租户ID: {}", tenantId);
                        }
                    }
                } catch (NoSuchFieldException e) {
                    // 如果没有tenantId字段，跳过
                    continue;
                }
            }
        }
        
        return point.proceed(args);
    }

    /**
     * 处理更新方法，确保租户隔离
     */
    private Object handleUpdateMethod(ProceedingJoinPoint point, String tenantId) throws Throwable {
        // 对于update方法，我们依赖MyBatis拦截器或在ServiceImpl中处理租户过滤
        return point.proceed();
    }

    /**
     * 处理查询方法，对结果进行租户过滤
     */
    private Object handleQueryMethod(ProceedingJoinPoint point, String tenantId) throws Throwable {
        Object result = point.proceed();
        
        // 如果返回结果是列表，尝试进行租户过滤
        if (result instanceof List && !((List<?>) result).isEmpty()) {
            List<?> originalList = (List<?>) result;
            List<Object> filteredList = new ArrayList<>();
            
            for (Object item : originalList) {
                // 检查对象是否有tenantId字段并且符合当前租户条件
                if (hasAccessToTenantData(item, tenantId)) {
                    filteredList.add(item);
                }
            }
            
            logger.debug("租户数据过滤: 原数量={}, 过滤后数量={}", originalList.size(), filteredList.size());
            return filteredList;
        }
        
        // 如果返回单个对象，检查租户权限
        if (result != null && !hasAccessToTenantData(result, tenantId)) {
            logger.warn("租户越权访问，尝试访问非授权数据");
            return null;
        }
        
        return result;
    }
    
    /**
     * 检查对象是否有权限访问（基于tenantId字段）
     */
    private boolean hasAccessToTenantData(Object obj, String tenantId) {
        try {
            Field tenantIdField = obj.getClass().getDeclaredField("tenantId");
            if (tenantIdField != null) {
                tenantIdField.setAccessible(true);
                Object objTenantId = tenantIdField.get(obj);
                // 允许访问租户ID为空（全局数据）
                if (objTenantId == null) {
                    return true;
                }
                
                // 根据字段类型进行比较
                if (objTenantId instanceof Long && tenantId != null) {
                    // 如果是Long类型，转换后比较
                    Long longTenantId = Long.valueOf(tenantId);
                    return objTenantId.equals(longTenantId);
                } else {
                    // 其他情况直接比较
                    return objTenantId.equals(tenantId);
                }
            }
        } catch (NoSuchFieldException | IllegalAccessException | NumberFormatException e) {
            // 如果没有tenantId字段或访问异常，默认为有权限访问
            return true;
        }
        return true;
    }
}
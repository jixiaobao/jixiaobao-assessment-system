package com.ruoyi.saas.monitoring.impl;

import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.monitoring.TenantMonitoringService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 租户查询性能监控器
 * 监控租户查询操作的性能并记录相关指标
 * 
 * @author ruoyi
 */
@Aspect
@Component
public class TenantQueryPerformanceMonitor {
    
    @Autowired
    private SaasProperties saasProperties;
    
    @Autowired
    private TenantMonitoringService tenantMonitoringService;
    
    /**
     * 定义切点：拦截业务层的方法，而不是Mapper层，避免与其他性能监控组件冲突
     * 主要针对Service层的复杂业务方法进行监控
     */
    @Pointcut("execution(* com.ruoyi.saas.service.*.*(..)) || execution(* com.ruoyi.saas.service.impl.*.*(..))")
    public void servicePointcut() {}
    
    /**
     * 环绕通知：监控Service层方法的执行性能
     */
    @Around("servicePointcut()")
    public Object aroundServiceMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取当前租户ID - 从方法参数中获取租户ID，避免使用不存在的TenantContext
        String tenantId = extractTenantIdFromArgs(joinPoint.getArgs());
        
        // 获取方法名和类名
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = joinPoint.getSignature().getName();
        String operation = className + "." + methodName;
        
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        Object result = null;
        try {
            // 执行原始方法
            result = joinPoint.proceed();
            return result;
        } finally {
            // 计算执行时间
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 使用配置中的慢查询阈值
            int slowQueryThreshold = saasProperties.getMonitoring() != null ? 
                saasProperties.getMonitoring().getSlowSqlThreshold() : 5000;
            
            // 只对慢查询进行记录
            if (executionTime > slowQueryThreshold && tenantId != null) {
                String params = Arrays.toString(joinPoint.getArgs());
                tenantMonitoringService.recordSlowSql(tenantId, "Service: " + operation + "(" + params + ")", executionTime);
                
                // 记录性能指标
                tenantMonitoringService.recordMetric(tenantId, "service_execution_time", executionTime);
            }
        }
    }
    
    /**
     * 从方法参数中提取租户ID
     * 尝试从常见的参数位置或类型中获取租户ID
     */
    private String extractTenantIdFromArgs(Object[] args) {
        if (args != null && args.length > 0) {
            // 检查第一个参数是否为字符串类型（常见的租户ID参数位置）
            if (args[0] instanceof String) {
                return (String) args[0];
            }
            
            // 检查其他位置的参数
            for (Object arg : args) {
                if (arg instanceof String) {
                    // 可以根据参数名或特定模式来判断是否为租户ID
                    // 这里简单返回第一个字符串参数作为租户ID
                    return (String) arg;
                }
            }
        }
        return null;
    }
}
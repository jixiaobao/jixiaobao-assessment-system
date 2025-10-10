package com.ruoyi.saas.aspect;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.monitoring.TenantMonitoringService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 租户批量操作AOP拦截器
 * 用于监控、限制和优化租户的批量操作
 */
@Aspect
@Component
public class TenantBatchOperationAspect {

    private static final Logger log = LoggerFactory.getLogger(TenantBatchOperationAspect.class);

    @Autowired
    private TenantMonitoringService tenantMonitoringService;

    @Autowired
    private SaasProperties saasProperties;

    // 用于记录租户当前进行的批量操作数量
    private final Map<String, Integer> tenantBatchOperationCount = new ConcurrentHashMap<>();

    /**
     * 定义切点：拦截所有包含batch或Batch的service方法
     */
    @Pointcut("execution(* com.ruoyi.saas.service.*.*Batch*.*(..)) || execution(* com.ruoyi.saas.service.*.*batch*.*(..))")
    public void batchOperationPointcut() {}

    /**
     * 环绕通知：监控和优化批量操作
     */
    @Around("batchOperationPointcut()")
    public Object aroundBatchOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        String tenantId = getCurrentTenantId();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("开始拦截租户[{}]的批量操作: {}", tenantId, methodName);

        // 1. 检查批量操作数量限制
        if (!checkBatchOperationLimit(tenantId)) {
            log.warn("租户[{}]超过最大批量操作并发限制", tenantId);
            return AjaxResult.error("当前批量操作过多，请稍后重试");
        }

        // 2. 检查数据量限制
        int batchSize = calculateBatchSize(args);
        if (batchSize > saasProperties.getPerformance().getBatchOperationSize()) {
            log.warn("租户[{}]批量操作数据量[{}]超过限制[{}]", 
                    tenantId, batchSize, saasProperties.getPerformance().getBatchOperationSize());
            return AjaxResult.error("批量操作数据量超过系统限制");
        }

        // 3. 记录开始执行
        tenantBatchOperationCount.compute(tenantId, (k, v) -> v == null ? 1 : v + 1);
        long startTime = System.currentTimeMillis();
        boolean success = false;

        try {
            // 4. 执行批量操作
            Object result = joinPoint.proceed();
            success = true;
            return result;
        } catch (Exception e) {
            log.error("租户[{}]批量操作执行失败: {}", tenantId, e.getMessage(), e);
            throw e;
        } finally {
            // 5. 记录执行结果和性能指标
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            // 减少租户批量操作计数
            tenantBatchOperationCount.compute(tenantId, (k, v) -> v == null || v <= 1 ? 0 : v - 1);
            
            // 记录性能指标
            tenantMonitoringService.recordMetric(tenantId, "batch_operation_execution_time", executionTime);
            tenantMonitoringService.recordMetric(tenantId, "batch_operation_size", batchSize);
            
            // 如果执行时间超过阈值，记录为慢操作
            if (executionTime > saasProperties.getPerformance().getSlowOperationThreshold()) {
                tenantMonitoringService.recordMetric(tenantId, "slow_batch_operations", 1);
                log.warn("租户[{}]慢批量操作检测: {}，执行时间: {}ms", 
                        tenantId, methodName, executionTime);
                // 记录到慢操作缓存中
                tenantMonitoringService.recordSlowBatchOperation(tenantId, methodName, executionTime, batchSize);
            }
            
            log.info("租户[{}]批量操作完成: {}，数据量: {}，执行时间: {}ms，状态: {}",
                    tenantId, methodName, batchSize, executionTime, success ? "成功" : "失败");
        }
    }

    /**
     * 获取当前租户ID
     */
    private String getCurrentTenantId() {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            if (loginUser != null) {
                // 直接从LoginUser获取租户ID或使用默认方式
                // 由于getTenant()方法不存在，返回unknown作为默认值
                return "unknown"; // 可以根据实际LoginUser类结构修改此处
            }
        } catch (Exception e) {
            log.warn("获取当前租户信息失败: {}", e.getMessage());
        }
        return "unknown";
    }

    /**
     * 检查批量操作并发限制
     */
    private boolean checkBatchOperationLimit(String tenantId) {
        Integer currentCount = tenantBatchOperationCount.getOrDefault(tenantId, 0);
        int maxConcurrentBatch = saasProperties.getPerformance().getMaxConcurrentBatchOperations();
        return currentCount < maxConcurrentBatch;
    }

    /**
     * 计算批量操作的数据量大小
     */
    private int calculateBatchSize(Object[] args) {
        if (args == null || args.length == 0) {
            return 0;
        }

        for (Object arg : args) {
            if (arg instanceof Collection) {
                return ((Collection<?>) arg).size();
            } else if (arg instanceof Object[]) {
                return ((Object[]) arg).length;
            }
        }

        return 1; // 默认为1，表示单个操作
    }
}
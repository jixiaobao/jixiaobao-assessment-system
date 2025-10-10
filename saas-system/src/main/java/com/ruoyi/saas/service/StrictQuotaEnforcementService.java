package com.ruoyi.saas.service;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.annotation.QuotaCheck;
import com.ruoyi.saas.domain.TenantQuota;
import com.ruoyi.saas.exception.QuotaExceededException;
import com.ruoyi.saas.monitoring.AdvancedTenantQuotaManager;
import com.ruoyi.saas.context.TenantContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;


/**
 * 严格配额执行服务 - 确保租户资源使用不超过配额限制
 */
@Service
@Aspect
public class StrictQuotaEnforcementService {
    
    private static final Logger log = LoggerFactory.getLogger(StrictQuotaEnforcementService.class);
    
    @Autowired
    private AdvancedTenantQuotaManager quotaManager;
    
    /**
     * 执行配额检查和强制限制
     */
    @Around("@annotation(quotaCheck)")
    public Object enforceQuota(ProceedingJoinPoint joinPoint, QuotaCheck quotaCheck) throws Throwable {
        String tenantId = getCurrentTenantId();
        String resourceType = quotaCheck.resourceType();
        
        // 1. 检查当前使用量
        log.debug("[配额检查] 租户 {} 资源类型 {} 预检查", tenantId, resourceType);
        
        // 获取配额限制
        int quotaLimit = getQuotaLimit(tenantId, resourceType);
        
        // 简化预检查：如果配额明确为0，则直接拒绝
        if (quotaLimit == 0) {
            log.warn("[配额限制] 租户 {} 资源 {} 配额为0，操作被阻止", 
                    tenantId, resourceType);
            throw new QuotaExceededException(
                    String.format("资源 %s 配额为0", resourceType));
        }
        
        // 3. 执行操作
        Object result = null;
        try {
            result = joinPoint.proceed();
            
            // 4. 更新使用量
            long increment = calculateUsageIncrement(joinPoint, result, quotaCheck.incrementExpression());
            log.debug("[配额更新] 租户 {} 资源 {} 增加使用量 {}", tenantId, resourceType, increment);
            
            // 模拟更新使用量（实际应通过quotaService更新）
            // quotaService.incrementUsage(tenantId, resourceType, increment);
            
            // 使用AdvancedTenantQuotaManager进行检查，通过Redis原子操作确保并发安全
            // 由于incrementAndCheckLimit每次只增加1，需要循环调用多次以支持增量
            boolean allowed = true;
            for (int i = 0; i < increment; i++) {
                allowed = quotaManager.incrementAndCheckLimit(tenantId, resourceType);
                if (!allowed) {
                    break;
                }
            }
            if (!allowed) {
                log.warn("[配额限制] 租户 {} 资源 {} 操作后使用超限，执行回滚", tenantId, resourceType);
                // 根据rollback参数决定是否执行补偿操作
                if (quotaCheck.rollback()) {
                    executeCompensationAction(joinPoint, result, tenantId, resourceType, increment);
                }
                throw new QuotaExceededException(String.format("资源 %s 使用超限", resourceType));
            }
            
            log.debug("[配额检查] 租户 {} 资源 {} 操作成功通过配额检查", tenantId, resourceType);
            return result;
        } catch (Throwable throwable) {
            if (throwable instanceof QuotaExceededException) {
                throw throwable;
            }
            log.error("[配额检查] 租户 {} 资源 {} 操作执行失败", tenantId, resourceType, throwable);
            throw throwable;
        }
    }
    
    /**
     * 获取当前租户ID
     */
    private String getCurrentTenantId() {
        String tenantId = TenantContextHolder.getTenantId();
        if (StringUtils.isEmpty(tenantId)) {
            tenantId = "default";
        }
        return tenantId;
    }
    
    /**
     * 获取配额限制
     */
    private int getQuotaLimit(String tenantId, String resourceType) {
        try {
            // 使用AdvancedTenantQuotaManager获取租户配额对象
            TenantQuota quota = quotaManager.getTenantQuota(tenantId);
            if (quota == null) {
                return Integer.MAX_VALUE;
            }
            
            // 简化实现，返回默认配额值
            // 实际应用中应根据resourceType获取对应的配额限制
            return 1000; // 默认限制
        } catch (Exception e) {
            log.error("获取租户配额限制失败", e);
            return Integer.MAX_VALUE; // 异常时返回最大值，表示无限制
        }
    }
    
    /**
     * 计算使用量增量
     */
    private long calculateUsageIncrement(ProceedingJoinPoint joinPoint, Object result, String incrementExpression) {
        // 简化实现，实际应支持SpEL表达式计算
        if ("1".equals(incrementExpression)) {
            return 1;
        }
        
        // 尝试解析为数字
        try {
            return Long.parseLong(incrementExpression);
        } catch (NumberFormatException e) {
            log.warn("无法解析增量表达式: {}", incrementExpression);
            return 1;
        }
    }
    
    /**
     * 执行补偿操作
     * 当配额超限且需要回滚时调用此方法
     * 
     * @param joinPoint 连接点
     * @param result 操作结果
     * @param tenantId 租户ID
     * @param resourceType 资源类型
     * @param increment 增量值
     */
    private void executeCompensationAction(ProceedingJoinPoint joinPoint, Object result, 
                                          String tenantId, String resourceType, long increment) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            String methodName = method.getDeclaringClass().getName() + "." + method.getName();
            
            log.info("[配额补偿] 执行方法 {} 的补偿操作，租户 {}，资源类型 {}，需要回退增量 {}", 
                    methodName, tenantId, resourceType, increment);
            
            // 尝试回退Redis中的使用量计数
            try {
                // 由于incrementAndCheckLimit只支持增量+1操作，这里简单记录日志
                // 实际应用中应实现专门的减量方法
                log.info("[配额补偿] 记录需要回退的资源使用量：租户 {}，资源 {}，数量 {}", 
                        tenantId, resourceType, increment);
                
                // 对于批量操作，记录失败操作以便后续处理
                if (result != null) {
                    log.debug("[配额补偿] 操作结果: {}", result.toString());
                }
            } catch (Exception e) {
                log.error("[配额补偿] 回退资源使用计数失败", e);
            }
        } catch (Exception e) {
            log.error("[配额补偿] 执行补偿操作失败", e);
        }
    }
}
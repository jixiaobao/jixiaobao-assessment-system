package com.ruoyi.saas.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.service.TenantCacheService;

/**
 * 租户缓存清除切面
 * 自动拦截租户数据变更操作，清除相应的缓存
 * 确保数据一致性
 */
@Aspect
@Component
public class TenantCacheAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(TenantCacheAspect.class);
    
    @Autowired
    private TenantCacheService tenantCacheService;
    
    /**
     * 定义租户配置变更的切点
     * 拦截租户服务中修改租户配置的方法
     */
    @Pointcut("execution(* com.ruoyi.saas.service.ITenantService.activateTenant(..)) || " +
              "execution(* com.ruoyi.saas.service.ITenantService.createTenant(..)) || " +
              "execution(* com.ruoyi.saas.service.ITenantService.deleteTenant(..))")
    public void tenantConfigPointcut() {}
    
    /**
     * 定义用户权限变更的切点
     * 实际项目中需要根据具体的权限服务调整
     */
    @Pointcut("execution(* com.ruoyi.saas.service.ITenantService.*(..))")
    public void userPermissionPointcut() {}
    
    /**
     * 处理租户配置变更后的缓存清除
     */
    @AfterReturning("tenantConfigPointcut()")
    public void handleTenantConfigChange(JoinPoint joinPoint) {
        String tenantId = getTenantIdFromArgs(joinPoint.getArgs());
        if (tenantId != null) {
            int clearedCount = tenantCacheService.clearTenantConfigCache(tenantId);
            logger.info("租户配置变更，清除租户[{}]的配置缓存，清除键数量: {}", tenantId, clearedCount);
        }
    }
    
    /**
     * 处理用户权限变更后的缓存清除
     */
    @AfterReturning("userPermissionPointcut()")
    public void handleUserPermissionChange(JoinPoint joinPoint) {
        String tenantId = getTenantIdFromArgs(joinPoint.getArgs());
        if (tenantId != null) {
            int clearedCount = tenantCacheService.clearUserPermissionCache(tenantId);
            logger.info("用户权限变更，清除租户[{}]的权限缓存，清除键数量: {}", tenantId, clearedCount);
        }
    }
    
    /**
     * 从方法参数中提取租户ID
     * @param args 方法参数数组
     * @return 租户ID，如果无法提取则返回当前上下文的租户ID
     */
    private String getTenantIdFromArgs(Object[] args) {
        if (args != null && args.length > 0) {
            // 通常第一个参数是租户ID
            if (args[0] instanceof String) {
                String potentialTenantId = (String) args[0];
                // 简单验证是否为租户ID格式
                if (potentialTenantId != null && !potentialTenantId.isEmpty()) {
                    return potentialTenantId;
                }
            }
        }
        // 如果无法从参数中提取，使用当前上下文的租户ID
        return TenantContextHolder.getTenantId();
    }
    
    /**
     * 为其他业务服务提供缓存清除的辅助方法
     * 可以通过注入此类直接调用
     */
    public void clearCacheForCurrentTenant(String cacheType) {
        String tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            logger.warn("无法清除缓存：当前没有设置租户ID");
            return;
        }
        
        switch (cacheType) {
            case "config":
                tenantCacheService.clearTenantConfigCache(tenantId);
                break;
            case "permissions":
            case "permission":
                tenantCacheService.clearUserPermissionCache(tenantId);
                break;
            case "dict":
                tenantCacheService.clearDictCache(tenantId);
                break;
            case "system_params":
            case "params":
                tenantCacheService.clearSystemParamsCache(tenantId);
                break;
            case "user_session":
            case "session":
                tenantCacheService.clearUserSessionCache(tenantId);
                break;
            case "all":
                tenantCacheService.clearAllTenantCache(tenantId);
                break;
            default:
                logger.warn("未知的缓存类型: {}", cacheType);
                break;
        }
    }
}
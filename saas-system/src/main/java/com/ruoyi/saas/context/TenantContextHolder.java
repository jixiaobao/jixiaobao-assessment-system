package com.ruoyi.saas.context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.regex.Pattern;

/**
 * 租户上下文管理器
 * 使用ThreadLocal维护当前线程的租户ID，提供线程安全的租户上下文管理
 */
public class TenantContextHolder {
    
    private static final Logger log = LoggerFactory.getLogger(TenantContextHolder.class);
    
    /**
     * 租户ID验证正则表达式，限制为字母、数字、下划线和连字符，最大长度50
     */
    private static final Pattern TENANT_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{1,50}$");
    
    /**
     * 默认租户ID
     */
    public static final String DEFAULT_TENANT_ID = "master";
    
    /**
     * 使用ThreadLocal维护变量，为每个线程提供独立的变量副本
     * 使用withInitial确保初始值为null而非默认值
     */
    private static final ThreadLocal<String> TENANT_CONTEXT = ThreadLocal.withInitial(() -> null);
    
    /**
     * 设置当前租户ID
     * @param tenantId 租户ID
     * @throws IllegalArgumentException 当租户ID格式无效时抛出
     */
    public static void setTenantId(String tenantId) {
        try {
            // 验证租户ID格式
            if (tenantId != null && !isValidTenantId(tenantId)) {
                throw new IllegalArgumentException("无效的租户ID格式: " + tenantId);
            }
            
            if (log.isDebugEnabled()) {
                log.debug("设置租户ID: {}", tenantId);
            }
            TENANT_CONTEXT.set(tenantId);
        } catch (Exception e) {
            log.error("设置租户ID时发生异常: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * 获取当前租户ID，如果未设置则返回null
     * @return 租户ID
     */
    public static String getTenantId() {
        String tenantId = TENANT_CONTEXT.get();
        if (log.isTraceEnabled()) {
            log.trace("获取租户ID: {}", tenantId);
        }
        return tenantId;
    }
    
    /**
     * 获取当前租户ID，如果未设置则返回默认租户ID
     * @return 租户ID
     */
    public static String getTenantIdOrDefault() {
        String tenantId = getTenantId();
        return tenantId != null ? tenantId : DEFAULT_TENANT_ID;
    }
    
    /**
     * 清除当前租户ID
     */
    public static void clearTenantId() {
        try {
            TENANT_CONTEXT.remove();
            if (log.isDebugEnabled()) {
                log.debug("已清理租户上下文");
            }
        } catch (Exception e) {
            log.error("清理租户ID时发生异常: {}", e.getMessage(), e);
            // 即使发生异常也要尝试移除，避免ThreadLocal泄漏
            try {
                TENANT_CONTEXT.remove();
            } catch (Exception ex) {
                log.error("强制清理租户ID失败: {}", ex.getMessage());
            }
        }
    }
    
    /**
     * 清除当前租户ID（别名方法，保持兼容性）
     */
    public static void clear() {
        clearTenantId();
    }
    
    /**
     * 检查是否设置了租户ID
     * @return true表示已设置租户ID
     */
    public static boolean hasTenantId() {
        return TENANT_CONTEXT.get() != null;
    }
    
    /**
     * 验证租户ID格式是否有效
     * @param tenantId 租户ID
     * @return true表示格式有效
     */
    public static boolean isValidTenantId(String tenantId) {
        return tenantId != null && TENANT_ID_PATTERN.matcher(tenantId).matches();
    }
    
    /**
     * 获取当前租户ID，不带默认值（别名方法，保持兼容性）
     * @return 租户ID，如果未设置则返回null
     */
    public static String getCurrentTenantId() {
        return getTenantId();
    }
    
    /**
     * 安全地设置租户ID，忽略无效ID
     * @param tenantId 租户ID
     */
    public static void setTenantIdSafely(String tenantId) {
        if (isValidTenantId(tenantId)) {
            setTenantId(tenantId);
        }
    }
    
    /**
     * 获取ThreadLocal当前状态信息，用于调试
     * @return 线程上下文状态信息
     */
    public static String getContextInfo() {
        String tenantId = getTenantId();
        boolean hasId = hasTenantId();
        return String.format("TenantContextHolder{tenantId='%s', hasTenantId=%s}", 
                             tenantId != null ? tenantId : "null", hasId);
    }
}
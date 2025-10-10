package com.ruoyi.saas.error;

/**
 * 租户上下文错误处理器接口
 */
public interface TenantContextErrorHandler {
    /**
     * 处理租户上下文错误
     * @param e 错误异常
     * @return 是否进入回退模式
     */
    boolean handleTenantContextError(Exception e);
    
    /**
     * 检查是否处于回退模式
     * @return 是否处于回退模式
     */
    boolean isFallbackMode();
}
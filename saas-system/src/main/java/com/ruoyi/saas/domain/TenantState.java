package com.ruoyi.saas.domain;

/**
 * 租户状态枚举
 * 定义租户在生命周期中的所有可能状态
 */
public enum TenantState {
    /**
     * 已创建：租户刚刚创建，但尚未激活
     */
    CREATED,
    
    /**
     * 活跃：租户正常运行状态，可访问所有功能
     */
    ACTIVE,
    
    /**
     * 已拒绝：租户申请被管理员拒绝
     */
    REJECTED,
    
    /**
     * 已暂停：租户因违反规则等原因被临时暂停
     */
    SUSPENDED,
    
    /**
     * 已过期：租户订阅期已过，需要续费
     */
    EXPIRED,
    
    /**
     * 已归档：租户数据已归档，不再提供服务
     */
    ARCHIVED;
    
    /**
     * 将字符串转换为枚举值
     * @param status 状态字符串
     * @return 对应的TenantState枚举值
     */
    public static TenantState fromString(String status) {
        if (status == null) {
            return null;
        }
        
        try {
            return TenantState.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            // 处理无效状态
            return null;
        }
    }
    
    /**
     * 检查状态是否允许访问系统
     * @return 是否允许访问
     */
    public boolean allowsAccess() {
        return this == ACTIVE;
    }
    
    /**
     * 检查状态是否可以恢复
     * @return 是否可以恢复
     */
    public boolean canBeRestored() {
        return this == SUSPENDED || this == EXPIRED;
    }
}
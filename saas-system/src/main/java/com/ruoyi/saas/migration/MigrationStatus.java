package com.ruoyi.saas.migration;

/**
 * 迁移状态枚举
 * 定义数据迁移过程中的各种状态
 * 
 * @author ruoyi
 */
public enum MigrationStatus {
    
    /**
     * 待处理
     */
    PENDING("待处理", 0),
    
    /**
     * 准备中
     */
    PREPARING("准备中", 1),
    
    /**
     * 执行中
     */
    IN_PROGRESS("执行中", 2),
    
    /**
     * 验证中
     */
    VALIDATING("验证中", 3),
    
    /**
     * 已完成
     */
    COMPLETED("已完成", 10),
    
    /**
     * 成功
     */
    SUCCESS("成功", 12),
    
    /**
     * 已部分完成
     */
    PARTIALLY_COMPLETED("部分完成", 11),
    
    /**
     * 失败
     */
    FAILED("失败", 20),
    
    /**
     * 已取消
     */
    CANCELLED("已取消", 30),
    
    /**
     * 回滚中
     */
    ROLLING_BACK("回滚中", 40),
    
    /**
     * 已回滚
     */
    ROLLED_BACK("已回滚", 50),
    
    /**
     * 回滚失败
     */
    ROLLBACK_FAILED("回滚失败", 60);
    
    private final String label;
    private final int value;
    
    MigrationStatus(String label, int value) {
        this.label = label;
        this.value = value;
    }
    
    public String getLabel() {
        return label;
    }
    
    public int getValue() {
        return value;
    }
    
    /**
     * 根据值获取枚举
     * @param value 值
     * @return 枚举实例
     */
    public static MigrationStatus fromValue(int value) {
        for (MigrationStatus status : values()) {
            if (status.value == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown migration status value: " + value);
    }
    
    /**
     * 是否为终态
     * @return 是否为终态
     */
    public boolean isFinal() {
        return this == COMPLETED || 
               this == PARTIALLY_COMPLETED || 
               this == FAILED || 
               this == CANCELLED || 
               this == ROLLED_BACK || 
               this == ROLLBACK_FAILED;
    }
    
    /**
     * 是否成功
     * @return 是否成功
     */
    public boolean isSuccess() {
        return this == COMPLETED;
    }
    
    /**
     * 是否失败
     * @return 是否失败
     */
    public boolean isFailure() {
        return this == FAILED || this == ROLLBACK_FAILED;
    }
    
    /**
     * 是否可回滚
     * @return 是否可回滚
     */
    public boolean isRollbackable() {
        return this == COMPLETED || 
               this == PARTIALLY_COMPLETED || 
               this == FAILED;
    }
}
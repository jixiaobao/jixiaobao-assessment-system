package com.ruoyi.saas.migration;

/**
 * 验证状态枚举
 * 定义数据迁移验证过程中的各种状态
 * 
 * @author ruoyi
 */
public enum ValidationStatus {
    
    /**
     * 待验证
     */
    PENDING("待验证", 0),
    
    /**
     * 验证中
     */
    IN_PROGRESS("验证中", 1),
    
    /**
     * 验证成功
     */
    SUCCESS("验证成功", 10),
    
    /**
     * 已验证
     */
    VALIDATED("已验证", 15),
    
    /**
     * 验证失败
     */
    FAILED("验证失败", 20),
    
    /**
     * 部分成功
     */
    PARTIAL_SUCCESS("部分成功", 11),
    
    /**
     * 验证警告
     */
    WARNING("验证警告", 5);
    
    private final String label;
    private final int value;
    
    ValidationStatus(String label, int value) {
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
    public static ValidationStatus fromValue(int value) {
        for (ValidationStatus status : values()) {
            if (status.value == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown validation status value: " + value);
    }
    
    /**
     * 是否验证通过
     * @return 是否验证通过
     */
    public boolean isPassed() {
        return this == SUCCESS || this == PARTIAL_SUCCESS || this == WARNING;
    }
    
    /**
     * 是否验证失败
     * @return 是否验证失败
     */
    public boolean isFailed() {
        return this == FAILED;
    }
    
    /**
     * 是否需要注意
     * @return 是否需要注意
     */
    public boolean needsAttention() {
        return this == WARNING || this == PARTIAL_SUCCESS;
    }
}
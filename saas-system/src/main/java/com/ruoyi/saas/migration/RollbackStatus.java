package com.ruoyi.saas.migration;

/**
 * 回滚状态枚举
 * 定义数据迁移回滚操作的各种状态
 * 
 * @author ruoyi
 */
public enum RollbackStatus {
    
    /**
     * 待回滚
     */
    PENDING("PENDING", "待回滚"),
    
    /**
     * 回滚中
     */
    IN_PROGRESS("IN_PROGRESS", "回滚中"),
    
    /**
     * 回滚成功
     */
    SUCCESS("SUCCESS", "回滚成功"),
    
    /**
     * 回滚失败
     */
    FAILED("FAILED", "回滚失败"),
    
    /**
     * 回滚部分成功
     */
    PARTIAL_SUCCESS("PARTIAL_SUCCESS", "部分成功"),
    
    /**
     * 回滚取消
     */
    CANCELLED("CANCELLED", "已取消");
    
    /**
     * 状态码
     */
    private final String code;
    
    /**
     * 状态描述
     */
    private final String description;
    
    /**
     * 构造函数
     * @param code 状态码
     * @param description 状态描述
     */
    RollbackStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    /**
     * 获取状态码
     * @return 状态码
     */
    public String getCode() {
        return code;
    }
    
    /**
     * 获取状态描述
     * @return 状态描述
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据状态码获取枚举值
     * @param code 状态码
     * @return 对应的枚举值
     */
    public static RollbackStatus fromCode(String code) {
        for (RollbackStatus status : values()) {
            if (status.code.equalsIgnoreCase(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown rollback status code: " + code);
    }
    
    /**
     * 判断是否为成功状态
     * @return 是否为成功状态
     */
    public boolean isSuccess() {
        return this == SUCCESS || this == PARTIAL_SUCCESS;
    }
    
    /**
     * 判断是否为失败状态
     * @return 是否为失败状态
     */
    public boolean isFailed() {
        return this == FAILED;
    }
    
    /**
     * 判断是否为进行中状态
     * @return 是否为进行中状态
     */
    public boolean isInProgress() {
        return this == IN_PROGRESS;
    }
    
    /**
     * 判断是否为终止状态（成功、失败或取消）
     * @return 是否为终止状态
     */
    public boolean isTerminated() {
        return this == SUCCESS || this == FAILED || this == PARTIAL_SUCCESS || this == CANCELLED;
    }
}
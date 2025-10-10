package com.ruoyi.saas.compliance;

/**
 * 数据导出状态枚举
 * 表示租户数据导出任务的不同状态
 */
public enum ExportStatus {
    /**
     * 待处理：任务已创建但尚未开始执行
     */
    PENDING,
    
    /**
     * 进行中：任务正在执行
     */
    IN_PROGRESS,
    
    /**
     * 已完成：任务成功执行完成
     */
    COMPLETED,
    
    /**
     * 失败：任务执行失败
     */
    FAILED
}
package com.ruoyi.saas.deployment;

/**
 * 验证检查接口
 * 所有部署前检查项都需要实现此接口
 * 
 * @author ruoyi
 */
public interface ValidationCheck {
    
    /**
     * 获取检查项名称
     * @return 检查项名称
     */
    String getName();
    
    /**
     * 执行检查
     * @return 检查结果
     */
    CheckResult execute();
}
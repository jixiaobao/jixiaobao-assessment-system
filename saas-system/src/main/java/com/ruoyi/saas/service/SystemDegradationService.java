package com.ruoyi.saas.service;

import com.ruoyi.saas.exception.SystemDegradationException;

/**
 * 系统降级服务接口
 * 定义系统降级相关的核心功能
 */
public interface SystemDegradationService {
    
    /**
     * 初始化降级规则
     */
    void initDegradationRules();
    
    /**
     * 记录服务错误，可能触发降级
     * @param serviceName 服务名称
     */
    void recordError(String serviceName);
    
    /**
     * 记录服务超时，可能触发降级
     * @param serviceName 服务名称
     */
    void recordTimeout(String serviceName);
    
    /**
     * 触发服务降级
     * @param serviceName 服务名称
     * @param reason 降级原因
     */
    void triggerDegradation(String serviceName, String reason);
    
    /**
     * 恢复服务，退出降级状态
     * @param serviceName 服务名称
     */
    void recoverService(String serviceName);
    
    /**
     * 检查服务是否处于降级状态
     * @param serviceName 服务名称
     * @return 是否降级
     */
    boolean isServiceDegraded(String serviceName);
    
    /**
     * 触发系统级降级
     * @param reason 降级原因
     */
    void triggerSystemDegradation(String reason);
    
    /**
     * 恢复系统级降级
     */
    void recoverSystemDegradation();
    
    /**
     * 检查降级状态，如已降级则抛出异常
     * @param serviceName 服务名称
     * @throws SystemDegradationException 系统降级异常
     */
    void checkDegradationAndThrow(String serviceName) throws SystemDegradationException;
    
    /**
     * 获取当前降级状态报告
     * @return 降级状态报告
     */
    String getDegradationStatusReport();
}
package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.ExceptionRecord;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 异常告警服务接口
 * 用于实现异常告警机制，及时通知相关人员
 */
public interface ExceptionAlertService {

    /**
     * 发送异常告警
     * @param exception 异常对象
     * @param request HTTP请求
     * @param tenantId 租户ID
     */
    void sendAlert(Exception exception, HttpServletRequest request, String tenantId);

    /**
     * 批量发送异常告警
     * @param exceptions 异常记录列表
     */
    void sendBatchAlert(List<ExceptionRecord> exceptions);

    /**
     * 配置告警规则
     * @param rules 告警规则配置
     */
    void configureAlertRules(Map<String, Object> rules);

    /**
     * 获取告警规则
     * @return 告警规则配置
     */
    Map<String, Object> getAlertRules();

    /**
     * 检查是否需要告警
     * @param exceptionRecord 异常记录
     * @return 是否需要告警
     */
    boolean shouldAlert(ExceptionRecord exceptionRecord);

    /**
     * 获取告警历史
     * @param tenantId 租户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 告警历史列表
     */
    List<Map<String, Object>> getAlertHistory(String tenantId, int pageNum, int pageSize);
}
package com.ruoyi.saas.monitoring;

import com.ruoyi.saas.monitoring.model.Alert;
import com.ruoyi.saas.monitoring.model.AnomalyEvent;
import com.ruoyi.saas.monitoring.model.AlertRule;

import java.util.List;

/**
 * 告警生成服务接口
 * 用于根据异常事件和告警规则生成、更新和关闭告警
 * 
 * @author ruoyi
 */
public interface AlertGenerationService {
    
    /**
     * 根据异常事件生成告警
     * 
     * @param anomalyEvent 异常事件
     * @return 生成的告警列表
     */
    List<Alert> generateAlerts(AnomalyEvent anomalyEvent);
    
    /**
     * 批量根据异常事件生成告警
     * 
     * @param anomalyEvents 异常事件列表
     * @return 生成的告警列表
     */
    List<Alert> generateAlerts(List<AnomalyEvent> anomalyEvents);
    
    /**
     * 根据告警规则和当前指标值检查是否需要生成告警
     * 
     * @param tenantId 租户ID
     * @param rule 告警规则
     * @param currentValue 当前指标值
     * @return 生成的告警，如果不需要则返回null
     */
    Alert checkRuleAndGenerateAlert(String tenantId, AlertRule rule, double currentValue);
    
    /**
     * 更新告警状态
     * 
     * @param alertId 告警ID
     * @param status 新状态
     * @return 更新后的告警
     */
    Alert updateAlertStatus(String alertId, Alert.AlertStatus status);
    
    /**
     * 关闭告警
     * 
     * @param alertId 告警ID
     * @param resolutionNote 解决说明
     * @return 更新后的告警
     */
    Alert closeAlert(String alertId, String resolutionNote);
    
    /**
     * 根据租户ID获取活跃告警列表
     * 
     * @param tenantId 租户ID
     * @return 活跃告警列表
     */
    List<Alert> getActiveAlerts(String tenantId);
    
    /**
     * 获取所有活跃告警
     * 
     * @return 所有活跃告警列表
     */
    List<Alert> getAllActiveAlerts();
    
    /**
     * 根据告警ID获取告警详情
     * 
     * @param alertId 告警ID
     * @return 告警详情
     */
    Alert getAlertById(String alertId);
    
    /**
     * 合并相似告警，避免告警风暴
     * 
     * @param alert 新生成的告警
     * @return 是否成功合并（如果返回true表示已合并，不需要再次处理）
     */
    boolean mergeSimilarAlerts(Alert alert);
    
    /**
     * 自动解决过期的告警
     */
    void autoResolveExpiredAlerts();
    
    /**
     * 根据租户ID和时间范围获取告警历史
     * 
     * @param tenantId 租户ID
     * @param startTime 开始时间戳
     * @param endTime 结束时间戳
     * @return 告警历史列表
     */
    List<Alert> getAlertHistory(String tenantId, long startTime, long endTime);
    
    /**
     * 获取告警统计信息
     * 
     * @param tenantId 租户ID
     * @return 告警统计信息
     */
    AlertStats getAlertStats(String tenantId);
    
    /**
     * 告警统计信息类
     */
    class AlertStats {
        private long newCount;         // 新增告警数
        private long processingCount;  // 处理中告警数
        private long resolvedCount;    // 已解决告警数
        private long closedCount;      // 已关闭告警数
        private long ignoredCount;     // 已忽略告警数
        private long totalCount;       // 总告警数
        
        // Getters and Setters
        public long getNewCount() {
            return newCount;
        }
        
        public void setNewCount(long newCount) {
            this.newCount = newCount;
        }
        
        public long getProcessingCount() {
            return processingCount;
        }
        
        public void setProcessingCount(long processingCount) {
            this.processingCount = processingCount;
        }
        
        public long getResolvedCount() {
            return resolvedCount;
        }
        
        public void setResolvedCount(long resolvedCount) {
            this.resolvedCount = resolvedCount;
        }
        
        public long getClosedCount() {
            return closedCount;
        }
        
        public void setClosedCount(long closedCount) {
            this.closedCount = closedCount;
        }
        
        public long getIgnoredCount() {
            return ignoredCount;
        }
        
        public void setIgnoredCount(long ignoredCount) {
            this.ignoredCount = ignoredCount;
        }
        
        public long getTotalCount() {
            return totalCount;
        }
        
        public void setTotalCount(long totalCount) {
            this.totalCount = totalCount;
        }
    }
}
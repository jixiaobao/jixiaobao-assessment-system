package com.ruoyi.saas.monitoring.impl;

import com.ruoyi.saas.monitoring.AlertGenerationService;
import com.ruoyi.saas.monitoring.model.Alert;
import com.ruoyi.saas.monitoring.model.AnomalyEvent;
import com.ruoyi.saas.monitoring.model.AlertRule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 告警生成服务实现类
 * 实现告警的生成、合并、状态管理等功能
 * 
 * @author ruoyi
 */
@Service
public class AlertGenerationServiceImpl implements AlertGenerationService {
    
    private static final Logger logger = LoggerFactory.getLogger(AlertGenerationServiceImpl.class);
    

    
    // 存储所有告警的内存数据库（实际项目中应该使用持久化存储）
    private final ConcurrentHashMap<String, Alert> alerts = new ConcurrentHashMap<>();
    
    // 存储按租户ID分组的活跃告警
    private final ConcurrentHashMap<String, List<String>> activeAlertsByTenant = new ConcurrentHashMap<>();
    
    // 合并间隔配置（秒）
    private final Map<String, Integer> mergeIntervalConfig = new HashMap<String, Integer>() {
        {
            put("CPU_OVERUSE", 300);        // CPU告警5分钟内合并
            put("MEMORY_OVERUSE", 300);     // 内存告警5分钟内合并
            put("DISK_OVERUSE", 180);       // 磁盘告警3分钟内合并
            put("API_ERROR_RATE_HIGH", 60); // API错误率告警1分钟内合并
            put("RESPONSE_TIME_HIGH", 60);   // 响应时间告警1分钟内合并
        }
    };
    
    @Override
    public List<Alert> generateAlerts(AnomalyEvent anomalyEvent) {
        List<Alert> result = new ArrayList<>();
        Alert alert = createAlertFromAnomaly(anomalyEvent);
        
        // 检查是否需要合并相似告警
        if (!mergeSimilarAlerts(alert)) {
            // 如果不需要合并，则保存新告警
            saveAlert(alert);
            result.add(alert);
            logger.info("为租户 {} 生成新告警: {}", alert.getTenantId(), alert.getId());
        }
        
        return result;
    }
    
    @Override
    public List<Alert> generateAlerts(List<AnomalyEvent> anomalyEvents) {
        List<Alert> result = new ArrayList<>();
        
        for (AnomalyEvent event : anomalyEvents) {
            List<Alert> alerts = generateAlerts(event);
            result.addAll(alerts);
        }
        
        return result;
    }
    
    @Override
    public Alert checkRuleAndGenerateAlert(String tenantId, AlertRule rule, double currentValue) {
        // 检查规则条件是否满足
        boolean conditionMet = evaluateCondition(rule.getCondition(), currentValue, rule.getThreshold());
        
        if (conditionMet) {
            // 创建告警对象
            Alert alert = new Alert();
            // 不再需要手动设置ID，构造函数已自动生成
            alert.setTenantId(tenantId);
            alert.setAlertType(rule.getMetricName());
            alert.setMessage(String.format("指标 %s 超过阈值 %.2f，当前值 %.2f", 
                rule.getMetricName(), rule.getThreshold(), currentValue));
            alert.setSeverity(convertToAlertSeverity(rule.getSeverity()));
            
            // 检查是否需要合并
            alert.setStatus(Alert.AlertStatus.NEW);
            // 使用LocalDateTime而不是long时间戳
            alert.setCreatedAt(LocalDateTime.now());
            alert.setUpdatedAt(LocalDateTime.now());
            
            // 检查是否需要合并
            if (!mergeSimilarAlerts(alert)) {
                saveAlert(alert);
                return alert;
            }
        }
        
        return null;
    }
    
    @Override
    public Alert updateAlertStatus(String alertId, Alert.AlertStatus status) {
        Alert alert = alerts.get(alertId);
        if (alert != null) {
            alert.setStatus(status);
            alert.setUpdatedAt(LocalDateTime.now());
            
            // 更新活跃告警列表
            updateActiveAlertsByTenant(alert);
            
            logger.info("告警 {} 状态更新为: {}", alertId, status);
        }
        
        return alert;
    }
    
    @Override
    public Alert closeAlert(String alertId, String resolutionNote) {
        Alert alert = updateAlertStatus(alertId, Alert.AlertStatus.CLOSED);
        if (alert != null) {
            alert.setResolutionNote(resolutionNote);
            alert.setResolveTime(System.currentTimeMillis());
            logger.info("告警 {} 已关闭，解决说明: {}", alertId, resolutionNote);
        }
        
        return alert;
    }
    
    @Override
    public List<Alert> getActiveAlerts(String tenantId) {
        List<String> alertIds = activeAlertsByTenant.getOrDefault(tenantId, Collections.emptyList());
        return alertIds.stream()
            .map(alerts::get)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Alert> getAllActiveAlerts() {
        return alerts.values().stream()
            .filter(alert -> alert.getStatus() == Alert.AlertStatus.NEW || 
                            alert.getStatus() == Alert.AlertStatus.PROCESSING)
            .collect(Collectors.toList());
    }
    
    @Override
    public Alert getAlertById(String alertId) {
        return alerts.get(alertId);
    }
    
    @Override
    public boolean mergeSimilarAlerts(Alert alert) {
        String tenantId = alert.getTenantId();
        String alertType = alert.getAlertType();
        Alert.AlertSeverity alertSeverity = alert.getSeverity();
        AnomalyEvent.AnomalySeverity severity = convertToAnomalySeverity(alertSeverity);
        
        int mergeInterval = mergeIntervalConfig.getOrDefault(alertType, 300);
        
        // 查找相同租户、相同类型、相同严重程度且在合并时间窗口内的活跃告警
        List<String> tenantAlertIds = activeAlertsByTenant.getOrDefault(tenantId, Collections.emptyList());
        for (String alertId : tenantAlertIds) {
            Alert existingAlert = alerts.get(alertId);
            if (existingAlert != null && 
                existingAlert.getAlertType().equals(alertType) && 
                convertToAnomalySeverity(existingAlert.getSeverity()) == severity && 
                // 计算时间差（秒）
                (System.currentTimeMillis() / 1000 - existingAlert.getCreatedAt().toEpochSecond(ZoneOffset.UTC)) < mergeInterval) {
                
                // 合并告警：增加发生次数并更新时间
                existingAlert.setOccurrenceCount(existingAlert.getOccurrenceCount() + 1);
                existingAlert.setUpdatedAt(LocalDateTime.now());
                // 我们没有lastOccurrenceTime字段，但可以更新updatedAt作为替代
                existingAlert.setUpdatedAt(LocalDateTime.now());
                
                logger.info("告警已合并: 原告警ID={}, 新增告警ID={}", alertId, alert.getId());
                return true;
            }
        }
        
        return false;
    }
    
    @Override
    public void autoResolveExpiredAlerts() {
        // 24小时前的时间
        LocalDateTime autoResolveThreshold = LocalDateTime.now().minusHours(24);
        
        List<String> alertsToResolve = alerts.values().stream()
            .filter(alert -> alert.getStatus() == Alert.AlertStatus.NEW && 
                            alert.getCreatedAt().isBefore(autoResolveThreshold))
            .map(Alert::getId)
            .collect(Collectors.toList());
        
        for (String alertId : alertsToResolve) {
            updateAlertStatus(alertId, Alert.AlertStatus.RESOLVED);
            logger.info("自动解决过期告警: {}", alertId);
        }
    }
    
    @Override
    public List<Alert> getAlertHistory(String tenantId, long startTime, long endTime) {
        // 将long时间戳转换为LocalDateTime
        LocalDateTime startLocalDateTime = LocalDateTime.ofEpochSecond(startTime / 1000, (int)(startTime % 1000) * 1000000, ZoneOffset.UTC);
        LocalDateTime endLocalDateTime = LocalDateTime.ofEpochSecond(endTime / 1000, (int)(endTime % 1000) * 1000000, ZoneOffset.UTC);
        
        return alerts.values().stream()
            .filter(alert -> alert.getTenantId().equals(tenantId) && 
                            !alert.getCreatedAt().isBefore(startLocalDateTime) && 
                            !alert.getCreatedAt().isAfter(endLocalDateTime))
            .sorted(Comparator.comparing(Alert::getCreatedAt).reversed())
            .collect(Collectors.toList());
    }
    
    @Override
    public AlertStats getAlertStats(String tenantId) {
        List<Alert> tenantAlerts = alerts.values().stream()
            .filter(alert -> alert.getTenantId().equals(tenantId))
            .collect(Collectors.toList());
        
        AlertStats stats = new AlertStats();
        stats.setTotalCount(tenantAlerts.size());
        
        for (Alert alert : tenantAlerts) {
            switch (alert.getStatus()) {
                case NEW:
                    stats.setNewCount(stats.getNewCount() + 1);
                    break;
                case PROCESSING:
                    stats.setProcessingCount(stats.getProcessingCount() + 1);
                    break;
                case RESOLVED:
                    stats.setResolvedCount(stats.getResolvedCount() + 1);
                    break;
                case CLOSED:
                    stats.setClosedCount(stats.getClosedCount() + 1);
                    break;
                case IGNORED:
                    stats.setIgnoredCount(stats.getIgnoredCount() + 1);
                    break;
            }
        }
        
        return stats;
    }
    
    /**
     * 从异常事件创建告警
     */
    private Alert createAlertFromAnomaly(AnomalyEvent anomalyEvent) {
        Alert alert = new Alert();
        // 不再需要手动设置ID，构造函数已自动生成
        alert.setTenantId(anomalyEvent.getTenantId());
        alert.setAlertType(anomalyEvent.getType());
        alert.setMessage(anomalyEvent.getMessage());
        alert.setSeverity(convertToAlertSeverity(anomalyEvent.getSeverity()));
        
        alert.setStatus(Alert.AlertStatus.NEW);
        // 使用LocalDateTime而不是long时间戳
        alert.setCreatedAt(LocalDateTime.now());
        alert.setUpdatedAt(LocalDateTime.now());
        // 设置发生次数
        alert.setOccurrenceCount(1);
        
        // 暂时不处理附加信息，因为Alert类没有相应的方法
        // Map<String, Object> additionalInfo = anomalyEvent.getAdditionalInfo();
        // if (additionalInfo != null && !additionalInfo.isEmpty()) {
        //     // 可以考虑将附加信息添加到message中或其他方式处理
        // }
        
        return alert;
    }
    
    /**
     * 保存告警到内存数据库
     */
    private void saveAlert(Alert alert) {
        alerts.put(alert.getId(), alert);
        
        // 更新活跃告警列表
        updateActiveAlertsByTenant(alert);
    }
    
    /**
     * 将AnomalySeverity转换为AlertSeverity
     */
    private Alert.AlertSeverity convertToAlertSeverity(AnomalyEvent.AnomalySeverity anomalySeverity) {
        switch (anomalySeverity) {
            case INFO:
                return Alert.AlertSeverity.INFO;
            case WARNING:
                return Alert.AlertSeverity.WARNING;
            case ERROR:
                return Alert.AlertSeverity.ERROR;
            case CRITICAL:
                return Alert.AlertSeverity.CRITICAL;
            default:
                return Alert.AlertSeverity.WARNING;
        }
    }
    
    /**
     * 将AlertSeverity转换为AnomalySeverity
     */
    private AnomalyEvent.AnomalySeverity convertToAnomalySeverity(Alert.AlertSeverity alertSeverity) {
        switch (alertSeverity) {
            case INFO:
                return AnomalyEvent.AnomalySeverity.INFO;
            case WARNING:
                return AnomalyEvent.AnomalySeverity.WARNING;
            case ERROR:
                return AnomalyEvent.AnomalySeverity.ERROR;
            case CRITICAL:
            case FATAL:
                return AnomalyEvent.AnomalySeverity.CRITICAL;
            default:
                return AnomalyEvent.AnomalySeverity.WARNING;
        }
    }
    
    /**
     * 更新按租户ID分组的活跃告警列表
     */
    private void updateActiveAlertsByTenant(Alert alert) {
        String tenantId = alert.getTenantId();
        
        // 清理旧的活跃告警列表
        activeAlertsByTenant.computeIfPresent(tenantId, (k, v) -> {
            List<String> updated = v.stream()
                .filter(id -> {
                    Alert a = alerts.get(id);
                    return a != null && 
                           (a.getStatus() == Alert.AlertStatus.NEW || 
                            a.getStatus() == Alert.AlertStatus.PROCESSING);
                })
                .collect(Collectors.toList());
            
            // 如果当前告警是活跃状态，则添加到列表
            if (alert.getStatus() == Alert.AlertStatus.NEW || 
                alert.getStatus() == Alert.AlertStatus.PROCESSING) {
                updated.add(alert.getId());
            }
            
            return updated;
        });
        
        // 如果租户没有活跃告警列表但当前告警是活跃的，创建新列表
        if (activeAlertsByTenant.get(tenantId) == null && 
            (alert.getStatus() == Alert.AlertStatus.NEW || 
             alert.getStatus() == Alert.AlertStatus.PROCESSING)) {
            List<String> newList = new ArrayList<>();
            newList.add(alert.getId());
            activeAlertsByTenant.put(tenantId, newList);
        }
    }
    

    
    /**
     * 评估条件表达式
     */
    private boolean evaluateCondition(String conditionExpression, double currentValue, double threshold) {
        switch (conditionExpression) {
            case ">":
                return currentValue > threshold;
            case ">=":
                return currentValue >= threshold;
            case "<":
                return currentValue < threshold;
            case "<=":
                return currentValue <= threshold;
            case "==":
                return Math.abs(currentValue - threshold) < 0.001; // 浮点数比较
            default:
                logger.warn("不支持的条件表达式: {}", conditionExpression);
                return false;
        }
    }
    

}
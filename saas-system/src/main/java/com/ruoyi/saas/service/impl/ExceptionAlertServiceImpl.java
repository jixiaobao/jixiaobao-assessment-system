package com.ruoyi.saas.service.impl;

import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.saas.domain.ExceptionRecord;
import com.ruoyi.saas.service.ExceptionAlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 异常告警服务实现类
 */
@Service
public class ExceptionAlertServiceImpl implements ExceptionAlertService {

    private static final Logger log = LoggerFactory.getLogger(ExceptionAlertServiceImpl.class);

    @Autowired
    private RedisCache redisCache;

    @Value("${saas.exception.alert.enabled:true}")
    private boolean alertEnabled;

    @Value("${saas.exception.alert.interval:5}")
    private int alertIntervalMinutes;

    @Value("${saas.exception.alert.webhook.url:}")
    private String webhookUrl;

    // 告警规则配置
    private Map<String, Object> alertRules = new ConcurrentHashMap<>();

    // 严重异常类型列表
    private List<String> criticalExceptionTypes = Arrays.asList(
            "OutOfMemoryError",
            "StackOverflowError",
            "NullPointerException",
            "DatabaseException",
            "AccessDeniedException"
    );

    // 忽略的异常类型
    private List<String> ignoredExceptionTypes = Arrays.asList(
            "NotFoundException",
            "ValidationException"
    );

    public ExceptionAlertServiceImpl() {
        // 初始化默认告警规则
        initDefaultRules();
    }

    /**
     * 初始化默认告警规则
     */
    private void initDefaultRules() {
        alertRules.put("enabled", true);
        alertRules.put("intervalMinutes", 5);
        alertRules.put("criticalThreshold", 3);  // 严重异常阈值
        alertRules.put("warningThreshold", 10);  // 警告级别阈值
        alertRules.put("sameTypeThreshold", 5);  // 相同类型异常阈值
        alertRules.put("webhookEnabled", StringUtils.isNotEmpty(webhookUrl));
        alertRules.put("mailEnabled", false);
        alertRules.put("smsEnabled", false);
    }

    @Override
    public void sendAlert(Exception exception, HttpServletRequest request, String tenantId) {
        if (!alertEnabled || !(Boolean)alertRules.getOrDefault("enabled", false)) {
            return;
        }

        try {
            // 创建异常记录
            ExceptionRecord record = new ExceptionRecord();
            record.setTenantId(tenantId);
            record.setExceptionType(exception.getClass().getName());
            record.setExceptionMessage(exception.getMessage());
            record.setRequestUrl(request != null ? request.getRequestURI() : "");
            record.setRequestMethod(request != null ? request.getMethod() : "");
            record.setClientIp(request != null ? request.getRemoteAddr() : "");
            record.setUserAgent(request != null ? request.getHeader("User-Agent") : "");
            record.setOccurTime(new Date());

            // 检查是否需要告警
            if (shouldAlert(record)) {
                // 检查告警频率限制
                if (!isAlertRateLimited(tenantId, exception.getClass().getName())) {
                    // 根据异常类型选择告警级别
                    AlertLevel level = determineAlertLevel(record);
                    
                    // 发送告警
                    doSendAlert(record, level);
                    
                    // 记录告警频率控制
                    markAlertSent(tenantId, exception.getClass().getName());
                }
            }
        } catch (Exception e) {
            log.error("发送异常告警失败", e);
        }
    }

    @Override
    public void sendBatchAlert(List<ExceptionRecord> exceptions) {
        if (exceptions == null || exceptions.isEmpty()) {
            return;
        }

        // 按租户和异常类型分组
        Map<String, Map<String, List<ExceptionRecord>>> groupedExceptions = exceptions.stream()
                .filter(this::shouldAlert)
                .collect(Collectors.groupingBy(
                        ExceptionRecord::getTenantId,
                        Collectors.groupingBy(ExceptionRecord::getExceptionType)
                ));

        // 对每个组发送批量告警
        groupedExceptions.forEach((tenantId, typeMap) -> {
            typeMap.forEach((exceptionType, records) -> {
                try {
                    if (records.size() >= getThresholdByLevel(AlertLevel.WARNING)) {
                        ExceptionRecord representative = records.get(0);
                        AlertLevel level = determineAlertLevel(representative);
                        
                        // 构建批量告警消息
                        String message = buildBatchAlertMessage(tenantId, exceptionType, records);
                        log.warn("[批量告警] {}", message);
                        
                        // 发送批量告警
                        doSendBatchAlert(tenantId, exceptionType, records, level);
                    }
                } catch (Exception e) {
                    log.error("发送批量异常告警失败", e);
                }
            });
        });
    }

    @Override
    public void configureAlertRules(Map<String, Object> rules) {
        if (rules != null && !rules.isEmpty()) {
            // 创建新的规则集合，然后原子性地替换，确保线程安全
            Map<String, Object> newAlertRules = new ConcurrentHashMap<>(alertRules);
            newAlertRules.putAll(rules);
            
            // 原子性地替换整个规则集合
            this.alertRules = newAlertRules;
            log.info("异常告警规则已更新: {}", alertRules);
        }
    }

    @Override
    public Map<String, Object> getAlertRules() {
        return new HashMap<>(alertRules);
    }

    @Override
    public boolean shouldAlert(ExceptionRecord exceptionRecord) {
        // 检查是否禁用告警
        if (!(Boolean)alertRules.getOrDefault("enabled", false)) {
            return false;
        }

        // 检查是否为忽略的异常类型
        String exceptionType = exceptionRecord.getExceptionType();
        for (String ignoredType : ignoredExceptionTypes) {
            if (exceptionType.contains(ignoredType)) {
                return false;
            }
        }

        // 检查异常消息是否包含敏感信息或特定模式
        String message = exceptionRecord.getExceptionMessage();
        if (StringUtils.isEmpty(message)) {
            return false;
        }

        // 可以添加更多自定义规则
        return true;
    }

    @Override
    public List<Map<String, Object>> getAlertHistory(String tenantId, int pageNum, int pageSize) {
        // 实现从Redis或数据库获取告警历史记录
        // 此处为示例实现，实际应连接到存储层
        List<Map<String, Object>> history = new ArrayList<>();
        
        // 模拟数据
        Map<String, Object> record = new HashMap<>();
        record.put("id", 1L);
        record.put("tenantId", tenantId);
        record.put("exceptionType", "NullPointerException");
        record.put("alertLevel", "CRITICAL");
        record.put("alertTime", new Date());
        record.put("alertMethod", "WEBHOOK");
        record.put("status", "SENT");
        history.add(record);
        
        return history;
    }

    /**
     * 确定告警级别
     */
    private AlertLevel determineAlertLevel(ExceptionRecord record) {
        String exceptionType = record.getExceptionType();
        
        // 检查是否为严重异常
        for (String criticalType : criticalExceptionTypes) {
            if (exceptionType.contains(criticalType)) {
                return AlertLevel.CRITICAL;
            }
        }
        
        return AlertLevel.WARNING;
    }

    /**
     * 获取指定级别阈值
     */
    private int getThresholdByLevel(AlertLevel level) {
        switch (level) {
            case CRITICAL:
                return (int) alertRules.getOrDefault("criticalThreshold", 3);
            case WARNING:
            default:
                return (int) alertRules.getOrDefault("warningThreshold", 10);
        }
    }

    /**
     * 检查告警频率限制
     */
    private boolean isAlertRateLimited(String tenantId, String exceptionType) {
        String cacheKey = String.format("exception_alert_limit:%s:%s", tenantId, exceptionType);
        Integer count = redisCache.getCacheObject(cacheKey);
        
        if (count != null && count > 0) {
            return true;
        }
        
        return false;
    }

    /**
     * 标记告警已发送，设置频率限制
     */
    private void markAlertSent(String tenantId, String exceptionType) {
        String cacheKey = String.format("exception_alert_limit:%s:%s", tenantId, exceptionType);
        int expireMinutes = (int) alertRules.getOrDefault("intervalMinutes", alertIntervalMinutes);
        redisCache.setCacheObject(cacheKey, 1, expireMinutes, java.util.concurrent.TimeUnit.MINUTES);
    }

    /**
     * 执行发送告警
     */
    private void doSendAlert(ExceptionRecord record, AlertLevel level) {
        try {
            String alertMessage = buildAlertMessage(record, level);
            log.warn("[异常告警] [{}] {}", level, alertMessage);
            
            // 根据配置的告警方式发送
            if ((boolean) alertRules.getOrDefault("webhookEnabled", false)) {
                sendWebhookAlert(record, level, alertMessage);
            }
            
            // 可以添加邮件、短信等其他告警方式
        } catch (Exception e) {
            log.error("执行异常告警发送失败", e);
        }
    }

    /**
     * 执行发送批量告警
     */
    private void doSendBatchAlert(String tenantId, String exceptionType, List<ExceptionRecord> records, AlertLevel level) {
        // 实现批量告警逻辑
        String message = buildBatchAlertMessage(tenantId, exceptionType, records);
        log.warn("[批量异常告警] [{}] {}", level, message);
        
        // 发送webhook等告警
    }

    /**
     * 构建告警消息
     */
    private String buildAlertMessage(ExceptionRecord record, AlertLevel level) {
        return String.format(
                "租户[%s]发生%s异常: %s\n请求URL: %s\n异常类型: %s\n时间: %s\nIP: %s",
                record.getTenantId(),
                level,
                StringUtils.substring(record.getExceptionMessage(), 0, 200),
                record.getRequestUrl(),
                record.getExceptionType(),
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(record.getOccurTime()),
                record.getClientIp()
        );
    }

    /**
     * 构建批量告警消息
     */
    private String buildBatchAlertMessage(String tenantId, String exceptionType, List<ExceptionRecord> records) {
        return String.format(
                "租户[%s]在短时间内发生%s次%s异常，首次发生: %s，最近发生: %s",
                tenantId,
                records.size(),
                exceptionType,
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(records.get(0).getOccurTime()),
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(records.get(records.size() - 1).getOccurTime())
        );
    }

    /**
     * 发送Webhook告警
     */
    private void sendWebhookAlert(ExceptionRecord record, AlertLevel level, String message) {
        if (StringUtils.isEmpty(webhookUrl)) {
            return;
        }
        
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("level", level.name());
            payload.put("tenantId", record.getTenantId());
            payload.put("exceptionType", record.getExceptionType());
            payload.put("message", message);
            payload.put("timestamp", System.currentTimeMillis());
            
            // 发送HTTP请求到webhook
            try {
                ObjectMapper mapper = new ObjectMapper();
                String jsonPayload = mapper.writeValueAsString(payload);
                HttpUtils.sendPost(webhookUrl, "application/json", jsonPayload);
            } catch (Exception e) {
                log.error("JSON序列化失败", e);
                throw e;
            }
        } catch (Exception e) {
            log.error("发送Webhook告警失败", e);
        }
    }

    /**
     * 告警级别枚举
     */
    public enum AlertLevel {
        CRITICAL,  // 严重
        WARNING    // 警告
    }
}
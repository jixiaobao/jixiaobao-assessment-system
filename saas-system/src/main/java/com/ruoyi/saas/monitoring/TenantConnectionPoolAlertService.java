package com.ruoyi.saas.monitoring;

import com.ruoyi.saas.service.AlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 租户连接池告警服务
 * 负责监控连接池状态并在异常情况下发送告警
 *
 * @author ruoyi
 */
@Service
public class TenantConnectionPoolAlertService {

    private static final Logger log = LoggerFactory.getLogger(TenantConnectionPoolAlertService.class);

    @Autowired
    private TenantMetricsStorageService metricsStorageService;

    @Autowired
    private AlertService alertService;

    // 告警阈值配置
    private static final int ACTIVE_CONNECTION_THRESHOLD = 80; // 活跃连接百分比阈值
    private static final int WAIT_THREAD_THRESHOLD = 10; // 等待线程数阈值
    private static final int ERROR_COUNT_THRESHOLD = 5; // 错误计数阈值
    private static final long CONNECTION_LEAK_THRESHOLD = 60000; // 连接泄漏检测阈值（毫秒）

    // 告警频率控制（防止告警风暴）
    private final Map<String, Long> lastAlertTime = new ConcurrentHashMap<>();
    private static final long ALERT_INTERVAL_MS = 5 * 60 * 1000; // 5分钟告警间隔

    /**
     * 检查所有租户的连接池状态并发送告警
     */
    public void checkAllTenantsAndAlert() {
        try {
            // 获取所有租户的最新指标
            Map<String, TenantConnectionPoolMetrics> allMetrics = metricsStorageService.getAllLatestMetrics();

            for (Map.Entry<String, TenantConnectionPoolMetrics> entry : allMetrics.entrySet()) {
                String tenantId = entry.getKey();
                TenantConnectionPoolMetrics metrics = entry.getValue();

                // 检查单个租户的连接池状态
                List<String> anomalies = checkTenantConnectionPool(tenantId, metrics);

                // 如果发现异常，发送告警
                if (!anomalies.isEmpty() && canSendAlert(tenantId)) {
                    sendConnectionPoolAlert(tenantId, anomalies, metrics);
                }
            }
        } catch (Exception e) {
            log.error("检查租户连接池状态时发生错误", e);
        }
    }

    /**
     * 检查单个租户的连接池状态
     *
     * @param tenantId 租户ID
     * @param metrics 连接池指标
     * @return 异常信息列表
     */
    public List<String> checkTenantConnectionPool(String tenantId, TenantConnectionPoolMetrics metrics) {
        List<String> anomalies = new ArrayList<>();

        // 1. 检查活跃连接使用率
        if (metrics.getMaxActive() > 0) {
            double usageRatio = (double) metrics.getActiveConnections() / metrics.getMaxActive() * 100;
            if (usageRatio >= ACTIVE_CONNECTION_THRESHOLD) {
                anomalies.add(String.format("连接池使用率过高: %.2f%% (阈值: %d%%)", 
                        usageRatio, ACTIVE_CONNECTION_THRESHOLD));
            }
        }

        // 2. 检查等待线程数
        if (metrics.getWaitThreadCount() >= WAIT_THREAD_THRESHOLD) {
            anomalies.add(String.format("等待连接的线程数过多: %d (阈值: %d)", 
                    metrics.getWaitThreadCount(), WAIT_THREAD_THRESHOLD));
        }

        // 3. 检查错误计数
        if (metrics.getErrorCount() >= ERROR_COUNT_THRESHOLD) {
            anomalies.add(String.format("连接错误计数过高: %d (阈值: %d)", 
                    metrics.getErrorCount(), ERROR_COUNT_THRESHOLD));
        }

        // 4. 检查连接泄漏（通过最大等待时间和活跃时间判断）
        if (metrics.getMaxWaitTime() > CONNECTION_LEAK_THRESHOLD) {
            anomalies.add(String.format("检测到潜在的连接泄漏: 最大等待时间 %dms (阈值: %dms)", 
                    metrics.getMaxWaitTime(), CONNECTION_LEAK_THRESHOLD));
        }

        // 5. 检查连接池是否几乎耗尽
        if (metrics.getPoolingCount() > 0 && 
                metrics.getActiveConnections() >= metrics.getPoolingCount() * 0.95) {
            anomalies.add("连接池几乎耗尽，活跃连接接近池容量");
        }

        // 6. 检查回滚次数异常
        if (metrics.getRollbackCount() > metrics.getCloseCount() * 0.3) {
            anomalies.add(String.format("事务回滚率异常: %d次回滚 / %d次关闭", 
                    metrics.getRollbackCount(), metrics.getCloseCount()));
        }

        return anomalies;
    }

    /**
     * 发送连接池告警
     *
     * @param tenantId 租户ID
     * @param anomalies 异常信息列表
     * @param metrics 连接池指标
     */
    private void sendConnectionPoolAlert(String tenantId, List<String> anomalies, TenantConnectionPoolMetrics metrics) {
        try {
            // 构建告警标题和消息
            String title = String.format("[连接池告警] 租户 %s 连接池异常", tenantId);
            StringBuilder messageBuilder = new StringBuilder();
            messageBuilder.append("检测到租户连接池异常情况：\n");

            for (String anomaly : anomalies) {
                messageBuilder.append("- ").append(anomaly).append("\n");
            }

            // 添加详细指标信息
            messageBuilder.append("\n详细指标：");
            messageBuilder.append("\n- 活跃连接数: ").append(metrics.getActiveConnections());
            messageBuilder.append("\n- 空闲连接数: ").append(metrics.getIdleConnections());
            messageBuilder.append("\n- 最大活跃连接: ").append(metrics.getMaxActive());
            messageBuilder.append("\n- 等待线程数: ").append(metrics.getWaitThreadCount());
            messageBuilder.append("\n- 错误计数: ").append(metrics.getErrorCount());
            messageBuilder.append("\n- 最大等待时间: ").append(metrics.getMaxWaitTime()).append("ms");

            // 添加附加参数
            Map<String, Object> params = new HashMap<>();
            params.put("tenantId", tenantId);
            params.put("activeConnections", metrics.getActiveConnections());
            params.put("waitThreadCount", metrics.getWaitThreadCount());
            params.put("errorCount", metrics.getErrorCount());
            params.put("timestamp", System.currentTimeMillis());

            // 发送告警
            alertService.sendAlert(title, messageBuilder.toString(), params);

            // 更新最后告警时间
            lastAlertTime.put(tenantId, System.currentTimeMillis());

            log.warn("已发送租户 {} 的连接池告警，异常数: {}", tenantId, anomalies.size());
        } catch (Exception e) {
            log.error("发送租户 {} 的连接池告警失败", tenantId, e);
        }
    }

    /**
     * 检查是否可以发送告警（频率控制）
     *
     * @param tenantId 租户ID
     * @return 是否可以发送告警
     */
    private boolean canSendAlert(String tenantId) {
        Long lastTime = lastAlertTime.get(tenantId);
        long currentTime = System.currentTimeMillis();
        
        // 如果从未发送过告警或者已经过了告警间隔时间，则可以发送
        return lastTime == null || (currentTime - lastTime) >= ALERT_INTERVAL_MS;
    }

    /**
     * 检查特定租户的连接池是否存在异常
     *
     * @param tenantId 租户ID
     * @return 异常信息列表，如果没有异常则返回空列表
     */
    public List<String> checkTenantAnomalies(String tenantId) {
        TenantConnectionPoolMetrics metrics = metricsStorageService.getLatestMetricsByTenant(tenantId);
        if (metrics == null) {
            List<String> result = new ArrayList<>();
            result.add("未找到租户的连接池指标数据");
            return result;
        }
        return checkTenantConnectionPool(tenantId, metrics);
    }
    
    /**
     * 检查连接池状态并发送告警（兼容方法）
     * 
     * @param tenantId 租户ID
     * @param metrics 连接池指标
     */
    public void checkConnectionPoolStatus(String tenantId, TenantConnectionPoolMetrics metrics) {
        // 检查单个租户的连接池状态
        List<String> anomalies = checkTenantConnectionPool(tenantId, metrics);
        
        // 如果发现异常，发送告警
        if (!anomalies.isEmpty() && canSendAlert(tenantId)) {
            sendConnectionPoolAlert(tenantId, anomalies, metrics);
        }
    }
}
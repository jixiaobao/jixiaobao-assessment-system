package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.exception.SystemDegradationException;
import com.ruoyi.saas.service.SystemDegradationService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 系统降级策略服务实现
 * 管理系统降级规则、触发机制和状态
 */
@Service
public class SystemDegradationServiceImpl implements SystemDegradationService {
    
    private static final Logger log = LoggerFactory.getLogger(SystemDegradationServiceImpl.class);
    
    // 系统降级开关
    private final AtomicBoolean systemDegradationEnabled = new AtomicBoolean(false);
    
    // 各功能模块降级状态
    private final Map<String, Boolean> moduleDegradationStatus = new ConcurrentHashMap<>();
    
    // 错误计数，用于触发降级
    private final Map<String, AtomicInteger> errorCounter = new ConcurrentHashMap<>();
    
    // 超时计数，用于触发降级
    private final Map<String, AtomicInteger> timeoutCounter = new ConcurrentHashMap<>();
    
    // 最后错误时间，用于自动恢复
    private final Map<String, AtomicLong> lastErrorTime = new ConcurrentHashMap<>();
    
    // 定时器，用于自动恢复和重置计数器
    private final Timer timer;
    
    // 降级规则配置
    private final Map<String, DegradationRule> degradationRules = new ConcurrentHashMap<>();
    
    /**
     * 构造函数，初始化定时器
     */
    public SystemDegradationServiceImpl() {
        // 初始化定时器，用于自动恢复和重置计数器
        this.timer = new Timer("System-Degradation-Timer", true);
        
        // 每隔10秒检查一次自动恢复条件
        this.timer.schedule(new TimerTask() {
            @Override
            public void run() {
                checkAutoRecovery();
                resetCountersIfNeeded();
            }
        }, 10000, 10000);
        
        // 初始化降级规则
        initDegradationRules();
    }
    
    /**
     * 记录服务超时，可能触发降级
     * @param serviceName 服务名称
     */
    public void recordTimeout(String serviceName) {
        if (!degradationRules.containsKey(serviceName)) {
            return;
        }
        
        // 增加超时计数
        AtomicInteger counter = timeoutCounter.computeIfAbsent(serviceName, k -> new AtomicInteger(0));
        int currentCount = counter.incrementAndGet();
        
        // 更新最后错误时间
        updateLastErrorTime(serviceName);
        
        // 检查是否触发降级条件（超时次数达到阈值）
        DegradationRule rule = degradationRules.get(serviceName);
        if (currentCount >= rule.getErrorThreshold() / 2) { // 超时触发阈值较低
            triggerDegradation(serviceName, "服务超时次数达到阈值");
        }
    }
    
    /**
     * 更新最后错误时间
     * @param serviceName 服务名称
     */
    private void updateLastErrorTime(String serviceName) {
        lastErrorTime.computeIfAbsent(serviceName, k -> new AtomicLong(0)).set(System.currentTimeMillis());
    }
    
    /**
     * 检查自动恢复条件
     */
    private void checkAutoRecovery() {
        if (systemDegradationEnabled.get()) {
            return; // 系统级降级不自动恢复
        }
        
        long currentTime = System.currentTimeMillis();
        
        moduleDegradationStatus.forEach((serviceName, degraded) -> {
            if (degraded && degradationRules.containsKey(serviceName)) {
                DegradationRule rule = degradationRules.get(serviceName);
                long lastError = lastErrorTime.getOrDefault(serviceName, new AtomicLong(0)).get();
                
                // 检查是否超过恢复时间窗口
                if (currentTime - lastError > rule.getRecoveryWindow() * 1000) {
                    // 重置错误计数和超时计数
                    errorCounter.put(serviceName, new AtomicInteger(0));
                    timeoutCounter.put(serviceName, new AtomicInteger(0));
                    moduleDegradationStatus.put(serviceName, false);
                    log.info("服务 [{}] 自动恢复正常，已超过恢复时间窗口 {}", 
                            serviceName, rule.getRecoveryWindow());
                }
            }
        });
    }
    
    /**
     * 定期重置计数器，避免错误累积
     */
    private void resetCountersIfNeeded() {
        if (systemDegradationEnabled.get()) {
            return; // 系统级降级时不重置计数器
        }
        
        long currentTime = System.currentTimeMillis();
        
        // 对于正常服务，如果很长时间没有错误，可以重置计数器
        errorCounter.forEach((serviceName, counter) -> {
            if (!moduleDegradationStatus.getOrDefault(serviceName, false)) {
                long lastError = lastErrorTime.getOrDefault(serviceName, new AtomicLong(0)).get();
                // 如果5分钟内没有错误，重置计数器
                if (currentTime - lastError > 5 * 60 * 1000 && counter.get() > 0) {
                    errorCounter.put(serviceName, new AtomicInteger(0));
                    timeoutCounter.put(serviceName, new AtomicInteger(0));
                    log.debug("服务 [{}] 计数器已重置，长时间无错误", serviceName);
                }
            }
        });
    }
    
    /**
     * 初始化降级规则
     */
    public void initDegradationRules() {
        // 配置用户服务降级规则
        degradationRules.put("userService", new DegradationRule(50, 10, 60));
        
        // 配置订单服务降级规则
        degradationRules.put("orderService", new DegradationRule(30, 5, 30));
        
        // 配置支付服务降级规则
        degradationRules.put("paymentService", new DegradationRule(20, 3, 45));
        
        // 配置库存服务降级规则
        degradationRules.put("inventoryService", new DegradationRule(40, 8, 60));
        
        log.info("系统降级规则初始化完成，共配置 {} 个模块的降级规则", degradationRules.size());
    }
    
    /**
     * 记录服务错误，可能触发降级
     * @param serviceName 服务名称
     */
    public void recordError(String serviceName) {
        if (!degradationRules.containsKey(serviceName)) {
            return;
        }
        
        // 增加错误计数
        AtomicInteger counter = errorCounter.computeIfAbsent(serviceName, k -> new AtomicInteger(0));
        int currentCount = counter.incrementAndGet();
        
        // 更新最后错误时间
        updateLastErrorTime(serviceName);
        
        // 检查是否触发降级条件
        DegradationRule rule = degradationRules.get(serviceName);
        if (currentCount >= rule.getErrorThreshold()) {
            triggerDegradation(serviceName, "服务错误率达到阈值");
        }
    }
    
    /**
     * 触发服务降级
     * @param serviceName 服务名称
     * @param reason 降级原因
     */
    public void triggerDegradation(String serviceName, String reason) {
        moduleDegradationStatus.put(serviceName, true);
        log.warn("服务 [{}] 已触发降级，原因: {}", serviceName, reason);
    }
    
    /**
     * 恢复服务，退出降级状态
     * @param serviceName 服务名称
     */
    public void recoverService(String serviceName) {
        moduleDegradationStatus.put(serviceName, false);
        errorCounter.put(serviceName, new AtomicInteger(0));
        timeoutCounter.put(serviceName, new AtomicInteger(0));
        log.info("服务 [{}] 已恢复正常", serviceName);
    }
    
    /**
     * 检查服务是否处于降级状态
     * @param serviceName 服务名称
     * @return 是否降级
     */
    public boolean isServiceDegraded(String serviceName) {
        // 系统级降级优先
        if (systemDegradationEnabled.get()) {
            return true;
        }
        
        return moduleDegradationStatus.getOrDefault(serviceName, false);
    }
    
    /**
     * 触发系统级降级
     * @param reason 降级原因
     */
    public void triggerSystemDegradation(String reason) {
        systemDegradationEnabled.set(true);
        log.error("系统已触发全局降级，原因: {}", reason);
    }
    
    /**
     * 恢复系统级降级
     */
    public void recoverSystemDegradation() {
        systemDegradationEnabled.set(false);
        // 重置所有模块降级状态
        if (!CollectionUtils.isEmpty(moduleDegradationStatus)) {
            moduleDegradationStatus.forEach((module, status) -> {
                moduleDegradationStatus.put(module, false);
            });
        }
        // 重置错误计数和超时计数
        errorCounter.clear();
        timeoutCounter.clear();
        lastErrorTime.clear();
        log.info("系统已退出全局降级状态");
    }
    
    /**
     * 检查降级状态，如已降级则抛出异常
     * @param serviceName 服务名称
     * @throws SystemDegradationException 系统降级异常
     */
    public void checkDegradationAndThrow(String serviceName) throws SystemDegradationException {
        if (isServiceDegraded(serviceName)) {
            throw new SystemDegradationException("服务 [" + serviceName + "] 当前已降级", serviceName);
        }
    }
    
    /**
     * 获取当前降级状态报告
     * @return 降级状态报告
     */
    public String getDegradationStatusReport() {
        StringBuilder report = new StringBuilder();
        report.append("系统降级状态报告：\n");
        report.append("系统级降级: ").append(systemDegradationEnabled.get() ? "开启" : "关闭").append("\n");
        report.append("模块级降级状态：\n");
        
        // 汇总所有配置了降级规则的服务
        degradationRules.keySet().forEach(serviceName -> {
            boolean degraded = moduleDegradationStatus.getOrDefault(serviceName, false);
            int errorCount = errorCounter.getOrDefault(serviceName, new AtomicInteger(0)).get();
            int timeoutCount = timeoutCounter.getOrDefault(serviceName, new AtomicInteger(0)).get();
            DegradationRule rule = degradationRules.get(serviceName);
            
            report.append("- [").append(serviceName).append("]: ")
                  .append(degraded ? "已降级" : "正常")
                  .append("，错误计数: ").append(errorCount).append("/").append(rule.getErrorThreshold())
                  .append("，超时计数: ").append(timeoutCount)
                  .append("，超时阈值: ").append(rule.getTimeoutThreshold()).append("ms")
                  .append("，恢复窗口: ").append(rule.getRecoveryWindow()).append("s")
                  .append("\n");
        });
        
        return report.toString();
    }
    
    /**
     * 降级规则内部类
     */
    private static class DegradationRule {
        // 错误阈值，超过此值触发降级
        private int errorThreshold;
        // 超时阈值(毫秒)
        private int timeoutThreshold;
        // 恢复时间窗口(秒)
        private int recoveryWindow;
        
        public DegradationRule(int errorThreshold, int timeoutThreshold, int recoveryWindow) {
            this.errorThreshold = errorThreshold;
            this.timeoutThreshold = timeoutThreshold;
            this.recoveryWindow = recoveryWindow;
        }
        
        public int getErrorThreshold() {
            return errorThreshold;
        }
        
        public int getTimeoutThreshold() {
            return timeoutThreshold;
        }
        
        public int getRecoveryWindow() {
            return recoveryWindow;
        }
    }
}
package com.ruoyi.saas.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.service.SystemDegradationService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;

/**
 * 系统保护控制器
 * 提供降级状态监控和管理的API，以及示例的降级服务使用方式
 */
@RestController
@RequestMapping("/saas/system-protection")
public class SystemProtectionController {
    
    private static final Logger log = LoggerFactory.getLogger(SystemProtectionController.class);
    
    @Autowired
    private SystemDegradationService systemDegradationService;
    
    /**
     * 初始化降级规则
     */
    @PostMapping("/init-rules")
    public AjaxResult initDegradationRules() {
        try {
            systemDegradationService.initDegradationRules();
            return AjaxResult.success("降级规则初始化成功");
        } catch (Exception e) {
            log.error("降级规则初始化失败", e);
            return AjaxResult.error("降级规则初始化失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取降级状态报告
     */
    @GetMapping("/status")
    @RateLimiter(name = "systemRateLimiter")
    public AjaxResult getDegradationStatus() {
        try {
            String statusReport = systemDegradationService.getDegradationStatusReport();
            return AjaxResult.success("获取降级状态成功", statusReport);
        } catch (Exception e) {
            log.error("获取降级状态失败", e);
            return AjaxResult.error("获取降级状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 手动触发服务降级
     */
    @PostMapping("/trigger-degradation")
    public AjaxResult triggerDegradation(@RequestParam String serviceName, @RequestParam String reason) {
        try {
            systemDegradationService.triggerDegradation(serviceName, reason);
            return AjaxResult.success("触发服务降级成功");
        } catch (Exception e) {
            log.error("触发服务降级失败", e);
            return AjaxResult.error("触发服务降级失败: " + e.getMessage());
        }
    }
    
    /**
     * 手动恢复服务
     */
    @PostMapping("/recover-service")
    public AjaxResult recoverService(@RequestParam String serviceName) {
        try {
            systemDegradationService.recoverService(serviceName);
            return AjaxResult.success("恢复服务成功");
        } catch (Exception e) {
            log.error("恢复服务失败", e);
            return AjaxResult.error("恢复服务失败: " + e.getMessage());
        }
    }
    
    /**
     * 触发系统级降级
     */
    @PostMapping("/trigger-system-degradation")
    public AjaxResult triggerSystemDegradation(@RequestParam String reason) {
        try {
            systemDegradationService.triggerSystemDegradation(reason);
            return AjaxResult.success("触发系统级降级成功");
        } catch (Exception e) {
            log.error("触发系统级降级失败", e);
            return AjaxResult.error("触发系统级降级失败: " + e.getMessage());
        }
    }
    
    /**
     * 恢复系统级降级
     */
    @PostMapping("/recover-system-degradation")
    public AjaxResult recoverSystemDegradation() {
        try {
            systemDegradationService.recoverSystemDegradation();
            return AjaxResult.success("恢复系统级降级成功");
        } catch (Exception e) {
            log.error("恢复系统级降级失败", e);
            return AjaxResult.error("恢复系统级降级失败: " + e.getMessage());
        }
    }
    
    /**
     * 示例：使用熔断器保护的服务
     */
    @GetMapping("/example-service/{serviceName}")
    @CircuitBreaker(name = "exampleService", fallbackMethod = "exampleServiceFallback")
    @RateLimiter(name = "systemRateLimiter")
    public AjaxResult exampleService(@PathVariable String serviceName) {
        // 检查服务是否已降级
        systemDegradationService.checkDegradationAndThrow(serviceName);
        
        // 模拟业务逻辑
        log.info("执行服务: {}", serviceName);
        
        // 返回正常响应
        return AjaxResult.success("服务执行成功", "服务 [" + serviceName + "] 于 " + LocalDateTime.now() + " 成功执行");
    }
    
    /**
     * 示例服务的降级处理方法
     */
    public AjaxResult exampleServiceFallback(String serviceName, Exception e) {
        log.warn("服务 [{}] 触发降级处理，异常: {}", serviceName, e.getMessage());
        
        // 记录错误，可能触发后续降级
        systemDegradationService.recordError(serviceName);
        
        // 返回降级响应
        return AjaxResult.error("服务暂时不可用，请稍后再试");
    }
}
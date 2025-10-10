package com.ruoyi.saas.exception;

import com.ruoyi.common.core.domain.AjaxResult;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 熔断器异常处理器
 * 处理系统降级和限流相关的异常，提供统一的错误响应
 * 设置较高优先级以确保先于通用异常处理器执行
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class CircuitBreakerExceptionHandler {
    
    private static final Logger log = LoggerFactory.getLogger(CircuitBreakerExceptionHandler.class);
    
    /**
     * 处理熔断器开启异常
     * 当服务熔断时，返回友好的错误信息
     */
    @ExceptionHandler(CallNotPermittedException.class)
    public AjaxResult handleCircuitBreakerOpen(CallNotPermittedException ex) {
        log.warn("服务熔断触发: {}", ex.getMessage());
        return AjaxResult.error(HttpStatus.SERVICE_UNAVAILABLE.value(), 
            "服务暂时不可用，请稍后再试");
    }
    
    /**
     * 处理限流异常
     * 当请求频率超过限制时，返回限流提示
     */
    @ExceptionHandler(RequestNotPermitted.class)
    public AjaxResult handleRateLimitExceeded(RequestNotPermitted ex) {
        log.warn("请求限流触发: {}", ex.getMessage());
        return AjaxResult.error(HttpStatus.TOO_MANY_REQUESTS.value(), 
            "请求频率过高，请稍后再试");
    }
    
    /**
     * 处理系统降级异常
     * 当系统进入降级模式时，返回友好提示，并利用异常中的降级代码提供更具体的信息
     */
    @ExceptionHandler(SystemDegradationException.class)
    public AjaxResult handleSystemDegradation(SystemDegradationException ex) {
        String degradationCode = ex.getDegradationCode();
        log.warn("系统降级触发: {}, 降级代码: {}", ex.getMessage(), degradationCode);
        
        // 根据降级代码提供更具体的错误信息
        String errorMessage = degradationCode != null ? 
            "系统已进入保护模式，服务[" + degradationCode + "]暂时不可用" : 
            "系统已进入保护模式，部分功能暂时不可用";
            
        return AjaxResult.error(HttpStatus.SERVICE_UNAVAILABLE.value(), errorMessage);
    }
    

}
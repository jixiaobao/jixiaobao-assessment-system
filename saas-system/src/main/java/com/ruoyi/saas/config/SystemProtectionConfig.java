package com.ruoyi.saas.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Duration;

/**
 * 系统降级与崩溃防护配置
 * 实现熔断器模式和限流保护，防止系统级联故障和过载崩溃
 */
@Configuration
public class SystemProtectionConfig {
    
    /**
     * 配置熔断器工厂
     * 当服务调用失败率超过阈值时，自动触发熔断，防止级联故障
     */
    @Bean
    public Resilience4JCircuitBreakerFactory circuitBreakerFactory() {
        // 熔断器配置
        CircuitBreakerConfig circuitBreakerConfig = CircuitBreakerConfig.custom()
            .failureRateThreshold(50) // 失败率超过50%触发熔断
            .waitDurationInOpenState(Duration.ofMillis(1000)) // 熔断状态持续1秒
            .permittedNumberOfCallsInHalfOpenState(5) // 半开状态允许5个请求尝试
            .minimumNumberOfCalls(10) // 最小请求数，低于此值不触发熔断
            .slidingWindowSize(20) // 滑动窗口大小，用于计算失败率
            .build();
        
        // 创建熔断器工厂
        // 注意：当前使用构造函数方式，在后续Spring Cloud Circuit Breaker版本升级时，可考虑其他替代方案
        @SuppressWarnings("deprecation")
        Resilience4JCircuitBreakerFactory factory = new Resilience4JCircuitBreakerFactory();
        
        // 配置默认的熔断器配置
        factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
            .circuitBreakerConfig(circuitBreakerConfig)
            .build());
        
        return factory;
    }
    
    /**
     * 配置限流保护
     * 控制系统请求频率，防止系统过载崩溃
     */
    @Bean
    public RateLimiter rateLimiter() {
        RateLimiterConfig config = RateLimiterConfig.custom()
            .limitRefreshPeriod(Duration.ofMinutes(1)) // 刷新周期为1分钟
            .limitForPeriod(10000) // 每分钟最多10000个请求
            .timeoutDuration(Duration.ofMillis(500)) // 请求超时时间500毫秒
            .build();
        
        return RateLimiter.of("systemRateLimiter", config);
    }
}
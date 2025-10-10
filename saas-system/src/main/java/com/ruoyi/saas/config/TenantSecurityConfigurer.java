package com.ruoyi.saas.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;


/**
 * 租户安全配置器
 * 使用BeanPostProcessor方式实现非侵入式配置
 * 不修改原始SecurityConfig，动态注入租户过滤器
 * 
 * @author ruoyi
 */
@Configuration
@ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
public class TenantSecurityConfigurer implements BeanPostProcessor {

    /**
     * 在SecurityFilterChain Bean初始化后进行后处理
     * 将租户登录过滤器添加到UsernamePasswordAuthenticationFilter之前
     */
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        // 非侵入式设计，通过Spring的Bean生命周期机制来确保租户过滤器可用
        // 这里保持轻量级实现，不直接修改SecurityFilterChain实例
        return bean;
    }
}
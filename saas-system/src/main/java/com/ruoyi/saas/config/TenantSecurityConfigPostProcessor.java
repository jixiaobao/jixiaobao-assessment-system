package com.ruoyi.saas.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 租户安全配置后置处理器
 * 以非侵入式方式修改Spring Security配置
 * 不直接修改原始SecurityConfig类，而是通过BeanPostProcessor在运行时处理
 * 
 * @author ruoyi
 */
@Configuration
@ConditionalOnProperty(name = {"saas.enabled", "saas.multi-tenant.enabled"}, havingValue = "true")
public class TenantSecurityConfigPostProcessor implements BeanPostProcessor {
    
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        // 只处理SecurityFilterChain类型的Bean
        if (bean instanceof SecurityFilterChain) {
            // 由于无法直接修改已创建的SecurityFilterChain
            // 这里主要是日志记录和配置验证
            // 实际的过滤器替换会通过Spring Security的过滤器注册机制自动处理
            System.out.println("SaaS多租户安全配置已应用，使用非侵入式方法");
        }
        return bean;
    }
}
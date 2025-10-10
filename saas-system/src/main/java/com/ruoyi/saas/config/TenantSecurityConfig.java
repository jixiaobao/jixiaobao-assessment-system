package com.ruoyi.saas.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;


import com.ruoyi.saas.security.filter.TenantLoginFilter;
import com.ruoyi.saas.security.provider.TenantLoginAuthenticationProvider;
import com.ruoyi.saas.security.service.TenantUserDetailsServiceImpl;

import java.util.Collections;

/**
 * 租户安全配置类
 * 采用非侵入式方式扩展Spring Security功能
 * 只有在saas.enabled=true时才会生效
 * 
 * @author ruoyi
 */
@Configuration
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true")
public class TenantSecurityConfig {
    
    @Autowired
    private TenantLoginAuthenticationProvider tenantLoginAuthenticationProvider;
    
    @Autowired
    private TenantUserDetailsServiceImpl tenantUserDetailsServiceImpl;

    /**
     * 租户登录过滤器
     * 用于从请求中提取租户ID并进行登录验证
     */
    @Bean
    @ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
    public TenantLoginFilter tenantLoginFilter() {
        TenantLoginFilter filter = new TenantLoginFilter();
        // 设置认证管理器
        filter.setAuthenticationManager(tenantAuthenticationManager());
        return filter;
    }

    /**
     * 强散列哈希加密实现
     */
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * 租户认证管理器
     * 使用租户特定的认证提供者
     */
    @Bean("tenantAuthenticationManager")
    @ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
    public AuthenticationManager tenantAuthenticationManager() {
        // 设置用户详情服务
        tenantLoginAuthenticationProvider.setUserDetailsService(tenantUserDetailsServiceImpl);
        // 使用BCrypt密码编码器
        tenantLoginAuthenticationProvider.setPasswordEncoder(bCryptPasswordEncoder());
        // 创建认证管理器
        return new ProviderManager(Collections.singletonList(tenantLoginAuthenticationProvider));
    }
    
    /**
     * 租户安全过滤器链处理器
     * 通过BeanPostProcessor方式进行非侵入式配置
     */
    @Bean
    @ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
    public TenantSecurityFilterChainPostProcessor tenantSecurityFilterChainPostProcessor() {
        return new TenantSecurityFilterChainPostProcessor();
    }
    
    /**
     * 租户安全过滤器链后处理器
     * 用于在不修改原始SecurityConfig的情况下，添加租户相关的过滤器和配置
     */
    public static class TenantSecurityFilterChainPostProcessor {
        // 这里可以实现对SecurityFilterChain的后处理逻辑
        // 在Spring Security 5.4+中，可以使用WebSecurityConfigurerAdapter的替代方案
    }
}
package com.ruoyi.saas.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.ExpressionUrlAuthorizationConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SaaS安全配置适配器
 * 这个类以非侵入式方式扩展Spring Security配置
 * 集成我们自定义的SaasPermitAllUrlProperties，避免修改原有的SecurityConfig
 * 
 * @author saas-system
 */
@Configuration
@Order(1) // 确保在主SecurityConfig之前执行
public class SaasSecurityConfigAdapter {

    @Autowired
    private SaasPermitAllUrlProperties saasPermitAllUrlProperties;

    /**
     * 配置额外的SaaS安全规则
     * 通过Bean的方式注入，不会影响原有的SecurityConfig
     * 使用兼容旧版Spring Security的API
     */
    @Configuration
    public static class SaasWebSecurityConfig {

        @Autowired
        private SaasPermitAllUrlProperties saasPermitAllUrlProperties;

        public void configureExpressionUrl(ExpressionUrlAuthorizationConfigurer<HttpSecurity>.ExpressionInterceptUrlRegistry registry) {
            // 添加SaaS特定的匿名访问路径
            if (saasPermitAllUrlProperties.getUrls() != null && !saasPermitAllUrlProperties.getUrls().isEmpty()) {
                for (String url : saasPermitAllUrlProperties.getUrls()) {
                    registry.antMatchers(url).permitAll();
                }
            }
            
            // 添加SaaS相关的特殊路径
            registry.antMatchers("/saas/**").permitAll();
            registry.antMatchers("/api/saas/**").permitAll();
        }
    }

    /**
     * 提供SaaS特定的安全过滤器链
     * 处理SaaS相关的特殊路径安全规则
     * 使用兼容旧版Spring Security的配置方式
     */
    @Configuration
    public static class SaasApiSecurityConfig {

        public SecurityFilterChain saasApiFilterChain(HttpSecurity http) throws Exception {
            // 使用antMatcher替代securityMatcher以兼容旧版本Spring Security
            http
                .antMatcher("/api/saas/**")
                .authorizeRequests()
                    .anyRequest().permitAll()
                    .and()
                .sessionManagement()
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                    .and()
                .csrf().disable();
            
            return http.build();
        }
    }
}
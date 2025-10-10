package com.ruoyi.saas.config;

import com.ruoyi.saas.interceptor.SaaSLoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * SaaS登录配置
 * 用于注册登录拦截器，实现非侵入式的登录功能扩展
 */
@Configuration
public class SaaSLoginConfig implements WebMvcConfigurer {

    @Autowired
    private SaaSLoginInterceptor saasLoginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册登录拦截器，只拦截登录请求
        registry.addInterceptor(saasLoginInterceptor)
                .addPathPatterns("/login") // 拦截登录请求
                .order(1); // 设置优先级，确保在其他拦截器之前执行
    }
}
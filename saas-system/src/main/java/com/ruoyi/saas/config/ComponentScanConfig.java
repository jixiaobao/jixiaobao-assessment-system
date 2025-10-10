package com.ruoyi.saas.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 组件扫描配置
 * 确保Spring能够扫描到saas-system模块中的所有组件
 * 
 * @author ruoyi
 */
@Configuration
@ComponentScan({
    "com.ruoyi.saas.controller",
    "com.ruoyi.saas.service",
    "com.ruoyi.saas.service.impl",
    "com.ruoyi.saas.mapper",
    "com.ruoyi.saas.aspect",
    "com.ruoyi.saas.interceptor",
    "com.ruoyi.saas.annotation",
    "com.ruoyi.saas.context"
})
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
@EnableAsync
public class ComponentScanConfig {
    // 配置类，用于启用组件扫描和AOP
}
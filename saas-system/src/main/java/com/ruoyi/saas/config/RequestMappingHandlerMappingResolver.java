package com.ruoyi.saas.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * 非侵入式解决方案：处理RequestMappingHandlerMapping的Bean冲突
 * 这个配置类通过BeanPostProcessor机制确保正确的RequestMappingHandlerMapping被使用
 * 而不需要修改若依框架的核心代码
 * 
 * @author saas-system
 */
@Configuration
public class RequestMappingHandlerMappingResolver implements BeanPostProcessor {

    /**
     * 存储主要的RequestMappingHandlerMapping实例
     */
    private RequestMappingHandlerMapping mainHandlerMapping;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        // 识别并保存主RequestMappingHandlerMapping
        if (bean instanceof RequestMappingHandlerMapping) {
            // 记录名为"requestMappingHandlerMapping"的Bean作为主要实例
            if ("requestMappingHandlerMapping".equals(beanName)) {
                mainHandlerMapping = (RequestMappingHandlerMapping) bean;
            }
        }
        return bean;
    }

    /**
     * 获取正确的RequestMappingHandlerMapping实例
     * 提供给其他SaaS组件使用，避免直接修改核心框架代码
     * 
     * @return 主RequestMappingHandlerMapping实例
     */
    public RequestMappingHandlerMapping getMainHandlerMapping() {
        return mainHandlerMapping;
    }
}
package com.ruoyi.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;
import java.util.Properties;

/**
 * SaaS配置激活器
 * 通过EnvironmentPostProcessor机制非侵入式地设置Swagger禁用配置
 * 避免直接修改核心配置文件，符合非侵入式开发原则
 * 
 * @author saas-system
 */
public class SaasConfigActivator implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        // 创建Properties对象来存储我们需要的配置
        Properties properties = new Properties();
        
        // 禁用Swagger，避免springfox相关错误
        properties.setProperty("swagger.enabled", "false");
        
        // 添加到环境中，优先级高于application.yml
        environment.getPropertySources().addFirst(
            new PropertiesPropertySource("saas-override", properties)
        );
    }
}
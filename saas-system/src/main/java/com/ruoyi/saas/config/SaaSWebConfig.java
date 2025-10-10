package com.ruoyi.saas.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * SaaS Web配置类
 * 配置静态资源访问路径、CORS等
 * 
 * @author ruoyi
 */
@Configuration
public class SaaSWebConfig implements WebMvcConfigurer {

    /**
     * 配置静态资源访问
     * 
     * @param registry 资源处理器注册表
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置SaaS模块的静态资源访问路径
        registry.addResourceHandler("/saas/**")
                .addResourceLocations("classpath:/static/saas/")
                .setCachePeriod(3600);
    }

    /**
     * 配置CORS
     * 
     * @param registry CORS注册表
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/saas/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
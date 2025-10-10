package com.ruoyi.config;

import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.support.DefaultPropertySourceFactory;
import org.springframework.core.io.support.EncodedResource;

import java.io.IOException;
import java.util.Properties;

/**
 * YAML属性源工厂
 * 支持通过@PropertySource加载YAML配置文件
 * 
 * @author saas-system
 */
public class YamlPropertySourceFactory extends DefaultPropertySourceFactory {

    @Override
    public PropertySource<?> createPropertySource(String name, EncodedResource resource) throws IOException {
        // 使用Spring的YamlPropertiesFactoryBean解析YAML文件
        YamlPropertiesFactoryBean factory = new YamlPropertiesFactoryBean();
        factory.setResources(resource.getResource());
        factory.afterPropertiesSet();
        
        Properties properties = factory.getObject();
        
        // 如果没有指定名称，则使用资源文件名作为属性源名称
        String propertySourceName = name != null ? name : resource.getResource().getFilename();
        
        // 返回PropertiesPropertySource
        return new PropertiesPropertySource(propertySourceName, properties);
    }
}
package com.ruoyi.saas.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.ruoyi.common.annotation.Anonymous;

import java.util.*;
import java.util.regex.Pattern;

import org.apache.commons.lang3.RegExUtils;

/**
 * SaaS版本的PermitAllUrlProperties
 * 这个类提供与原有PermitAllUrlProperties相同的功能，但使用非侵入式的方式实现
 * 通过依赖注入我们自定义的RequestMappingHandlerMappingResolver来避免Bean冲突
 * 
 * @author saas-system
 */
@Configuration
@ConfigurationProperties(prefix = "saas.permit-all")
public class SaasPermitAllUrlProperties implements InitializingBean {

    private static final Pattern PATTERN = Pattern.compile("\\{(.*?)\\}");

    private List<String> urls = new ArrayList<>();

    public String ASTERISK = "*";

    @Autowired
    private RequestMappingHandlerMappingResolver handlerMappingResolver;

    @Override
    public void afterPropertiesSet() {
        // 使用我们的非侵入式解决方案获取正确的RequestMappingHandlerMapping
        RequestMappingHandlerMapping mapping = handlerMappingResolver.getMainHandlerMapping();
        
        if (mapping != null) {
            Map<RequestMappingInfo, HandlerMethod> map = mapping.getHandlerMethods();
            
            map.keySet().forEach(info -> {
                HandlerMethod handlerMethod = map.get(info);

                // 获取方法上边的注解 替代path variable 为 *
                Anonymous method = AnnotationUtils.findAnnotation(handlerMethod.getMethod(), Anonymous.class);
                Optional.ofNullable(method).ifPresent(anonymous -> {
                    try {
                        Set<String> patterns = info.getPatternsCondition().getPatterns();
                        if (patterns != null) {
                            patterns.forEach(url -> urls.add(RegExUtils.replaceAll(url, PATTERN, ASTERISK)));
                        }
                    } catch (Exception e) {
                        // 安全处理，避免影响系统启动
                    }
                });

                // 获取类上边的注解, 替代path variable 为 *
                Anonymous controller = AnnotationUtils.findAnnotation(handlerMethod.getBeanType(), Anonymous.class);
                Optional.ofNullable(controller).ifPresent(anonymous -> {
                    try {
                        Set<String> patterns = info.getPatternsCondition().getPatterns();
                        if (patterns != null) {
                            patterns.forEach(url -> urls.add(RegExUtils.replaceAll(url, PATTERN, ASTERISK)));
                        }
                    } catch (Exception e) {
                        // 安全处理，避免影响系统启动
                    }
                });
            });
        }
    }

    public List<String> getUrls() {
        return urls;
    }

    public void setUrls(List<String> urls) {
        this.urls = urls;
    }
}
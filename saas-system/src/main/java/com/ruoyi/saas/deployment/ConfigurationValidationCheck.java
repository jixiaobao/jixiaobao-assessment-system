package com.ruoyi.saas.deployment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 配置验证检查
 * 验证系统配置的有效性和完整性
 * 
 * @author ruoyi
 */
@Component
public class ConfigurationValidationCheck implements ValidationCheck {
    
    @Autowired
    private Environment environment;
    
    @Override
    public String getName() {
        return "配置验证检查";
    }
    
    @Override
    public CheckResult execute() {
        List<String> errors = new ArrayList<>();
        
        try {
            // 检查必要的配置项
            checkRequiredProperties(errors);
            
            // 检查配置值有效性
            checkPropertyValues(errors);
            
            // 检查多租户配置
            checkMultiTenantProperties(errors);
            
        } catch (Exception e) {
            errors.add("配置验证检查失败: " + e.getMessage());
        }
        
        return errors.isEmpty() ? 
            CheckResult.passed("配置验证检查通过") : 
            CheckResult.failed("配置验证检查失败: " + String.join(", ", errors));
    }
    
    /**
     * 检查必要的配置项
     */
    private void checkRequiredProperties(List<String> errors) {
        String[] requiredProperties = {
            "spring.datasource.url",
            "spring.datasource.username",
            "spring.datasource.password",
            "saas.enabled",
            "saas.phase"
        };
        
        for (String property : requiredProperties) {
            if (!environment.containsProperty(property)) {
                errors.add("缺少必要配置: " + property);
            } else {
                String value = environment.getProperty(property);
                if (value == null || value.trim().isEmpty()) {
                    errors.add("配置值为空: " + property);
                }
            }
        }
    }
    
    /**
     * 检查配置值有效性
     */
    private void checkPropertyValues(List<String> errors) {
        // 检查saas.phase值有效性
        try {
            Integer phase = environment.getProperty("saas.phase", Integer.class);
            if (phase != null && (phase < 0 || phase > 3)) {
                errors.add("配置值无效: saas.phase 必须在0-3之间");
            }
        } catch (Exception e) {
            errors.add("配置值无效: saas.phase 必须是整数");
        }
        
        // 检查数据库连接URL
        String dbUrl = environment.getProperty("spring.datasource.url");
        if (dbUrl != null && !dbUrl.contains("jdbc:mysql")) {
            errors.add("配置值无效: spring.datasource.url 必须是MySQL连接URL");
        }
        
        // 检查Redis配置（如果存在）
        if (environment.containsProperty("spring.redis.host")) {
            String redisHost = environment.getProperty("spring.redis.host");
            if (redisHost == null || redisHost.trim().isEmpty()) {
                errors.add("配置值无效: spring.redis.host 不能为空");
            }
        }
    }
    
    /**
     * 检查多租户配置
     */
    private void checkMultiTenantProperties(List<String> errors) {
        // 检查多租户模式配置
        if (environment.containsProperty("saas.mode")) {
            String mode = environment.getProperty("saas.mode");
            List<String> validModes = Arrays.asList("schema", "database", "shared");
            if (!validModes.contains(mode)) {
                errors.add("配置值无效: saas.mode 必须是 schema、database 或 shared");
            }
        }
        
        // 检查租户隔离级别
        if (environment.containsProperty("saas.isolation.level")) {
            String level = environment.getProperty("saas.isolation.level");
            List<String> validLevels = Arrays.asList("soft", "strict");
            if (!validLevels.contains(level)) {
                errors.add("配置值无效: saas.isolation.level 必须是 soft 或 strict");
            }
        }
        
        // 检查租户缓存配置
        if (environment.containsProperty("saas.cache.enabled")) {
            boolean cacheEnabled = environment.getProperty("saas.cache.enabled", Boolean.class, false);
            if (cacheEnabled && !environment.containsProperty("spring.redis.host")) {
                errors.add("配置冲突: saas.cache.enabled=true 需要配置 Redis");
            }
        }
    }
}
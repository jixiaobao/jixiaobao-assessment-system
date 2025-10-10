package com.ruoyi.saas.deployment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * 缓存健康检查
 * 验证Redis缓存连接和状态
 * 
 * @author ruoyi
 */
@Component
public class CacheHealthCheck implements ValidationCheck {
    
    private static final Logger log = LoggerFactory.getLogger(CacheHealthCheck.class);
    
    @Autowired
    private Environment environment;
    
    @Autowired(required = false)
    private RedisConnectionFactory redisConnectionFactory;
    
    @Value("${saas.cache.enabled:false}")
    private boolean cacheEnabled;
    
    @Override
    public String getName() {
        return "缓存健康检查";
    }
    
    @Override
    public CheckResult execute() {
        List<String> errors = new ArrayList<>();
        
        try {
            // 如果缓存未启用，直接通过检查
            if (!cacheEnabled) {
                return CheckResult.passed("缓存未启用，跳过缓存健康检查");
            }
            
            // 检查Redis连接配置
            checkRedisConfiguration(errors);
            
            // 检查Redis连接状态
            if (errors.isEmpty()) {
                checkRedisConnection(errors);
            }
            
        } catch (Exception e) {
            errors.add("缓存健康检查失败: " + e.getMessage());
        }
        
        return errors.isEmpty() ? 
            CheckResult.passed("缓存健康检查通过") : 
            CheckResult.failed("缓存健康检查失败: " + String.join(", ", errors));
    }
    
    /**
     * 检查Redis配置
     */
    private void checkRedisConfiguration(List<String> errors) {
        // 检查必要的Redis配置
        String[] redisProperties = {
            "spring.redis.host",
            "spring.redis.port"
        };
        
        for (String property : redisProperties) {
            if (!environment.containsProperty(property)) {
                errors.add("缓存已启用，但缺少Redis配置: " + property);
            } else {
                String value = environment.getProperty(property);
                if (value == null || value.trim().isEmpty()) {
                    errors.add("缓存已启用，但Redis配置值为空: " + property);
                }
            }
        }
        
        // 检查Redis端口配置有效性
        try {
            String portStr = environment.getProperty("spring.redis.port", "6379");
            int port = Integer.parseInt(portStr);
            if (port <= 0 || port > 65535) {
                errors.add("Redis端口配置无效: " + portStr);
            }
        } catch (NumberFormatException e) {
            errors.add("Redis端口配置不是有效的整数");
        }
    }
    
    /**
     * 检查Redis连接
     */
    private void checkRedisConnection(List<String> errors) {
        // 检查Redis连接工厂是否可用
        if (redisConnectionFactory == null) {
            errors.add("Redis连接工厂不可用，请检查Redis依赖是否正确配置");
            return;
        }
        
        // 测试Redis连接
        RedisConnection connection = null;
        try {
            // 获取Redis连接
            connection = redisConnectionFactory.getConnection();
            
            // 发送PING命令测试连接
            String result = connection.ping();
            if (result == null || !"PONG".equals(result)) {
                errors.add("Redis连接测试失败，PING命令未返回PONG");
            }
            
            // 检查Redis版本
            Properties infoProps = connection.info();
            if (infoProps == null || !infoProps.containsKey("redis_version")) {
                errors.add("无法获取Redis版本信息");
            } else {
                String redisVersion = infoProps.getProperty("redis_version");
                if (redisVersion != null) {
                    log.info("Redis版本: {}", redisVersion);
                }
            }
            
        } catch (Exception e) {
            errors.add("Redis连接失败: " + e.getMessage());
        } finally {
            // 关闭连接
            if (connection != null) {
                try {
                    connection.close();
                } catch (Exception e) {
                    // 关闭连接失败不影响检查结果
                }
            }
        }
    }
}
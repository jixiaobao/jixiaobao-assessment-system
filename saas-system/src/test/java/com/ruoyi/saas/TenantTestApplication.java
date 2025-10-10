package com.ruoyi.saas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import com.ruoyi.common.config.RuoYiConfig;

/**
 * 租户测试应用配置类
 */
@SpringBootApplication
@ComponentScan(basePackages = {
    "com.ruoyi.common",
    "com.ruoyi.quartz",
    "com.ruoyi.saas"
})
@Import({ RuoYiConfig.class })
public class TenantTestApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(TenantTestApplication.class, args);
    }
}
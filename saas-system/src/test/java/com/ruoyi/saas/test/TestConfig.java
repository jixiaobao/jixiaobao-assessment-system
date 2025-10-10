package com.ruoyi.saas.test;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Bean;

import com.ruoyi.saas.service.impl.MultiTenantRegistrationService;

/**
 * 测试配置类，为租户注册与登录集成测试提供Spring Boot上下文
 */
@SpringBootConfiguration
@EnableAutoConfiguration(exclude = {
    DataSourceAutoConfiguration.class,
    HibernateJpaAutoConfiguration.class
})
@ComponentScan(basePackages = {
    "com.ruoyi.saas",
    "com.ruoyi.common.utils"
})
public class TestConfig {
    
    /**
     * 提供MultiTenantRegistrationService的模拟实现
     * 用于测试环境中验证流程
     */
    @Bean
    public MultiTenantRegistrationService multiTenantRegistrationService() {
        return new MultiTenantRegistrationServiceMock();
    }
    
    /**
     * MultiTenantRegistrationService的模拟实现
     */
    private static class MultiTenantRegistrationServiceMock extends MultiTenantRegistrationService {
        
        @Override
        public com.ruoyi.saas.domain.TenantRegistrationResult registerTenant(com.ruoyi.saas.domain.TenantRegisterRequest request) {
            // 验证必填字段
            if (request.getCompanyName() == null || request.getCompanyName().trim().isEmpty()) {
                return com.ruoyi.saas.domain.TenantRegistrationResult.failure("公司名称不能为空");
            }
            
            if (request.getPassword() != null && request.getPassword().length() < 6) {
                return com.ruoyi.saas.domain.TenantRegistrationResult.failure("密码长度不能少于6位");
            }
            
            // 模拟成功的注册
            String tenantId = "tenant_" + System.currentTimeMillis();
            Long adminUserId = System.currentTimeMillis(); // 修改为Long类型
            return com.ruoyi.saas.domain.TenantRegistrationResult.success(tenantId, adminUserId, "租户注册成功");
        }
    }
}
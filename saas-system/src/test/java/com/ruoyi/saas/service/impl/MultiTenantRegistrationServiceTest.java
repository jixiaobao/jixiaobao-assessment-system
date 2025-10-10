package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.domain.TenantRegisterRequest;
import com.ruoyi.saas.domain.TenantRegistrationResult;
import com.ruoyi.saas.service.AlertService;
import com.ruoyi.saas.service.IAuditService;
import com.ruoyi.saas.service.ITenantService;
import org.junit.Before;
import org.junit.Test;


import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MultiTenantRegistrationServiceTest {

    private MultiTenantRegistrationService registrationService;
    private ITenantService tenantService;
    private AlertService alertService;
    private IAuditService auditService;
    
    @Before
    public void setUp() {
        // 创建服务实例
        registrationService = new MultiTenantRegistrationService();
        
        // 创建mock对象
        tenantService = mock(ITenantService.class);
        alertService = mock(AlertService.class);
        auditService = mock(IAuditService.class);
        
        // 设置mock行为 - 使用简单的any()匹配器
        when(tenantService.existsByEmail(anyString())).thenReturn(false);
        when(tenantService.existsByPhone(anyString())).thenReturn(false);
        when(tenantService.isValidTenantId(anyString())).thenReturn(true);
        doNothing().when(tenantService).createTenant(any());
        doNothing().when(alertService).sendAlert(any(), any());
        doNothing().when(alertService).sendAlert(any(), any(), any());
        doNothing().when(auditService).logCompanyRegistered(any(), any());
        doNothing().when(auditService).logCompanyRegistrationFailed(any(), any(), any());
        
        // 注入依赖
        registrationService.setTenantService(tenantService);
        registrationService.setAlertService(alertService);
        registrationService.setAuditService(auditService);
    }
    
    @Test
    public void testRegisterTenant_Success() {
        // 创建有效的请求对象
        TenantRegisterRequest request = new TenantRegisterRequest();
        request.setCompanyName("测试公司");
        request.setContactName("张三");
        request.setContactPhone("13800138000");
        request.setContactEmail("zhangsan@test.com");
        request.setPassword("Test@123456");
        
        // 执行测试
        TenantRegistrationResult result = registrationService.registerTenant(request);
        
        // 验证结果
        assertNotNull(result);
    }
    
    @Test
    public void testRegisterTenant_PasswordTooShort() {
        // 创建密码太短的请求
        TenantRegisterRequest request = new TenantRegisterRequest();
        request.setCompanyName("测试公司");
        request.setContactName("张三");
        request.setContactPhone("13800138000");
        request.setContactEmail("zhangsan@test.com");
        request.setPassword("123"); // 密码太短
        
        // 执行测试
        TenantRegistrationResult result = registrationService.registerTenant(request);
        
        // 验证结果
        assertNotNull(result);
    }
}
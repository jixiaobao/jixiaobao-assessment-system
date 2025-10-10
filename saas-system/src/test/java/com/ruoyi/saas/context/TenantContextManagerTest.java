package com.ruoyi.saas.context;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.servlet.http.HttpServletRequest;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.saas.service.TenantUserService;
import com.ruoyi.saas.context.TenantContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * 租户上下文管理器测试类
 * 验证租户ID获取方式的正确性
 */
public class TenantContextManagerTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private TenantUserService tenantUserService;

    @InjectMocks
    private TenantContextManager tenantContextManager;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        // 测试前清除租户上下文
        TenantContextHolder.clear();
    }

    @Test
    public void testSetTenantContextFromHeader() {
        // 模拟从请求头获取租户ID
        when(request.getHeader("X-Tenant-Id")).thenReturn("tenant123");
        when(request.getRequestURI()).thenReturn("/api/test");

        // 调用设置租户上下文方法
        tenantContextManager.setTenantContext();

        // 验证租户ID是否正确设置
        assertEquals("tenant123", TenantContextHolder.getTenantId());
    }

    @Test
    public void testSetTenantContextFromPath() {
        // 模拟从URL路径获取租户ID
        when(request.getHeader("X-Tenant-Id")).thenReturn(null);
        when(request.getRequestURI()).thenReturn("/tenant/tenant456/api/test");

        // 调用设置租户上下文方法
        tenantContextManager.setTenantContext();

        // 验证租户ID是否正确设置
        assertEquals("tenant456", TenantContextHolder.getTenantId());
    }

    @Test
    public void testSetTenantContextFromUserAssociation() {
        // 模拟从租户-用户关联表获取租户ID
        when(request.getHeader("X-Tenant-Id")).thenReturn(null);
        when(request.getRequestURI()).thenReturn("/api/test");

        // 创建模拟登录用户
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(1L);

        // 设置SecurityContext
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null));

        // 模拟从租户-用户关联表获取租户ID
        when(tenantUserService.getTenantIdByUserId(1L)).thenReturn("tenant789");

        // 调用设置租户上下文方法
        tenantContextManager.setTenantContext();

        // 验证租户ID是否正确设置
        assertEquals("tenant789", TenantContextHolder.getTenantId());
    }

    @Test
    public void testSetTenantContextDefault() {
        // 模拟无法从任何方式获取租户ID
        when(request.getHeader("X-Tenant-Id")).thenReturn(null);
        when(request.getRequestURI()).thenReturn("/api/test");
        
        // 清除认证信息
        SecurityContextHolder.clearContext();

        // 调用设置租户上下文方法
        tenantContextManager.setTenantContext();

        // 验证租户ID是否为默认值
        assertEquals(TenantContextHolder.DEFAULT_TENANT_ID, TenantContextHolder.getTenantId());
    }

    @Test
    public void testIsSystemTenant() {
        // 设置系统租户
        tenantContextManager.setTenantId(TenantContextHolder.DEFAULT_TENANT_ID);
        
        // 验证是否为系统租户
        assertEquals(true, tenantContextManager.isSystemTenant());
        
        // 设置非系统租户
        tenantContextManager.setTenantId("custom-tenant");
        
        // 验证是否为非系统租户
        assertEquals(false, tenantContextManager.isSystemTenant());
    }

    @Test
    public void testClearContext() {
        // 设置租户ID
        tenantContextManager.setTenantId("tenant-to-clear");
        
        // 验证租户ID已设置
        assertEquals("tenant-to-clear", TenantContextHolder.getTenantId());
        
        // 清除上下文
        tenantContextManager.clearContext();
        
        // 验证上下文已清除
        assertEquals(null, TenantContextHolder.getTenantId());
    }
}
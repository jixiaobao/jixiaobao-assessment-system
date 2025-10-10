package com.ruoyi.saas.security.interceptor;

import com.ruoyi.saas.exception.AccountLockedException;
import com.ruoyi.saas.exception.IpNotAllowedException;
import com.ruoyi.saas.exception.TenantNotActiveException;
import com.ruoyi.saas.service.IAlertService;
import com.ruoyi.saas.service.IAnomalyDetectionService;
import com.ruoyi.saas.service.IIpWhitelistService;
import com.ruoyi.saas.service.ILoginAttemptService;
import com.ruoyi.saas.service.ITenantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 租户登录安全拦截器测试
 */
public class TenantLoginSecurityInterceptorTest {

    @Mock
    private ITenantService tenantService;

    @Mock
    private ILoginAttemptService loginAttemptService;

    @Mock
    private IIpWhitelistService ipWhitelistService;

    @Mock
    private IAnomalyDetectionService anomalyDetectionService;

    @Mock
    private IAlertService alertService;

    @InjectMocks
    private TenantLoginSecurityInterceptor interceptor;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        request.setRequestURI("/login");
        request.setParameter("username", "admin");
        request.addHeader("X-Tenant-Id", "test-tenant");
    }

    @Test
    public void testPreHandle_Success() throws Exception {
        // 准备测试数据
        when(tenantService.isTenantActive("test-tenant")).thenReturn(true);
        when(loginAttemptService.hasExceededMaxAttempts("test-tenant", "admin")).thenReturn(false);
        when(ipWhitelistService.isEnabledForTenant("test-tenant")).thenReturn(false);
        when(anomalyDetectionService.detectLoginAnomaly(anyString(), anyString(), anyString())).thenReturn(false);

        // 执行测试
        boolean result = interceptor.preHandle(request, response, null);

        // 验证结果
        assertTrue(result);
        verify(tenantService).isTenantActive("test-tenant");
        verify(loginAttemptService).hasExceededMaxAttempts("test-tenant", "admin");
        verify(ipWhitelistService).isEnabledForTenant("test-tenant");
        verify(anomalyDetectionService).detectLoginAnomaly(anyString(), anyString(), anyString());
    }

    @Test
    public void testPreHandle_TenantNotActive() throws Exception {
        // 准备测试数据
        when(tenantService.isTenantActive("test-tenant")).thenReturn(false);

        // 执行测试并验证异常
        TenantNotActiveException exception = assertThrows(TenantNotActiveException.class, () -> {
            interceptor.preHandle(request, response, null);
        });

        // 验证异常信息
        assertEquals("租户账号未激活或已被禁用", exception.getMessage());
        verify(tenantService).isTenantActive("test-tenant");
    }

    @Test
    public void testPreHandle_AccountLocked() throws Exception {
        // 准备测试数据
        when(tenantService.isTenantActive("test-tenant")).thenReturn(true);
        when(loginAttemptService.hasExceededMaxAttempts("test-tenant", "admin")).thenReturn(true);

        // 执行测试并验证异常
        AccountLockedException exception = assertThrows(AccountLockedException.class, () -> {
            interceptor.preHandle(request, response, null);
        });

        // 验证异常信息和告警调用
        assertEquals("登录失败次数过多，账号已临时锁定", exception.getMessage());
        verify(alertService).sendAccountLockedAlert(eq("test-tenant"), eq("admin"));
    }

    @Test
    public void testPreHandle_IpNotAllowed() throws Exception {
        // 准备测试数据
        when(tenantService.isTenantActive(eq("test-tenant"))).thenReturn(true);
        when(loginAttemptService.hasExceededMaxAttempts(eq("test-tenant"), eq("admin"))).thenReturn(false);
        when(ipWhitelistService.isEnabledForTenant(eq("test-tenant"))).thenReturn(true);
        when(ipWhitelistService.isIpAllowed(eq("test-tenant"), anyString())).thenReturn(false);

        // 执行测试并验证异常
        IpNotAllowedException exception = assertThrows(IpNotAllowedException.class, () -> {
            interceptor.preHandle(request, response, null);
        });

        // 验证异常信息和告警调用
        assertEquals("当前IP地址不允许登录该租户账号", exception.getMessage());
        verify(alertService).sendIpDeniedAlert(eq("test-tenant"), eq("admin"), anyString());
    }

    @Test
    public void testPreHandle_AnomalyDetected_Continue() throws Exception {
        // 准备测试数据
        when(tenantService.isTenantActive("test-tenant")).thenReturn(true);
        when(loginAttemptService.hasExceededMaxAttempts("test-tenant", "admin")).thenReturn(false);
        when(ipWhitelistService.isEnabledForTenant("test-tenant")).thenReturn(false);
        when(anomalyDetectionService.detectLoginAnomaly(anyString(), anyString(), anyString())).thenReturn(true);

        // 执行测试
        boolean result = interceptor.preHandle(request, response, null);

        // 验证结果：即使检测到异常，也应该返回true让请求继续
        assertTrue(result);
        verify(alertService).sendLoginAnomalyAlert(eq("test-tenant"), eq("admin"), anyString());
    }

    @Test
    public void testPreHandle_NonLoginRequest() throws Exception {
        // 设置非登录请求
        request.setRequestURI("/home");

        // 执行测试
        boolean result = interceptor.preHandle(request, response, null);

        // 验证结果：非登录请求应该直接通过
        assertTrue(result);
        // 验证服务方法没有被调用
        verify(tenantService, never()).isTenantActive(anyString());
    }
}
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 租户登录安全功能测试
 * 验证所有安全功能点
 */
@ExtendWith(MockitoExtension.class)
public class TenantLoginSecurityFeatureTest {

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
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        
        // 设置为登录请求
        request.setRequestURI("/login");
        request.setRemoteAddr("127.0.0.1");
    }

    /**
     * 测试1：禁用状态的租户无法登录
     */
    @Test
    void testDisabledTenantCannotLogin() throws Exception {
        // 准备测试数据
        String tenantId = "disabled-tenant";
        String username = "admin";
        when(tenantService.isTenantActive(tenantId)).thenReturn(false);
        
        // 设置请求参数
        request.setParameter("username", username);
        request.setParameter("tenantId", tenantId);
        
        // 执行测试并验证异常
        TenantNotActiveException exception = assertThrows(TenantNotActiveException.class, () -> {
            interceptor.preHandle(request, response, null);
        });
        
        // 验证异常信息
        assertEquals("租户账号未激活或已被禁用", exception.getMessage());
        
        // 验证服务方法调用
        verify(tenantService).isTenantActive(tenantId);
    }

    /**
     * 测试2：登录失败次数过多时账号被临时锁定
     */
    @Test
    void testAccountLockedAfterExcessiveFailedAttempts() throws Exception {
        // 准备测试数据
        String tenantId = "test-tenant";
        String username = "admin";
        
        when(tenantService.isTenantActive(tenantId)).thenReturn(true);
        when(loginAttemptService.hasExceededMaxAttempts(tenantId, username)).thenReturn(true);
        
        // 设置请求参数
        request.setParameter("username", username);
        request.setParameter("tenantId", tenantId);
        
        // 执行测试并验证异常
        AccountLockedException exception = assertThrows(AccountLockedException.class, () -> {
            interceptor.preHandle(request, response, null);
        });
        
        // 验证异常信息和告警调用
        assertEquals("登录失败次数过多，账号已临时锁定", exception.getMessage());
        verify(alertService).sendAccountLockedAlert(eq(tenantId), eq(username));
    }

    /**
     * 测试3：不在IP白名单内的地址无法访问已配置白名单的租户
     */
    @Test
    void testIpNotInWhitelistCannotAccess() throws Exception {
        // 准备测试数据
        String tenantId = "test-tenant";
        String username = "admin";
        String clientIp = "192.168.1.100";
        
        when(tenantService.isTenantActive(tenantId)).thenReturn(true);
        when(loginAttemptService.hasExceededMaxAttempts(tenantId, username)).thenReturn(false);
        when(ipWhitelistService.isEnabledForTenant(tenantId)).thenReturn(true);
        when(ipWhitelistService.isIpAllowed(tenantId, clientIp)).thenReturn(false);
        
        // 设置请求参数
        request.setParameter("username", username);
        request.setParameter("tenantId", tenantId);
        request.setRemoteAddr(clientIp);
        
        // 执行测试并验证异常
        IpNotAllowedException exception = assertThrows(IpNotAllowedException.class, () -> {
            interceptor.preHandle(request, response, null);
        });
        
        // 验证异常信息和告警调用
        assertEquals("当前IP地址不允许登录该租户账号", exception.getMessage());
        verify(alertService).sendIpDeniedAlert(eq(tenantId), eq(username), eq(clientIp));
    }

    /**
     * 测试4：异常登录行为被检测并告警
     */
    @Test
    void testAnomalyLoginBehaviorDetectedAndAlerted() throws Exception {
        // 准备测试数据
        String tenantId = "test-tenant";
        String username = "admin";
        String clientIp = "127.0.0.1";
        
        when(tenantService.isTenantActive(tenantId)).thenReturn(true);
        when(loginAttemptService.hasExceededMaxAttempts(tenantId, username)).thenReturn(false);
        when(ipWhitelistService.isEnabledForTenant(tenantId)).thenReturn(false);
        when(anomalyDetectionService.detectLoginAnomaly(tenantId, username, clientIp)).thenReturn(true);
        
        // 设置请求参数
        request.setParameter("username", username);
        request.setParameter("tenantId", tenantId);
        request.setRemoteAddr(clientIp);
        
        // 执行测试
        boolean result = interceptor.preHandle(request, response, null);
        
        // 验证结果：即使检测到异常，也应该返回true让请求继续
        assertTrue(result);
        // 验证告警调用
        verify(alertService).sendLoginAnomalyAlert(eq(tenantId), eq(username), eq(clientIp));
    }

    /**
     * 测试5：安全拦截不影响正常登录流程
     */
    @Test
    void testSecurityInterceptorDoesNotAffectNormalLogin() throws Exception {
        // 准备测试数据
        String tenantId = "test-tenant";
        String username = "admin";
        
        when(tenantService.isTenantActive(tenantId)).thenReturn(true);
        when(loginAttemptService.hasExceededMaxAttempts(tenantId, username)).thenReturn(false);
        when(ipWhitelistService.isEnabledForTenant(tenantId)).thenReturn(false);
        when(anomalyDetectionService.detectLoginAnomaly(anyString(), anyString(), anyString())).thenReturn(false);
        
        // 设置请求参数
        request.setParameter("username", username);
        request.setParameter("tenantId", tenantId);
        
        // 执行测试
        boolean result = interceptor.preHandle(request, response, null);
        
        // 验证结果：正常登录请求应该通过
        assertTrue(result);
        
        // 验证所有服务方法都被调用
        verify(tenantService).isTenantActive(tenantId);
        verify(loginAttemptService).hasExceededMaxAttempts(tenantId, username);
        verify(ipWhitelistService).isEnabledForTenant(tenantId);
        verify(anomalyDetectionService).detectLoginAnomaly(anyString(), anyString(), anyString());
        
        // 验证没有告警被发送
        verify(alertService, never()).sendAccountLockedAlert(anyString(), anyString());
        verify(alertService, never()).sendIpDeniedAlert(anyString(), anyString(), anyString());
        verify(alertService, never()).sendLoginAnomalyAlert(anyString(), anyString(), anyString());
    }
}
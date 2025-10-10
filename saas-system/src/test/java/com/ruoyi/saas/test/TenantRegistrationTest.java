package com.ruoyi.saas.test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.ruoyi.saas.controller.SaasTenantRegisterController;
import com.ruoyi.saas.domain.TenantCreateRequest;
import com.ruoyi.saas.domain.TenantRegisterDTO;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.generator.TenantIdGenerator;
import com.ruoyi.saas.service.CaptchaService;
import com.ruoyi.saas.service.EmailVerificationService;
import com.ruoyi.saas.service.ITenantService;
import com.ruoyi.saas.service.SmsVerificationService;
import com.ruoyi.saas.service.TenantAdminAccountService;

/**
 * 租户注册功能测试类
 * 验证租户注册的四个功能点
 */
public class TenantRegistrationTest {

    private SaasTenantRegisterController tenantRegisterController;

    @Mock
    private ITenantService tenantService;

    @Mock
    private TenantAdminAccountService tenantAdminAccountService;

    @Mock
    private EmailVerificationService emailVerificationService;

    @Mock
    private SmsVerificationService smsVerificationService;

    @Mock
    private CaptchaService captchaService;

    @Mock
    private TenantIdGenerator tenantIdGenerator;

    private TenantRegisterDTO createTestRegisterDTO() {
        TenantRegisterDTO dto = new TenantRegisterDTO();
        dto.setCompanyName("测试公司");
        dto.setProductType("标准版");
        dto.setContactName("张三");
        dto.setPassword("Test123456");
        dto.setCaptchaCode("123456");
        dto.setCaptchaKey("test-key");
        return dto;
    }

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        // 手动创建控制器并注入依赖
        tenantRegisterController = new SaasTenantRegisterController();
        
        // 使用反射注入依赖
        try {
            // 设置tenantService
            java.lang.reflect.Field tenantServiceField = SaasTenantRegisterController.class.getDeclaredField("tenantService");
            tenantServiceField.setAccessible(true);
            tenantServiceField.set(tenantRegisterController, tenantService);
            
            // 设置tenantAdminAccountService
            java.lang.reflect.Field adminServiceField = SaasTenantRegisterController.class.getDeclaredField("tenantAdminAccountService");
            adminServiceField.setAccessible(true);
            adminServiceField.set(tenantRegisterController, tenantAdminAccountService);
            
            // 设置emailVerificationService
            java.lang.reflect.Field emailServiceField = SaasTenantRegisterController.class.getDeclaredField("emailVerificationService");
            emailServiceField.setAccessible(true);
            emailServiceField.set(tenantRegisterController, emailVerificationService);
            
            // 设置smsVerificationService
            java.lang.reflect.Field smsServiceField = SaasTenantRegisterController.class.getDeclaredField("smsVerificationService");
            smsServiceField.setAccessible(true);
            smsServiceField.set(tenantRegisterController, smsVerificationService);
            
            // 设置captchaService
            java.lang.reflect.Field captchaField = SaasTenantRegisterController.class.getDeclaredField("captchaService");
            captchaField.setAccessible(true);
            captchaField.set(tenantRegisterController, captchaService);
            
            // 设置tenantIdGenerator
            java.lang.reflect.Field idGeneratorField = SaasTenantRegisterController.class.getDeclaredField("tenantIdGenerator");
            idGeneratorField.setAccessible(true);
            idGeneratorField.set(tenantRegisterController, tenantIdGenerator);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 模拟验证码验证通过
        when(captchaService.validateCaptcha(anyString(), anyString())).thenReturn(true);
        // 模拟生成租户ID
        when(tenantIdGenerator.generateTenantId(anyString())).thenReturn("test-tenant-123");
    }

    /**
     * 测试功能点1: 支持手机号验证注册
     */
    @Test
    public void testPhoneVerificationRegistration() {
        // 准备测试数据
        TenantRegisterDTO dto = createTestRegisterDTO();
        dto.setContactPhone("13800138000");
        dto.setSmsCode("123456");
        // 清空邮箱相关字段
        dto.setContactEmail(null);
        dto.setEmailCode(null);

        // 模拟短信验证码验证通过
        when(smsVerificationService.verifyCode("13800138000", "123456")).thenReturn(true);

        // 执行注册
        AjaxResult result = tenantRegisterController.register(dto);

        // 验证结果
        assertTrue(result.isSuccess(), "手机号验证注册应该成功");
        assertEquals("注册成功，您的申请正在审核中，请等待管理员开通", result.get("msg"));
        assertEquals("test-tenant-123", result.get("tenantId"));

        // 验证租户创建调用
        verify(tenantService, times(1)).createTenant(any(TenantCreateRequest.class));
        // 验证管理员账户创建调用
        verify(tenantAdminAccountService, times(1)).createTenantAdmin(
            eq("test-tenant-123"), 
            eq("13800138000"), 
            eq("Test123456"), 
            isNull(), 
            eq("13800138000")
        );
        // 验证短信通知发送
        verify(smsVerificationService, times(1)).sendRegistrationPendingSms(
            "13800138000", 
            "测试公司"
        );
    }

    /**
     * 测试功能点1: 支持邮箱验证注册
     */
    @Test
    public void testEmailVerificationRegistration() {
        // 准备测试数据
        TenantRegisterDTO dto = createTestRegisterDTO();
        dto.setContactEmail("test@example.com");
        dto.setEmailCode("123456");
        // 清空手机号相关字段
        dto.setContactPhone(null);
        dto.setSmsCode(null);

        // 模拟邮箱验证码验证通过
        when(emailVerificationService.verifyCode("test@example.com", "123456")).thenReturn(true);

        // 执行注册
        AjaxResult result = tenantRegisterController.register(dto);

        // 验证结果
        assertTrue(result.isSuccess(), "邮箱验证注册应该成功");
        assertEquals("注册成功，您的申请正在审核中，请等待管理员开通", result.get("msg"));
        assertEquals("test-tenant-123", result.get("tenantId"));

        // 验证租户创建调用
        verify(tenantService, times(1)).createTenant(any(TenantCreateRequest.class));
        // 验证管理员账户创建调用
        verify(tenantAdminAccountService, times(1)).createTenantAdmin(
            eq("test-tenant-123"), 
            eq("test@example.com"), 
            eq("Test123456"), 
            eq("test@example.com"), 
            isNull()
        );
        // 验证邮件通知发送
        verify(emailVerificationService, times(1)).sendRegistrationPendingEmail(
            "test@example.com", 
            "测试公司"
        );
    }

    /**
     * 测试功能点2: 注册后租户状态为"待审核"
     */
    @Test
    public void testTenantStatusIsPendingAfterRegistration() {
        // 准备测试数据
        TenantRegisterDTO dto = createTestRegisterDTO();
        dto.setContactPhone("13800138000");
        dto.setSmsCode("123456");

        // 模拟短信验证码验证通过
        when(smsVerificationService.verifyCode("13800138000", "123456")).thenReturn(true);

        // 使用回调捕获创建租户的请求对象
        doAnswer(invocation -> {
            TenantCreateRequest request = invocation.getArgument(0);
            // 验证状态是否设置为待审核
            assertEquals("PENDING", request.getStatus(), "租户状态应该被设置为PENDING(待审核)");
            return null;
        }).when(tenantService).createTenant(any(TenantCreateRequest.class));

        // 执行注册
        AjaxResult result = tenantRegisterController.register(dto);

        // 验证注册成功
        assertTrue(result.isSuccess(), "注册应该成功");
    }

    /**
     * 测试功能点3: 成功发送注册待审核通知
     */
    @Test
    public void testSendRegistrationPendingNotification() {
        // 测试邮件通知
        TenantRegisterDTO emailDTO = createTestRegisterDTO();
        emailDTO.setContactEmail("test@example.com");
        emailDTO.setEmailCode("123456");
        when(emailVerificationService.verifyCode("test@example.com", "123456")).thenReturn(true);

        tenantRegisterController.register(emailDTO);

        // 验证邮件通知发送
        verify(emailVerificationService, times(1)).sendRegistrationPendingEmail(
            "test@example.com", 
            "测试公司"
        );

        // 测试短信通知
        TenantRegisterDTO smsDTO = createTestRegisterDTO();
        smsDTO.setContactPhone("13800138000");
        smsDTO.setSmsCode("123456");
        when(smsVerificationService.verifyCode("13800138000", "123456")).thenReturn(true);

        tenantRegisterController.register(smsDTO);

        // 验证短信通知发送
        verify(smsVerificationService, times(1)).sendRegistrationPendingSms(
            "13800138000", 
            "测试公司"
        );
    }

    /**
     * 测试功能点4: 注册信息正确保存到数据库
     */
    @Test
    public void testRegistrationInfoSavedToDatabase() {
        // 准备测试数据 - 只使用手机号验证（更简单的场景）
        TenantRegisterDTO dto = createTestRegisterDTO();
        dto.setContactPhone("13800138000");
        dto.setSmsCode("123456");
        // 清空邮箱相关字段以避免验证问题
        dto.setContactEmail(null);
        dto.setEmailCode(null);

        // 模拟短信验证码验证通过
        when(smsVerificationService.verifyCode("13800138000", "123456")).thenReturn(true);

        // 使用回调捕获创建租户的请求对象
        doAnswer(invocation -> {
            TenantCreateRequest request = invocation.getArgument(0);
            // 验证租户信息是否正确设置
            assertEquals("test-tenant-123", request.getTenantId(), "租户ID应该正确设置");
            assertEquals("测试公司", request.getCompanyName(), "公司名称应该正确设置");
            assertEquals("标准版", request.getProductType(), "产品类型应该正确设置");
            assertEquals("张三", request.getContactName(), "联系人姓名应该正确设置");
            assertEquals("13800138000", request.getContactPhone(), "手机号应该正确设置");
            assertNull(request.getContactEmail(), "邮箱应该为null");
            assertEquals("PENDING", request.getStatus(), "状态应该设置为待审核");
            return null;
        }).when(tenantService).createTenant(any(TenantCreateRequest.class));

        // 执行注册
        AjaxResult result = tenantRegisterController.register(dto);

        // 验证注册成功
        assertTrue(result.isSuccess(), "注册应该成功");
        // 验证租户创建调用
        verify(tenantService, times(1)).createTenant(any(TenantCreateRequest.class));
        // 验证管理员账户创建调用
        verify(tenantAdminAccountService, times(1)).createTenantAdmin(
            eq("test-tenant-123"), 
            eq("13800138000"), 
            eq("Test123456"), 
            isNull(), 
            eq("13800138000")
        );
    }

    /**
     * 测试不满足二选一验证时的错误处理
     */
    @Test
    public void testNeitherPhoneNorEmailVerification() {
        // 准备测试数据 - 不提供手机号和邮箱
        TenantRegisterDTO dto = createTestRegisterDTO();
        dto.setContactPhone(null);
        dto.setSmsCode(null);
        dto.setContactEmail(null);
        dto.setEmailCode(null);

        // 执行注册
        AjaxResult result = tenantRegisterController.register(dto);

        // 验证结果
        assertFalse(result.isSuccess(), "没有提供验证方式时应该失败");
        assertEquals("请至少完成手机号或邮箱的验证码验证，支持二选一注册", result.get("msg"));
    }
}
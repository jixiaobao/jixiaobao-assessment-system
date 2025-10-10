package com.ruoyi.saas.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.slf4j.Logger;

import com.ruoyi.saas.service.domain.VerificationAttempt;

/**
 * 短信验证服务测试类
 * 验证短信验证码功能的各种场景
 */
public class SmsVerificationServiceImplTest {

    private SmsVerificationServiceImpl smsService;
    private Logger mockLogger;
    
    @BeforeEach
    public void setUp() throws Exception {
        smsService = new SmsVerificationServiceImpl();
        
        // 模拟Logger以避免实际日志输出
        mockLogger = Mockito.mock(Logger.class);
        Field logField = SmsVerificationServiceImpl.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(smsService, mockLogger);
    }
    
    /**
     * 测试发送验证码功能
     */
    @Test
    public void testSendVerificationCode() {
        // 执行发送验证码
        smsService.sendVerificationCode("13800138000");
        
        // 验证验证码被正确存储
        Map<String, VerificationAttempt> cache = getAttemptCache();
        assertNotNull(cache);
        assertTrue(cache.containsKey("13800138000"));
        assertNotNull(cache.get("13800138000").getCode());
        assertEquals(6, cache.get("13800138000").getCode().length());
    }
    
    /**
     * 测试验证码验证成功
     */
    @Test
    public void testVerifyCodeSuccess() {
        // 先发送验证码
        smsService.sendVerificationCode("13800138000");
        
        // 获取生成的验证码
        String code = getAttemptCache().get("13800138000").getCode();
        
        // 验证正确的验证码
        boolean result = smsService.verifyCode("13800138000", code);
        assertTrue(result);
        
        // 验证成功后验证码被清除
        assertNull(getAttemptCache().get("13800138000"));
    }
    
    /**
     * 测试验证码验证失败
     */
    @Test
    public void testVerifyCodeFailure() {
        // 先发送验证码
        smsService.sendVerificationCode("13800138000");
        
        // 验证错误的验证码
        boolean result = smsService.verifyCode("13800138000", "123456");
        assertFalse(result);
        
        // 验证失败后验证码仍然存在
        assertNotNull(getAttemptCache().get("13800138000"));
        // 验证尝试次数增加
        assertEquals(1, getAttemptCache().get("13800138000").getAttemptCount());
    }
    
    /**
     * 测试验证码过期
     */
    @Test
    public void testVerifyCodeExpired() throws Exception {
        // 先发送验证码
        smsService.sendVerificationCode("13800138000");
        
        // 修改验证码的过期时间为过去
        VerificationAttempt attempt = getAttemptCache().get("13800138000");
        Field expiresAtField = VerificationAttempt.class.getDeclaredField("expiresAt");
        expiresAtField.setAccessible(true);
        expiresAtField.set(attempt, LocalDateTime.now().minusMinutes(1));
        
        // 获取生成的验证码
        String code = attempt.getCode();
        
        // 验证过期的验证码
        boolean result = smsService.verifyCode("13800138000", code);
        assertFalse(result);
    }
    
    /**
     * 测试发送频率限制
     */
    @Test
    public void testSendRateLimit() throws Exception {
        // 先发送验证码
        smsService.sendVerificationCode("13800138000");
        
        // 修改最后发送时间为刚刚
        VerificationAttempt attempt = getAttemptCache().get("13800138000");
        Field lastSendTimeField = VerificationAttempt.class.getDeclaredField("lastSendTime");
        lastSendTimeField.setAccessible(true);
        lastSendTimeField.set(attempt, LocalDateTime.now());
        
        // 立即再次发送应该抛出异常
        SecurityException exception = assertThrows(SecurityException.class, () -> {
            smsService.sendVerificationCode("13800138000");
        });
        assertTrue(exception.getMessage().contains("发送频率过高"));
    }
    
    /**
     * 测试尝试次数超限
     */
    @Test
    public void testMaxAttemptsExceeded() throws Exception {
        // 先发送验证码
        smsService.sendVerificationCode("13800138000");
        
        // 修改尝试次数为最大值
        VerificationAttempt attempt = getAttemptCache().get("13800138000");
        Field attemptCountField = VerificationAttempt.class.getDeclaredField("attemptCount");
        attemptCountField.setAccessible(true);
        attemptCountField.set(attempt, 5); // MAX_ATTEMPTS = 5
        
        // 再次尝试验证应该抛出异常
        SecurityException exception = assertThrows(SecurityException.class, () -> {
            smsService.verifyCode("13800138000", "123456");
        });
        assertTrue(exception.getMessage().contains("验证尝试次数超限"));
    }
    
    /**
     * 测试不存在的验证码
     */
    @Test
    public void testNonExistentVerification() {
        boolean result = smsService.verifyCode("13900139000", "123456");
        assertFalse(result);
    }
    
    /**
     * 测试发送注册待审核短信
     */
    @Test
    public void testSendRegistrationPendingSms() {
        // 执行发送，不抛出异常即可
        smsService.sendRegistrationPendingSms("13800138000", "测试公司");
        // 由于是模拟发送，这里只能验证方法执行没有异常
        Mockito.verify(mockLogger).info(anyString(), anyString(), anyString());
    }
    
    /**
     * 通过反射获取attemptCache
     */
    @SuppressWarnings("unchecked")
    private Map<String, VerificationAttempt> getAttemptCache() {
        try {
            Field cacheField = SmsVerificationServiceImpl.class.getDeclaredField("attemptCache");
            cacheField.setAccessible(true);
            return (Map<String, VerificationAttempt>) cacheField.get(smsService);
        } catch (Exception e) {
            fail("无法获取attemptCache: " + e.getMessage());
            return null;
        }
    }
}
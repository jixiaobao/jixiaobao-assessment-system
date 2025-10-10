package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.model.TenantSessionInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 租户会话管理器测试类
 */
@ExtendWith(MockitoExtension.class)
public class TenantSessionManagerTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private SetOperations<String, Object> setOperations;

    @InjectMocks
    private TenantSessionManagerImpl tenantSessionManager;

    private String tenantId = "tenant123";
    private TestUser testUser;

    @BeforeEach
    void setUp() {
        // 模拟Redis操作
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
        when(redisTemplate.expire(anyString(), anyLong(), eq(TimeUnit.SECONDS))).thenReturn(true);

        // 创建测试用户
        testUser = new TestUser();
        testUser.setUserId(1001L);
        testUser.setUserName("testuser");
    }

    @AfterEach
    void tearDown() {
        reset(redisTemplate, valueOperations, setOperations);
    }

    /**
     * 测试会话创建功能
     */
    @Test
    void testCreateSession() {
        // 模拟并发会话检查
        when(setOperations.size(anyString())).thenReturn(0L);
        when(setOperations.add(anyString(), any())).thenReturn(1L);
        
        // 执行会话创建
        String sessionId = tenantSessionManager.createSession(testUser, tenantId);
        
        // 验证结果
        assertNotNull(sessionId);
        assertFalse(sessionId.isEmpty());
        
        // 验证Redis操作
        verify(valueOperations).set(anyString(), any(TenantSessionInfo.class), anyLong(), eq(TimeUnit.SECONDS));
        verify(setOperations).add(anyString(), eq(sessionId));
    }

    /**
     * 测试会话验证功能
     */
    @Test
    void testValidateSession() {
        // 创建测试会话信息
        String sessionId = "test-session-id-123";
        TenantSessionInfo sessionInfo = new TenantSessionInfo();
        sessionInfo.setSessionId(sessionId);
        sessionInfo.setTenantId(tenantId);
        sessionInfo.setUserId(testUser.getUserId());
        
        // 模拟Redis查询操作
        when(valueOperations.get(anyString())).thenReturn(sessionInfo);
        // 简化模拟set操作
        doNothing().when(valueOperations).set(anyString(), any(TenantSessionInfo.class), anyLong(), eq(TimeUnit.SECONDS));
        
        // 执行会话验证
        boolean isValid = tenantSessionManager.validateSession(sessionId, tenantId);
        
        // 验证结果
        assertTrue(isValid);
        
        // 简化验证 - 只验证get操作
        verify(valueOperations).get(anyString());
    }

    /**
     * 测试会话销毁功能
     */
    @Test
    void testInvalidateSession() {
        // 创建测试会话信息
        String sessionId = "test-session-id-456";
        TenantSessionInfo sessionInfo = new TenantSessionInfo();
        sessionInfo.setSessionId(sessionId);
        sessionInfo.setTenantId(tenantId);
        sessionInfo.setUserId(testUser.getUserId());
        
        // 模拟Redis查询和操作
        when(valueOperations.get(anyString())).thenReturn(sessionInfo);
        when(setOperations.remove(anyString(), any())).thenReturn(1L);
        when(redisTemplate.delete(anyString())).thenReturn(true);
        
        // 执行会话销毁
        tenantSessionManager.invalidateSession(sessionId, tenantId);
        
        // 验证Redis操作
        verify(setOperations).remove(anyString(), eq(sessionId));
        verify(redisTemplate).delete(anyString());
    }

    /**
     * 测试获取会话信息功能
     */
    @Test
    void testGetSessionInfo() {
        // 创建测试会话信息
        String sessionId = "test-session-id-789";
        TenantSessionInfo sessionInfo = new TenantSessionInfo();
        sessionInfo.setSessionId(sessionId);
        sessionInfo.setTenantId(tenantId);
        sessionInfo.setUserId(testUser.getUserId());
        
        // 模拟Redis查询
        when(valueOperations.get(anyString())).thenReturn(sessionInfo);
        
        // 执行获取会话信息
        TenantSessionInfo result = tenantSessionManager.getSessionInfo(sessionId, tenantId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(sessionId, result.getSessionId());
        assertEquals(tenantId, result.getTenantId());
        assertEquals(testUser.getUserId(), result.getUserId());
    }

    /**
     * 测试并发会话限制处理
     */
    @Test
    void testConcurrentSessionLimit() {
        // 模拟超过并发会话限制
        when(setOperations.size(anyString())).thenReturn(5L); // MAX_CONCURRENT_SESSIONS = 5
        when(setOperations.members(anyString())).thenReturn(java.util.Collections.singleton("old-session-id"));
        
        // 创建旧会话信息
        TenantSessionInfo oldSessionInfo = new TenantSessionInfo();
        oldSessionInfo.setSessionId("old-session-id");
        oldSessionInfo.setTenantId(tenantId);
        oldSessionInfo.setUserId(testUser.getUserId());
        oldSessionInfo.setLastAccessTime(new java.util.Date(System.currentTimeMillis() - 3600000)); // 1小时前
        
        // 模拟Redis查询旧会话
        when(valueOperations.get(anyString())).thenReturn(oldSessionInfo).thenReturn(null);
        
        // 模拟设置新会话
        when(setOperations.add(anyString(), any())).thenReturn(1L);
        
        // 执行会话创建
        String newSessionId = tenantSessionManager.createSession(testUser, tenantId);
        
        // 验证结果
        assertNotNull(newSessionId);
        assertFalse(newSessionId.equals("old-session-id"));
    }

    /**
     * 测试用户类，用于模拟SysUser
     */
    static class TestUser {
        private Long userId;
        private String userName;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }
    }
}
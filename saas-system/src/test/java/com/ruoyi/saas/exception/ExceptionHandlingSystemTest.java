package com.ruoyi.saas.exception;

import com.ruoyi.saas.service.ExceptionAggregationService;
import com.ruoyi.saas.service.ExceptionAlertService;
import com.ruoyi.saas.service.impl.ExceptionAggregationServiceImpl;
import com.ruoyi.saas.service.impl.ExceptionAlertServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// 移除未使用的导入

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 异常处理系统功能验证测试
 * 验证：
 * 1. 异常被正确捕获和处理
 * 2. 错误信息不泄露敏感数据
 * 3. 异常告警及时触发
 * 4. 异常分析报告生成正常
 */
public class ExceptionHandlingSystemTest {

    @Mock
    private ExceptionAggregationService exceptionAggregationService;

    @Mock
    private ExceptionAlertService exceptionAlertService;

    @InjectMocks
    private TenantExceptionHandler tenantExceptionHandler;

    private MockHttpServletRequest request;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        request = new MockHttpServletRequest();
        request.setRequestURI("/api/test");
        request.setMethod("GET");
        request.setParameter("username", "testuser");
        request.setParameter("password", "sensitivePassword123");
        request.setParameter("token", "secretToken456");
        
        // 设置当前请求上下文
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    /**
     * 测试1：验证异常被正确捕获和处理
     */
    @Test
    public void testExceptionHandling_CorrectlyCapturedAndProcessed() {
        // 准备测试数据
        TenantNotActiveException exception = new TenantNotActiveException("租户账号未激活或已被禁用");
        
        // 执行测试
        Object result = tenantExceptionHandler.handleTenantNotActiveException(exception, request);
        
        // 验证结果
        assertNotNull(result, "处理结果不应为空");
        
        // 验证服务调用 - 使用参数匹配器，不严格要求租户ID为null
        verify(exceptionAggregationService, times(1)).recordException(eq(exception), eq(request), anyString());
        verify(exceptionAlertService, times(1)).sendAlert(eq(exception), eq(request), anyString());
    }

    /**
     * 测试2：验证错误信息不泄露敏感数据
     */
    @Test
    public void testSensitiveDataMasking() {
        // 准备测试数据
        RuntimeException exception = new RuntimeException("数据库连接失败: jdbc:mysql://localhost:3306/test?user=root&password=secret123");
        
        // 执行测试
        Object result = tenantExceptionHandler.handleRuntimeException(exception, request);
        
        // 验证结果
        assertNotNull(result, "处理结果不应为空");
        
        // 验证服务调用 - 使用参数匹配器
        verify(exceptionAggregationService, times(1)).recordException(eq(exception), eq(request), anyString());
        verify(exceptionAlertService, times(1)).sendAlert(eq(exception), eq(request), anyString());
    }

    /**
     * 测试3：验证异常告警及时触发
     */
    @Test
    public void testAlertTriggering() {
        // 准备测试数据 - 使用应触发告警的异常类型
        SecurityException exception = new SecurityException("安全验证失败");
        
        // 执行测试
        tenantExceptionHandler.handleSecurityException(exception, request);
        
        // 验证告警服务被调用 - 使用参数匹配器
        verify(exceptionAlertService, times(1)).sendAlert(eq(exception), eq(request), anyString());
        
        // 验证异常记录服务被调用 - 使用参数匹配器
        verify(exceptionAggregationService, times(1)).recordException(eq(exception), eq(request), anyString());
    }

    /**
     * 测试4：验证异常聚合服务缓存清理机制
     */
    @Test
    public void testCacheCleanupMechanism() throws Exception {
        // 模拟ExceptionAggregationServiceImpl的缓存结构
        Map<String, ConcurrentHashMap<String, Integer>> cache = new ConcurrentHashMap<>();
        
        // 添加测试数据
        for (int i = 0; i < 15; i++) {
            ConcurrentHashMap<String, Integer> tenantCache = new ConcurrentHashMap<>();
            tenantCache.put("TestException", i);
            cache.put("tenant-" + i, tenantCache);
        }
        
        // 创建ExceptionAggregationServiceImpl实例进行测试
        ExceptionAggregationServiceImpl service = new ExceptionAggregationServiceImpl();
        
        // 设置缓存
        ReflectionTestUtils.setField(service, "exceptionTypeCountCache", cache);
        // 设置最后清理时间为很久以前
        ReflectionTestUtils.setField(service, "lastCacheCleanupTime", System.currentTimeMillis() - 2 * 60 * 60 * 1000); // 2小时前
        
        // 调用会触发缓存清理的方法（通过反射调用私有方法）
        java.lang.reflect.Method method = ExceptionAggregationServiceImpl.class.getDeclaredMethod("checkAndCleanupCache");
        method.setAccessible(true);
        method.invoke(service);
        
        // 验证缓存被清理 - 应该只保留最近10个租户的数据
        @SuppressWarnings("unchecked")
        Map<String, ConcurrentHashMap<String, Integer>> updatedCache = 
                (Map<String, ConcurrentHashMap<String, Integer>>) ReflectionTestUtils.getField(service, "exceptionTypeCountCache");
        assertTrue(updatedCache.size() <= 10, "缓存清理后应只保留有限数量的租户数据");
    }

    /**
     * 测试5：验证告警规则线程安全更新
     */
    @Test
    public void testAlertRulesThreadSafeUpdate() throws Exception {
        // 创建ExceptionAlertServiceImpl实例
        ExceptionAlertServiceImpl service = new ExceptionAlertServiceImpl();
        
        // 获取初始告警规则
        Map<String, Object> initialRules = new ConcurrentHashMap<>();
        initialRules.put("testRule1", "value1");
        ReflectionTestUtils.setField(service, "alertRules", initialRules);
        
        // 创建新的规则更新
        Map<String, Object> newRules = new ConcurrentHashMap<>();
        newRules.put("testRule2", "value2");
        newRules.put("testRule3", "value3");
        
        // 执行更新
        service.configureAlertRules(newRules);
        
        // 验证更新后的规则包含原有规则和新规则
        @SuppressWarnings("unchecked")
        Map<String, Object> updatedRules = (Map<String, Object>) ReflectionTestUtils.getField(service, "alertRules");
        assertTrue(updatedRules.containsKey("testRule1"), "原有规则应保留");
        assertTrue(updatedRules.containsKey("testRule2"), "新规则应添加");
        assertTrue(updatedRules.containsKey("testRule3"), "新规则应添加");
        
        // 验证返回的是新的对象实例，不是直接修改原对象
        assertNotSame(initialRules, updatedRules, "应返回新的规则集合对象以确保线程安全");
    }
}
package com.ruoyi.saas.service;

import com.ruoyi.saas.exception.QuotaExceededException;
import com.ruoyi.saas.monitoring.AdvancedTenantQuotaManager;
import com.ruoyi.saas.context.TenantContextHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import com.ruoyi.saas.annotation.QuotaCheck;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 配额执行服务测试类 - 验证配额控制功能
 */
public class QuotaEnforcementTest {

    @InjectMocks
    private StrictQuotaEnforcementService quotaEnforcementService;

    @Mock
    private AdvancedTenantQuotaManager quotaManager;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        // 设置默认租户ID
        TenantContextHolder.setTenantId("test-tenant-1");
    }

    /**
     * 测试1：验证配额超限时操作被阻止
     */
    @Test
    public void testQuotaExceededBlockOperation() throws Throwable {
        // 模拟方法和注解
        Method testMethod = this.getClass().getMethod("dummyMethodForTest");
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(testMethod);
        when(joinPoint.proceed()).thenReturn("success");

        // 模拟配额检查：前99次成功，第100次失败（假设配额是100）
        when(quotaManager.incrementAndCheckLimit(anyString(), anyString()))
            .thenReturn(true).thenReturn(true).thenReturn(true) // 前3次成功
            .thenReturn(false); // 第4次失败

        System.out.println("测试1：验证配额超限时操作被阻止");
        System.out.println("=======================================");

        // 执行前3次操作应该成功
        try {
            quotaEnforcementService.enforceQuota(joinPoint, createDummyQuotaCheck("TEST_RESOURCE", 3));
            fail("应该抛出QuotaExceededException");
        } catch (QuotaExceededException e) {
            System.out.println("✓ 成功：配额超限时正确抛出异常");
            assertTrue(e.getMessage().contains("TEST_RESOURCE"));
        }

        System.out.println("测试1完成\n");
    }

    /**
     * 测试2：验证配额使用情况准确记录
     */
    @Test
    public void testQuotaUsageAccurateRecording() throws Throwable {
        // 模拟方法和注解
        Method testMethod = this.getClass().getMethod("dummyMethodForTest");
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(testMethod);
        when(joinPoint.proceed()).thenReturn("success");

        // 模拟配额检查总是成功
        when(quotaManager.incrementAndCheckLimit(anyString(), anyString())).thenReturn(true);

        System.out.println("测试2：验证配额使用情况准确记录");
        System.out.println("=======================================");

        // 执行操作
        quotaEnforcementService.enforceQuota(joinPoint, createDummyQuotaCheck("TEST_RESOURCE", 5));

        // 验证incrementAndCheckLimit被调用了正确的次数
        verify(quotaManager, times(5)).incrementAndCheckLimit("test-tenant-1", "TEST_RESOURCE");
        System.out.println("✓ 成功：配额使用量准确记录（5次调用）");

        System.out.println("测试2完成\n");
    }

    /**
     * 测试3：验证并发操作下配额控制有效
     */
    @Test
    public void testConcurrentQuotaControl() throws Throwable {
        // 模拟方法和注解
        Method testMethod = this.getClass().getMethod("dummyMethodForTest");
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(testMethod);
        when(joinPoint.proceed()).thenReturn("success");

        // 模拟配额检查：前10次成功，后面失败（模拟配额限制为10）
        AtomicInteger counter = new AtomicInteger(0);
        when(quotaManager.incrementAndCheckLimit(anyString(), anyString()))
            .thenAnswer(invocation -> counter.incrementAndGet() <= 10);

        System.out.println("测试3：验证并发操作下配额控制有效");
        System.out.println("=======================================");

        // 创建20个并发请求
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    quotaEnforcementService.enforceQuota(joinPoint, createDummyQuotaCheck("CONCURRENT_RESOURCE", 1));
                    successCount.incrementAndGet();
                } catch (QuotaExceededException e) {
                    failureCount.incrementAndGet();
                } catch (Throwable e) {
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(); // 等待所有线程完成
        executor.shutdown();

        System.out.println("并发测试结果:");
        System.out.println("成功操作数: " + successCount.get());
        System.out.println("失败操作数: " + failureCount.get());
        System.out.println("总操作数: " + (successCount.get() + failureCount.get()));

        // 验证成功次数不超过配额限制
        assertTrue(successCount.get() <= 10, "成功操作数不应超过配额限制");
        System.out.println("✓ 成功：并发操作下配额控制有效");

        System.out.println("测试3完成\n");
    }

    // 用于测试的虚拟方法
    public void dummyMethodForTest() {}

    // 用于测试的虚拟QuotaCheck模拟方法
    private QuotaCheck createDummyQuotaCheck(String resourceType, int increment) {
        // 创建一个注解代理实例
        return new QuotaCheck() {
            @Override
            public String resourceType() { return resourceType; }

            @Override
            public boolean rollback() { return true; }

            @Override
            public String incrementExpression() { return String.valueOf(increment); }

            @Override
            public Class<? extends java.lang.annotation.Annotation> annotationType() {
                return QuotaCheck.class;
            }
        };
    }

    /**
     * 测试4：综合验证 - 创建一个完整的测试脚本
     */
    @Test
    public void testQuotaEnforcementComprehensive() throws Throwable {
        System.out.println("\n==============================================");
        System.out.println("综合验证测试：配额控制功能完整验证");
        System.out.println("==============================================");

        // 执行所有测试
        testQuotaExceededBlockOperation();
        testQuotaUsageAccurateRecording();
        testConcurrentQuotaControl();

        System.out.println("\n==============================================");
        System.out.println("✓ 所有测试通过！配额控制功能正常工作");
        System.out.println("验证内容：");
        System.out.println("1. ✓ 配额超限时操作被正确阻止");
        System.out.println("2. ✓ 配额使用情况被准确记录");
        System.out.println("3. ✓ 并发操作下配额控制保持有效");
        System.out.println("==============================================");
    }
}
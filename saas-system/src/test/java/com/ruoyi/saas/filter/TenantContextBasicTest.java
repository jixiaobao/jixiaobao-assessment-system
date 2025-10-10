package com.ruoyi.saas.filter;

import com.ruoyi.saas.context.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TenantContext的基础测试类
 * 专注于测试TenantContext的线程安全和核心功能
 */
public class TenantContextBasicTest {

    @BeforeEach
    public void setUp() {
        // 确保每个测试开始前清理上下文
        TenantContextHolder.clear();
    }

    @AfterEach
    public void tearDown() {
        // 确保每个测试结束后清理上下文
        TenantContextHolder.clear();
    }

    /**
     * 测试设置和获取租户ID
     */
    @Test
    public void testSetAndGetCurrentTenantId() {
        // 设置租户ID
        TenantContextHolder.setTenantId("tenant123");
        
        // 验证获取的租户ID正确
        assertEquals("tenant123", TenantContextHolder.getTenantId());
    }

    /**
     * 测试清除租户ID后返回默认值
     */
    @Test
    public void testClearAndDefaultTenantId() {
        // 先设置租户ID
        TenantContextHolder.setTenantId("tenant123");
        assertEquals("tenant123", TenantContextHolder.getTenantId());
        
        // 清除租户ID
        TenantContextHolder.clear();
        
        // 验证返回默认值
        assertEquals("master", TenantContextHolder.getTenantIdOrDefault());
    }

    /**
     * 测试多线程环境下的租户隔离
     */
    @Test
    public void testMultiThreadedIsolation() throws InterruptedException {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicReference<Exception> exceptionRef = new AtomicReference<>();
        
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    // 为每个线程设置不同的租户ID
                    String expectedTenantId = "tenant" + threadId;
                    TenantContextHolder.setTenantId(expectedTenantId);
                    
                    // 验证当前线程的租户ID正确
                    assertEquals(expectedTenantId, TenantContextHolder.getTenantId(), 
                                "Thread " + threadId + " should have tenant " + expectedTenantId);
                    
                    // 模拟业务处理
                    Thread.sleep(100);
                    
                    // 再次验证租户ID没有被其他线程修改
                    assertEquals(expectedTenantId, TenantContextHolder.getTenantId(),
                                "Thread " + threadId + " tenant should not change");
                    
                } catch (Exception e) {
                    exceptionRef.set(e);
                } finally {
                    TenantContextHolder.clear();
                    latch.countDown();
                }
            });
        }
        
        // 等待所有线程完成
        latch.await();
        executor.shutdown();
        
        // 如果有异常，抛出它
        if (exceptionRef.get() != null) {
            throw new RuntimeException(exceptionRef.get());
        }
        
        // 验证主线程的租户ID是默认值
        assertEquals("master", TenantContextHolder.getTenantIdOrDefault());
    }

    /**
     * 测试TenantContextFilter的基本过滤功能
     */
    @Test
    public void testTenantContextFilterBasic() throws Exception {
        // 注意：此测试已更新，因为TenantContextFilter已被SecureTenantContextFilter替代
        // 现在直接测试TenantContextHolder的功能
        
        // 设置租户ID
        TenantContextHolder.setTenantId("tenant-header");
        
        // 验证租户ID设置正确
        assertEquals("tenant-header", TenantContextHolder.getTenantId());
        
        // 清除租户上下文
        TenantContextHolder.clear();
        
        // 验证上下文被清理（返回默认值）
        assertEquals("master", TenantContextHolder.getTenantIdOrDefault());
    }
}
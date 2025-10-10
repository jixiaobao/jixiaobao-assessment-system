package com.ruoyi.saas.filter;

import com.ruoyi.saas.context.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 测试TenantContextHolder的功能，替代原TenantContextFilterTest
 */
public class TenantContextHolderTest {

    @BeforeEach
    public void setUp() {
        // 清除可能存在的租户上下文
        TenantContextHolder.clear();
    }

    @AfterEach
    public void tearDown() {
        TenantContextHolder.clear();
    }

    @Test
    public void testSetAndGetTenantId() {
        // 设置租户ID
        TenantContextHolder.setTenantId("tenant123");

        // 验证租户ID被正确设置
        assertEquals("tenant123", TenantContextHolder.getTenantId());
    }

    @Test
    public void testDefaultTenantId() {
        // 未设置租户ID时，应返回默认值
        assertEquals("master", TenantContextHolder.getTenantIdOrDefault());
    }

    @Test
    public void testClearContext() {
        // 设置租户ID
        TenantContextHolder.setTenantId("tenant456");
        assertEquals("tenant456", TenantContextHolder.getTenantId());
        
        // 清除上下文
        TenantContextHolder.clear();
        
        // 验证返回默认租户ID
        assertEquals("master", TenantContextHolder.getTenantIdOrDefault());
    }

    @Test
    public void testThreadSafety() throws Exception {
        // 创建一个多线程测试，验证线程安全
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        List<String> results = new ArrayList<>();
        AtomicReference<Exception> exceptionRef = new AtomicReference<>();

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    // 为每个线程设置不同的租户ID
                    String tenantId = "tenant" + threadId;
                    TenantContextHolder.setTenantId(tenantId);
                    
                    // 立即记录当前线程的租户ID
                    String currentTenantId = TenantContextHolder.getTenantId();
                    synchronized (results) {
                        results.add(currentTenantId);
                    }
                    
                    // 模拟业务处理
                    Thread.sleep(50);
                    
                    // 再次验证租户ID没有被其他线程修改
                    assertEquals(tenantId, TenantContextHolder.getTenantId());
                    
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
        
        // 检查是否有异常
        if (exceptionRef.get() != null) {
            throw exceptionRef.get();
        }
        
        // 验证所有线程都能正确获取自己的租户ID
        assertEquals(threadCount, results.size());
        for (int i = 0; i < threadCount; i++) {
            assertTrue(results.contains("tenant" + i));
        }
        
        // 验证上下文是否已清理
        assertEquals("master", TenantContextHolder.getTenantIdOrDefault());
    }
}
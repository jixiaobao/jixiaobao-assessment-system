package com.ruoyi.saas.context;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 测试TenantAwareThreadPoolTaskExecutor的功能
 * 验证多线程环境下租户上下文的正确传递和清理
 */
public class TenantAwareThreadPoolTaskExecutorTest {

    private static final Logger log = LoggerFactory.getLogger(TenantAwareThreadPoolTaskExecutorTest.class);
    
    private TenantAwareThreadPoolTaskExecutor executor;
    
    @BeforeEach
    public void setUp() {
        // 创建并配置线程池执行器
        executor = new TenantAwareThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("tenant-aware-");
        executor.initialize();
        
        // 确保测试前清理上下文
        TenantContextHolder.clear();
    }
    
    /**
     * 测试基本的租户上下文传递功能
     */
    @Test
    public void testTenantContextPropagation() throws InterruptedException, ExecutionException {
        // 设置主线程的租户ID
        String expectedTenantId = "test-tenant-1";
        TenantContextHolder.setTenantId(expectedTenantId);
        
        try {
            // 提交任务到线程池
            Future<String> future = executor.submit(() -> {
                // 在子线程中获取租户ID
                String tenantId = TenantContextHolder.getCurrentTenantId();
                log.info("子线程中获取的租户ID: {}", tenantId);
                return tenantId;
            });
            
            // 获取结果
            String actualTenantId = future.get();
            
            // 验证租户ID正确传递
            assertEquals(expectedTenantId, actualTenantId, "租户ID应该正确传递到子线程");
            
            // 等待子线程执行完成后，再次检查子线程是否已清理上下文
            Thread.sleep(100); // 给足够时间让子线程完成清理
            
        } finally {
            // 清理主线程上下文
            TenantContextHolder.clear();
        }
    }
    
    /**
     * 测试多线程并发环境下的租户隔离
     */
    @Test
    public void testMultiThreadIsolation() throws InterruptedException {
        int threadCount = 5;
        CountDownLatch latch = new CountDownLatch(threadCount);
        List<String> results = new ArrayList<>();
        AtomicReference<Exception> exceptionRef = new AtomicReference<>();
        
        // 为每个任务设置不同的租户ID
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            final String expectedTenantId = "tenant-" + threadId;
            
            // 设置当前线程的租户ID
            TenantContextHolder.setTenantId(expectedTenantId);
            
            try {
                executor.execute(() -> {
                    try {
                        // 验证子线程中获取的租户ID
                        String actualTenantId = TenantContextHolder.getCurrentTenantId();
                        log.info("线程 {} 中的租户ID: {}", threadId, actualTenantId);
                        
                        synchronized (results) {
                            results.add(actualTenantId);
                        }
                        
                        // 验证租户ID正确
                        assertEquals(expectedTenantId, actualTenantId, 
                                "线程 " + threadId + " 应该获取到正确的租户ID");
                        
                        // 模拟业务处理
                        Thread.sleep(100);
                        
                        // 再次验证租户ID没有被其他线程修改
                        assertEquals(expectedTenantId, TenantContextHolder.getCurrentTenantId(),
                                "线程 " + threadId + " 的租户ID不应该被其他线程修改");
                        
                    } catch (Exception e) {
                        log.error("线程 {} 执行异常: {}", threadId, e.getMessage(), e);
                        exceptionRef.set(e);
                    } finally {
                        latch.countDown();
                    }
                });
            } finally {
                // 清理主线程上下文
                TenantContextHolder.clear();
            }
        }
        
        // 等待所有线程完成
        latch.await();
        
        // 检查是否有异常
        if (exceptionRef.get() != null) {
            fail("测试过程中发生异常: " + exceptionRef.get().getMessage(), exceptionRef.get());
        }
        
        // 验证所有租户ID都被正确传递
        assertEquals(threadCount, results.size(), "所有任务都应该执行完成");
        for (int i = 0; i < threadCount; i++) {
            assertTrue(results.contains("tenant-" + i), "租户ID tenant-" + i + " 应该在结果列表中");
        }
    }
    
    /**
     * 测试无租户上下文时的行为
     */
    @Test
    public void testNoTenantContext() throws InterruptedException, ExecutionException {
        // 确保没有设置租户ID
        TenantContextHolder.clear();
        assertNull(TenantContextHolder.getCurrentTenantId(), "初始状态下租户ID应为null");
        
        // 提交任务
        Future<String> future = executor.submit(() -> {
            return TenantContextHolder.getCurrentTenantId();
        });
        
        // 获取结果
        String tenantId = future.get();
        
        // 验证结果
        assertNull(tenantId, "当主线程没有设置租户ID时，子线程也应该返回null");
    }
    
    /**
     * 测试任务执行后上下文清理
     */
    @Test
    public void testContextCleanupAfterTask() throws InterruptedException {
        // 创建一个可以在任务完成后检查线程状态的任务
        CountDownLatch taskDoneLatch = new CountDownLatch(1);
        String testTenantId = "cleanup-test-tenant";
        
        TenantContextHolder.setTenantId(testTenantId);
        
        try {
            executor.execute(() -> {
                try {
                    // 验证租户ID被正确设置
                    assertEquals(testTenantId, TenantContextHolder.getCurrentTenantId());
                } finally {
                    taskDoneLatch.countDown();
                    // 任务完成后，上下文应该被清理
                }
            });
            
            // 等待任务完成
            taskDoneLatch.await();
            
            // 给线程池一些时间来清理
            Thread.sleep(100);
            
            // 提交一个新任务，验证之前的上下文没有影响
            CountDownLatch verifyLatch = new CountDownLatch(1);
            AtomicReference<String> newTaskTenantId = new AtomicReference<>();
            
            executor.execute(() -> {
                try {
                    newTaskTenantId.set(TenantContextHolder.getCurrentTenantId());
                } finally {
                    verifyLatch.countDown();
                }
            });
            
            verifyLatch.await();
            
            // 新任务应该没有租户上下文
            assertNull(newTaskTenantId.get(), "新任务不应该继承之前任务的租户上下文");
            
        } finally {
            TenantContextHolder.clear();
        }
    }
    
    /**
     * 测试异常情况下的上下文清理
     */
    @Test
    public void testContextCleanupOnException() throws InterruptedException {
        CountDownLatch exceptionLatch = new CountDownLatch(1);
        CountDownLatch verifyLatch = new CountDownLatch(1);
        AtomicReference<String> newTaskTenantId = new AtomicReference<>();
        
        String testTenantId = "exception-test-tenant";
        TenantContextHolder.setTenantId(testTenantId);
        
        try {
            // 提交一个会抛出异常的任务
            executor.execute(() -> {
                try {
                    // 验证租户ID设置
                    assertEquals(testTenantId, TenantContextHolder.getCurrentTenantId());
                    // 抛出异常
                    throw new RuntimeException("测试异常清理");
                } finally {
                    exceptionLatch.countDown();
                    // 即使发生异常，finally块也应该执行清理
                }
            });
            
            // 等待异常任务完成
            exceptionLatch.await();
            
            // 给线程池时间处理异常和清理
            Thread.sleep(100);
            
            // 提交新任务验证上下文清理
            executor.execute(() -> {
                try {
                    newTaskTenantId.set(TenantContextHolder.getCurrentTenantId());
                } finally {
                    verifyLatch.countDown();
                }
            });
            
            verifyLatch.await();
            
            // 新任务应该没有租户上下文
            assertNull(newTaskTenantId.get(), "即使前一个任务抛出异常，上下文也应该被清理");
            
        } finally {
            TenantContextHolder.clear();
        }
    }
}
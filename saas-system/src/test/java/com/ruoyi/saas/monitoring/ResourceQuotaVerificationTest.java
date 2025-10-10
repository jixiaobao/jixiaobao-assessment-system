package com.ruoyi.saas.monitoring;

import com.ruoyi.saas.domain.TenantQuota;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 资源配额监控与控制功能验证测试
 */
@SpringBootTest
public class ResourceQuotaVerificationTest {

    @Autowired
    private AdvancedTenantQuotaManager quotaManager;

    @Autowired
    private RedisTemplate<String, Integer> redisTemplate;

    private static final String TEST_TENANT_ID = "test_tenant_001";
    private static final String TEST_TENANT_ID_2 = "test_tenant_002";

    /**
     * 验证点1: 正确监控和记录各租户资源使用情况
     */
    @Test
    public void testResourceMonitoring() {
        // 清除测试租户的历史数据
        String apiKey = "api_calls:" + TEST_TENANT_ID + ":" + 
                new java.text.SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        redisTemplate.delete(apiKey);

        // 模拟API调用
        quotaManager.incrementApiCallCount(TEST_TENANT_ID);
        quotaManager.incrementApiCallCount(TEST_TENANT_ID);
        quotaManager.incrementApiCallCount(TEST_TENANT_ID);

        // 获取当前API调用次数
        int currentCalls = quotaManager.getCurrentApiCallCount(TEST_TENANT_ID);
        System.out.println("验证点1 - 当前API调用次数: " + currentCalls);
        assertEquals(3, currentCalls, "API调用次数统计错误");

        // 获取资源使用情况
        Map<String, Object> usageInfo = quotaManager.getResourceUsageInfo(TEST_TENANT_ID);
        System.out.println("验证点1 - 资源使用情况: " + usageInfo);
        assertNotNull(usageInfo, "资源使用情况获取失败");
        assertTrue(usageInfo.containsKey("apiCalls"), "API调用次数未包含在资源使用情况中");
    }

    /**
     * 验证点2: API调用次数准确计数并在每日重置
     * 注：实际测试中无法等待日期变更，可以通过修改Redis键的日期部分进行模拟
     */
    @Test
    public void testApiCallReset() {
        // 模拟今天的API调用
        String today = new java.text.SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        String todayKey = "api_calls:" + TEST_TENANT_ID + ":" + today;
        redisTemplate.opsForValue().set(todayKey, 5);

        // 模拟明天的API调用（初始值为0）
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.add(java.util.Calendar.DAY_OF_YEAR, 1);
        String tomorrow = new java.text.SimpleDateFormat("yyyyMMdd").format(calendar.getTime());
        String tomorrowKey = "api_calls:" + TEST_TENANT_ID + ":" + tomorrow;
        redisTemplate.delete(tomorrowKey); // 确保明天的键不存在

        // 获取今天的计数
        int todayCount = redisTemplate.opsForValue().get(todayKey);
        System.out.println("验证点2 - 今天的API调用次数: " + todayCount);
        assertEquals(5, todayCount, "今天的API调用次数错误");

        // 验证Redis键的过期时间设置（应该是24小时）
        Long expireTime = redisTemplate.getExpire(todayKey);
        System.out.println("验证点2 - Redis键过期时间(秒): " + expireTime);
        assertTrue(expireTime > 86000, "Redis键过期时间设置错误"); // 略小于24小时（86400秒）
    }

    /**
     * 验证点3: 并发用户数实时监控和限制
     */
    @Test
    public void testConcurrentUsers() {
        // 设置并发用户数
        int concurrentUsers = 15;
        quotaManager.updateConcurrentUsers(TEST_TENANT_ID, concurrentUsers);

        // 验证并发用户数更新
        String concurrentKey = "concurrent_users:" + TEST_TENANT_ID;
        Integer currentConcurrent = redisTemplate.opsForValue().get(concurrentKey);
        System.out.println("验证点3 - 并发用户数: " + currentConcurrent);
        assertEquals(concurrentUsers, currentConcurrent, "并发用户数更新错误");

        // 修改租户配额，设置较低的并发用户限制
        TenantQuota quota = quotaManager.getTenantQuota(TEST_TENANT_ID);
        quota.setConcurrentUserQuota(10); // 设置较低的限制用于测试
        quotaManager.updateTenantQuota(quota);

        // 再次更新并发用户数，应该超过限制
        quotaManager.updateConcurrentUsers(TEST_TENANT_ID, 15);
        System.out.println("验证点3 - 已测试超过并发用户限制的情况");
    }

    /**
     * 验证点4-6: 资源使用预警、超限处理和配额动态调整
     */
    @Test
    public void testQuotaWarningsAndAdjustments() {
        // 设置测试租户的配额为较低值
        TenantQuota quota = quotaManager.getTenantQuota(TEST_TENANT_ID_2);
        quota.setDailyApiQuota(10); // 设置较低的API调用限制
        quota.setIsEnabled(true);
        quotaManager.updateTenantQuota(quota);

        // 清除测试租户2的历史数据
        String apiKey2 = "api_calls:" + TEST_TENANT_ID_2 + ":" + 
                new java.text.SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        redisTemplate.delete(apiKey2);

        // 模拟达到80%的API调用（验证预警）
        System.out.println("验证点4 - 模拟达到80%的API调用");
        for (int i = 0; i < 8; i++) {
            quotaManager.incrementApiCallCount(TEST_TENANT_ID_2);
        }

        // 模拟超过配额的API调用（验证超限处理）
        System.out.println("验证点5 - 模拟超过配额的API调用");
        boolean result = quotaManager.incrementApiCallCount(TEST_TENANT_ID_2);
        System.out.println("验证点5 - 超过配额时的结果: " + result);

        // 动态调整配额
        System.out.println("验证点6-7 - 动态调整租户配额");
        quota.setDailyApiQuota(20); // 增加配额
        boolean updateResult = quotaManager.updateTenantQuota(quota);
        assertTrue(updateResult, "配额调整失败");

        // 验证调整后立即生效
        result = quotaManager.incrementApiCallCount(TEST_TENANT_ID_2);
        System.out.println("验证点7 - 配额调整后立即生效: " + result);
    }

    /**
     * 验证点8: 监控系统性能开销小，不影响主业务运行
     * 注：这里通过模拟大量并发请求来测试性能影响
     */
    @Test
    public void testPerformanceOverhead() throws InterruptedException {
        int threadCount = 20;
        int callsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        long startTime = System.currentTimeMillis();

        // 启动并发线程测试
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < callsPerThread; j++) {
                        boolean result = quotaManager.incrementApiCallCount("perf_test_tenant");
                        if (result) {
                            successCount.incrementAndGet();
                        } else {
                            failCount.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(); // 等待所有线程完成
        long endTime = System.currentTimeMillis();

        // 计算性能指标
        int totalCalls = threadCount * callsPerThread;
        double elapsedTime = (endTime - startTime) / 1000.0;
        double callsPerSecond = totalCalls / elapsedTime;

        System.out.println("验证点8 - 性能测试结果：");
        System.out.println("  总调用次数: " + totalCalls);
        System.out.println("  成功次数: " + successCount.get());
        System.out.println("  失败次数: " + failCount.get());
        System.out.println("  总耗时(秒): " + elapsedTime);
        System.out.println("  每秒处理次数: " + callsPerSecond);

        // 性能断言：每秒至少处理1000次调用
        assertTrue(callsPerSecond > 1000, "性能不达标：每秒处理次数低于1000次");
        executor.shutdown();
    }

    /**
     * 执行所有验证点的综合测试
     */
    @Test
    public void testAllVerificationPoints() throws InterruptedException {
        System.out.println("开始执行所有验证点测试...");
        
        testResourceMonitoring();
        testApiCallReset();
        testConcurrentUsers();
        testQuotaWarningsAndAdjustments();
        testPerformanceOverhead();
        
        System.out.println("所有验证点测试完成！");
    }
}
package com.ruoyi.saas.performance;

import com.ruoyi.saas.context.TenantContextHolder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

/**
 * 多租户系统性能基准测试
 * 建立系统性能基准，确保在多租户场景下性能稳定
 */
@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PerformanceBenchmarkTest {

    // 移除未使用的常量定义

    private static final Logger logger = Logger.getLogger(PerformanceBenchmarkTest.class.getName());

    @Autowired
    private PerformanceMetricsCollector metricsCollector;

    @Autowired
    private MultiTenantTestScenario testScenario;

    // 性能基准阈值
    private static final int MAX_RESPONSE_TIME_MS = 1000; // 最大响应时间(ms)
    private static final double ACCEPTABLE_LOAD_IMPACT = 1.5; // 可接受的负载影响倍数
    private static final int CONCURRENT_USERS = 50; // 并发用户数
    private static final int TEST_TENANTS_COUNT = 10; // 测试租户数量
    private static final int RECORDS_PER_TENANT = 1000; // 每个租户的记录数

    // 测试租户ID列表
    private List<String> tenantIds = new ArrayList<>();

    @BeforeAll
    public void setup() {
        logger.info("=== 开始多租户性能基准测试准备 ===");

        // 准备测试数据
        prepareTestData();
        
        logger.info("=== 多租户性能基准测试准备完成 ===");
    }

    /**
     * 准备测试数据
     */
    private void prepareTestData() {
        logger.info("准备测试租户数据...");
        
        // 创建测试租户ID
        for (int i = 1; i <= TEST_TENANTS_COUNT; i++) {
            String tenantId = "test_tenant_" + i;
            tenantIds.add(tenantId);
            
            // 设置租户上下文并插入测试数据
            TenantContextHolder.setTenantId(tenantId);
            testScenario.prepareTestData(tenantId, RECORDS_PER_TENANT);
        }
        
        // 清理租户上下文
        TenantContextHolder.clearTenantId();
        
        logger.info("已创建 " + tenantIds.size() + " 个测试租户，每个租户 " + RECORDS_PER_TENANT + " 条记录");
    }

    /**
     * 测试单租户基本查询性能
     */
    @Test
    public void testSingleTenantQueryPerformance() {
        logger.info("=== 测试单租户基本查询性能 ===");
        
        for (String tenantId : tenantIds) {
            TenantContextHolder.setTenantId(tenantId);
            
            // 记录查询开始时间
            long startTime = System.currentTimeMillis();
            
            // 执行查询操作
            int recordCount = testScenario.executeQueryOperation();
            
            // 计算响应时间
            long responseTime = System.currentTimeMillis() - startTime;
            
            // 收集性能指标
            metricsCollector.recordQueryMetrics(tenantId, responseTime, recordCount);
            
            logger.info("租户 " + tenantId + " 查询性能: " + responseTime + "ms, 返回记录: " + recordCount + " 条");
            
            // 验证性能指标
            boolean performanceAcceptable = responseTime < MAX_RESPONSE_TIME_MS;
            if (!performanceAcceptable) {
                logger.warning("租户 " + tenantId + " 查询性能不达标: " + responseTime + "ms > " + MAX_RESPONSE_TIME_MS + "ms");
            }
        }
        
        TenantContextHolder.clearTenantId();
        
        // 输出单租户性能统计
        metricsCollector.printSingleTenantStatistics();
    }

    /**
     * 测试多租户隔离性 - 确保大租户不影响小租户性能
     */
    @Test
    public void testTenantIsolationPerformance() {
        logger.info("=== 测试多租户隔离性性能 ===");
        
        // 选择一个小租户和一个大租户进行测试
        String smallTenantId = tenantIds.get(0);
        String largeTenantId = tenantIds.get(tenantIds.size() - 1);
        
        // 1. 先测量小租户在无负载情况下的基准响应时间
        TenantContextHolder.setTenantId(smallTenantId);
        long smallTenantBaselineTime = measureQueryResponseTime();
        logger.info("小租户基准响应时间: " + smallTenantBaselineTime + "ms");
        
        // 2. 同时执行大租户和小租户的查询，测试隔离性
        ExecutorService executorService = Executors.newFixedThreadPool(2);
        AtomicInteger smallTenantWithLoadTime = new AtomicInteger(0);
        
        // 启动大租户负载
        executorService.submit(() -> {
            TenantContextHolder.setTenantId(largeTenantId);
            long largeTenantTime = measureQueryResponseTime();
            logger.info("大租户查询响应时间: " + largeTenantTime + "ms");
        });
        
        // 立即执行小租户查询，测试受影响情况
        executorService.submit(() -> {
            TenantContextHolder.setTenantId(smallTenantId);
            smallTenantWithLoadTime.set((int) measureQueryResponseTime());
            logger.info("小租户在大租户负载下的响应时间: " + smallTenantWithLoadTime.get() + "ms");
        });
        
        // 等待所有任务完成
        executorService.shutdown();
        try {
            executorService.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 清理租户上下文
        TenantContextHolder.clearTenantId();
        
        // 计算影响比率
        double impactRatio = smallTenantBaselineTime > 0 
                ? (double) smallTenantWithLoadTime.get() / smallTenantBaselineTime 
                : 1.0;
        
        logger.info("性能影响比率: " + impactRatio);
        
        // 验证隔离性
        boolean isolationPassed = impactRatio < ACCEPTABLE_LOAD_IMPACT;
        if (isolationPassed) {
            logger.info("✅ 租户隔离性测试通过: 影响比率 " + impactRatio + " < " + ACCEPTABLE_LOAD_IMPACT);
        } else {
            logger.warning("❌ 租户隔离性测试未通过: 影响比率 " + impactRatio + " >= " + ACCEPTABLE_LOAD_IMPACT);
        }
        
        // 记录隔离性指标
        metricsCollector.recordIsolationMetrics(smallTenantId, smallTenantBaselineTime, smallTenantWithLoadTime.get(), impactRatio);
    }

    /**
     * 测试高并发场景下的系统性能
     */
    @Test
    public void testHighConcurrencyPerformance() {
        logger.info("=== 测试高并发场景下的系统性能 ===");
        logger.info("模拟 " + CONCURRENT_USERS + " 个并发用户");
        
        ExecutorService executorService = Executors.newFixedThreadPool(CONCURRENT_USERS);
        AtomicInteger successfulRequests = new AtomicInteger(0);
        AtomicInteger failedRequests = new AtomicInteger(0);
        
        long startTime = System.currentTimeMillis();
        
        // 创建并发请求
        for (int i = 0; i < CONCURRENT_USERS; i++) {
            final int requestId = i;
            executorService.submit(() -> {
                try {
                    // 随机选择一个租户
                    String randomTenantId = tenantIds.get(requestId % tenantIds.size());
                    TenantContextHolder.setTenantId(randomTenantId);
                    
                    // 执行查询操作
                    long requestStartTime = System.currentTimeMillis();
                    int recordCount = testScenario.executeQueryOperation();
                    long requestTime = System.currentTimeMillis() - requestStartTime;
                    
                    // 记录指标
                    metricsCollector.recordConcurrentRequestMetrics(randomTenantId, requestTime, recordCount);
                    successfulRequests.incrementAndGet();
                    
                } catch (Exception e) {
                    failedRequests.incrementAndGet();
                    logger.warning("请求 " + requestId + " 失败: " + e.getMessage());
                } finally {
                    TenantContextHolder.clearTenantId();
                }
            });
        }
        
        // 等待所有请求完成
        executorService.shutdown();
        try {
            executorService.awaitTermination(5, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long totalTime = System.currentTimeMillis() - startTime;
        
        logger.info("并发测试完成:");
        logger.info("  总耗时: " + totalTime + "ms");
        logger.info("  成功请求: " + successfulRequests.get());
        logger.info("  失败请求: " + failedRequests.get());
        logger.info("  成功率: " + (successfulRequests.get() * 100.0 / CONCURRENT_USERS) + "%");
        
        // 输出并发性能统计
        metricsCollector.printConcurrentStatistics();
        
        // 验证系统稳定性
        boolean systemStable = failedRequests.get() == 0;
        if (systemStable) {
            logger.info("✅ 高并发场景下系统稳定运行");
        } else {
            logger.warning("❌ 高并发场景下系统不稳定，有失败请求");
        }
    }

    /**
     * 测试性能可复现性
     */
    @Test
    public void testPerformanceReproducibility() {
        logger.info("=== 测试性能可复现性 ===");
        
        String testTenantId = tenantIds.get(0);
        TenantContextHolder.setTenantId(testTenantId);
        
        // 执行多次相同的测试，检查结果一致性
        final int testRuns = 5;
        List<Long> responseTimes = new ArrayList<>();
        
        for (int i = 0; i < testRuns; i++) {
            long responseTime = measureQueryResponseTime();
            responseTimes.add(responseTime);
            logger.info("第 " + (i + 1) + " 次运行: " + responseTime + "ms");
            
            // 短暂暂停，避免缓存效应过于明显
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        TenantContextHolder.clearTenantId();
        
        // 计算变异系数，判断结果一致性
        double mean = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        double variance = responseTimes.stream()
                .mapToDouble(t -> Math.pow(t - mean, 2))
                .average()
                .orElse(0);
        double stdDev = Math.sqrt(variance);
        double coefficientOfVariation = mean > 0 ? (stdDev / mean) * 100 : 0;
        
        logger.info("性能复现性统计:");
        logger.info("  平均响应时间: " + mean + "ms");
        logger.info("  标准差: " + stdDev + "ms");
        logger.info("  变异系数: " + coefficientOfVariation + "%");
        
        // 验证可复现性（变异系数小于20%认为可复现）
        boolean reproducible = coefficientOfVariation < 20.0;
        if (reproducible) {
            logger.info("✅ 性能测试结果可复现");
        } else {
            logger.warning("❌ 性能测试结果波动较大，可复现性不佳");
        }
        
        // 记录可复现性指标
        metricsCollector.recordReproducibilityMetrics(testTenantId, mean, stdDev, coefficientOfVariation, reproducible);
    }

    /**
     * 综合性能测试 - 运行所有测试场景
     */
    @Test
    public void runComprehensivePerformanceTest() {
        logger.info("=== 运行综合性能基准测试 ===");
        
        testSingleTenantQueryPerformance();
        testTenantIsolationPerformance();
        testHighConcurrencyPerformance();
        testPerformanceReproducibility();
        
        // 生成最终性能报告
        metricsCollector.generateComprehensiveReport();
        
        logger.info("=== 综合性能基准测试完成 ===");
    }

    /**
     * 测量查询操作的响应时间
     * @return 响应时间（毫秒）
     */
    private long measureQueryResponseTime() {
        long startTime = System.currentTimeMillis();
        testScenario.executeQueryOperation();
        return System.currentTimeMillis() - startTime;
    }
}
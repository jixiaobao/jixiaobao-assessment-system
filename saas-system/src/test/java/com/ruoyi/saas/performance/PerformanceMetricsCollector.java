package com.ruoyi.saas.performance;

// 移除不必要的Spring注解

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * 性能指标收集器
 * 负责收集、分析和报告性能测试数据
 */
// 移除@Component注解，因为这是测试类
public class PerformanceMetricsCollector {

    private static final Logger logger = Logger.getLogger(PerformanceMetricsCollector.class.getName());
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
    
    // 单租户查询性能指标
    private Map<String, List<QueryMetrics>> singleTenantMetrics = new HashMap<>();
    
    // 租户隔离性指标
    private Map<String, IsolationMetrics> tenantIsolationMetrics = new HashMap<>();
    
    // 并发请求指标
    private List<ConcurrentRequestMetrics> concurrentRequestMetrics = new ArrayList<>();
    
    // 可复现性指标
    private Map<String, ReproducibilityMetrics> reproducibilityMetrics = new HashMap<>();
    
    // 测试开始时间
    private final Date testStartTime = new Date();
    
    /**
     * 记录查询性能指标
     */
    public void recordQueryMetrics(String tenantId, long responseTime, int recordCount) {
        singleTenantMetrics.computeIfAbsent(tenantId, k -> new ArrayList<>())
                .add(new QueryMetrics(tenantId, responseTime, recordCount));
    }
    
    /**
     * 记录租户隔离性指标
     */
    public void recordIsolationMetrics(String tenantId, long baselineTime, long underLoadTime, double impactRatio) {
        tenantIsolationMetrics.put(tenantId, new IsolationMetrics(tenantId, baselineTime, underLoadTime, impactRatio));
    }
    
    /**
     * 记录并发请求指标
     */
    public void recordConcurrentRequestMetrics(String tenantId, long responseTime, int recordCount) {
        concurrentRequestMetrics.add(new ConcurrentRequestMetrics(tenantId, responseTime, recordCount));
    }
    
    /**
     * 记录可复现性指标
     */
    public void recordReproducibilityMetrics(String tenantId, double mean, double stdDev, 
                                             double coefficientOfVariation, boolean reproducible) {
        reproducibilityMetrics.put(tenantId, new ReproducibilityMetrics(tenantId, mean, stdDev, 
                coefficientOfVariation, reproducible));
    }
    
    /**
     * 输出单租户性能统计
     */
    public void printSingleTenantStatistics() {
        logger.info("\n单租户查询性能统计:");
        logger.info("----------------------------------------");
        logger.info(String.format("%-20s %-15s %-15s", "租户ID", "平均响应时间(ms)", "最大响应时间(ms)"));
        logger.info("----------------------------------------");
        
        // 计算每个租户的统计数据
        Map<String, TenantQueryStats> tenantStats = new HashMap<>();
        
        singleTenantMetrics.forEach((tenantId, metricsList) -> {
            long totalTime = metricsList.stream().mapToLong(m -> m.responseTime).sum();
            long avgTime = metricsList.size() > 0 ? totalTime / metricsList.size() : 0;
            long maxTime = metricsList.stream().mapToLong(m -> m.responseTime).max().orElse(0);
            
            tenantStats.put(tenantId, new TenantQueryStats(tenantId, avgTime, maxTime));
            
            logger.info(String.format("%-20s %-15d %-15d", tenantId, avgTime, maxTime));
        });
        
        // 计算总体统计
        long overallAvgTime = (long) singleTenantMetrics.values().stream()
                .flatMap(List::stream)
                .mapToLong(m -> m.responseTime)
                .average()
                .orElse(0);
                
        logger.info("----------------------------------------");
        logger.info(String.format("%-20s %-15d", "总体平均", overallAvgTime));
    }
    
    /**
     * 输出并发性能统计
     */
    public void printConcurrentStatistics() {
        logger.info("\n并发请求性能统计:");
        logger.info("----------------------------------------");
        
        // 计算总体并发统计
        long totalRequests = concurrentRequestMetrics.size();
        long totalResponseTime = concurrentRequestMetrics.stream()
                .mapToLong(m -> m.responseTime)
                .sum();
        long avgResponseTime = totalRequests > 0 ? totalResponseTime / totalRequests : 0;
        long maxResponseTime = concurrentRequestMetrics.stream()
                .mapToLong(m -> m.responseTime)
                .max()
                .orElse(0);
        long minResponseTime = concurrentRequestMetrics.stream()
                .mapToLong(m -> m.responseTime)
                .min()
                .orElse(0);
        
        // 计算按租户的并发统计
        Map<String, List<ConcurrentRequestMetrics>> metricsByTenant = concurrentRequestMetrics.stream()
                .collect(Collectors.groupingBy(m -> m.tenantId));
        
        logger.info(String.format("总请求数: %d", totalRequests));
        logger.info(String.format("平均响应时间: %dms", avgResponseTime));
        logger.info(String.format("最大响应时间: %dms", maxResponseTime));
        logger.info(String.format("最小响应时间: %dms", minResponseTime));
        logger.info("\n各租户并发请求统计:");
        logger.info("----------------------------------------");
        logger.info(String.format("%-20s %-15s %-15s", "租户ID", "请求数", "平均响应时间(ms)"));
        logger.info("----------------------------------------");
        
        metricsByTenant.forEach((tenantId, metrics) -> {
            long tenantTotalTime = metrics.stream().mapToLong(m -> m.responseTime).sum();
            long tenantAvgTime = metrics.size() > 0 ? tenantTotalTime / metrics.size() : 0;
            
            logger.info(String.format("%-20s %-15d %-15d", tenantId, metrics.size(), tenantAvgTime));
        });
    }
    
    /**
     * 生成综合性能报告
     */
    public void generateComprehensiveReport() {
        String timestamp = DATE_FORMAT.format(new Date());
        String reportFileName = "performance_benchmark_report_" + timestamp + ".log";
        
        try (FileWriter writer = new FileWriter(reportFileName)) {
            writer.write("==========================\n");
            writer.write("多租户系统性能基准测试综合报告\n");
            writer.write("==========================\n\n");
            
            writer.write("测试信息:\n");
            writer.write("测试开始时间: " + DATE_FORMAT.format(testStartTime) + "\n");
            writer.write("测试结束时间: " + DATE_FORMAT.format(new Date()) + "\n\n");
            
            // 1. 单租户性能报告
            writer.write("1. 单租户查询性能:\n");
            writer.write("----------------------------------------\n");
            writer.write(String.format("%-20s %-15s %-15s\n", "租户ID", "平均响应时间(ms)", "最大响应时间(ms)"));
            writer.write("----------------------------------------\n");
            
            singleTenantMetrics.forEach((tenantId, metricsList) -> {
                long totalTime = metricsList.stream().mapToLong(m -> m.responseTime).sum();
                long avgTime = metricsList.size() > 0 ? totalTime / metricsList.size() : 0;
                long maxTime = metricsList.stream().mapToLong(m -> m.responseTime).max().orElse(0);
                
                try {
                    writer.write(String.format("%-20s %-15d %-15d\n", tenantId, avgTime, maxTime));
                } catch (IOException e) {
                    logger.warning("写入性能报告时出错: " + e.getMessage());
                }
            });
            
            // 2. 租户隔离性报告
            writer.write("\n2. 租户隔离性性能:\n");
            writer.write("----------------------------------------\n");
            writer.write(String.format("%-20s %-15s %-15s %-15s %-10s\n", 
                    "租户ID", "基准时间(ms)", "负载时间(ms)", "影响比率", "通过状态"));
            writer.write("----------------------------------------\n");
            
            tenantIsolationMetrics.forEach((tenantId, metrics) -> {
                String passed = metrics.impactRatio < 1.5 ? "通过" : "未通过";
                try {
                    writer.write(String.format("%-20s %-15d %-15d %-15.2f %-10s\n", 
                            tenantId, metrics.baselineTime, metrics.underLoadTime, metrics.impactRatio, passed));
                } catch (IOException e) {
                    logger.warning("写入性能报告时出错: " + e.getMessage());
                }
            });
            
            // 3. 并发性能报告
            writer.write("\n3. 并发性能:\n");
            writer.write("----------------------------------------\n");
            
            long totalRequests = concurrentRequestMetrics.size();
            long totalResponseTime = concurrentRequestMetrics.stream()
                    .mapToLong(m -> m.responseTime)
                    .sum();
            long avgResponseTime = totalRequests > 0 ? totalResponseTime / totalRequests : 0;
            long maxResponseTime = concurrentRequestMetrics.stream()
                    .mapToLong(m -> m.responseTime)
                    .max()
                    .orElse(0);
            
            writer.write(String.format("总请求数: %d\n", totalRequests));
            writer.write(String.format("平均响应时间: %dms\n", avgResponseTime));
            writer.write(String.format("最大响应时间: %dms\n", maxResponseTime));
            
            // 4. 可复现性报告
            writer.write("\n4. 性能可复现性:\n");
            writer.write("----------------------------------------\n");
            writer.write(String.format("%-20s %-15s %-15s %-15s %-10s\n", 
                    "租户ID", "平均时间(ms)", "标准差(ms)", "变异系数(%)", "可复现"));
            writer.write("----------------------------------------\n");
            
            reproducibilityMetrics.forEach((tenantId, metrics) -> {
                String reproducible = metrics.reproducible ? "是" : "否";
                try {
                    writer.write(String.format("%-20s %-15.2f %-15.2f %-15.2f %-10s\n", 
                            tenantId, metrics.mean, metrics.stdDev, metrics.coefficientOfVariation, reproducible));
                } catch (IOException e) {
                    logger.warning("写入性能报告时出错: " + e.getMessage());
                }
            });
            
            // 5. 总结评估
            writer.write("\n5. 性能评估总结:\n");
            writer.write("----------------------------------------\n");
            
            // 评估单租户性能
            boolean singleTenantPassed = singleTenantMetrics.values().stream()
                    .flatMap(List::stream)
                    .allMatch(m -> m.responseTime < 1000);
            
            // 评估隔离性
            boolean isolationPassed = tenantIsolationMetrics.values().stream()
                    .allMatch(m -> m.impactRatio < 1.5);
            
            // 评估并发性能
            boolean concurrencyPassed = !concurrentRequestMetrics.isEmpty() && 
                    avgResponseTime < 1500; // 并发平均响应时间阈值
            
            // 评估可复现性
            boolean reproducibilityPassed = reproducibilityMetrics.values().stream()
                    .allMatch(m -> m.reproducible);
            
            // 总体评估
            boolean overallPassed = singleTenantPassed && isolationPassed && 
                                   concurrencyPassed && reproducibilityPassed;
            
            writer.write("单租户基本性能: " + (singleTenantPassed ? "✅ 通过" : "❌ 未通过") + "\n");
            writer.write("租户隔离性: " + (isolationPassed ? "✅ 通过" : "❌ 未通过") + "\n");
            writer.write("并发性能: " + (concurrencyPassed ? "✅ 通过" : "❌ 未通过") + "\n");
            writer.write("性能可复现性: " + (reproducibilityPassed ? "✅ 通过" : "❌ 未通过") + "\n");
            writer.write("\n总体评估: " + (overallPassed ? "✅ 全部测试通过" : "❌ 部分测试未通过") + "\n");
            
            logger.info("性能基准测试报告已保存到: " + reportFileName);
            
        } catch (IOException e) {
            logger.warning("生成性能报告时出错: " + e.getMessage());
        }
    }
    
    // 内部数据类
    private static class QueryMetrics {
        // 仅保留使用的字段
        long responseTime;
        
        QueryMetrics(String tenantId, long responseTime, int recordCount) {
            this.responseTime = responseTime;
        }
    }
    
    private static class IsolationMetrics {
        // 仅保留使用的字段
        long baselineTime;
        long underLoadTime;
        double impactRatio;
        
        IsolationMetrics(String tenantId, long baselineTime, long underLoadTime, double impactRatio) {
            this.baselineTime = baselineTime;
            this.underLoadTime = underLoadTime;
            this.impactRatio = impactRatio;
        }
    }
    
    private static class ConcurrentRequestMetrics {
        String tenantId;
        long responseTime;
        
        ConcurrentRequestMetrics(String tenantId, long responseTime, int recordCount) {
            this.tenantId = tenantId;
            this.responseTime = responseTime;
        }
    }
    
    private static class ReproducibilityMetrics {
        double mean;
        double stdDev;
        double coefficientOfVariation;
        boolean reproducible;
        
        ReproducibilityMetrics(String tenantId, double mean, double stdDev, 
                              double coefficientOfVariation, boolean reproducible) {
            this.mean = mean;
            this.stdDev = stdDev;
            this.coefficientOfVariation = coefficientOfVariation;
            this.reproducible = reproducible;
        }
    }
    
    private static class TenantQueryStats {
        // 简化TenantQueryStats类，移除未使用的字段
        // 保留构造函数以确保调用点不会出错
        TenantQueryStats(String tenantId, long avgResponseTime, long maxResponseTime) {
            // 构造函数保持原样但不存储字段值
        }
    }
}
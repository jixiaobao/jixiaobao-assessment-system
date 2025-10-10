package com.ruoyi.saas.batch.impl;

import com.ruoyi.saas.batch.TenantBatchOptimizer;
import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.monitoring.TenantMonitoringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 默认租户批量操作优化器实现
 * 实现多租户场景下的批量操作优化策略
 * 
 * @author ruoyi
 */
@Component
public class DefaultTenantBatchOptimizer implements TenantBatchOptimizer {

    private static final Logger logger = LoggerFactory.getLogger(DefaultTenantBatchOptimizer.class);
    
    @Autowired
    private ThreadPoolTaskExecutor batchTenantTaskExecutor;
    
    @Autowired
    private TenantMonitoringService tenantMonitoringService;
    
    @Autowired
    private SaasProperties saasProperties;
    
    private SaasProperties.Performance performanceProperties;
    
    // 租户并发操作计数器
    private final AtomicInteger globalConcurrentOperations = new AtomicInteger(0);
    
    @Override
    public void setPerformanceProperties(SaasProperties.Performance performanceProperties) {
        this.performanceProperties = performanceProperties;
    }
    
    @Override
    public <T> List<BatchResult<T>> optimizeBatchOperation(String tenantId, List<T> dataList, BatchOperation<T> operation) {
        if (dataList == null || dataList.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 确保性能属性已初始化
        if (performanceProperties == null && saasProperties != null) {
            this.performanceProperties = saasProperties.getPerformance();
        }
        
        // 检查操作限制
        if (isOperationExceedLimit(tenantId, dataList.size())) {
            logger.warn("租户[{}]的批量操作超出限制: {}", tenantId, dataList.size());
            throw new RuntimeException("批量操作数量超出系统限制");
        }
        
        // 增加全局并发操作计数
        globalConcurrentOperations.incrementAndGet();
        
        long startTime = System.currentTimeMillis();
        
        // 根据性能配置决定是否分批处理
        int batchSize = getOptimalBatchSize(tenantId, dataList.size());
        
        List<List<T>> batches = splitIntoBatches(dataList, batchSize);
        List<BatchResult<T>> results = new ArrayList<>(dataList.size());
        
        // 记录批量操作开始
        tenantMonitoringService.recordMetric(tenantId, "batch_operation_start", dataList.size());
        
        try {
            // 执行批量操作
            for (List<T> batch : batches) {
                // 注意：这里不再在executeBatch中增加并发计数，避免重复计数
                executeBatchInternal(tenantId, batch, operation, results);
            }
            
            return results;
        } finally {
            // 减少全局并发操作计数
            globalConcurrentOperations.decrementAndGet();
            
            // 记录批量操作结束和执行时间
            long executionTime = System.currentTimeMillis() - startTime;
            tenantMonitoringService.recordMetric(tenantId, "batch_operation_end", executionTime);
            
            // 记录慢批量操作
            if (executionTime > performanceProperties.getQueryTimeout()) {
                tenantMonitoringService.recordSlowSql(tenantId, "批量操作", executionTime);
            }
        }
    }
    
    @Override
    public <T> CompletableFuture<List<BatchResult<T>>> executeBatchAsync(String tenantId, List<T> dataList, BatchOperation<T> operation) {
        if (dataList == null || dataList.isEmpty()) {
            return CompletableFuture.completedFuture(new ArrayList<>());
        }
        
        // 检查操作限制
        if (isOperationExceedLimit(tenantId, dataList.size())) {
            logger.warn("租户[{}]的异步批量操作超出限制: {}", tenantId, dataList.size());
            CompletableFuture<List<BatchResult<T>>> future = new CompletableFuture<>();
            future.completeExceptionally(new RuntimeException("批量操作数量超出系统限制"));
            return future;
        }
        
        // 使用批处理线程池执行异步任务
        return CompletableFuture.supplyAsync(() -> {
            try {
                // 设置租户上下文
                TenantContextHolder.setTenantId(tenantId);
                return optimizeBatchOperation(tenantId, dataList, operation);
            } finally {
                // 清理租户上下文
                TenantContextHolder.clear();
            }
        }, batchTenantTaskExecutor);
    }
    
    @Override
    public boolean isOperationExceedLimit(String tenantId, int operationSize) {
        if (performanceProperties == null) {
            return false;
        }
        
        // 检查单个批量操作大小限制
        int maxBatchSize = performanceProperties.getBatchOperationSize();
        if (operationSize > maxBatchSize) {
            return true;
        }
        
        // 检查全局并发操作限制
        int currentConcurrent = globalConcurrentOperations.get();
        int maxConcurrent = performanceProperties.getMaxConcurrentBatchOperations();
        return currentConcurrent >= maxConcurrent;
    }
    
    /**
     * 获取最佳批处理大小
     */
    private int getOptimalBatchSize(String tenantId, int totalSize) {
        if (performanceProperties == null) {
            return 100;
        }
        
        int baseBatchSize = performanceProperties.getBatchOperationSize();
        
        // 根据数据量动态调整批处理大小
        if (totalSize > baseBatchSize * 10) {
            return baseBatchSize * 2; // 大数据量时适当增大批次
        } else if (totalSize < baseBatchSize / 10) {
            return Math.max(10, baseBatchSize / 2); // 小数据量时减小批次
        }
        
        return baseBatchSize;
    }
    
    /**
     * 将数据分割成多个批次
     */
    private <T> List<List<T>> splitIntoBatches(List<T> dataList, int batchSize) {
        int size = dataList.size();
        int numBatches = (int) Math.ceil((double) size / batchSize);
        
        return IntStream.range(0, numBatches)
            .mapToObj(i -> {
                int fromIndex = i * batchSize;
                int toIndex = Math.min(fromIndex + batchSize, size);
                return dataList.subList(fromIndex, toIndex);
            })
            .collect(Collectors.toList());
    }
    
    /**
     * 执行单个批次的操作（内部方法，不处理并发计数）
     */
    private <T> void executeBatchInternal(String tenantId, List<T> batch, BatchOperation<T> operation, List<BatchResult<T>> results) {
        try {
            // 执行批处理
            for (T data : batch) {
                long itemStartTime = System.currentTimeMillis();
                boolean success = false;
                String errorMessage = null;
                
                try {
                    success = operation.execute(data);
                } catch (Exception e) {
                    logger.error("租户[{}]批量操作项执行失败", tenantId, e);
                    errorMessage = e.getMessage();
                }
                
                long executionTime = System.currentTimeMillis() - itemStartTime;
                results.add(new BatchResult<>(data, success, errorMessage, executionTime));
            }
        } catch (Exception e) {
            logger.error("租户[{}]批量操作批次执行失败", tenantId, e);
            // 继续抛出异常，由调用方处理
            throw e;
        }
    }
}
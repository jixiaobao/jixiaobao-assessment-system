package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.batch.TenantBatchOptimizer;
import com.ruoyi.saas.batch.TenantBatchOptimizer.BatchResult;
import com.ruoyi.saas.batch.TenantBatchOptimizer.BatchOperation;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.service.TenantBatchOperationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 租户批量操作服务实现
 * 提供批量操作示例和通用批量处理功能
 * 
 * @author ruoyi
 */
@Service
public class TenantBatchOperationServiceImpl implements TenantBatchOperationService {

    private static final Logger logger = LoggerFactory.getLogger(TenantBatchOperationServiceImpl.class);
    
    @Autowired
    private TenantBatchOptimizer tenantBatchOptimizer;
    
    /**
     * 执行批量数据更新操作
     * 
     * @param <T> 数据类型
     * @param dataList 待更新数据列表
     * @param updateOperation 更新操作回调
     * @return 更新结果
     */
    @Override
    public <T> TenantBatchOperationService.BatchOperationResult<T> executeBatchUpdate(List<T> dataList, BatchOperation<T> updateOperation) {
        String tenantId = TenantContextHolder.getTenantId();
        logger.info("租户[{}]开始执行批量更新操作，数据量: {}", tenantId, dataList.size());
        
        long startTime = System.currentTimeMillis();
        List<BatchResult<T>> results = tenantBatchOptimizer.optimizeBatchOperation(tenantId, dataList, updateOperation);
        long executionTime = System.currentTimeMillis() - startTime;
        
        // 统计结果
        int successCount = (int) results.stream().filter(BatchResult::isSuccess).count();
        int failCount = results.size() - successCount;
        
        logger.info("租户[{}]批量更新操作完成，总时间: {}ms, 成功: {}, 失败: {}", 
                   tenantId, executionTime, successCount, failCount);
        
        return new TenantBatchOperationService.BatchOperationResult<>(results, successCount, failCount, executionTime);
    }
    
    /**
     * 异步执行批量数据操作
     * 
     * @param <T> 数据类型
     * @param dataList 待操作数据列表
     * @param operation 操作回调
     * @return 异步操作结果
     */
    @Override
    public <T> CompletableFuture<TenantBatchOperationService.BatchOperationResult<T>> executeAsyncBatchOperation(List<T> dataList, BatchOperation<T> operation) {
        String tenantId = TenantContextHolder.getTenantId();
        logger.info("租户[{}]开始异步执行批量操作，数据量: {}", tenantId, dataList.size());
        
        long startTime = System.currentTimeMillis();
        
        return tenantBatchOptimizer.executeBatchAsync(tenantId, dataList, operation)
            .thenApply(results -> {
                long executionTime = System.currentTimeMillis() - startTime;
                int successCount = (int) results.stream().filter(BatchResult::isSuccess).count();
                int failCount = results.size() - successCount;
                
                logger.info("租户[{}]异步批量操作完成，总时间: {}ms, 成功: {}, 失败: {}", 
                           tenantId, executionTime, successCount, failCount);
                
                return new TenantBatchOperationService.BatchOperationResult<>(results, successCount, failCount, executionTime);
            });
    }
    
    /**
     * 检查批量操作是否可执行
     * 
     * @param operationSize 操作大小
     * @return 是否可执行
     */
    @Override
    public boolean checkBatchOperationPermitted(int operationSize) {
        String tenantId = TenantContextHolder.getTenantId();
        boolean permitted = !tenantBatchOptimizer.isOperationExceedLimit(tenantId, operationSize);
        
        if (!permitted) {
            logger.warn("租户[{}]批量操作超出限制: {}", tenantId, operationSize);
        }
        
        return permitted;
    }
    

}
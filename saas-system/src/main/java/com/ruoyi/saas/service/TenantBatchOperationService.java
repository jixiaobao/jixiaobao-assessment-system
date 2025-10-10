package com.ruoyi.saas.service;

import com.ruoyi.saas.batch.TenantBatchOptimizer.BatchOperation;
import com.ruoyi.saas.batch.TenantBatchOptimizer.BatchResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 租户批量操作服务接口
 * 提供批量操作相关的服务方法定义
 * 
 * @author ruoyi
 */
public interface TenantBatchOperationService {

    /**
     * 执行批量数据更新操作
     * 
     * @param <T> 数据类型
     * @param dataList 待更新数据列表
     * @param updateOperation 更新操作回调
     * @return 更新结果
     */
    <T> BatchOperationResult<T> executeBatchUpdate(List<T> dataList, BatchOperation<T> updateOperation);
    
    /**
     * 异步执行批量数据操作
     * 
     * @param <T> 数据类型
     * @param dataList 待操作数据列表
     * @param operation 操作回调
     * @return 异步操作结果
     */
    <T> CompletableFuture<BatchOperationResult<T>> executeAsyncBatchOperation(List<T> dataList, BatchOperation<T> operation);
    
    /**
     * 检查批量操作是否可执行
     * 
     * @param operationSize 操作大小
     * @return 是否可执行
     */
    boolean checkBatchOperationPermitted(int operationSize);
    
    /**
     * 批量操作结果封装
     */
    public static class BatchOperationResult<T> {
        private List<BatchResult<T>> results;
        private int successCount;
        private int failCount;
        private long totalExecutionTime;
        private List<T> failedData;
        
        public BatchOperationResult(List<BatchResult<T>> results, int successCount, int failCount, long totalExecutionTime) {
            this.results = results;
            this.successCount = successCount;
            this.failCount = failCount;
            this.totalExecutionTime = totalExecutionTime;
            
            // 收集失败的数据
            this.failedData = results.stream()
                .filter(result -> !result.isSuccess())
                .map(BatchResult::getData)
                .collect(Collectors.toList());
        }
        
        public List<BatchResult<T>> getResults() {
            return results;
        }
        
        public int getSuccessCount() {
            return successCount;
        }
        
        public int getFailCount() {
            return failCount;
        }
        
        public long getTotalExecutionTime() {
            return totalExecutionTime;
        }
        
        public List<T> getFailedData() {
            return failedData;
        }
        
        public boolean isAllSuccess() {
            return failCount == 0;
        }
    }
}
package com.ruoyi.saas.batch;

import com.ruoyi.saas.config.SaasProperties;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 租户批量操作优化器接口
 * 负责在多租户场景下优化批量操作，提高执行效率并确保资源隔离
 * 
 * @author ruoyi
 */
public interface TenantBatchOptimizer {
    
    /**
     * 优化批量操作
     * 
     * @param <T> 操作数据类型
     * @param tenantId 租户ID
     * @param dataList 待操作数据列表
     * @param operation 批量操作回调函数
     * @return 操作结果
     */
    <T> List<BatchResult<T>> optimizeBatchOperation(String tenantId, List<T> dataList, BatchOperation<T> operation);
    
    /**
     * 异步执行批量操作
     * 
     * @param <T> 操作数据类型
     * @param tenantId 租户ID
     * @param dataList 待操作数据列表
     * @param operation 批量操作回调函数
     * @return 异步操作结果
     */
    <T> CompletableFuture<List<BatchResult<T>>> executeBatchAsync(String tenantId, List<T> dataList, BatchOperation<T> operation);
    
    /**
     * 检查批量操作是否超出限制
     * 
     * @param tenantId 租户ID
     * @param operationSize 操作大小
     * @return 是否超出限制
     */
    boolean isOperationExceedLimit(String tenantId, int operationSize);
    
    /**
     * 设置性能配置
     * 
     * @param properties SaasProperties配置
     */
    void setPerformanceProperties(SaasProperties.Performance properties);
    
    /**
     * 批量操作回调接口
     */
    public interface BatchOperation<T> {
        boolean execute(T data) throws Exception;
    }
    
    /**
     * 批量操作结果
     */
    public static class BatchResult<T> {
        private T data;
        private boolean success;
        private String errorMessage;
        private long executionTime;
        
        public BatchResult(T data, boolean success, String errorMessage, long executionTime) {
            this.data = data;
            this.success = success;
            this.errorMessage = errorMessage;
            this.executionTime = executionTime;
        }
        
        public T getData() {
            return data;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public long getExecutionTime() {
            return executionTime;
        }
    }
}
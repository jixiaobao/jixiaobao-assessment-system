package com.ruoyi.saas.service;

import com.ruoyi.saas.annotation.QuotaCheck;
import org.springframework.stereotype.Service;

/**
 * 配额测试服务实现类 - 用于演示和验证@QuotaCheck注解的使用
 */
@Service
public class QuotaTestServiceImpl {
    
    /**
     * 创建资源测试方法 - 使用默认配额检查配置
     */
    @QuotaCheck(resourceType = "RESOURCE_TYPE_A")
    public String createResource(String name) {
        // 业务逻辑实现
        return "Created resource: " + name;
    }
    
    /**
     * 批量处理测试方法 - 自定义增量表达式和回滚设置
     */
    @QuotaCheck(resourceType = "RESOURCE_TYPE_B", incrementExpression = "5", rollback = true)
    public int batchProcess(int count) {
        // 批量处理逻辑
        return count * 2; // 模拟处理结果
    }
    
    /**
     * 上传大文件测试方法 - 禁用回滚
     */
    @QuotaCheck(resourceType = "STORAGE_SPACE", incrementExpression = "100", rollback = false)
    public boolean uploadLargeFile(String fileName, long size) {
        // 大文件上传逻辑
        return true; // 模拟上传成功
    }
    
    /**
     * 并发操作测试方法 - 使用默认配置
     */
    @QuotaCheck(resourceType = "CONCURRENT_OPERATIONS")
    public String concurrentOperation(String operationId) {
        // 并发操作逻辑
        return "Operation " + operationId + " processed";
    }
}
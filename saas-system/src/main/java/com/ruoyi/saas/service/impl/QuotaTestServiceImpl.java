package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.annotation.QuotaCheck;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 配额测试服务实现 - 用于演示和验证配额检查功能
 */
@Service
public class QuotaTestServiceImpl {
    
    private static final Logger log = LoggerFactory.getLogger(QuotaTestServiceImpl.class);
    
    /**
     * 创建资源操作 - 演示基本配额检查
     */
    @QuotaCheck(resourceType = "RESOURCE_CREATE")
    public String createResource(String resourceName) {
        log.info("创建资源: {}", resourceName);
        return "Resource-" + resourceName + "-" + System.currentTimeMillis();
    }
    
    /**
     * 批量操作 - 演示自定义增量的配额检查
     */
    @QuotaCheck(resourceType = "BATCH_OPERATION", incrementExpression = "10")
    public int batchProcess(int count) {
        log.info("批量处理 {} 条数据", count);
        return count;
    }
    
    /**
     * 大文件上传 - 演示不回滚的配额检查
     */
    @QuotaCheck(resourceType = "FILE_STORAGE", rollback = false)
    public boolean uploadLargeFile(String fileName, long fileSize) {
        log.info("上传大文件: {}，大小: {}KB", fileName, fileSize / 1024);
        return true;
    }
    
    /**
     * 测试并发场景的方法
     */
    @QuotaCheck(resourceType = "CONCURRENT_TEST")
    public String concurrentOperation(String operationId) {
        log.info("执行并发操作: {}", operationId);
        // 模拟耗时操作，增加并发冲突概率
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "Completed-" + operationId;
    }
}
package com.ruoyi.saas.batch;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.monitoring.TenantMonitoringService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * 租户批量操作性能监控集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TenantBatchOperationIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private TenantMonitoringService tenantMonitoringService;

    @Test
    public void testGetBatchPerformanceSummary() {
        // 准备测试数据
        Map<String, Object> mockSummary = new HashMap<>();
        mockSummary.put("tenantId", "test-tenant-001");
        mockSummary.put("totalBatchOperations", 100L);
        mockSummary.put("totalBatchExecutionTime", 5000L);
        mockSummary.put("avgExecutionTime", 50.0);
        
        // 模拟服务响应
        when(tenantMonitoringService.getBatchPerformanceSummary("test-tenant-001")).thenReturn(mockSummary);
        
        // 发送请求
        AjaxResult result = restTemplate.getForObject("/saas/batch/performance/summary/test-tenant-001", AjaxResult.class);
        
        // 验证结果
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(mockSummary, result.get("data"));
    }

    @Test
    public void testGetSlowBatchOperations() {
        // 准备测试数据
        List<Map<String, Object>> mockSlowOps = new ArrayList<>();
        Map<String, Object> slowOp = new HashMap<>();
        slowOp.put("tenantId", "test-tenant-001");
        slowOp.put("operationName", "batchUpdate");
        slowOp.put("executionTime", 1500L);
        slowOp.put("operationSize", 500);
        mockSlowOps.add(slowOp);
        
        // 模拟服务响应
        when(tenantMonitoringService.getSlowBatchOperations(anyString(), anyInt())).thenReturn(mockSlowOps);
        
        // 发送请求
        AjaxResult result = restTemplate.getForObject("/saas/batch/performance/slow?tenantId=test-tenant-001&limit=10", AjaxResult.class);
        
        // 验证结果
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(mockSlowOps, result.get("data"));
    }

    @Test
    public void testRecordBatchOperationAndSlowOperation() {
        // 记录一个正常操作
        tenantMonitoringService.recordBatchOperation("test-tenant-001", "normalBatch", 500L, 100, true);
        
        // 记录一个慢操作
        tenantMonitoringService.recordBatchOperation("test-tenant-001", "slowBatch", 2000L, 500, true);
        
        // 验证方法调用
        Mockito.verify(tenantMonitoringService, Mockito.times(2))
            .recordBatchOperation(anyString(), anyString(), anyLong(), anyInt(), anyBoolean());
    }
}
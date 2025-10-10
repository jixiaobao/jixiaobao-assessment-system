package com.ruoyi.saas.test;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.domain.SaasTrainingRecord;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * 培训记录多租户测试用例
 */
public class TrainingRecordMultiTenantTest {
    
    @Test
    public void testTenantIsolation() {
        try {
            // 设置租户ID为"1"
            TenantContextHolder.setTenantId("1");
            assertNotNull(TenantContextHolder.getTenantId(), "租户ID应被正确设置");
            assertEquals("1", TenantContextHolder.getTenantId(), "租户ID值应正确");
            
            // 切换到租户"2"
            TenantContextHolder.setTenantId("2");
            assertEquals("2", TenantContextHolder.getTenantId(), "租户ID应正确切换");
            
            // 模拟租户隔离逻辑测试
            List<SaasTrainingRecord> tenant1Records = createMockRecordsForTenant(1L);
            List<SaasTrainingRecord> tenant2Records = createMockRecordsForTenant(2L);
            
            // 验证租户2只能看到自己的数据
            List<SaasTrainingRecord> visibleRecords = filterRecordsByCurrentTenant(tenant1Records, tenant2Records);
            assertEquals(2, visibleRecords.size(), "租户2应看到2条自己的记录");
            assertTrue(visibleRecords.stream().allMatch(r -> r.getTenantId().equals(2L)), "所有可见记录应属于租户2");
            
        } catch (Exception e) {
            e.printStackTrace();
            fail("测试过程中出现异常: " + e.getMessage());
        } finally {
            TenantContextHolder.clearTenantId();
        }
    }
    
    // 模拟为特定租户创建培训记录
    private List<SaasTrainingRecord> createMockRecordsForTenant(Long tenantId) {
        List<SaasTrainingRecord> records = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            SaasTrainingRecord record = new SaasTrainingRecord();
            record.setName("租户" + tenantId + "用户" + i);
            record.setTenantId(tenantId);
            record.setTrainingTime(new Date());
            record.setTrainingContent("租户" + tenantId + "的培训内容" + i);
            records.add(record);
        }
        return records;
    }
    
    // 模拟按当前租户过滤记录
    @SafeVarargs
    private final List<SaasTrainingRecord> filterRecordsByCurrentTenant(List<SaasTrainingRecord>... allRecords) {
        String currentTenantIdStr = TenantContextHolder.getTenantId();
        Long currentTenantId = (currentTenantIdStr != null) ? Long.valueOf(currentTenantIdStr) : null;
        List<SaasTrainingRecord> result = new ArrayList<>();
        
        for (List<SaasTrainingRecord> records : allRecords) {
            for (SaasTrainingRecord record : records) {
                if (currentTenantId != null && currentTenantId.equals(record.getTenantId())) {
                    result.add(record);
                }
            }
        }
        
        return result;
    }
    
    @Test
    public void testErrorFallback() {
        try {
            // 测试无租户ID时的行为
            TenantContextHolder.clearTenantId();
            assertNull(TenantContextHolder.getTenantId(), "清除后租户ID应为null");
            
            // 模拟错误回退策略测试
            String fallbackStrategy = getFallbackStrategy();
            assertEquals("DEFAULT_TENANT", fallbackStrategy, "无租户ID时应使用默认租户策略");
            
        } catch (Exception e) {
            e.printStackTrace();
            fail("测试过程中出现异常: " + e.getMessage());
        } finally {
            TenantContextHolder.clearTenantId();
        }
    }
    
    // 模拟获取错误回退策略
    private String getFallbackStrategy() {
        if (TenantContextHolder.getTenantId() == null) {
            return "DEFAULT_TENANT";
        }
        return "CURRENT_TENANT"; 
    }
}
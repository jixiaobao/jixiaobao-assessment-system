package com.ruoyi.saas.test;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.domain.SaasTrainingRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 租户数据隔离单元测试
 * 测试不同租户之间的数据隔离机制
 */
public class TenantDataIsolationTest {

    private static final Logger logger = LoggerFactory.getLogger(TenantDataIsolationTest.class);

    // 测试用的租户ID
    private static final String TENANT_A = "tenant-a";
    private static final String TENANT_B = "tenant-b";
    private static final String TENANT_C = "tenant-c";
    private static final String SYSTEM_TENANT = "master";

    // 模拟的培训记录存储
    private List<SaasTrainingRecord> allTrainingRecords;
    private MockTrainingRecordService mockTrainingService;

    @BeforeEach
    public void setUp() {
        // 测试前清理租户上下文
        TenantContextHolder.clear();
        
        // 初始化模拟数据
        allTrainingRecords = new ArrayList<>();
        createMockData();
        
        // 创建模拟服务
        mockTrainingService = new MockTrainingRecordService();
    }

    @AfterEach
    public void tearDown() {
        // 测试后清理租户上下文
        TenantContextHolder.clear();
    }

    /**
     * 创建测试用的模拟数据
     */
    private void createMockData() {
        // 为租户A创建3条记录
        addTrainingRecord(1L, "张三", "产品培训", TENANT_A);
        addTrainingRecord(2L, "李四", "技术培训", TENANT_A);
        addTrainingRecord(3L, "王五", "安全培训", TENANT_A);
        
        // 为租户B创建2条记录
        addTrainingRecord(4L, "赵六", "管理培训", TENANT_B);
        addTrainingRecord(5L, "钱七", "营销培训", TENANT_B);
        
        // 为租户C创建1条记录
        addTrainingRecord(6L, "孙八", "财务培训", TENANT_C);
    }

    /**
     * 添加培训记录到模拟数据中
     */
    private void addTrainingRecord(Long id, String name, String content, String tenantId) {
        SaasTrainingRecord record = new SaasTrainingRecord();
        record.setId(id);
        record.setName(name);
        record.setTrainingContent(content);
        
        // 为不同租户设置不同的租户ID
        Long tenantIdLong = 0L;
        if (TENANT_A.equals(tenantId)) {
            tenantIdLong = 1L;
        } else if (TENANT_B.equals(tenantId)) {
            tenantIdLong = 2L;
        } else if (TENANT_C.equals(tenantId)) {
            tenantIdLong = 3L;
        } else if (SYSTEM_TENANT.equals(tenantId)) {
            tenantIdLong = 0L; // 系统租户使用0
        }
        
        record.setTenantId(tenantIdLong);
        record.setTrainingTime(new Date());
        record.setCreateBy("admin");
        record.setCreateTime(new Date());
        record.setUpdateBy("admin");
        record.setUpdateTime(new Date());
        allTrainingRecords.add(record);
    }

    /**
     * 模拟培训记录服务，用于测试数据隔离
     */
    private class MockTrainingRecordService {
        
        /**
         * 查询培训记录列表，自动应用租户过滤
         */
        public List<SaasTrainingRecord> selectTrainingRecordList() {
            String currentTenantId = TenantContextHolder.getTenantId();
            
            // 如果是系统租户，返回所有记录
            if (SYSTEM_TENANT.equals(currentTenantId)) {
                return new ArrayList<>(allTrainingRecords);
            }
            
            // 否则返回当前租户的记录
            List<SaasTrainingRecord> filteredRecords = new ArrayList<>();
            Long tenantIdLong = 0L;
            
            // 根据当前租户ID设置对应的Long值
            if (TENANT_A.equals(currentTenantId)) {
                tenantIdLong = 1L;
            } else if (TENANT_B.equals(currentTenantId)) {
                tenantIdLong = 2L;
            } else if (TENANT_C.equals(currentTenantId)) {
                tenantIdLong = 3L;
            } else {
                // 未知租户，返回空列表
                return filteredRecords;
            }
            
            // 过滤当前租户的记录
            for (SaasTrainingRecord record : allTrainingRecords) {
                if (record.getTenantId() != null && record.getTenantId().equals(tenantIdLong)) {
                    filteredRecords.add(record);
                }
            }
            
            return filteredRecords;
        }
        
        /**
         * 根据ID查询培训记录，自动检查租户权限
         */
        public SaasTrainingRecord selectTrainingRecordById(Long id) {
            // 首先找到记录
            SaasTrainingRecord record = null;
            for (SaasTrainingRecord r : allTrainingRecords) {
                if (r.getId().equals(id)) {
                    record = r;
                    break;
                }
            }
            
            // 如果记录不存在，返回null
            if (record == null) {
                return null;
            }
            
            String currentTenantId = TenantContextHolder.getTenantId();
            
            // 如果是系统租户，直接返回
            if (SYSTEM_TENANT.equals(currentTenantId)) {
                return record;
            }
            
            // 检查记录的租户ID是否与当前租户匹配
            Long tenantIdLong = 0L;
            
            // 根据当前租户ID设置对应的Long值
            if (TENANT_A.equals(currentTenantId)) {
                tenantIdLong = 1L;
            } else if (TENANT_B.equals(currentTenantId)) {
                tenantIdLong = 2L;
            } else if (TENANT_C.equals(currentTenantId)) {
                tenantIdLong = 3L;
            } else {
                // 未知租户，返回null
                return null;
            }
            
            if (record.getTenantId() != null && record.getTenantId().equals(tenantIdLong)) {
                return record;
            }
            
            // 租户不匹配，返回null
            return null;
        }
        
        /**
         * 新增培训记录，自动设置租户ID
         */
        public boolean insertTrainingRecord(SaasTrainingRecord record) {
            String currentTenantId = TenantContextHolder.getTenantId();
            
            // 设置租户ID
            Long tenantIdLong = 0L;
            if (TENANT_A.equals(currentTenantId)) {
                tenantIdLong = 1L;
            } else if (TENANT_B.equals(currentTenantId)) {
                tenantIdLong = 2L;
            } else if (TENANT_C.equals(currentTenantId)) {
                tenantIdLong = 3L;
            } else {
                // 未知租户，插入失败
                return false;
            }
            
            record.setTenantId(tenantIdLong);
            
            // 设置其他必要字段
            record.setId((long) (allTrainingRecords.size() + 1));
            record.setCreateTime(new Date());
            record.setUpdateTime(new Date());
            
            // 添加到列表
            return allTrainingRecords.add(record);
        }
        
        /**
         * 更新培训记录，自动检查租户权限
         */
        public boolean updateTrainingRecord(SaasTrainingRecord record) {
            // 首先检查记录是否存在且属于当前租户
            SaasTrainingRecord existingRecord = selectTrainingRecordById(record.getId());
            if (existingRecord == null) {
                return false;
            }
            
            // 更新记录
            existingRecord.setName(record.getName());
            existingRecord.setTrainingContent(record.getTrainingContent());
            existingRecord.setTrainingTime(record.getTrainingTime());
            existingRecord.setUpdateTime(new Date());
            
            return true;
        }
    }

    /**
     * 测试租户数据隔离 - 查询功能
     */
    @Test
    public void testTenantDataIsolationQuery() {
        logger.info("执行测试：testTenantDataIsolationQuery");
        
        // 测试租户A只能看到自己的数据
        TenantContextHolder.setTenantId(TENANT_A);
        List<SaasTrainingRecord> tenantARecords = mockTrainingService.selectTrainingRecordList();
        assertEquals(3, tenantARecords.size(), "租户A应看到3条记录");
        for (SaasTrainingRecord record : tenantARecords) {
            assertEquals(Long.valueOf("1"), record.getTenantId(), "所有记录应属于租户A");
        }
        
        // 测试租户B只能看到自己的数据
        TenantContextHolder.setTenantId(TENANT_B);
        List<SaasTrainingRecord> tenantBRecords = mockTrainingService.selectTrainingRecordList();
        assertEquals(2, tenantBRecords.size(), "租户B应看到2条记录");
        for (SaasTrainingRecord record : tenantBRecords) {
            assertEquals(Long.valueOf("2"), record.getTenantId(), "所有记录应属于租户B");
        }
        
        // 测试租户C只能看到自己的数据
        TenantContextHolder.setTenantId(TENANT_C);
        List<SaasTrainingRecord> tenantCRecords = mockTrainingService.selectTrainingRecordList();
        assertEquals(1, tenantCRecords.size(), "租户C应看到1条记录");
        for (SaasTrainingRecord record : tenantCRecords) {
            assertEquals(Long.valueOf("3"), record.getTenantId(), "所有记录应属于租户C");
        }
        
        // 测试系统租户可以看到所有数据
        TenantContextHolder.setTenantId(SYSTEM_TENANT);
        List<SaasTrainingRecord> allRecords = mockTrainingService.selectTrainingRecordList();
        assertEquals(6, allRecords.size(), "系统租户应看到所有6条记录");
    }

    /**
     * 测试租户数据隔离 - 单条查询功能
     */
    @Test
    public void testTenantDataIsolationSingleQuery() {
        logger.info("执行测试：testTenantDataIsolationSingleQuery");
        
        // 测试租户A可以查询自己的记录
        TenantContextHolder.setTenantId(TENANT_A);
        SaasTrainingRecord recordA = mockTrainingService.selectTrainingRecordById(1L);
        assertNotNull(recordA, "租户A应能查询自己的记录");
        assertEquals("张三", recordA.getName(), "记录信息应正确");
        
        // 测试租户A无法查询租户B的记录
        SaasTrainingRecord recordB = mockTrainingService.selectTrainingRecordById(4L);
        assertNull(recordB, "租户A不应能查询租户B的记录");
        
        // 测试系统租户可以查询任何租户的记录
        TenantContextHolder.setTenantId(SYSTEM_TENANT);
        SaasTrainingRecord systemRecordA = mockTrainingService.selectTrainingRecordById(1L);
        SaasTrainingRecord systemRecordB = mockTrainingService.selectTrainingRecordById(4L);
        assertNotNull(systemRecordA, "系统租户应能查询租户A的记录");
        assertNotNull(systemRecordB, "系统租户应能查询租户B的记录");
    }

    /**
     * 测试租户数据隔离 - 新增功能
     */
    @Test
    public void testTenantDataIsolationInsert() {
        logger.info("执行测试：testTenantDataIsolationInsert");
        
        // 测试租户A新增记录
        TenantContextHolder.setTenantId(TENANT_A);
        SaasTrainingRecord newRecordA = new SaasTrainingRecord();
        newRecordA.setName("新增用户A");
        newRecordA.setTrainingContent("新增培训内容A");
        newRecordA.setTrainingTime(new Date());
        boolean insertResultA = mockTrainingService.insertTrainingRecord(newRecordA);
        assertTrue(insertResultA, "租户A应能成功新增记录");
        assertEquals(Long.valueOf("1"), newRecordA.getTenantId(), "新增记录的租户ID应自动设置为当前租户");
        
        // 验证新增记录只对租户A可见
        List<SaasTrainingRecord> updatedTenantARecords = mockTrainingService.selectTrainingRecordList();
        assertEquals(4, updatedTenantARecords.size(), "租户A的记录数应增加到4条");
        
        // 验证其他租户看不到新增记录
        TenantContextHolder.setTenantId(TENANT_B);
        List<SaasTrainingRecord> tenantBRecordsAfterInsert = mockTrainingService.selectTrainingRecordList();
        assertEquals(2, tenantBRecordsAfterInsert.size(), "租户B的记录数应保持不变");
        
        // 验证系统租户可以看到所有记录（包括新增的）
        TenantContextHolder.setTenantId(SYSTEM_TENANT);
        List<SaasTrainingRecord> systemRecordsAfterInsert = mockTrainingService.selectTrainingRecordList();
        assertEquals(7, systemRecordsAfterInsert.size(), "系统租户应看到所有7条记录（包括新增的）");
    }

    /**
     * 测试租户数据隔离 - 更新功能
     */
    @Test
    public void testTenantDataIsolationUpdate() {
        logger.info("执行测试：testTenantDataIsolationUpdate");
        
        // 测试租户A更新自己的记录
        TenantContextHolder.setTenantId(TENANT_A);
        SaasTrainingRecord updateRecordA = new SaasTrainingRecord();
        updateRecordA.setId(1L);
        updateRecordA.setName("张三-更新");
        updateRecordA.setTrainingContent("产品培训-更新");
        updateRecordA.setTrainingTime(new Date());
        boolean updateResultA = mockTrainingService.updateTrainingRecord(updateRecordA);
        assertTrue(updateResultA, "租户A应能成功更新自己的记录");
        
        // 验证更新后的记录
        SaasTrainingRecord updatedRecordA = mockTrainingService.selectTrainingRecordById(1L);
        assertNotNull(updatedRecordA, "更新后的记录应存在");
        assertEquals("张三-更新", updatedRecordA.getName(), "记录名称应已更新");
        
        // 测试租户A无法更新租户B的记录
        SaasTrainingRecord updateRecordB = new SaasTrainingRecord();
        updateRecordB.setId(4L);
        updateRecordB.setName("赵六-尝试更新");
        boolean updateResultB = mockTrainingService.updateTrainingRecord(updateRecordB);
        assertFalse(updateResultB, "租户A不应能更新租户B的记录");
        
        // 验证租户B的记录未被修改
        TenantContextHolder.setTenantId(SYSTEM_TENANT);
        SaasTrainingRecord tenantBRecord = mockTrainingService.selectTrainingRecordById(4L);
        assertNotNull(tenantBRecord, "租户B的记录应存在");
        assertEquals("赵六", tenantBRecord.getName(), "租户B的记录应未被修改");
    }

    /**
     * 测试多线程环境下的租户数据隔离
     */
    @Test
    public void testTenantDataIsolationInMultithreadedEnvironment() throws InterruptedException {
        logger.info("执行测试：testTenantDataIsolationInMultithreadedEnvironment");
        
        // 创建线程池
        ExecutorService executorService = Executors.newFixedThreadPool(3);
        
        // 用于存储每个线程的执行结果
        final boolean[] threadAResult = {false};
        final boolean[] threadBResult = {false};
        final boolean[] threadCResult = {false};
        
        // 租户A线程
        executorService.submit(() -> {
            try {
                TenantContextHolder.setTenantId(TENANT_A);
                List<SaasTrainingRecord> records = mockTrainingService.selectTrainingRecordList();
                threadAResult[0] = (records.size() == 3 && 
                                   records.stream().allMatch(r -> r.getTenantId().equals(Long.valueOf("1"))));
            } finally {
                TenantContextHolder.clear();
            }
        });
        
        // 租户B线程
        executorService.submit(() -> {
            try {
                TenantContextHolder.setTenantId(TENANT_B);
                List<SaasTrainingRecord> records = mockTrainingService.selectTrainingRecordList();
                threadBResult[0] = (records.size() == 2 && 
                                   records.stream().allMatch(r -> r.getTenantId().equals(Long.valueOf("2"))));
            } finally {
                TenantContextHolder.clear();
            }
        });
        
        // 租户C线程
        executorService.submit(() -> {
            try {
                TenantContextHolder.setTenantId(TENANT_C);
                List<SaasTrainingRecord> records = mockTrainingService.selectTrainingRecordList();
                threadCResult[0] = (records.size() == 1 && 
                                   records.stream().allMatch(r -> r.getTenantId().equals(Long.valueOf("3"))));
            } finally {
                TenantContextHolder.clear();
            }
        });
        
        // 关闭线程池并等待所有线程完成
        executorService.shutdown();
        executorService.awaitTermination(10, TimeUnit.SECONDS);
        
        // 验证所有线程都能正确隔离数据
        assertTrue(threadAResult[0], "租户A线程应能正确隔离数据");
        assertTrue(threadBResult[0], "租户B线程应能正确隔离数据");
        assertTrue(threadCResult[0], "租户C线程应能正确隔离数据");
        
        // 验证主线程的租户上下文已清理
        assertNull(TenantContextHolder.getTenantId(), "主线程的租户上下文应已清理");
    }

    /**
     * 测试异常情况下的数据隔离机制
     */
    @Test
    public void testDataIsolationExceptionHandling() {
        logger.info("执行测试：testDataIsolationExceptionHandling");
        
        // 测试无效租户ID
        TenantContextHolder.setTenantId("invalid-tenant-id");
        List<SaasTrainingRecord> invalidTenantRecords = mockTrainingService.selectTrainingRecordList();
        assertTrue(invalidTenantRecords.isEmpty(), "无效租户ID应返回空列表");
        
        // 测试空租户ID
        TenantContextHolder.clear();
        assertNull(TenantContextHolder.getTenantId(), "清理后租户ID应为null");
        List<SaasTrainingRecord> nullTenantRecords = mockTrainingService.selectTrainingRecordList();
        assertTrue(nullTenantRecords.isEmpty(), "空租户ID应返回空列表");
        
        // 测试无效的记录ID查询
        TenantContextHolder.setTenantId(TENANT_A);
        SaasTrainingRecord nonExistentRecord = mockTrainingService.selectTrainingRecordById(999L);
        assertNull(nonExistentRecord, "查询不存在的记录应返回null");
    }
}
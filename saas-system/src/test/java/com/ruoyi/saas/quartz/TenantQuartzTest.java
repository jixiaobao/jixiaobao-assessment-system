package com.ruoyi.saas.quartz;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.springframework.boot.test.context.SpringBootTest;
import com.ruoyi.common.constant.ScheduleConstants;
import com.ruoyi.quartz.domain.SysJob;
import com.ruoyi.saas.context.TenantContextHolder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 测试定时任务租户隔离功能
 */
@SpringBootTest
public class TenantQuartzTest {
    
    @BeforeEach
    public void setUp() {
        // 清理租户上下文
        TenantContextHolder.clear();
    }
    
    @Test
    public void testTenantAwareQuartzJobExecution() throws Exception {
        // 创建测试任务
        SysJob sysJob = new SysJob();
        sysJob.setJobName("测试任务");
        sysJob.setJobGroup("test-group");
        sysJob.setRemark("tenantId=test-tenant-1");
        
        // 创建模拟的JobExecutionContext
        JobExecutionContext context = mock(JobExecutionContext.class);
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, sysJob);
        jobDataMap.put("tenantId", "test-tenant-1");
        
        when(context.getMergedJobDataMap()).thenReturn(jobDataMap);
        
        // 创建租户感知的任务执行器
        TenantAwareQuartzJobExecution job = new TenantAwareQuartzJobExecution() {
            @Override
            protected void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception {
                // 验证租户ID是否正确设置
                String tenantId = TenantContextHolder.getCurrentTenantId();
                assertEquals("test-tenant-1", tenantId, "租户ID应该被正确设置");
            }
        };
        
        // 执行任务
        job.execute(context);
        
        // 验证任务执行后租户上下文已清理
        assertNull(TenantContextHolder.getCurrentTenantId(), "任务执行后租户上下文应该被清理");
    }
    
    @Test
    public void testTenantAwareQuartzDisallowConcurrentExecution() throws Exception {
        // 创建测试任务
        SysJob sysJob = new SysJob();
        sysJob.setJobName("测试禁止并发任务");
        sysJob.setJobGroup("test-group");
        sysJob.setRemark("tenantId=test-tenant-2");
        
        // 创建模拟的JobExecutionContext
        JobExecutionContext context = mock(JobExecutionContext.class);
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, sysJob);
        jobDataMap.put("tenantId", "test-tenant-2");
        
        when(context.getMergedJobDataMap()).thenReturn(jobDataMap);
        
        // 创建租户感知的禁止并发任务执行器
        TenantAwareQuartzDisallowConcurrentExecution job = new TenantAwareQuartzDisallowConcurrentExecution() {
            @Override
            protected void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception {
                // 验证租户ID是否正确设置
                String tenantId = TenantContextHolder.getCurrentTenantId();
                assertEquals("test-tenant-2", tenantId, "租户ID应该被正确设置");
            }
        };
        
        // 执行任务
        job.execute(context);
        
        // 验证任务执行后租户上下文已清理
        assertNull(TenantContextHolder.getCurrentTenantId(), "任务执行后租户上下文应该被清理");
    }
    
    @Test
    public void testExceptionInJobExecution() throws Exception {
        // 创建测试任务
        SysJob sysJob = new SysJob();
        sysJob.setJobName("测试异常任务");
        sysJob.setJobGroup("test-group");
        sysJob.setRemark("tenantId=test-tenant-3");
        
        // 创建模拟的JobExecutionContext
        JobExecutionContext context = mock(JobExecutionContext.class);
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, sysJob);
        jobDataMap.put("tenantId", "test-tenant-3");
        
        when(context.getMergedJobDataMap()).thenReturn(jobDataMap);
        
        // 创建会抛出异常的任务执行器
        TenantAwareQuartzJobExecution job = new TenantAwareQuartzJobExecution() {
            @Override
            protected void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception {
                // 验证租户ID是否正确设置
                String tenantId = TenantContextHolder.getCurrentTenantId();
                assertEquals("test-tenant-3", tenantId, "租户ID应该被正确设置");
                // 抛出异常
                throw new RuntimeException("测试任务执行异常");
            }
        };
        
        // 执行任务，应该会抛出异常
        assertThrows(RuntimeException.class, () -> job.execute(context));
        
        // 验证即使任务执行异常，租户上下文也应该被清理
        assertNull(TenantContextHolder.getCurrentTenantId(), "即使任务执行异常，租户上下文也应该被清理");
    }
    
    @Test
    public void testGetTenantIdFromJob() {
        // 测试从任务组获取租户ID
        SysJob job1 = new SysJob();
        job1.setJobGroup("tenant-123:default-group");
        String tenantId1 = TenantAwareScheduleUtils.getTenantIdFromJob(job1);
        assertEquals("tenant-123", tenantId1, "应该从任务组中正确提取租户ID");
        
        // 测试从备注获取租户ID
        SysJob job2 = new SysJob();
        job2.setJobGroup("default-group");
        job2.setRemark("这是一个测试任务,tenantId=tenant-456");
        String tenantId2 = TenantAwareScheduleUtils.getTenantIdFromJob(job2);
        assertEquals("tenant-456", tenantId2, "应该从备注中正确提取租户ID");
        
        // 测试无租户ID的情况
        SysJob job3 = new SysJob();
        job3.setJobGroup("default-group");
        job3.setRemark("无租户ID的任务");
        String tenantId3 = TenantAwareScheduleUtils.getTenantIdFromJob(job3);
        assertNull(tenantId3, "无租户ID时应该返回null");
    }
}
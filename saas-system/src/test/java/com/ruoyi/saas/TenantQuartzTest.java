package com.ruoyi.saas;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit4.SpringRunner;
import org.quartz.Scheduler;
import com.ruoyi.quartz.domain.SysJob;
import com.ruoyi.saas.quartz.TenantAwareScheduleUtils;

/**
 * 租户感知定时任务测试类
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = { TenantTestApplication.class })
public class TenantQuartzTest {

    @MockBean
    private Scheduler scheduler;

    /**
     * 测试租户感知定时任务创建
     */
    @Test
    public void testCreateTenantAwareJob() throws Exception {
        // 创建测试任务
        SysJob job = new SysJob();
        job.setJobId(1L);
        job.setJobName("测试任务");
        job.setJobGroup("tenant_001:DEFAULT");
        job.setCronExpression("0/5 * * * * ?");
        job.setConcurrent("0");
        job.setStatus("0");
        job.setRemark("tenantId=tenant_001");
        
        // 验证租户ID提取
        String tenantId = TenantAwareScheduleUtils.getTenantIdFromJob(job);
        assert tenantId.equals("tenant_001");
        
        // 注意：由于我们使用MockBean，实际的scheduleJob方法不会执行
        // 在实际测试中，我们可以验证scheduler的方法是否被正确调用
    }
    
    /**
     * 测试从备注中提取租户ID
     */
    @Test
    public void testExtractTenantIdFromRemark() {
        SysJob job = new SysJob();
        job.setJobGroup("DEFAULT");
        job.setRemark("tenantId=test_tenant,description=测试任务");
        
        String tenantId = TenantAwareScheduleUtils.getTenantIdFromJob(job);
        assert tenantId.equals("test_tenant");
    }
}
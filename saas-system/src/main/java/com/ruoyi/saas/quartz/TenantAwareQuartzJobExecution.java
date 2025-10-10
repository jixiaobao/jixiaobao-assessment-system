package com.ruoyi.saas.quartz;

import org.quartz.JobExecutionContext;
import com.ruoyi.quartz.domain.SysJob;
import com.ruoyi.quartz.util.JobInvokeUtil;

/**
 * 租户感知的定时任务执行器（允许并发执行）
 */
public class TenantAwareQuartzJobExecution extends TenantAwareQuartzJob {

    @Override
    protected void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception {
        // 使用JobInvokeUtil执行目标方法
        JobInvokeUtil.invokeMethod(sysJob);
    }
}
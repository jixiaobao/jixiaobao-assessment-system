package com.ruoyi.saas.quartz;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import com.ruoyi.quartz.domain.SysJob;
import com.ruoyi.quartz.util.JobInvokeUtil;

/**
 * 租户感知的定时任务执行器（禁止并发执行）
 * 确保在禁止并发执行的定时任务中也能正确处理租户上下文
 */
@DisallowConcurrentExecution
public class TenantAwareQuartzDisallowConcurrentExecution extends TenantAwareQuartzJob {

    @Override
    protected void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception {
        // 使用JobInvokeUtil执行目标方法，此时租户上下文已经在父类中设置好了
        JobInvokeUtil.invokeMethod(sysJob);
    }
}
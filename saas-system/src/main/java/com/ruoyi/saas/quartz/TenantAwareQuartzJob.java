package com.ruoyi.saas.quartz;

import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.quartz.domain.SysJob;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.quartz.util.AbstractQuartzJob;

/**
 * 租户感知的定时任务执行器
 * 确保在执行定时任务时正确设置和清理租户上下文
 */
public abstract class TenantAwareQuartzJob extends AbstractQuartzJob {

    private static final Logger log = LoggerFactory.getLogger(TenantAwareQuartzJob.class);

    @Override
    protected void before(JobExecutionContext context, SysJob sysJob) {
        try {
            // 尝试从JobDataMap中获取租户ID
            JobDataMap dataMap = context.getMergedJobDataMap();
            String tenantId = (String) dataMap.get("tenantId");
            
            // 如果JobDataMap中没有，则从任务的remark字段尝试解析
            if (tenantId == null && sysJob.getRemark() != null) {
                tenantId = extractTenantIdFromRemark(sysJob.getRemark());
            }
            
            // 设置租户上下文
            if (tenantId != null && !tenantId.isEmpty()) {
                TenantContextHolder.setTenantId(tenantId);
                log.debug("为定时任务 [{}] 设置租户ID: {}", sysJob.getJobName(), tenantId);
            } else {
                log.debug("定时任务 [{}] 未设置租户ID，使用默认上下文", sysJob.getJobName());
            }
            
            // 调用父类的before方法
            super.before(context, sysJob);
        } catch (Exception e) {
            log.error("设置定时任务租户上下文失败: {}", e.getMessage(), e);
        }
    }

    @Override
    protected void after(JobExecutionContext context, SysJob sysJob, Exception e) {
        try {
            // 调用父类的after方法
            super.after(context, sysJob, e);
        } finally {
            // 无论任务执行成功与否，都清理租户上下文
            try {
                TenantContextHolder.clear();
                log.debug("定时任务 [{}] 执行完成，已清理租户上下文", sysJob.getJobName());
            } catch (Exception ex) {
                log.error("清理定时任务租户上下文失败: {}", ex.getMessage());
            }
        }
    }
    
    /**
     * 从备注中提取租户ID
     * 格式: tenantId=xxx
     */
    private String extractTenantIdFromRemark(String remark) {
        if (remark == null || remark.isEmpty()) {
            return null;
        }
        
        String prefix = "tenantId=";
        int startIndex = remark.indexOf(prefix);
        if (startIndex != -1) {
            int endIndex = remark.indexOf(",", startIndex);
            if (endIndex != -1) {
                return remark.substring(startIndex + prefix.length(), endIndex).trim();
            } else {
                return remark.substring(startIndex + prefix.length()).trim();
            }
        }
        
        return null;
    }
    
    /**
     * 任务执行入口
     */
    @Override
    protected abstract void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception;
}
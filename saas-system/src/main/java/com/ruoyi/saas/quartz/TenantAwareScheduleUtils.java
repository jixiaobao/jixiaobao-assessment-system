package com.ruoyi.saas.quartz;

import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.constant.ScheduleConstants;
import com.ruoyi.quartz.domain.SysJob;
import com.ruoyi.common.exception.job.TaskException;
import com.ruoyi.common.exception.job.TaskException.Code;

/**
 * 租户感知的定时任务调度工具类
 */
public class TenantAwareScheduleUtils {

    private static final Logger logger = LoggerFactory.getLogger(TenantAwareScheduleUtils.class);

    /**
     * 获取租户感知的任务类
     */
    public static Class<? extends TenantAwareQuartzJob> getTenantAwareJobClass(SysJob sysJob) {
        boolean isConcurrent = "0".equals(sysJob.getConcurrent());
        return isConcurrent ? TenantAwareQuartzJobExecution.class : TenantAwareQuartzDisallowConcurrentExecution.class;
    }

    /**
     * 创建租户感知的定时任务
     */
    public static void createScheduleJob(Scheduler scheduler, SysJob job) throws SchedulerException, TaskException {
        String tenantId = getTenantIdFromJob(job);
        createTenantAwareScheduleJob(scheduler, job, tenantId);
    }

    /**
     * 创建租户感知的定时任务（指定租户ID）
     */
    public static void createTenantAwareScheduleJob(Scheduler scheduler, SysJob job, String tenantId) throws SchedulerException, TaskException {
        try {
            Class<? extends TenantAwareQuartzJob> jobClass = getTenantAwareJobClass(job);
            
            JobDetail jobDetail = JobBuilder.newJob(jobClass)
                .withIdentity(job.getJobId().toString(), job.getJobGroup())
                .build();
            
            JobDataMap jobDataMap = jobDetail.getJobDataMap();
            jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, job);
            if (tenantId != null) {
                jobDataMap.put("tenantId", tenantId);
            }
            
            Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(job.getJobId().toString(), job.getJobGroup())
                .withSchedule(CronScheduleBuilder.cronSchedule(job.getCronExpression()))
                .build();
            
            scheduler.scheduleJob(jobDetail, trigger);
            
            if (job.getStatus().equals(ScheduleConstants.Status.PAUSE.getValue())) {
                scheduler.pauseJob(JobKey.jobKey(job.getJobId().toString(), job.getJobGroup()));
            }
            
            logger.info("创建租户[{}]的定时任务[{}]成功", tenantId, job.getJobName());
        } catch (SchedulerException e) {
            logger.error("创建租户定时任务失败: {}", e.getMessage(), e);
            throw new TaskException("创建定时任务失败", Code.CONFIG_ERROR, e);
        }
    }

    /**
     * 更新租户感知的定时任务
     */
    public static void updateScheduleJob(Scheduler scheduler, SysJob job) throws SchedulerException, TaskException {
        String tenantId = getTenantIdFromJob(job);
        updateTenantAwareScheduleJob(scheduler, job, tenantId);
    }

    /**
     * 更新租户感知的定时任务（指定租户ID）
     */
    public static void updateTenantAwareScheduleJob(Scheduler scheduler, SysJob job, String tenantId) throws SchedulerException, TaskException {
        try {
            TriggerKey triggerKey = TriggerKey.triggerKey(job.getJobId().toString(), job.getJobGroup());
            JobKey jobKey = JobKey.jobKey(job.getJobId().toString(), job.getJobGroup());
            
            if (scheduler.checkExists(jobKey)) {
                JobDetail jobDetail = scheduler.getJobDetail(jobKey);
                JobDataMap jobDataMap = jobDetail.getJobDataMap();
                
                jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, job);
                if (tenantId != null) {
                    jobDataMap.put("tenantId", tenantId);
                }
                
                Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .withSchedule(CronScheduleBuilder.cronSchedule(job.getCronExpression()))
                    .build();
                
                scheduler.rescheduleJob(triggerKey, trigger);
                
                if (job.getStatus().equals(ScheduleConstants.Status.PAUSE.getValue())) {
                    scheduler.pauseJob(jobKey);
                } else {
                    scheduler.resumeJob(jobKey);
                }
                
                logger.info("更新租户[{}]的定时任务[{}]成功", tenantId, job.getJobName());
            }
        } catch (SchedulerException e) {
            logger.error("更新租户定时任务失败: {}", e.getMessage(), e);
            throw new TaskException("更新定时任务失败", Code.CONFIG_ERROR, e);
        }
    }

    /**
     * 删除租户感知的定时任务
     */
    public static void deleteScheduleJob(Scheduler scheduler, String jobId, String jobGroup) throws SchedulerException {
        deleteTenantAwareScheduleJob(scheduler, Long.parseLong(jobId), jobGroup);
    }

    /**
     * 删除租户感知的定时任务（指定租户ID）
     */
    public static void deleteTenantAwareScheduleJob(Scheduler scheduler, Long jobId, String jobGroup) throws SchedulerException {
        try {
            JobKey jobKey = JobKey.jobKey(jobId.toString(), jobGroup);
            scheduler.deleteJob(jobKey);
            logger.info("删除定时任务[{}]成功，任务组: {}", jobId, jobGroup);
        } catch (SchedulerException e) {
            logger.error("删除租户定时任务失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 从任务中提取租户ID
     */
    public static String getTenantIdFromJob(SysJob job) {
        if (job == null) {
            return null;
        }
        
        String jobGroup = job.getJobGroup();
        if (jobGroup != null && jobGroup.contains(":")) {
            return jobGroup.split(":")[0];
        }
        
        String remark = job.getRemark();
        if (remark != null && remark.contains("tenantId=")) {
            int startIndex = remark.indexOf("tenantId=") + 9;
            int endIndex = remark.indexOf(",", startIndex);
            if (endIndex == -1) {
                endIndex = remark.length();
            }
            return remark.substring(startIndex, endIndex).trim();
        }
        
        return null;
    }
}
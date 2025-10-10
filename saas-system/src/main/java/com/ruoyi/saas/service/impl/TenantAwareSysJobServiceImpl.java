package com.ruoyi.saas.service.impl;

import java.util.List;
import java.util.stream.Collectors;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.quartz.domain.SysJob;
import com.ruoyi.common.exception.job.TaskException;
import com.ruoyi.quartz.mapper.SysJobMapper;
import com.ruoyi.quartz.service.impl.SysJobServiceImpl;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.quartz.TenantAwareScheduleUtils;

/**
 * 租户感知的定时任务服务实现
 * 确保定时任务按租户隔离执行
 */
@Service("tenantAwareSysJobService")
public class TenantAwareSysJobServiceImpl extends SysJobServiceImpl {

    private static final Logger log = LoggerFactory.getLogger(TenantAwareSysJobServiceImpl.class);

    @Autowired
    private SysJobMapper jobMapper;

    @Autowired
    private Scheduler scheduler;

    /**
     * 项目启动时，初始化定时器
     * 主要是防止手动修改数据库导致未同步到定时任务处理
     */
    @Override
    public void init() throws SchedulerException, TaskException {
        // 获取当前租户ID
        String tenantId = TenantContextHolder.getCurrentTenantId();
        
        try {
            // 如果没有设置租户ID，使用默认租户ID
            final String currentTenantId;
            if (tenantId == null) {
                currentTenantId = TenantContextHolder.DEFAULT_TENANT_ID;
                TenantContextHolder.setTenantId(currentTenantId);
            } else {
                currentTenantId = tenantId;
            }
            
            log.info("初始化租户[{}]的定时任务", currentTenantId);
            
            scheduler.clear();
            // 查询该租户的所有任务
            List<SysJob> jobList = jobMapper.selectJobAll();
            
            // 过滤出当前租户的任务
            List<SysJob> tenantJobs = jobList.stream()
                .filter(job -> {
                    String jobTenantId = TenantAwareScheduleUtils.getTenantIdFromJob(job);
                    return jobTenantId == null || jobTenantId.equals(currentTenantId);
                })
                .collect(Collectors.toList());
            
            log.info("租户[{}]共有{}个定时任务需要初始化", currentTenantId, tenantJobs.size());
            
            for (SysJob job : tenantJobs) {
                try {
                    // 使用租户感知的方法创建任务
                    TenantAwareScheduleUtils.createTenantAwareScheduleJob(scheduler, job, currentTenantId);
                } catch (Exception e) {
                    log.error("初始化租户[{}]的定时任务[{}]失败: {}", 
                        currentTenantId, job.getJobName(), e.getMessage(), e);
                }
            }
        } finally {
            // 清理租户上下文
            TenantContextHolder.clear();
        }
    }

    /**
     * 获取定时任务列表，只返回当前租户的任务
     */
    @Override
    public List<SysJob> selectJobList(SysJob job) {
        String tenantId = TenantContextHolder.getTenantId();
        
        // 如果没有设置租户ID，使用默认租户ID
        final String currentTenantId = (tenantId == null) ? TenantContextHolder.DEFAULT_TENANT_ID : tenantId;
        
        log.debug("查询租户[{}]的定时任务列表", currentTenantId);
        
        // 查询所有任务
        List<SysJob> allJobs = jobMapper.selectJobList(job);
        
        // 过滤出当前租户的任务
        return allJobs.stream()
            .filter(j -> {
                String jobTenantId = TenantAwareScheduleUtils.getTenantIdFromJob(j);
                return jobTenantId == null || jobTenantId.equals(currentTenantId);
            })
            .collect(Collectors.toList());
    }

    /**
     * 添加任务
     */
    @Override
    public int insertJob(SysJob job) throws SchedulerException, TaskException {
        String tenantId = TenantContextHolder.getCurrentTenantId();
        
        // 如果没有设置租户ID，使用默认租户ID
        final String currentTenantId = (tenantId == null) ? TenantContextHolder.DEFAULT_TENANT_ID : tenantId;
        
        // 在备注中记录租户ID
        if (StringUtils.isEmpty(job.getRemark())) {
            job.setRemark("tenantId=" + currentTenantId);
        } else if (!job.getRemark().contains("tenantId=")) {
            job.setRemark(job.getRemark() + ",tenantId=" + currentTenantId);
        }
        
        // 使用任务组名前缀标识租户
        if (!job.getJobGroup().startsWith(currentTenantId + ":")) {
            job.setJobGroup(currentTenantId + ":" + job.getJobGroup());
        }
        
        // 插入数据库
        int rows = jobMapper.insertJob(job);
        if (rows > 0) {
            // 创建租户感知的定时任务
            TenantAwareScheduleUtils.createTenantAwareScheduleJob(scheduler, job, currentTenantId);
        }
        
        log.info("租户[{}]添加定时任务[{}]成功", currentTenantId, job.getJobName());
        return rows;
    }

    /**
     * 更新任务
     */
    @Override
    public int updateJob(SysJob job) throws SchedulerException, TaskException {
        String currentTenantId = TenantContextHolder.getCurrentTenantId();
        
        // 如果没有设置租户ID，使用默认租户ID
        if (currentTenantId == null) {
            currentTenantId = TenantContextHolder.DEFAULT_TENANT_ID;
        }
        
        // 验证任务属于当前租户
        SysJob oldJob = jobMapper.selectJobById(job.getJobId());
        if (oldJob != null) {
            String jobTenantId = TenantAwareScheduleUtils.getTenantIdFromJob(oldJob);
            if (jobTenantId != null && !jobTenantId.equals(currentTenantId)) {
                log.error("租户[{}]无权修改租户[{}]的定时任务[{}]", 
                    currentTenantId, jobTenantId, job.getJobName());
                throw new SecurityException("无权修改其他租户的任务");
            }
        }
        
        // 更新数据库
        int rows = jobMapper.updateJob(job);
        if (rows > 0) {
            // 更新租户感知的定时任务
            TenantAwareScheduleUtils.updateTenantAwareScheduleJob(scheduler, job, currentTenantId);
        }
        
        log.info("租户[{}]更新定时任务[{}]成功", currentTenantId, job.getJobName());
        return rows;
    }

    /**
     * 删除任务
     */
    @Override
    public int deleteJob(SysJob job) throws SchedulerException {
        String currentTenantId = TenantContextHolder.getCurrentTenantId();
        
        // 如果没有设置租户ID，使用默认租户ID
        if (currentTenantId == null) {
            currentTenantId = TenantContextHolder.DEFAULT_TENANT_ID;
        }
        
        // 验证任务属于当前租户
        String jobTenantId = TenantAwareScheduleUtils.getTenantIdFromJob(job);
        if (jobTenantId != null && !jobTenantId.equals(currentTenantId)) {
            log.error("租户[{}]无权删除租户[{}]的定时任务[{}]", 
                currentTenantId, jobTenantId, job.getJobName());
            throw new SecurityException("无权删除其他租户的任务");
        }
        
        // 删除任务
        int rows = jobMapper.deleteJobById(job.getJobId());
        if (rows > 0) {
            // 删除租户感知的定时任务
            TenantAwareScheduleUtils.deleteTenantAwareScheduleJob(scheduler, job.getJobId(), job.getJobGroup());
        }
        
        log.info("租户[{}]删除定时任务[{}]成功", currentTenantId, job.getJobName());
        return rows;
    }

    /**
     * 批量删除任务
     */
    @Override
    public void deleteJobByIds(Long[] jobIds) throws SchedulerException {
        for (Long jobId : jobIds) {
            SysJob job = jobMapper.selectJobById(jobId);
            if (job != null) {
                deleteJob(job);
            }
        }
    }

    /**
     * 运行任务
     */
    @Override
    public boolean run(SysJob job) throws SchedulerException {
        String currentTenantId = TenantContextHolder.getCurrentTenantId();
        
        // 如果没有设置租户ID，使用默认租户ID
        if (currentTenantId == null) {
            currentTenantId = TenantContextHolder.DEFAULT_TENANT_ID;
        }
        
        // 验证任务属于当前租户
        String jobTenantId = TenantAwareScheduleUtils.getTenantIdFromJob(job);
        if (jobTenantId != null && !jobTenantId.equals(currentTenantId)) {
            log.error("租户[{}]无权运行租户[{}]的定时任务[{}]", 
                currentTenantId, jobTenantId, job.getJobName());
            throw new SecurityException("无权运行其他租户的任务");
        }
        
        try {
            // 设置租户上下文并运行任务
            TenantContextHolder.setTenantId(currentTenantId);
            return super.run(job);
        } finally {
            TenantContextHolder.clear();
        }
    }
    
    /**
     * 继承父类方法，确保能正确访问作业信息
     */
    @Override
    public SysJob selectJobById(Long jobId) {
        return super.selectJobById(jobId);
    }
}
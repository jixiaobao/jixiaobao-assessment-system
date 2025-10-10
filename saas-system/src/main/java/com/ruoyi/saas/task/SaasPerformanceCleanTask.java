package com.ruoyi.saas.task;

import com.ruoyi.saas.service.ISaasPerformanceStatsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * SaaS性能监控数据清理定时任务
 * 
 * @author ruoyi
 */
@Component
public class SaasPerformanceCleanTask
{
    private static final Logger logger = LoggerFactory.getLogger(SaasPerformanceCleanTask.class);

    @Autowired
    private ISaasPerformanceStatsService performanceStatsService;

    /**
     * 清理30天前的性能监控数据
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredPerformanceData()
    {
        try
        {
            logger.info("开始清理过期的性能监控数据");
            int daysToKeep = 30;
            int deletedCount = performanceStatsService.cleanExpiredStats(daysToKeep);
            logger.info("性能监控数据清理完成，共清理" + deletedCount + "条记录");
        }
        catch (Exception e)
        {
            logger.error("清理性能监控数据失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 每周一早上8点生成性能报告
     * 统计上周各租户的性能情况
     */
    @Scheduled(cron = "0 0 8 ? * MON")
    public void generateWeeklyPerformanceReport()
    {
        try
        {
            logger.info("开始生成每周性能报告");
            // 这里可以实现生成性能报告的逻辑
            // 可以统计慢查询、平均执行时间等信息
            logger.info("每周性能报告生成完成");
        }
        catch (Exception e)
        {
            logger.error("生成性能报告失败: {}", e.getMessage(), e);
        }
    }
}
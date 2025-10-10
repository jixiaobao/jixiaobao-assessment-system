package com.ruoyi.saas.task;

import com.ruoyi.saas.service.ExceptionAggregationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;

/**
 * 异常聚合分析定时任务
 * 用于定期清理过期异常记录和生成异常分析报告
 */
@Component("exceptionAggregationTask")
public class ExceptionAggregationTask {

    private static final Logger log = LoggerFactory.getLogger(ExceptionAggregationTask.class);

    @Autowired
    private ExceptionAggregationService exceptionAggregationService;

    @Value("${saas.exception.cleanup.days:30}")
    private int cleanupDays;

    @Value("${saas.exception.report.enable:true}")
    private boolean enableReport;

    /**
     * 清理过期的异常记录
     */
    public void cleanupOldExceptionRecords() {
        try {
            log.info("开始清理过期异常记录，保留最近 {} 天的数据", cleanupDays);
            exceptionAggregationService.cleanupOldRecords(cleanupDays);
            log.info("异常记录清理完成");
        } catch (Exception e) {
            log.error("清理过期异常记录失败", e);
        }
    }

    /**
     * 生成昨日异常分析报告
     */
    public void generateDailyExceptionReport() {
        if (!enableReport) {
            log.info("异常报告功能已禁用");
            return;
        }

        try {
            log.info("开始生成昨日异常分析报告");
            
            // 计算昨日的开始和结束时间
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -1);
            Date yesterday = cal.getTime();
            
            // 设置为当天开始时间
            Calendar startCal = Calendar.getInstance();
            startCal.setTime(yesterday);
            startCal.set(Calendar.HOUR_OF_DAY, 0);
            startCal.set(Calendar.MINUTE, 0);
            startCal.set(Calendar.SECOND, 0);
            startCal.set(Calendar.MILLISECOND, 0);
            Date startTime = startCal.getTime();
            
            // 设置为当天结束时间
            Calendar endCal = Calendar.getInstance();
            endCal.setTime(yesterday);
            endCal.set(Calendar.HOUR_OF_DAY, 23);
            endCal.set(Calendar.MINUTE, 59);
            endCal.set(Calendar.SECOND, 59);
            endCal.set(Calendar.MILLISECOND, 999);
            Date endTime = endCal.getTime();
            
            // 生成所有租户的报告
            Map<String, Object> report = exceptionAggregationService.generateExceptionReport(null, startTime, endTime);
            
            // 记录报告生成信息
            Object basicStatsObj = report.get("basicStatistics");
            if (basicStatsObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> basicStats = (Map<String, Object>) basicStatsObj;
                Object countValue = basicStats.getOrDefault("totalCount", 0L);
                Long totalCount = (countValue instanceof Long) ? (Long) countValue : 0L;
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                log.info("昨日异常分析报告生成完成，总异常数：{}, 报告时间：{}", 
                         totalCount, sdf.format(startTime));
            }
            
            // 这里可以扩展报告通知功能，如发送邮件、短信等
            // notifyReportReady(report);
            
        } catch (Exception e) {
            log.error("生成异常分析报告失败", e);
        }
    }

    /**
     * 生成周报
     */
    public void generateWeeklyExceptionReport() {
        if (!enableReport) {
            log.info("异常报告功能已禁用");
            return;
        }

        try {
            log.info("开始生成周异常分析报告");
            
            // 计算上周的开始和结束时间
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -7);
            Date lastWeek = cal.getTime();
            
            // 获取上周开始时间（周一）
            Calendar startCal = Calendar.getInstance();
            startCal.setTime(lastWeek);
            int dayOfWeek = startCal.get(Calendar.DAY_OF_WEEK);
            int daysToSubtract = dayOfWeek == 1 ? 6 : dayOfWeek - 2; // 周日为1
            startCal.add(Calendar.DAY_OF_MONTH, -daysToSubtract);
            startCal.set(Calendar.HOUR_OF_DAY, 0);
            startCal.set(Calendar.MINUTE, 0);
            startCal.set(Calendar.SECOND, 0);
            startCal.set(Calendar.MILLISECOND, 0);
            Date startTime = startCal.getTime();
            
            // 获取上周结束时间（周日）
            Calendar endCal = Calendar.getInstance();
            endCal.setTime(startTime);
            endCal.add(Calendar.DAY_OF_MONTH, 6);
            endCal.set(Calendar.HOUR_OF_DAY, 23);
            endCal.set(Calendar.MINUTE, 59);
            endCal.set(Calendar.SECOND, 59);
            endCal.set(Calendar.MILLISECOND, 999);
            Date endTime = endCal.getTime();
            
            // 生成所有租户的报告
            Map<String, Object> report = exceptionAggregationService.generateExceptionReport(null, startTime, endTime);
            
            // 记录报告生成信息
            Object basicStatsObj = report.get("basicStatistics");
            if (basicStatsObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> basicStats = (Map<String, Object>) basicStatsObj;
                Object countValue = basicStats.getOrDefault("totalCount", 0L);
                Long totalCount = (countValue instanceof Long) ? (Long) countValue : 0L;
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                log.info("周异常分析报告生成完成，总异常数：{}, 报告周期：{} 至 {}", 
                         totalCount, 
                         sdf.format(startTime),
                         sdf.format(endTime));
            }
            
            // 这里可以扩展报告通知功能
            // notifyWeeklyReport(report);
            
        } catch (Exception e) {
            log.error("生成周异常分析报告失败", e);
        }
    }
}
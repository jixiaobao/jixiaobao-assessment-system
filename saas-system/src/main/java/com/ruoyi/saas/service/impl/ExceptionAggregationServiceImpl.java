package com.ruoyi.saas.service.impl;

import java.util.Calendar;
import com.ruoyi.saas.domain.ExceptionRecord;
import com.ruoyi.saas.mapper.ExceptionRecordMapper;
import com.ruoyi.saas.service.ExceptionAggregationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 异常聚合分析服务实现类
 * 用于记录、分析和聚合租户级异常信息
 */
@Service
public class ExceptionAggregationServiceImpl implements ExceptionAggregationService {

    private static final Logger log = LoggerFactory.getLogger(ExceptionAggregationServiceImpl.class);

    @Autowired
    private ExceptionRecordMapper exceptionRecordMapper;

    // 内存缓存，用于短期聚合统计，提高性能
    private final Map<String, ConcurrentHashMap<String, Integer>> exceptionTypeCountCache = new ConcurrentHashMap<>();
    
    // 缓存上次清理时间
    private volatile long lastCacheCleanupTime = System.currentTimeMillis();
    
    // 缓存清理间隔（毫秒）
    private static final long CACHE_CLEANUP_INTERVAL = 60 * 60 * 1000; // 1小时

    /**
     * 记录异常信息
     * 使用异步处理避免影响主业务流程
     */
    @Async
    @Override
    public void recordException(Exception ex, HttpServletRequest request, String tenantId) {
        // 检查并清理缓存
        checkAndCleanupCache();
        try {
            ExceptionRecord record = new ExceptionRecord();
            record.setTenantId(tenantId);
            record.setExceptionType(ex.getClass().getName());
            record.setExceptionMessage(ex.getMessage());
            record.setStackTrace(getStackTrace(ex));
            record.setRequestUrl(request.getRequestURI());
            record.setRequestMethod(request.getMethod());
            record.setRequestParams(getRequestParams(request));
            record.setClientIp(getClientIp(request));
            record.setUserAgent(request.getHeader("User-Agent"));
            record.setOccurTime(new Date());
            record.setProcessed(false);

            // 保存到数据库
            exceptionRecordMapper.insertExceptionRecord(record);

            // 更新内存缓存统计
            updateExceptionTypeCountCache(tenantId, ex.getClass().getName());

            // 记录日志
            log.info("异常记录已保存: 租户[{}], 类型[{}], 消息[{}]", 
                     tenantId, ex.getClass().getSimpleName(), ex.getMessage());

        } catch (Exception e) {
            // 确保异常记录功能本身的故障不会影响主业务
            log.error("记录异常信息失败", e);
        }
    }

    /**
     * 获取异常统计数据
     */
    @Override
    public Map<String, Object> getExceptionStatistics(String tenantId, Date startTime, Date endTime) {
        Map<String, Object> statistics = new HashMap<>();

        // 从数据库获取统计数据
        Map<String, Object> dbStats = exceptionRecordMapper.selectExceptionStatistics(tenantId, startTime, endTime);
        if (dbStats != null) {
            statistics.putAll(dbStats);
        }

        // 添加时间范围信息
        statistics.put("startTime", startTime);
        statistics.put("endTime", endTime);
        statistics.put("tenantId", tenantId);

        // 获取异常类型分布
        List<Map<String, Object>> typeDistribution = exceptionRecordMapper.selectExceptionTypeDistribution(tenantId, startTime, endTime);
        statistics.put("typeDistribution", typeDistribution);

        return statistics;
    }

    /**
     * 获取异常趋势数据
     */
    @Override
    public List<Map<String, Object>> getExceptionTrend(String tenantId, int days) {
        return exceptionRecordMapper.selectExceptionTrend(tenantId, days);
    }

    /**
     * 获取异常详情列表
     */
    @Override
    public List<ExceptionRecord> getExceptionRecords(String tenantId, String exceptionType, 
                                                   Date startTime, Date endTime, 
                                                   int pageNum, int pageSize) {
        ExceptionRecord query = new ExceptionRecord();
        query.setTenantId(tenantId);
        query.setExceptionType(exceptionType);
        // 设置正确的时间字段
        query.setOccurTime(startTime); // 使用occurTime作为异常发生时间
        // 结束时间可以不设置，或者根据实际字段名调整
        // 实际项目中应该进行分页计算
        return exceptionRecordMapper.selectExceptionRecordList(query);
    }

    /**
     * 生成异常分析报告
     */
    @Override
    public Map<String, Object> generateExceptionReport(String tenantId, Date startTime, Date endTime) {
        Map<String, Object> report = new HashMap<>();

        // 获取基本统计数据
        report.put("basicStatistics", getExceptionStatistics(tenantId, startTime, endTime));

        // 获取趋势数据（默认7天）
        int trendDays = Math.min(7, (int) ((endTime.getTime() - startTime.getTime()) / (1000 * 60 * 60 * 24)));
        report.put("trendData", getExceptionTrend(tenantId, trendDays));

        // 获取Top 10 异常类型
        if (report.containsKey("basicStatistics") && report.get("basicStatistics") instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> basicStats = (Map<String, Object>) report.get("basicStatistics");
            List<Map<String, Object>> typeDistribution = null;
            if (basicStats.containsKey("typeDistribution") && basicStats.get("typeDistribution") instanceof List) {
                @SuppressWarnings("unchecked")
                List<? extends Map<String, Object>> tempList = (List<? extends Map<String, Object>>) basicStats.get("typeDistribution");
                typeDistribution = new ArrayList<>(tempList);
            }
            if (typeDistribution != null && !typeDistribution.isEmpty()) {
                // 只取前10个
                List<Map<String, Object>> topExceptions = typeDistribution.subList(0, Math.min(10, typeDistribution.size()));
                report.put("topExceptions", topExceptions);
            }
        }

        // 分析建议
        report.put("analysisSuggestions", generateAnalysisSuggestions(report));

        // 报告生成时间
        report.put("generateTime", new Date());

        return report;
    }

    /**
     * 清理过期的异常记录
     * 删除超过指定天数的异常记录，避免数据无限增长
     */
    @Override
    public void cleanupOldRecords(int days) {
        if (days <= 0) {
            log.warn("清理过期异常记录失败：天数参数必须大于0");
            return;
        }
        
        try {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -days);
            Date expireTime = cal.getTime();
            
            // 执行清理操作
            int deletedCount = exceptionRecordMapper.deleteOldExceptionRecords(expireTime);
            
            log.info("清理过期异常记录成功，删除了 {} 条记录，清理时间点：{}", deletedCount, expireTime);
            
            // 如果删除了大量记录，可以触发缓存清理
            if (deletedCount > 1000) {
                checkAndCleanupCache();
                log.info("因删除大量记录，触发缓存清理");
            }
        } catch (Exception e) {
            log.error("清理过期异常记录失败", e);
        }
    }

    /**
     * 获取异常堆栈信息
     */
    private String getStackTrace(Exception ex) {
        try (StringWriter sw = new StringWriter();
             PrintWriter pw = new PrintWriter(sw)) {
            ex.printStackTrace(pw);
            String stackTrace = sw.toString();
            // 限制堆栈大小，避免占用过多存储空间
            return stackTrace.length() > 10000 ? stackTrace.substring(0, 10000) + "..." : stackTrace;
        } catch (IOException e) {
            return "获取堆栈信息失败: " + e.getMessage();
        }
    }

    /**
     * 获取请求参数
     */
    private String getRequestParams(HttpServletRequest request) {
        try {
            Map<String, String[]> parameterMap = request.getParameterMap();
            StringBuilder params = new StringBuilder();
            for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                // 屏蔽敏感参数
                String paramName = entry.getKey();
                if (isSensitiveParam(paramName)) {
                    params.append(paramName).append("=***&amp;");
                } else {
                    params.append(paramName).append("=[");
                    String[] values = entry.getValue();
                    for (int i = 0; i < values.length; i++) {
                        params.append(values[i]);
                        if (i < values.length - 1) {
                            params.append(",");
                        }
                    }
                    params.append("]&amp;");
                }
            }
            if (params.length() > 0) {
                params.setLength(params.length() - 5); // 移除最后的 "&amp;"
            }
            // 限制参数长度
            return params.toString().length() > 1000 ? params.substring(0, 1000) + "..." : params.toString();
        } catch (Exception e) {
            return "获取请求参数失败";
        }
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 对于多个代理的情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 更新异常类型计数缓存
     */
    private void updateExceptionTypeCountCache(String tenantId, String exceptionType) {
        exceptionTypeCountCache.computeIfAbsent(tenantId, k -> new ConcurrentHashMap<>())
                              .compute(exceptionType, (k, v) -> v == null ? 1 : v + 1);
    }

    /**
     * 检查并清理缓存
     * 使用双重检查锁定模式确保线程安全
     */
    private void checkAndCleanupCache() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastCacheCleanupTime > CACHE_CLEANUP_INTERVAL) {
            synchronized (this) {
                if (currentTime - lastCacheCleanupTime > CACHE_CLEANUP_INTERVAL) {
                    try {
                        // 创建新的缓存对象，让旧缓存被垃圾回收
                        Map<String, ConcurrentHashMap<String, Integer>> newCache = new ConcurrentHashMap<>();
                        
                        // 保留最近的租户数据（这里简化处理，实际可以有更复杂的保留策略）
                        int retainedTenants = 10; // 保留最近10个租户的数据
                        int count = 0;
                        for (Map.Entry<String, ConcurrentHashMap<String, Integer>> entry : exceptionTypeCountCache.entrySet()) {
                            if (count < retainedTenants) {
                                newCache.put(entry.getKey(), entry.getValue());
                                count++;
                            }
                        }
                        
                        // 替换缓存
                        exceptionTypeCountCache.clear();
                        exceptionTypeCountCache.putAll(newCache);
                        
                        lastCacheCleanupTime = currentTime;
                        log.info("已清理异常类型计数缓存，保留了 {} 个租户的数据", newCache.size());
                    } catch (Exception e) {
                        log.error("清理异常类型计数缓存失败", e);
                    }
                }
            }
        }
    }

    /**
     * 检查是否为敏感参数
     */
    private boolean isSensitiveParam(String paramName) {
        String lowerName = paramName.toLowerCase();
        return lowerName.contains("password") || lowerName.contains("pwd") 
               || lowerName.contains("token") || lowerName.contains("secret")
               || lowerName.contains("key") || lowerName.contains("密码")
               || lowerName.contains("密钥") || lowerName.contains("令牌");
    }

    /**
     * 生成分析建议
     */
    private List<String> generateAnalysisSuggestions(Map<String, Object> report) {
        List<String> suggestions = new ArrayList<>();

        try {
            if (report.containsKey("basicStatistics") && report.get("basicStatistics") instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> stats = (Map<String, Object>) report.get("basicStatistics");
                
                // 基于异常数量的建议
                Object countObj = stats.get("totalCount");
                Long totalCount = countObj instanceof Long ? (Long) countObj : 0L;
                if (totalCount > 100) {
                    suggestions.add("异常数量较多，建议优先检查系统稳定性");
                }

                // 基于异常类型分布的建议
                List<Map<String, Object>> typeDistribution = null;
                if (stats.containsKey("typeDistribution") && stats.get("typeDistribution") instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<? extends Map<String, Object>> tempList = (List<? extends Map<String, Object>>) stats.get("typeDistribution");
                    typeDistribution = new ArrayList<>(tempList);
                }
                if (typeDistribution != null && !typeDistribution.isEmpty()) {
                    Map<String, Object> topException = typeDistribution.get(0);
                    String exceptionType = topException.containsKey("exceptionType") ? topException.get("exceptionType").toString() : "";
                    Object countObj2 = topException.get("count");
                    Long count = countObj2 instanceof Long ? (Long) countObj2 : 0L;

                    // 根据不同类型的异常给出建议
                    if (exceptionType.contains("NullPointerException")) {
                        suggestions.add("空指针异常较多，建议检查代码中的空值处理");
                    } else if (exceptionType.contains("SQL")) {
                        suggestions.add("数据库异常较多，建议检查SQL语句和数据库连接");
                    } else if (exceptionType.contains("OutOfMemory")) {
                        suggestions.add("内存溢出异常，建议检查内存配置和资源释放");
                    }

                    // 如果某类异常占比超过50%
                    if (totalCount > 0 && (count * 100 / totalCount) > 50) {
                        suggestions.add("某类异常占比过高，建议重点排查该类问题");
                    }
                }
            }

            // 默认建议
            if (suggestions.isEmpty()) {
                suggestions.add("系统运行正常，建议定期检查异常日志");
            }

        } catch (Exception e) {
            log.error("生成分析建议失败", e);
            suggestions.add("无法生成详细分析建议，请手动检查异常日志");
        }

        return suggestions;
    }
}
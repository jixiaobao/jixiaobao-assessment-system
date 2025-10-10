package com.ruoyi.saas.monitoring.model;

import lombok.Data;
import java.util.HashMap;
import java.util.Map;

/**
 * 业务关键指标类
 * 显示租户的业务KPI数据
 * 
 * @author ruoyi
 */
@Data
public class BusinessKpi {
    private long totalUsers;        // 总用户数
    private long activeUsers;       // 活跃用户数
    private long dailyNewUsers;     // 今日新增用户
    private long dataRecords;       // 数据记录总数
    private long transactionCount;  // 事务处理数
    private double conversionRate;  // 转化率(%)
    private Map<String, Object> customKpis; // 自定义KPI指标
    
    public BusinessKpi() {
    }
    
    /**
     * 添加自定义KPI指标
     */
    public void addCustomKpi(String kpiName, Object value) {
        if (customKpis == null) {
            customKpis = new HashMap<>();
        }
        customKpis.put(kpiName, value);
    }
    
    public void setNewUsersToday(long newUsersToday) {
        this.dailyNewUsers = newUsersToday;
    }
    
    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }
    
    public void setActiveUsers(long activeUsers) {
        this.activeUsers = activeUsers;
    }
}
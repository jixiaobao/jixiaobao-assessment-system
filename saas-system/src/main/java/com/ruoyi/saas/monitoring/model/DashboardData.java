package com.ruoyi.saas.monitoring.model;

import lombok.Data;
import org.springframework.data.domain.Page;

/**
 * 仪表盘数据类
 * 用于返回租户自监控仪表盘的数据
 * 
 * @author ruoyi
 */
@Data
public class DashboardData {
    private ResourceOverview resourceOverview;   // 资源使用概览
    private ApiStatistics apiStatistics;         // API调用统计
    private Page<Alert> recentAlerts;            // 最近告警列表
    private BusinessKpi businessKpi;             // 业务关键指标
    private long activeUsers;                    // 当前活跃用户数
    private double systemLoad;                   // 系统负载
    
    public DashboardData() {
    }
    
    public DashboardData(ResourceOverview resourceOverview, ApiStatistics apiStatistics, 
                        Page<Alert> recentAlerts, BusinessKpi businessKpi) {
        this.resourceOverview = resourceOverview;
        this.apiStatistics = apiStatistics;
        this.recentAlerts = recentAlerts;
        this.businessKpi = businessKpi;
    }
    
    public void setBusinessKpi(BusinessKpi businessKpi) {
        this.businessKpi = businessKpi;
    }
    
    public void setApiStatistics(ApiStatistics apiStatistics) {
        this.apiStatistics = apiStatistics;
    }
    
    public void setRecentAlerts(Page<Alert> recentAlerts) {
        this.recentAlerts = recentAlerts;
    }
    
    public void setResourceOverview(ResourceOverview resourceOverview) {
        this.resourceOverview = resourceOverview;
    }
}
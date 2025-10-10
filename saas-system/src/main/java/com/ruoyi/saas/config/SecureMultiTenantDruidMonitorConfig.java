package com.ruoyi.saas.config;

import com.ruoyi.saas.datasource.TenantAwareStatViewServlet;
import com.ruoyi.saas.datasource.TenantWebStatFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 安全的多租户Druid监控配置类
 * 注册Druid监控Servlet和过滤器，支持多租户环境下的数据源监控
 * 
 * @author ruoyi
 */
@Configuration
@ConditionalOnExpression("${spring.saas.enabled:true} && ${spring.saas.monitor-enabled:true}")
public class SecureMultiTenantDruidMonitorConfig {



    /**
     * 注册租户感知的Druid监控Servlet
     * 提供多租户隔离的连接池监控视图
     * 
     * @return ServletRegistrationBean
     */
    @Bean
    public ServletRegistrationBean<TenantAwareStatViewServlet> druidStatViewServlet() {
        TenantAwareStatViewServlet tenantAwareServlet = new TenantAwareStatViewServlet();
        ServletRegistrationBean<TenantAwareStatViewServlet> registrationBean = 
            new ServletRegistrationBean<>(tenantAwareServlet, "/druid/*");
        
        // 设置监控页面的访问参数
        registrationBean.addInitParameter("loginUsername", "admin"); // 监控页面登录用户名
        registrationBean.addInitParameter("loginPassword", "admin"); // 监控页面登录密码
        registrationBean.addInitParameter("allow", ""); // 允许所有访问，生产环境建议设置具体IP
        registrationBean.addInitParameter("deny", ""); // 禁止访问的IP
        registrationBean.addInitParameter("resetEnable", "false"); // 禁用重置功能
        
        return registrationBean;
    }
    
    /**
     * 注册租户感知的Druid监控过滤器
     * 为多租户环境提供隔离的Web-JDBC关联监控
     * 
     * @return FilterRegistrationBean
     */
    @Bean
    public FilterRegistrationBean<TenantWebStatFilter> druidWebStatFilter() {
        TenantWebStatFilter tenantWebStatFilter = new TenantWebStatFilter();
        FilterRegistrationBean<TenantWebStatFilter> registrationBean = 
            new FilterRegistrationBean<>(tenantWebStatFilter);
        
        // 设置过滤器拦截路径
        registrationBean.addUrlPatterns("/*");
        
        // 设置排除监控的路径
        registrationBean.addInitParameter("exclusions", "*.js,*.gif,*.jpg,*.png,*.css,*.ico,/druid/*");
        
        // 设置会话监控
        registrationBean.addInitParameter("sessionStatEnable", "true");
        
        // 设置用户监控
        registrationBean.addInitParameter("profileEnable", "true");
        
        // 添加租户ID作为会话属性
        registrationBean.addInitParameter("principalSessionName", "current_monitor_tenant_id");
        
        return registrationBean;
    }
}
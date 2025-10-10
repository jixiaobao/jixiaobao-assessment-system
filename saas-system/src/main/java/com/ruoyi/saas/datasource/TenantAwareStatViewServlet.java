package com.ruoyi.saas.datasource;

import com.alibaba.druid.support.http.StatViewServlet;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.service.TenantDataSourceService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 租户感知的Druid监控Servlet
 * 为多租户环境提供隔离的连接池监控视图
 * 
 * @author ruoyi
 */
public class TenantAwareStatViewServlet extends StatViewServlet {

    private static final Logger log = LoggerFactory.getLogger(TenantAwareStatViewServlet.class);
    
    // 租户ID到数据源名称的映射缓存
    private final Map<String, String> tenantDataSourceNameCache = new ConcurrentHashMap<>();
    
    @Autowired
    private TenantDataSourceService tenantDataSourceService;
    
    /**
     * 重写服务方法，添加租户上下文信息
     */
    @Override
    public void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 从请求参数或会话中获取租户ID
        String tenantId = request.getParameter("tenantId");
        if (StringUtils.isNotEmpty(tenantId)) {
            // 设置租户上下文
            TenantContextHolder.setTenantId(tenantId);
            log.debug("监控页面切换到租户: {}", tenantId);
        }
        
        try {
            // 添加租户信息到请求属性中，供JSP页面使用
            String currentTenantId = TenantContextHolder.getTenantId();
            if (currentTenantId == null) {
                currentTenantId = "master";
            }
            request.setAttribute("currentTenantId", currentTenantId);
            request.setAttribute("availableTenants", tenantDataSourceService.loadTenantDataSources().keySet());
            
            // 如果是数据源列表请求，进行租户过滤
            if ("datasourceList.json".equals(request.getRequestURI().substring(request.getRequestURI().lastIndexOf("/") + 1))) {
                handleDatasourceListWithTenantFilter(request, response);
                return;
            }
            
            // 正常处理其他请求
            super.service(request, response);
        } finally {
            // 清理租户上下文（如果是临时设置的）
            if (StringUtils.isNotEmpty(tenantId)) {
                TenantContextHolder.clearTenantId();
            }
        }
    }
    
    /**
     * 处理数据源列表请求，根据当前租户进行过滤
     */
    private void handleDatasourceListWithTenantFilter(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String currentTenantId = TenantContextHolder.getTenantId();
        if (currentTenantId == null) {
            currentTenantId = "master";
        }
        
        // 构建租户特定的响应
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("[");
        
        // 获取当前租户的数据源
        String dataSourceName = getTenantDataSourceName(currentTenantId);
        if (StringUtils.isNotEmpty(dataSourceName)) {
            jsonBuilder.append("{\"name\":\"").append(dataSourceName).append("\",\"url\":\"jdbc:mysql://localhost:3306/ry-vue_")
                      .append(currentTenantId).append("\",\"username\":\"root\"}");
        }
        
        jsonBuilder.append("]");
        
        // 设置响应头和内容
        response.setContentType("application/json;charset=utf-8");
        try (PrintWriter writer = response.getWriter()) {
            writer.write(jsonBuilder.toString());
        }
        
        log.debug("返回租户 {} 的数据源监控列表", currentTenantId);
    }
    
    /**
     * 获取租户对应的数据源名称
     */
    private String getTenantDataSourceName(String tenantId) {
        return tenantDataSourceNameCache.computeIfAbsent(tenantId, id -> {
            // 这里可以根据实际情况构建数据源名称
            return "druidDataSource_" + id;
        });
    }
}
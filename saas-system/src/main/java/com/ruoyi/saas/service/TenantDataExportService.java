package com.ruoyi.saas.service;

import com.ruoyi.saas.compliance.ExportTask;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 租户数据导出服务接口
 * 定义数据导出相关功能
 */
public interface TenantDataExportService {

    /**
     * 导出数据
     * @param tenantId 租户ID
     * @param dataType 数据类型
     * @param requestParams 请求参数
     * @param request HTTP请求
     * @return 导出任务
     */
    ExportTask exportData(String tenantId, String dataType, Map<String, Object> requestParams, HttpServletRequest request);

    /**
     * 批量导出数据（大数据量处理）
     * @param tenantId 租户ID
     * @param dataType 数据类型
     * @param requestParams 请求参数
     * @param request HTTP请求
     * @return 任务ID
     */
    String batchExportData(String tenantId, String dataType, Map<String, Object> requestParams, HttpServletRequest request);

    /**
     * 查询导出任务状态
     * @param requestId 请求ID
     * @return 导出任务
     */
    ExportTask getExportTaskStatus(String requestId);
}
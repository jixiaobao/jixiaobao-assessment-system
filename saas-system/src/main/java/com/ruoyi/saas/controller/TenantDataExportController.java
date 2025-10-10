package com.ruoyi.saas.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.saas.compliance.ExportTask;
import com.ruoyi.saas.config.TenantDataExportConfig;
import com.ruoyi.saas.compliance.ExportStatus;
import com.ruoyi.saas.service.TenantDataExportService;
import com.ruoyi.common.utils.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * 租户数据导出控制器
 * 提供数据导出相关的API接口
 */
@RestController
@RequestMapping("/saas/export")
public class TenantDataExportController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(TenantDataExportController.class);

    @Autowired
    private TenantDataExportService exportService;

    @Autowired
    private TenantDataExportConfig exportConfig;

    @Value("${saas.export.base-path:./export}")
    private String baseExportPath;

    /**
     * 导出数据
     * @param dataType 数据类型
     * @param params 查询参数
     * @param request HTTP请求
     * @return 导出任务信息
     */
    @PreAuthorize("hasRole('TENANT_ADMIN') or hasPermi('saas:export:data')")
    @Log(title = "租户数据导出", businessType = BusinessType.EXPORT)
    @PostMapping("/data")
    public AjaxResult exportData(@RequestParam String dataType,
                                @RequestBody Map<String, Object> params,
                                HttpServletRequest request) {
        try {
            // 获取当前租户ID
            // 临时解决方案，使用用户ID作为租户ID标识
            String tenantId = String.valueOf(SecurityUtils.getUserId());
            
            // 验证参数
            if (params == null) {
                params = new HashMap<>();
            }
            
            // 记录请求
            logger.info("租户[{}]请求导出数据，类型：{}", tenantId, dataType);
            
            // 执行导出
            ExportTask task = exportService.exportData(tenantId, dataType, params, request);
            
            // 返回任务信息
            return AjaxResult.success().put("task", task);
        } catch (Exception e) {
            logger.error("数据导出失败", e);
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 批量导出数据（大数据量）
     * @param dataType 数据类型
     * @param params 查询参数
     * @param request HTTP请求
     * @return 任务ID
     */
    @PreAuthorize("hasRole('TENANT_ADMIN') or hasPermi('saas:export:batch')")
    @Log(title = "租户批量数据导出", businessType = BusinessType.EXPORT)
    @PostMapping("/batch")
    public AjaxResult batchExportData(@RequestParam String dataType,
                                     @RequestBody Map<String, Object> params,
                                     HttpServletRequest request) {
        try {
            // 获取当前租户ID
            // 临时解决方案，使用用户ID作为租户ID标识
            String tenantId = String.valueOf(SecurityUtils.getUserId());
            
            // 执行批量导出
            String taskId = exportService.batchExportData(tenantId, dataType, params, request);
            
            // 返回任务ID
            return AjaxResult.success()
                    .put("taskId", taskId)
                    .put("message", "批量导出任务已提交，请稍后查询状态");
        } catch (Exception e) {
            logger.error("批量数据导出失败", e);
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 查询导出任务状态
     * @param requestId 请求ID
     * @return 任务状态
     */
    @PreAuthorize("hasRole('TENANT_ADMIN') or hasPermi('saas:export:status')")
    @GetMapping("/status/{requestId}")
    public AjaxResult getExportStatus(@PathVariable String requestId) {
        try {
            ExportTask task = exportService.getExportTaskStatus(requestId);
            if (task == null) {
                return AjaxResult.error("任务不存在");
            }
            
            // 验证租户权限（只能查看自己的任务）
            // 临时解决方案，使用用户ID作为租户ID标识
            String currentTenantId = String.valueOf(SecurityUtils.getUserId());
            if (!task.getTenantId().equals(currentTenantId) && !SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
                return AjaxResult.error("无权限查看此任务");
            }
            
            return AjaxResult.success().put("task", task);
        } catch (Exception e) {
            logger.error("查询导出状态失败", e);
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 下载导出文件
     * @param requestId 请求ID
     * @param response HTTP响应
     */
    @PreAuthorize("hasRole('TENANT_ADMIN') or hasPermi('saas:export:download')")
    @GetMapping("/download/{requestId}")
    public void downloadExportFile(@PathVariable String requestId,
                                 HttpServletResponse response) {
        try {
            // 获取任务信息
            ExportTask task = exportService.getExportTaskStatus(requestId);
            if (task == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("导出任务不存在");
                return;
            }
            
            // 验证租户权限
            // 临时解决方案，使用用户ID作为租户ID标识
            String currentTenantId = String.valueOf(SecurityUtils.getUserId());
            if (!task.getTenantId().equals(currentTenantId) && !SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("无权限下载此文件");
                return;
            }
            
            // 检查任务状态
            if (task.getStatus() != ExportStatus.COMPLETED) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("导出任务未完成，无法下载");
                return;
            }
            
            // 构建文件路径
            String fileName = "export_" + requestId + ".json";
            File file = new File(baseExportPath, fileName);
            
            if (!file.exists() || !file.isFile()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("导出文件不存在");
                return;
            }
            
            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setContentLength((int) file.length());
            response.setHeader("Content-Disposition", "attachment; filename=" + 
                              URLEncoder.encode("tenant_export_" + task.getTenantId() + ".json", "UTF-8"));
            
            // 写入响应
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
                os.flush();
            }
            
            logger.info("租户[{}]下载导出文件成功，请求ID：{}", task.getTenantId(), requestId);
        } catch (IOException e) {
            logger.error("文件下载失败", e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("文件下载失败：" + e.getMessage());
            } catch (IOException ex) {
                logger.error("响应写入失败", ex);
            }
        } catch (Exception e) {
            logger.error("下载导出文件异常", e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("服务器内部错误");
            } catch (IOException ex) {
                logger.error("响应写入失败", ex);
            }
        }
    }

    /**
     * 获取导出配置信息
     * @return 配置信息
     */
    @PreAuthorize("hasRole('TENANT_ADMIN') or hasPermi('saas:export:config')")
    @GetMapping("/config")
    public AjaxResult getExportConfig() {
        try {
            Map<String, Object> config = new HashMap<>();
            config.put("maxExportCount", exportConfig.getMaxExportCount());
            config.put("maxFileSizeMB", exportConfig.getMaxFileSizeMB());
            config.put("maxConcurrentTasks", exportConfig.getMaxConcurrentTasksPerTenant());
            config.put("fileExpireHours", exportConfig.getFileExpireHours());
            return AjaxResult.success().put("config", config);
        } catch (Exception e) {
            logger.error("获取导出配置失败", e);
            return AjaxResult.error(e.getMessage());
        }
    }
}
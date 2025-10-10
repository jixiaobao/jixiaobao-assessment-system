package com.ruoyi.saas.service.impl;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.UUID;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.saas.compliance.DataExportRepository;
import com.ruoyi.saas.compliance.ExportStatus;
import com.ruoyi.saas.compliance.ExportTask;
import com.ruoyi.saas.config.TenantDataExportConfig;
import com.ruoyi.saas.domain.export.ExportAuditLog;
import com.ruoyi.saas.mapper.ExportAuditLogMapper;
import com.ruoyi.saas.service.TenantDataExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 租户数据导出服务实现
 * 包含数据导出控制、权限管理、日志记录和数据量限制
 */
@Service
public class TenantDataExportServiceImpl implements TenantDataExportService {

    private static final Logger logger = LoggerFactory.getLogger(TenantDataExportServiceImpl.class);

    @Autowired
    private DataExportRepository dataExportRepository;

    @Autowired
    private ExportAuditLogMapper exportAuditLogMapper;

    @Autowired
    private ThreadPoolTaskExecutor exportTaskExecutor;

    @Autowired
    private TenantDataExportConfig exportConfig;

    @Value("${saas.export.base-path:./export}")
    private String baseExportPath;

    /**
     * 导出数据
     * @param tenantId 租户ID
     * @param dataType 数据类型
     * @param requestParams 请求参数
     * @param request HTTP请求
     * @return 导出任务
     */
    @Transactional
    @Override
    public ExportTask exportData(String tenantId, String dataType, Map<String, Object> requestParams, HttpServletRequest request) {
        // 1. 记录导出审计日志（开始）
        ExportAuditLog auditLog = createAuditLog(tenantId, dataType, requestParams, request);
        auditLog.setSuccess(false); // 初始状态为失败
        exportAuditLogMapper.insert(auditLog);

        try {
            // 2. 权限验证
            if (!hasExportPermission(tenantId, dataType)) {
                throw new SecurityException("无权限导出此类数据");
            }
            
            // 3. 导出限制检查
            checkExportLimits(tenantId, "NORMAL");

            // 4. 数据量预估和限制检查
            long estimatedCount = estimateDataCount(tenantId, dataType, requestParams);
            if (estimatedCount > exportConfig.getMaxExportCount()) {
                // 大数据量异步处理
                logger.warn("租户[{}]导出数据量[{}]超过阈值，将异步处理", tenantId, estimatedCount);
                throw new RuntimeException("数据量过大，请使用批量导出功能");
            }

            // 4. 创建导出任务
            ExportTask task = new ExportTask();
            task.setTenantId(tenantId);
            task.setStatus(ExportStatus.PENDING);
            task.setCreatedAt(LocalDateTime.now());
            task.setRequestId(UUID.fastUUID().toString());
            task.setExportType(dataType);
            dataExportRepository.insert(task);

            // 5. 异步执行导出
            exportTaskExecutor.execute(() -> {
                try {
                    // 更新任务状态为进行中
                    task.setStatus(ExportStatus.IN_PROGRESS);
                    dataExportRepository.updateById(task);

                    // 执行数据导出（这里是示例，实际需要根据数据类型实现具体导出逻辑）
                    Map<String, Object> exportData = collectData(tenantId, dataType, requestParams);
                    String downloadUrl = generateExportFile(exportData, task.getRequestId());

                    // 更新任务状态为完成
                    task.setStatus(ExportStatus.COMPLETED);
                    task.setDownloadUrl(downloadUrl);
                    task.setCompletedAt(LocalDateTime.now());
                    task.setDataCount(Long.valueOf(estimatedCount));
                    dataExportRepository.updateById(task);

                    // 更新审计日志为成功
                    auditLog.setSuccess(true);
                    auditLog.setExportCount(estimatedCount);
                    exportAuditLogMapper.updateById(auditLog);

                    logger.info("租户[{}]数据导出成功，导出数量：{}", tenantId, estimatedCount);
                } catch (Exception e) {
                    // 记录失败信息
                    task.setStatus(ExportStatus.FAILED);
                    task.setErrorMessage(e.getMessage());
                    dataExportRepository.updateById(task);

                    // 更新审计日志
                    auditLog.setError(e.getMessage());
                    exportAuditLogMapper.updateById(auditLog);

                    logger.error("租户[{}]数据导出失败", tenantId, e);
                }
            });

            return task;
        } catch (Exception e) {
            // 更新审计日志为失败
            auditLog.setError(e.getMessage());
            exportAuditLogMapper.updateById(auditLog);
            throw e;
        }
    }

    /**
     * 处理大数据量导出请求
     * @param tenantId 租户ID
     * @param dataType 数据类型
     * @param requestParams 请求参数
     * @param request HTTP请求
     * @return 异步任务ID
     */
    @Override
    public String batchExportData(String tenantId, String dataType, Map<String, Object> requestParams, HttpServletRequest request) {
        // 记录导出审计日志
        ExportAuditLog auditLog = createAuditLog(tenantId, "BATCH_" + dataType, requestParams, request);
        auditLog.setSuccess(false);
        exportAuditLogMapper.insert(auditLog);

        try {
            // 权限验证
            if (!hasExportPermission(tenantId, dataType)) {
                throw new SecurityException("无权限导出此类数据");
            }
            
            // 导出限制检查
            checkExportLimits(tenantId, "BATCH");
            
            // 批量导出需要更严格的权限检查
            if (!SecurityUtils.hasRole("TENANT_ADMIN")) {
                throw new SecurityException("批量导出需要租户管理员权限");
            }

            // 数据量预估
            long estimatedCount = estimateDataCount(tenantId, dataType, requestParams);
            auditLog.setExportCount(estimatedCount);

            // 创建批量导出任务
            ExportTask task = new ExportTask();
            task.setTenantId(tenantId);
            task.setStatus(ExportStatus.PENDING);
            task.setCreatedAt(LocalDateTime.now());
            task.setRequestId(UUID.fastUUID().toString());
            task.setExportType("BATCH_" + dataType);
            task.setDataCount(Long.valueOf(estimatedCount));
            dataExportRepository.insert(task);

            // 异步执行批量导出（使用单独的线程池或队列）
            exportTaskExecutor.execute(() -> {
                try {
                    // 实现批量导出逻辑
                    // ...
                    task.setStatus(ExportStatus.COMPLETED);
                    task.setCompletedAt(LocalDateTime.now());
                    dataExportRepository.updateById(task);

                    // 更新审计日志
                    auditLog.setSuccess(true);
                    exportAuditLogMapper.updateById(auditLog);
                } catch (Exception e) {
                    task.setStatus(ExportStatus.FAILED);
                    task.setErrorMessage(e.getMessage());
                    dataExportRepository.updateById(task);

                    auditLog.setError(e.getMessage());
                    exportAuditLogMapper.updateById(auditLog);
                }
            });

            return task.getRequestId();
        } catch (Exception e) {
            auditLog.setError(e.getMessage());
            exportAuditLogMapper.updateById(auditLog);
            throw e;
        }
    }

    /**
     * 查询导出任务状态
     * @param requestId 请求ID
     * @return 导出任务
     */
    @Override
    public ExportTask getExportTaskStatus(String requestId) {
        return dataExportRepository.selectByRequestId(requestId);
    }

    /**
     * 权限验证
     * @param tenantId 租户ID
     * @param dataType 数据类型
     * @return 是否有权限
     */
    private boolean hasExportPermission(String tenantId, String dataType) {
        // 获取当前用户ID作为临时租户ID
        String currentTenantId = String.valueOf(SecurityUtils.getUserId());
        // 租户只能导出自己的数据
        if (!StringUtils.equals(tenantId, currentTenantId)) {
            // 管理员可以导出所有租户数据
            return SecurityUtils.isAdmin(SecurityUtils.getUserId());
        }
        // 检查用户是否有导出权限
        return SecurityUtils.hasPermi("saas:export:data") || 
               SecurityUtils.hasPermi("saas:export:batch") || 
               SecurityUtils.hasRole("TENANT_ADMIN");
    }
    
    // CSV conversion methods removed as they are not being used
    
    /**
     * 检查导出限制
     * @param tenantId 租户ID
     * @param exportType 导出类型（NORMAL或BATCH）
     */
    private void checkExportLimits(String tenantId, String exportType) {
        // 1. 检查并发任务限制
        List<ExportTask> runningTasks = dataExportRepository.selectByTenantIdAndStatus(
            tenantId, ExportStatus.IN_PROGRESS);
            
        if (runningTasks.size() >= exportConfig.getMaxConcurrentTasksPerTenant()) {
            throw new RuntimeException("当前导出任务过多，请稍后再试。同时最多允许 " + 
                                      exportConfig.getMaxConcurrentTasksPerTenant() + " 个并发导出任务");
        }
        
        // 2. 检查导出频率限制
        if (exportConfig.getRateLimitMinutes() > 0 && exportConfig.getRateLimitCount() > 0) {
            // 计算时间范围
            LocalDateTime startTime = LocalDateTime.now().minusMinutes(exportConfig.getRateLimitMinutes());
            LocalDateTime endTime = LocalDateTime.now();
            
            // 使用现有的selectExportStatistics方法来获取统计数据
            List<ExportAuditLog> recentExports = exportAuditLogMapper.selectExportStatistics(
                Long.valueOf(tenantId), startTime, endTime);
            
            int recentExportCount = recentExports != null ? recentExports.size() : 0;
            
            if (recentExportCount >= exportConfig.getRateLimitCount()) {
                throw new RuntimeException("导出频率过高，请在 " + exportConfig.getRateLimitMinutes() + 
                                          " 分钟后再试。每 " + exportConfig.getRateLimitMinutes() + 
                                          " 分钟最多允许 " + exportConfig.getRateLimitCount() + " 次导出");
            }
        }
        
        // 3. 批量导出的特殊限制
        if ("BATCH".equals(exportType)) {
            // 可以添加批量导出的特殊限制
            logger.info("租户[{}]通过批量导出限制检查", tenantId);
        }
    }

    /**
     * 估计数据量
     * @param tenantId 租户ID
     * @param dataType 数据类型
     * @param params 查询参数
     * @return 估计的数据量
     */
    private long estimateDataCount(String tenantId, String dataType, Map<String, Object> params) {
        // 根据不同数据类型实现数据量估计
        // 实现实际的数据量统计逻辑，根据dataType调用不同的数据查询方法
        if (StringUtils.isEmpty(dataType)) {
            throw new IllegalArgumentException("数据类型不能为空");
        }
        
        // 统计当前查询的数据量
        // 这里使用模拟数据，实际实现应查询数据库
        switch (dataType) {
            case "user":
                return 500; // 示例：用户数据
            case "order":
                return 5000; // 示例：订单数据
            case "product":
                return 2000; // 示例：产品数据
            default:
                return 1000; // 默认数据量
        }
    }

    /**
     * 收集数据
     * @param tenantId 租户ID
     * @param dataType 数据类型
     * @param params 查询参数
     * @return 导出数据
     */
    private Map<String, Object> collectData(String tenantId, String dataType, Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 根据数据类型收集相应的数据
            // 实现实际的数据收集逻辑，根据dataType调用不同的数据查询方法
            result.put("tenantId", tenantId);
            result.put("dataType", dataType);
            result.put("timestamp", LocalDateTime.now().toString());
            result.put("params", params);
            result.put("status", "success");
            
            // 将导出数据转换为CSV格式
            // 这里模拟数据收集，实际应查询数据库获取真实数据
            result.put("message", "数据收集成功");
        } catch (Exception e) {
            logger.error("收集数据失败，租户ID: {}, 数据类型: {}", tenantId, dataType, e);
            result.put("status", "error");
            result.put("message", "数据收集失败: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * 生成导出文件
     * @param data 导出数据
     * @param requestId 请求ID
     * @return 下载链接
     */
    private String generateExportFile(Map<String, Object> data, String requestId) {
        // 创建导出目录
        File exportDir = new File(baseExportPath);
        if (!exportDir.exists()) {
            boolean created = exportDir.mkdirs();
            if (!created) {
                throw new RuntimeException("无法创建导出目录: " + baseExportPath);
            }
        }
        
        // 生成文件名
        String fileName = "export_" + requestId + ".json";
        File exportFile = new File(exportDir, fileName);
        
        // 写入文件
        try (FileOutputStream fos = new FileOutputStream(exportFile)) {
            // 实际实现应该使用JSON库进行序列化，这里简化处理
            String jsonData = mapToString(data);
            byte[] dataBytes = jsonData.getBytes("UTF-8");
            
            // 检查文件大小限制
            long fileSizeBytes = dataBytes.length;
            long maxFileSizeBytes = (long) exportConfig.getMaxFileSizeMB() * 1024 * 1024;
            if (fileSizeBytes > maxFileSizeBytes) {
                throw new RuntimeException("导出文件大小超出限制: " + 
                                          fileSizeBytes + " > " + maxFileSizeBytes + " bytes");
            }
            
            fos.write(dataBytes);
            fos.flush();
            
            logger.info("导出文件生成成功，请求ID: {}, 文件大小: {} bytes", requestId, fileSizeBytes);
        } catch (IOException e) {
            logger.error("生成导出文件失败，请求ID: {}", requestId, e);
            throw new RuntimeException("生成导出文件失败", e);
        }
        
        // 返回下载链接
        return "/saas/export/download/" + requestId;
    }

    /**
     * 创建审计日志
     * @param tenantId 租户ID
     * @param dataType 数据类型
     * @param params 请求参数
     * @param request HTTP请求
     * @return 审计日志
     */
    private ExportAuditLog createAuditLog(String tenantId, String dataType, Map<String, Object> params, HttpServletRequest request) {
        ExportAuditLog log = new ExportAuditLog();
        log.setTenantId(Long.valueOf(tenantId));
        log.setUserId(SecurityUtils.getUserId());
        log.setOperationType("EXPORT_DATA");
        log.setDataType(dataType);
        log.setRequestParams(mapToString(params));
        // 从请求头获取IP地址
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (StringUtils.isEmpty(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (StringUtils.isEmpty(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StringUtils.isEmpty(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        log.setIpAddress(ipAddress);
        log.setUserAgent(request.getHeader("User-Agent"));
        log.setCreatedAt(LocalDateTime.now());
        return log;
    }

    /**
     * Map转换为String (JSON格式)
     */
    private String mapToString(Map<String, Object> map) {
        if (map == null) {
            return "{}";
        }
        
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            first = false;
            
            // 确保键被正确转义，处理所有特殊字符
            String key = entry.getKey();
            // 使用escapeJsonString方法确保所有特殊字符都被正确转义
            String escapedKey = escapeJsonString(key);
            // 确保键用双引号包围
            sb.append('"').append(escapedKey).append('"').append(":");
            
            // 处理值，区分字符串和其他类型
            Object value = entry.getValue();
            if (value == null) {
                sb.append("null");
            } else if (value instanceof String) {
                String strValue = escapeJsonString(value.toString());
                sb.append('"').append(strValue).append('"');
            } else if (value instanceof Number || value instanceof Boolean) {
                sb.append(value.toString());
            } else if (value instanceof Map<?, ?>) {
                // 递归处理嵌套的Map，并进行类型安全检查
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> nestedMap = (Map<String, Object>) value;
                    sb.append(mapToString(nestedMap));
                } catch (ClassCastException e) {
                    // 如果类型转换失败，记录错误并将Map转换为字符串
                    logger.error("嵌套Map类型转换失败: {}", e.getMessage());
                    sb.append('"').append(escapeJsonString(value.toString())).append('"');
                }
            } else if (value instanceof List) {
                // 处理列表类型
                sb.append("[");
                List<?> list = (List<?>) value;
                boolean listFirst = true;
                for (Object item : list) {
                    if (!listFirst) {
                        sb.append(", ");
                    }
                    listFirst = false;
                    if (item == null) {
                        sb.append("null");
                    } else if (item instanceof String) {
                        sb.append('"').append(escapeJsonString(item.toString())).append('"');
                    } else if (item instanceof Number || item instanceof Boolean) {
                        sb.append(item.toString());
                    } else if (item instanceof Map<?, ?>) {
                        // 递归处理列表中的Map，并进行类型安全检查
                        try {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> nestedMap = (Map<String, Object>) item;
                            sb.append(mapToString(nestedMap));
                        } catch (ClassCastException e) {
                            // 如果类型转换失败，记录错误并将Map转换为字符串
                            logger.error("列表中嵌套Map类型转换失败: {}", e.getMessage());
                            sb.append('"').append(escapeJsonString(item.toString())).append('"');
                        }
                    } else {
                        // 其他类型转为字符串并转义
                        sb.append('"').append(escapeJsonString(item.toString())).append('"');
                    }
                }
                sb.append("]");
            } else {
                // 对于其他类型，转换为字符串并转义
                String strValue = escapeJsonString(value.toString());
                sb.append('"').append(strValue).append('"');
            }
        }
        
        sb.append("}");
        return sb.toString();
    }
    
    /**
     * 转义JSON字符串中的特殊字符
     * 确保所有特殊字符都被正确转义，特别是在Map键中出现的特殊字符
     */
    private String escapeJsonString(String input) {
        if (input == null) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder(input.length() * 2); // 预分配空间以提高性能
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            switch (ch) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\"':
                    sb.append("\\\"");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '/':
                    // 转义斜杠，避免在某些JSON解析器中出现问题
                    sb.append("\\/");
                    break;
                case 0x2028: // 行分隔符
                    sb.append("\\u2028");
                    break;
                case 0x2029: // 段落分隔符
                    sb.append("\\u2029");
                    break;
                default:
                    if (ch < 32) {
                        // 控制字符，使用Unicode转义
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else if (ch > 127) {
                        // 对于所有非ASCII字符，使用Unicode转义确保正确处理
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        // 普通ASCII字符直接添加
                        sb.append(ch);
                    }
                    break;
            }
        }
        return sb.toString();
    }
}
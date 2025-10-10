package com.ruoyi.saas.deployment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 验证结果类
 * 收集所有检查项的结果，生成综合报告
 * 
 * @author ruoyi
 */
public class ValidationResult {
    
    private static final Logger log = LoggerFactory.getLogger(ValidationResult.class);
    
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<CheckResult> checkResults = new ArrayList<>();
    private List<String> errorMessages = new ArrayList<>();
    
    public ValidationResult() {
        this.startTime = LocalDateTime.now();
    }
    
    /**
     * 添加检查结果
     * @param result 检查结果
     */
    public void addCheckResult(CheckResult result) {
        checkResults.add(result);
    }
    
    /**
     * 添加错误信息
     * @param checkName 检查名称
     * @param errorMessage 错误消息
     */
    public void addError(String checkName, String errorMessage) {
        String fullError = checkName + ": " + errorMessage;
        errorMessages.add(fullError);
        
        // 创建失败的检查结果
        CheckResult failedResult = CheckResult.failed(fullError);
        failedResult.setCheckName(checkName);
        checkResults.add(failedResult);
    }
    
    /**
     * 完成验证，设置结束时间
     */
    public void finish() {
        this.endTime = LocalDateTime.now();
    }
    
    /**
     * 获取总检查数
     */
    public int getTotalChecks() {
        return checkResults.size();
    }
    
    /**
     * 获取通过检查数
     */
    public int getPassedChecks() {
        return (int) checkResults.stream().filter(CheckResult::isPassed).count();
    }
    
    /**
     * 获取失败检查数
     */
    public int getFailedChecks() {
        return (int) checkResults.stream().filter(r -> !r.isPassed()).count();
    }
    
    /**
     * 检查是否全部通过
     */
    public boolean isAllPassed() {
        return checkResults.stream().allMatch(CheckResult::isPassed) && errorMessages.isEmpty();
    }
    
    /**
     * 获取所有检查结果
     */
    public List<CheckResult> getCheckResults() {
        return new ArrayList<>(checkResults);
    }
    
    /**
     * 获取所有错误信息
     */
    public List<String> getErrorMessages() {
        return new ArrayList<>(errorMessages);
    }
    
    /**
     * 获取失败检查数（适配方法）
     */
    public int getFailedCount() {
        return getFailedChecks();
    }
    
    /**
     * 获取通过检查数（适配方法）
     */
    public int getPassedCount() {
        return getPassedChecks();
    }
    
    /**
     * 获取总执行时间（毫秒）
     */
    public long getTotalExecutionTime() {
        if (endTime != null) {
            return java.time.Duration.between(startTime, endTime).toMillis();
        }
        return java.time.Duration.between(startTime, java.time.LocalDateTime.now()).toMillis();
    }
    
    /**
     * 获取错误信息列表（适配方法）
     */
    public List<String> getErrors() {
        return getErrorMessages();
    }
    
    /**
     * 生成文本报告（适配方法）
     */
    public String generateTextReport() {
        return generateReport();
    }
    
    /**
     * 生成格式化的报告
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        
        report.append("====================== 部署前检查报告 ======================\n");
        report.append("开始时间: " + startTime + "\n");
        report.append("结束时间: " + endTime + "\n");
        report.append("\n检查摘要:\n");
        report.append("  总检查项: " + getTotalChecks() + "\n");
        report.append("  通过项:   " + getPassedChecks() + "\n");
        report.append("  失败项:   " + getFailedChecks() + "\n");
        report.append("  总体验证: " + (isAllPassed() ? "通过 ✅" : "失败 ❌") + "\n");
        
        report.append("\n详细检查结果:\n");
        for (CheckResult result : checkResults) {
            report.append("- " + result.getCheckName() + ": " + 
                          (result.isPassed() ? "通过 ✅" : "失败 ❌") + "\n");
            report.append("  消息: " + result.getMessage() + "\n");
            report.append("  执行时间: " + result.getExecutionTimeMs() + "ms\n");
        }
        
        if (!errorMessages.isEmpty()) {
            report.append("\n错误详情:\n");
            for (String error : errorMessages) {
                report.append("- " + error + "\n");
            }
        }
        
        report.append("===========================================================\n");
        
        return report.toString();
    }
    
    /**
     * 生成HTML格式的报告
     */
    public String generateHtmlReport() {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"zh-CN\">\n");
        html.append("<head>\n");
        html.append("    <meta charset=\"UTF-8\">\n");
        html.append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("    <title>部署前检查报告</title>\n");
        html.append("    <style>\n");
        html.append("        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; line-height: 1.6; color: #333; margin: 0; padding: 20px; background-color: #f5f5f5; }\n");
        html.append("        .container { max-width: 900px; margin: 0 auto; background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }\n");
        html.append("        .header { background-color: #2c3e50; color: white; padding: 30px; border-radius: 8px; margin-bottom: 20px; text-align: center; }\n");
        html.append("        .header h1 { margin: 0 0 10px 0; }\n");
        html.append("        .summary { background-color: #f8f9fa; padding: 20px; border-radius: 8px; margin-bottom: 20px; }\n");
        html.append("        .passed { color: #27ae60; }\n");
        html.append("        .failed { color: #e74c3c; }\n");
        html.append("        table { width: 100%; border-collapse: collapse; margin-top: 20px; }\n");
        html.append("        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }\n");
        html.append("        th { background-color: #f2f2f2; }\n");
        html.append("        tr:nth-child(even) { background-color: #f9f9f9; }\n");
        html.append("        .status-badge { padding: 4px 8px; border-radius: 4px; font-size: 12px; }\n");
        html.append("        .status-passed { background-color: #d5f5e3; color: #27ae60; }\n");
        html.append("        .status-failed { background-color: #fadbd8; color: #e74c3c; }\n");
        html.append("        .recommendation { margin-top: 30px; padding: 20px; border-radius: 8px; }\n");
        html.append("        .recommendation-success { background-color: #d4edda; border-left: 4px solid #28a745; }\n");
        html.append("        .recommendation-danger { background-color: #f8d7da; border-left: 4px solid #dc3545; }\n");
        html.append("        .recommendation-warning { background-color: #fff3cd; border-left: 4px solid #ffc107; }\n");
        html.append("        .errors-section { margin-top: 30px; }\n");
        html.append("        .error-item { padding: 10px; margin: 5px 0; background-color: #f8d7da; border-left: 4px solid #dc3545; border-radius: 4px; }\n");
        html.append("    </style>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        html.append("    <div class=\"container\">\n");
        html.append("    <div class=\"header\">\n");
        html.append("        <h1>部署前检查报告</h1>\n");
        html.append("        <p>开始时间: " + startTime + "</p>\n");
        html.append("        <p>结束时间: " + endTime + "</p>\n");
        html.append("        <p>验证时长: " + getTotalExecutionTime() + "ms</p>\n");
        html.append("    </div>\n");
        html.append("    <div class=\"summary\">\n");
        html.append("        <h2>检查摘要</h2>\n");
        html.append("        <p>总检查项: <strong>" + getTotalChecks() + "</strong></p>\n");
        html.append("        <p>通过项: <strong class=\"passed\">" + getPassedChecks() + "</strong></p>\n");
        html.append("        <p>失败项: <strong class=\"failed\">" + getFailedChecks() + "</strong></p>\n");
        html.append("        <p>通过率: <strong>" + String.format("%.1f", (getTotalChecks() > 0 ? (double)getPassedChecks() / getTotalChecks() * 100 : 0)) + "%</strong></p>\n");
        html.append("        <p>总体验证: <strong class=\"" + (isAllPassed() ? "passed" : "failed") + "\">" + 
                     (isAllPassed() ? "通过 ✅" : "失败 ❌") + "</strong></p>\n");
        html.append("    </div>\n");
        html.append("    <h2>详细检查结果</h2>\n");
        html.append("    <table>\n");
        html.append("        <thead>\n");
        html.append("            <tr>\n");
        html.append("                <th>检查项</th>\n");
        html.append("                <th>状态</th>\n");
        html.append("                <th>消息</th>\n");
        html.append("                <th>执行时间</th>\n");
        html.append("            </tr>\n");
        html.append("        </thead>\n");
        html.append("        <tbody>\n");
        
        for (CheckResult result : checkResults) {
            html.append("            <tr>\n");
            html.append("                <td>" + result.getCheckName() + "</td>\n");
            html.append("                <td><span class=\"status-badge status-" + 
                         (result.isPassed() ? "passed" : "failed") + ">" + 
                         (result.isPassed() ? "通过" : "失败") + "</span></td>\n");
            html.append("                <td>" + result.getMessage() + "</td>\n");
            html.append("                <td>" + result.getExecutionTimeMs() + "ms</td>\n");
            html.append("            </tr>\n");
        }
        
        html.append("        </tbody>\n");
        html.append("    </table>\n");
        
        // 错误详情部分
        if (!errorMessages.isEmpty()) {
            html.append("    <div class=\"errors-section\">\n");
            html.append("        <h2>错误详情</h2>\n");
            for (String error : errorMessages) {
                html.append("        <div class=\"error-item\">" + error + "</div>\n");
            }
            html.append("    </div>\n");
        }
        
        // 部署建议部分
        html.append("    <div class=\"recommendation\">\n");
        html.append("        <h2>部署建议</h2>\n");
        
        if (isAllPassed()) {
            html.append("        <div class=\"recommendation-success\">\n");
            html.append("            <strong>✅ 系统环境已准备就绪，可以进行部署。</strong>\n");
            html.append("        </div>\n");
        } else {
            int criticalErrors = (int) errorMessages.stream().filter(e -> e.contains("严重") || e.contains("Critical")).count();
            
            if (criticalErrors > 0) {
                html.append("        <div class=\"recommendation-danger\">\n");
                html.append("            <strong>❌ 发现严重问题，请在解决所有关键问题后再部署。</strong>\n");
                html.append("        </div>\n");
            } else {
                html.append("        <div class=\"recommendation-warning\">\n");
                html.append("            <strong>⚠️  发现一些非关键问题，建议在部署前解决这些问题。</strong>\n");
                html.append("        </div>\n");
            }
        }
        html.append("    </div>\n");
        html.append("    </div>\n");
        html.append("</body>\n");
        html.append("</html>");
        
        return html.toString();
    }
    
    /**
     * 导出报告到文件
     * 
     * @param filePath 文件路径
     * @param isHtml 是否导出为HTML格式
     * @return 是否导出成功
     */
    public boolean exportReport(String filePath, boolean isHtml) {
        try {
            // 确保验证已完成
            if (endTime == null) {
                finish();
            }
            
            String reportContent = isHtml ? generateHtmlReport() : generateReport();
            
            // 确保目录存在
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            try (FileWriter writer = new FileWriter(filePath)) {
                writer.write(reportContent);
                writer.flush();
            }
            
            log.info("验证报告已导出到: {}", filePath);
            return true;
        } catch (IOException e) {
            log.error("导出验证报告失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 转换为部署验证记录器的验证报告
     * 
     * @return 验证报告
     */
    public DeploymentValidationRecorder.ValidationReport toValidationReport() {
        // 确保验证已完成
        if (endTime == null) {
            finish();
        }
        
        List<DeploymentValidationRecorder.ValidationEntry> entries = new ArrayList<>();
        List<DeploymentValidationRecorder.ValidationIssue> issues = new ArrayList<>();
        
        // 转换检查结果
        for (CheckResult result : checkResults) {
            String category = "部署前检查";
            String name = result.getCheckName() != null ? result.getCheckName() : "验证项";
            entries.add(new DeploymentValidationRecorder.ValidationEntry(
                    category, name, result.isPassed(), result.getMessage(), java.sql.Timestamp.valueOf(startTime)));
            
            // 转换失败结果为问题
            if (!result.isPassed()) {
                issues.add(new DeploymentValidationRecorder.ValidationIssue(
                        category, name, result.getMessage(), 
                        DeploymentValidationRecorder.Severity.MEDIUM, java.sql.Timestamp.valueOf(startTime)));
            }
        }
        
        // 转换错误为问题
        for (String error : errorMessages) {
            issues.add(new DeploymentValidationRecorder.ValidationIssue(
                    "部署前检查", "检查异常", error, 
                    DeploymentValidationRecorder.Severity.HIGH, java.sql.Timestamp.valueOf(startTime)));
        }
        
        return new DeploymentValidationRecorder.ValidationReport(
                entries, issues, 
                java.sql.Timestamp.valueOf(startTime), 
                java.sql.Timestamp.valueOf(endTime));
    }
    
    /**
     * 按类别获取检查结果
     * 
     * @return 按类别分组的检查结果
     */
    public Map<String, List<CheckResult>> getResultsByCategory() {
        return checkResults.stream()
                .collect(Collectors.groupingBy(r -> {
                    String checkName = r.getCheckName();
                    return checkName != null ? checkName : "未分类";
                }));
    }
    
    /**
     * 获取验证的通过率
     * 
     * @return 通过率百分比
     */
    public double getPassRate() {
        if (getTotalChecks() == 0) {
            return 0.0;
        }
        return (double) getPassedChecks() / getTotalChecks() * 100;
    }
}
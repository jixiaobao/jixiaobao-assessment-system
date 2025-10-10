package com.ruoyi.saas.deployment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 部署验证结果记录器
 * 用于记录和管理部署验证过程中的所有检查结果
 * 
 * @author ruoyi
 */
@Component
public class DeploymentValidationRecorder {

    private static final Logger log = LoggerFactory.getLogger(DeploymentValidationRecorder.class);
    
    // 验证结果存储
    private final Map<String, ValidationEntry> validationResults = new ConcurrentHashMap<>();
    
    // 验证问题列表
    private final List<ValidationIssue> issues = Collections.synchronizedList(new ArrayList<>());
    
    // 验证开始时间
    private Date startTime;
    
    // 验证结束时间
    private Date endTime;
    
    /**
     * 开始验证记录
     */
    public void startRecording() {
        startTime = new Date();
        validationResults.clear();
        issues.clear();
        log.info("开始记录部署验证结果");
    }
    
    /**
     * 记录验证结果
     * 
     * @param category 验证类别
     * @param name 验证项名称
     * @param passed 是否通过
     * @param message 验证消息
     */
    public void recordResult(String category, String name, boolean passed, String message) {
        String key = category + ":" + name;
        ValidationEntry entry = new ValidationEntry(category, name, passed, message, new Date());
        validationResults.put(key, entry);
        
        if (!passed) {
            ValidationIssue issue = new ValidationIssue(category, name, message, new Date());
            issues.add(issue);
            log.error("验证失败: [{}] {}", name, message);
        } else {
            log.info("验证通过: [{}] {}", name, message);
        }
    }
    
    /**
     * 记录验证问题
     * 
     * @param category 问题类别
     * @param component 相关组件
     * @param description 问题描述
     * @param severity 严重程度
     */
    public void recordIssue(String category, String component, String description, Severity severity) {
        ValidationIssue issue = new ValidationIssue(category, component, description, severity, new Date());
        issues.add(issue);
        log.error("记录问题: [{}] {} (严重程度: {})", component, description, severity);
    }
    
    /**
     * 结束验证记录
     */
    public void endRecording() {
        endTime = new Date();
        log.info("部署验证记录结束，总计验证项: {}, 失败项: {}", 
                validationResults.size(), issues.size());
    }
    
    /**
     * 生成验证报告
     * 
     * @return 验证报告
     */
    public ValidationReport generateReport() {
        return new ValidationReport(
                new ArrayList<>(validationResults.values()),
                new ArrayList<>(issues),
                startTime,
                endTime
        );
    }
    
    /**
     * 导出验证报告为文本文件
     * 
     * @param filePath 文件路径
     * @return 是否成功导出
     */
    public boolean exportReportToFile(String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            ValidationReport report = generateReport();
            writer.write(report.generateTextReport());
            writer.flush();
            log.info("验证报告已导出到: {}", filePath);
            return true;
        } catch (IOException e) {
            log.error("导出验证报告失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 导出验证报告为HTML文件
     * 
     * @param filePath 文件路径
     * @return 是否成功导出
     */
    public boolean exportHtmlReportToFile(String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            ValidationReport report = generateReport();
            writer.write(report.generateHtmlReport());
            writer.flush();
            log.info("HTML验证报告已导出到: {}", filePath);
            return true;
        } catch (IOException e) {
            log.error("导出HTML验证报告失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 获取验证统计信息
     * 
     * @return 验证统计信息
     */
    public ValidationStatistics getStatistics() {
        int total = validationResults.size();
        int passed = (int) validationResults.values().stream()
                .filter(ValidationEntry::isPassed)
                .count();
        int failed = total - passed;
        int issueCount = issues.size();
        
        // 按严重程度统计问题
        Map<Severity, Integer> severityCount = new EnumMap<>(Severity.class);
        for (ValidationIssue issue : issues) {
            severityCount.put(issue.getSeverity(), 
                    severityCount.getOrDefault(issue.getSeverity(), 0) + 1);
        }
        
        return new ValidationStatistics(total, passed, failed, issueCount, severityCount);
    }
    
    /**
     * 验证严重程度枚举
     */
    public enum Severity {
        CRITICAL, HIGH, MEDIUM, LOW, INFO
    }
    
    /**
     * 验证条目
     */
    public static class ValidationEntry {
        private final String category;
        private final String name;
        private final boolean passed;
        private final String message;
        private final Date timestamp;
        
        public ValidationEntry(String category, String name, boolean passed, String message, Date timestamp) {
            this.category = category;
            this.name = name;
            this.passed = passed;
            this.message = message;
            this.timestamp = timestamp;
        }
        
        public String getCategory() { return category; }
        public String getName() { return name; }
        public boolean isPassed() { return passed; }
        public String getMessage() { return message; }
        public Date getTimestamp() { return timestamp; }
    }
    
    /**
     * 验证问题
     */
    public static class ValidationIssue {
        private final String category;
        private final String component;
        private final String description;
        private final Severity severity;
        private final Date timestamp;
        private String resolution;
        private Date resolvedTime;
        private String resolver;
        
        public ValidationIssue(String category, String component, String description, Date timestamp) {
            this(category, component, description, Severity.MEDIUM, timestamp);
        }
        
        public ValidationIssue(String category, String component, String description, Severity severity, Date timestamp) {
            this.category = category;
            this.component = component;
            this.description = description;
            this.severity = severity;
            this.timestamp = timestamp;
        }
        
        public String getCategory() { return category; }
        public String getComponent() { return component; }
        public String getDescription() { return description; }
        public Severity getSeverity() { return severity; }
        public Date getTimestamp() { return timestamp; }
        public String getResolution() { return resolution; }
        public Date getResolvedTime() { return resolvedTime; }
        public String getResolver() { return resolver; }
        
        public void resolve(String resolution, String resolver) {
            this.resolution = resolution;
            this.resolver = resolver;
            this.resolvedTime = new Date();
        }
        
        public boolean isResolved() {
            return resolvedTime != null;
        }
    }
    
    /**
     * 验证统计信息
     */
    public static class ValidationStatistics {
        private final int totalChecks;
        private final int passedChecks;
        private final int failedChecks;
        private final int totalIssues;
        private final Map<Severity, Integer> severityCounts;
        
        public ValidationStatistics(int totalChecks, int passedChecks, int failedChecks, int totalIssues, Map<Severity, Integer> severityCounts) {
            this.totalChecks = totalChecks;
            this.passedChecks = passedChecks;
            this.failedChecks = failedChecks;
            this.totalIssues = totalIssues;
            this.severityCounts = severityCounts;
        }
        
        public int getTotalChecks() { return totalChecks; }
        public int getPassedChecks() { return passedChecks; }
        public int getFailedChecks() { return failedChecks; }
        public int getTotalIssues() { return totalIssues; }
        public Map<Severity, Integer> getSeverityCounts() { return severityCounts; }
        
        public double getPassRate() {
            return totalChecks > 0 ? (double) passedChecks / totalChecks * 100 : 0;
        }
    }
    
    /**
     * 验证报告
     */
    public static class ValidationReport {
        private final List<ValidationEntry> entries;
        private final List<ValidationIssue> issues;
        private final Date startTime;
        private final Date endTime;
        
        public ValidationReport(List<ValidationEntry> entries, List<ValidationIssue> issues, Date startTime, Date endTime) {
            this.entries = entries;
            this.issues = issues;
            this.startTime = startTime;
            this.endTime = endTime;
        }
        
        /**
         * 生成文本格式报告
         */
        public String generateTextReport() {
            StringBuilder report = new StringBuilder();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            report.append("=====================================================\n");
            report.append("           SaaS系统部署验证报告           \n");
            report.append("=====================================================\n");
            report.append(String.format("开始时间: %s\n", dateFormat.format(startTime)));
            report.append(String.format("结束时间: %s\n", dateFormat.format(endTime)));
            report.append(String.format("验证时长: %d 秒\n", (endTime.getTime() - startTime.getTime()) / 1000));
            report.append("\n");
            
            // 统计信息
            int total = entries.size();
            int passed = (int) entries.stream().filter(ValidationEntry::isPassed).count();
            int failed = total - passed;
            
            report.append("验证统计:\n");
            report.append(String.format("总验证项: %d\n", total));
            report.append(String.format("通过项数: %d\n", passed));
            report.append(String.format("失败项数: %d\n", failed));
            report.append(String.format("通过率: %.1f%%\n", (double) passed / total * 100));
            report.append("\n");
            
            // 验证详情
            report.append("验证详情:\n");
            report.append("-----------------------------------------------------\n");
            
            // 按类别分组
            Map<String, List<ValidationEntry>> categoryMap = new LinkedHashMap<>();
            for (ValidationEntry entry : entries) {
                categoryMap.computeIfAbsent(entry.getCategory(), k -> new ArrayList<>()).add(entry);
            }
            
            for (Map.Entry<String, List<ValidationEntry>> category : categoryMap.entrySet()) {
                report.append(String.format("[类别] %s\n", category.getKey()));
                for (ValidationEntry entry : category.getValue()) {
                    String status = entry.isPassed() ? "✅ 通过" : "❌ 失败";
                    report.append(String.format("  %s - %s: %s\n", 
                            status, entry.getName(), entry.getMessage()));
                }
                report.append("\n");
            }
            
            // 问题列表
            if (!issues.isEmpty()) {
                report.append("发现问题:\n");
                report.append("-----------------------------------------------------\n");
                for (ValidationIssue issue : issues) {
                    report.append(String.format("[严重程度] %s\n", issue.getSeverity()));
                    report.append(String.format("[组件] %s\n", issue.getComponent()));
                    report.append(String.format("[描述] %s\n", issue.getDescription()));
                    report.append(String.format("[时间] %s\n", dateFormat.format(issue.getTimestamp())));
                    if (issue.isResolved()) {
                        report.append(String.format("[已解决] %s 由 %s 解决\n", 
                                dateFormat.format(issue.getResolvedTime()), issue.getResolver()));
                        report.append(String.format("[解决方案] %s\n", issue.getResolution()));
                    }
                    report.append("\n");
                }
            }
            
            // 部署建议
            report.append("部署建议:\n");
            report.append("-----------------------------------------------------\n");
            if (failed == 0) {
                report.append("✅ 所有验证项通过，系统可以部署。\n");
            } else {
                int criticalCount = (int) issues.stream()
                        .filter(issue -> issue.getSeverity() == Severity.CRITICAL)
                        .count();
                
                if (criticalCount > 0) {
                    report.append("❌ 发现严重问题，请在解决所有关键问题后再部署。\n");
                } else {
                    report.append("⚠️  发现一些非关键问题，建议在部署前解决这些问题。\n");
                }
            }
            
            report.append("=====================================================\n");
            
            return report.toString();
        }
        
        /**
         * 生成HTML格式报告
         */
        public String generateHtmlReport() {
            StringBuilder report = new StringBuilder();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            report.append("<!DOCTYPE html>");
            report.append("<html lang=\"zh-CN\">");
            report.append("<head>");
            report.append("<meta charset=\"UTF-8\">");
            report.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
            report.append("<title>SaaS系统部署验证报告</title>");
            report.append("<style>");
            report.append("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f5f5f5; }");
            report.append(".container { max-width: 1200px; margin: 0 auto; background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }");
            report.append(".header { text-align: center; margin-bottom: 30px; padding-bottom: 20px; border-bottom: 2px solid #eaeaea; }");
            report.append(".header h1 { color: #333; margin: 0; }");
            report.append(".header-info { margin-top: 10px; color: #666; }");
            report.append(".summary { margin-bottom: 30px; }");
            report.append(".summary h2 { color: #444; border-bottom: 1px solid #ddd; padding-bottom: 10px; }");
            report.append(".summary-table { width: 100%; border-collapse: collapse; margin-top: 15px; }");
            report.append(".summary-table th { background-color: #f8f9fa; padding: 12px; text-align: left; border: 1px solid #ddd; }");
            report.append(".summary-table td { padding: 12px; border: 1px solid #ddd; }");
            report.append(".check-details { margin-bottom: 30px; }");
            report.append(".check-details h2 { color: #444; border-bottom: 1px solid #ddd; padding-bottom: 10px; }");
            report.append(".category { margin-bottom: 20px; }");
            report.append(".category h3 { color: #555; margin-bottom: 10px; }");
            report.append(".check-item { padding: 10px; margin-bottom: 8px; border-radius: 4px; border-left: 4px solid #ddd; }");
            report.append(".check-passed { background-color: #f0fff0; border-left-color: #28a745; }");
            report.append(".check-failed { background-color: #fff0f0; border-left-color: #dc3545; }");
            report.append(".issues { margin-bottom: 30px; }");
            report.append(".issues h2 { color: #444; border-bottom: 1px solid #ddd; padding-bottom: 10px; }");
            report.append(".issue-item { padding: 15px; margin-bottom: 15px; border-radius: 4px; background-color: #fff5f5; border-left: 4px solid #dc3545; }");
            report.append(".issue-critical { border-left-color: #dc3545; }");
            report.append(".issue-high { border-left-color: #fd7e14; }");
            report.append(".issue-medium { border-left-color: #ffc107; }");
            report.append(".issue-low { border-left-color: #17a2b8; }");
            report.append(".issue-info { border-left-color: #6c757d; }");
            report.append(".issue-header { display: flex; justify-content: space-between; align-items: center; }");
            report.append(".issue-severity { font-weight: bold; padding: 2px 8px; border-radius: 12px; font-size: 12px; }");
            report.append(".severity-critical { background-color: #dc3545; color: white; }");
            report.append(".severity-high { background-color: #fd7e14; color: white; }");
            report.append(".severity-medium { background-color: #ffc107; color: #333; }");
            report.append(".severity-low { background-color: #17a2b8; color: white; }");
            report.append(".severity-info { background-color: #6c757d; color: white; }");
            report.append(".issue-component { font-weight: bold; }");
            report.append(".issue-description { margin: 10px 0; }");
            report.append(".issue-time { color: #666; font-size: 12px; }");
            report.append(".recommendation { margin-bottom: 20px; }");
            report.append(".recommendation h2 { color: #444; border-bottom: 1px solid #ddd; padding-bottom: 10px; }");
            report.append(".recommendation-content { padding: 15px; border-radius: 4px; }");
            report.append(".recommendation-success { background-color: #f0fff0; border-left: 4px solid #28a745; }");
            report.append(".recommendation-warning { background-color: #fff3cd; border-left: 4px solid #ffc107; }");
            report.append(".recommendation-danger { background-color: #f8d7da; border-left: 4px solid #dc3545; }");
            report.append("</style>");
            report.append("</head>");
            report.append("<body>");
            report.append("<div class=\"container\">");
            
            // 报告头部
            report.append("<div class=\"header\">");
            report.append("<h1>SaaS系统部署验证报告</h1>");
            report.append("<div class=\"header-info\">");
            report.append(String.format("开始时间: %s | 结束时间: %s | 验证时长: %d 秒", 
                    dateFormat.format(startTime), 
                    dateFormat.format(endTime), 
                    (endTime.getTime() - startTime.getTime()) / 1000));
            report.append("</div>");
            report.append("</div>");
            
            // 统计信息
            int total = entries.size();
            int passed = (int) entries.stream().filter(ValidationEntry::isPassed).count();
            int failed = total - passed;
            
            report.append("<div class=\"summary\">");
            report.append("<h2>验证统计</h2>");
            report.append("<table class=\"summary-table\">");
            report.append("<tr><th>总验证项</th><th>通过项数</th><th>失败项数</th><th>通过率</th></tr>");
            report.append(String.format("<tr><td>%d</td><td>%d</td><td>%d</td><td>%.1f%%</td></tr>", 
                    total, passed, failed, (double) passed / total * 100));
            report.append("</table>");
            report.append("</div>");
            
            // 验证详情
            report.append("<div class=\"check-details\">");
            report.append("<h2>验证详情</h2>");
            
            // 按类别分组
            Map<String, List<ValidationEntry>> categoryMap = new LinkedHashMap<>();
            for (ValidationEntry entry : entries) {
                categoryMap.computeIfAbsent(entry.getCategory(), k -> new ArrayList<>()).add(entry);
            }
            
            for (Map.Entry<String, List<ValidationEntry>> category : categoryMap.entrySet()) {
                report.append(String.format("<div class=\"category\">"));
                report.append(String.format("<h3>%s</h3>", category.getKey()));
                
                for (ValidationEntry entry : category.getValue()) {
                    String cssClass = entry.isPassed() ? "check-passed" : "check-failed";
                    String status = entry.isPassed() ? "✅ 通过" : "❌ 失败";
                    
                    report.append(String.format("<div class=\"check-item %s\">", cssClass));
                    report.append(String.format("<strong>%s - %s</strong>: %s", 
                            status, entry.getName(), entry.getMessage()));
                    report.append("</div>");
                }
                
                report.append("</div>");
            }
            
            report.append("</div>");
            
            // 问题列表
            if (!issues.isEmpty()) {
                report.append("<div class=\"issues\">");
                report.append("<h2>发现问题</h2>");
                
                for (ValidationIssue issue : issues) {
                    String severityClass = "issue-" + issue.getSeverity().toString().toLowerCase();
                    String severityBadgeClass = "severity-" + issue.getSeverity().toString().toLowerCase();
                    
                    report.append(String.format("<div class=\"issue-item %s\">", severityClass));
                    report.append("<div class=\"issue-header\">");
                    report.append(String.format("<span class=\"issue-component\">%s</span>", issue.getComponent()));
                    report.append(String.format("<span class=\"issue-severity %s\">%s</span>", 
                            severityBadgeClass, issue.getSeverity()));
                    report.append("</div>");
                    report.append(String.format("<div class=\"issue-description\">%s</div>", issue.getDescription()));
                    report.append(String.format("<div class=\"issue-time\">%s</div>", 
                            dateFormat.format(issue.getTimestamp())));
                    
                    if (issue.isResolved()) {
                        report.append("<div style=\"margin-top: 10px; padding-top: 10px; border-top: 1px solid #ddd;\">");
                        report.append(String.format("<strong>已解决</strong>: %s 由 %s 解决<br>", 
                                dateFormat.format(issue.getResolvedTime()), issue.getResolver()));
                        report.append(String.format("<strong>解决方案</strong>: %s", issue.getResolution()));
                        report.append("</div>");
                    }
                    
                    report.append("</div>");
                }
                
                report.append("</div>");
            }
            
            // 部署建议
            report.append("<div class=\"recommendation\">");
            report.append("<h2>部署建议</h2>");
            
            if (failed == 0) {
                report.append("<div class=\"recommendation-content recommendation-success\">");
                report.append("<strong>✅ 所有验证项通过，系统可以部署。</strong>");
                report.append("</div>");
            } else {
                int criticalCount = (int) issues.stream()
                        .filter(issue -> issue.getSeverity() == Severity.CRITICAL)
                        .count();
                
                if (criticalCount > 0) {
                    report.append("<div class=\"recommendation-content recommendation-danger\">");
                    report.append("<strong>❌ 发现严重问题，请在解决所有关键问题后再部署。</strong>");
                    report.append("</div>");
                } else {
                    report.append("<div class=\"recommendation-content recommendation-warning\">");
                    report.append("<strong>⚠️  发现一些非关键问题，建议在部署前解决这些问题。</strong>");
                    report.append("</div>");
                }
            }
            
            report.append("</div>");
            
            report.append("</div>");
            report.append("</body>");
            report.append("</html>");
            
            return report.toString();
        }
    }
}
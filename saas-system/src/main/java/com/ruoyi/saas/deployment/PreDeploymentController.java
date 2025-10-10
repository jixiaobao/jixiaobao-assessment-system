package com.ruoyi.saas.deployment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 部署前验证控制器
 * 提供API接口执行部署前验证并获取报告
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/api/deployment")
public class PreDeploymentController {
    
    @Autowired
    private PreDeploymentValidator preDeploymentValidator;
    
    /**
     * 执行部署前验证
     * 
     * @return 验证结果
     */
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateDeployment() {
        try {
            ValidationResult result = preDeploymentValidator.validateDeployment();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", result.isAllPassed());
            response.put("totalChecks", result.getCheckResults().size());
            response.put("passedChecks", result.getPassedCount());
            response.put("failedChecks", result.getFailedCount());
            response.put("executionTimeMs", result.getTotalExecutionTime());
            response.put("checkResults", result.getCheckResults());
            response.put("errors", result.getErrors());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "验证执行失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * 获取文本格式的验证报告
     * 
     * @return 文本格式报告
     */
    @GetMapping("/report/text")
    public ResponseEntity<String> getTextReport() {
        try {
            String report = preDeploymentValidator.generateValidationReport();
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("生成报告失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取HTML格式的验证报告
     * 
     * @return HTML格式报告
     */
    @GetMapping("/report/html")
    public ResponseEntity<String> getHtmlReport() {
        try {
            String htmlReport = preDeploymentValidator.generateHtmlValidationReport();
            return ResponseEntity.ok()
                .header("Content-Type", "text/html")
                .body(htmlReport);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("生成HTML报告失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取验证状态摘要
     * 
     * @return 验证状态摘要
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getValidationStatus() {
        try {
            ValidationResult result = preDeploymentValidator.validateDeployment();
            
            Map<String, Object> status = new HashMap<>();
            status.put("allPassed", result.isAllPassed());
            status.put("passedCount", result.getPassedCount());
            status.put("failedCount", result.getFailedCount());
            status.put("canDeploy", result.isAllPassed());
            
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            Map<String, Object> status = new HashMap<>();
            status.put("allPassed", false);
            status.put("canDeploy", false);
            status.put("error", "获取状态失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(status);
        }
    }
}
package com.ruoyi.saas.deployment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 部署前验证器
 * 集成所有检查项并执行部署前的全面验证
 * 
 * @author ruoyi
 */
@Component
public class PreDeploymentValidator {
    
    private static final Logger log = LoggerFactory.getLogger(PreDeploymentValidator.class);
    
    @Autowired
    private DatabaseSchemaCheck databaseSchemaCheck;
    
    @Autowired
    private TenantDataConsistencyCheck tenantDataConsistencyCheck;
    
    @Autowired
    private ConfigurationValidationCheck configurationValidationCheck;
    
    @Autowired
    private IndexIntegrityCheck indexIntegrityCheck;
    
    @Autowired
    private CacheHealthCheck cacheHealthCheck;
    
    /**
     * 执行部署前验证
     * 
     * @return 验证结果
     */
    public ValidationResult validateDeployment() {
        log.info("开始执行部署前验证...");
        
        List<ValidationCheck> checks = Arrays.asList(
            databaseSchemaCheck,
            tenantDataConsistencyCheck,
            configurationValidationCheck,
            indexIntegrityCheck,
            cacheHealthCheck
        );
        
        ValidationResult result = new ValidationResult();
        
        for (ValidationCheck check : checks) {
            try {
                log.info("执行检查: {}", check.getName());
                CheckResult checkResult = check.execute();
                result.addCheckResult(checkResult);
                
                if (!checkResult.isPassed()) {
                    log.error("部署前检查失败: {}", checkResult.getMessage());
                } else {
                    log.info("部署前检查通过: {}", check.getName());
                }
            } catch (Exception e) {
                log.error("检查执行异常: {}", check.getName(), e);
                result.addError(check.getName(), "检查执行失败: " + e.getMessage());
            }
        }
        
        // 记录整体验证结果
        if (result.isAllPassed()) {
            log.info("部署前验证全部通过，环境符合部署要求");
        } else {
            log.error("部署前验证失败，环境不符合部署要求");
        }
        
        return result;
    }
    
    /**
     * 生成验证报告
     * 
     * @return 格式化的验证报告
     */
    public String generateValidationReport() {
        ValidationResult result = validateDeployment();
        return result.generateTextReport();
    }
    
    /**
     * 生成HTML格式的验证报告
     * 
     * @return HTML格式的验证报告
     */
    public String generateHtmlValidationReport() {
        ValidationResult result = validateDeployment();
        return result.generateHtmlReport();
    }
}
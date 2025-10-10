package com.ruoyi.saas.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ruoyi.saas.config.SaasProperties;

/**
 * 隔离模型选择工具类
 * 根据租户数量、安全级别、预算等因素智能选择合适的数据隔离模型
 * 
 * @author ruoyi
 */
@Component
public class IsolationModelSelector {
    
    private static final Logger logger = LoggerFactory.getLogger(IsolationModelSelector.class);
    
    @Autowired
    private SaasProperties saasProperties;
    
    /**
     * 选择合适的数据隔离模型
     * 
     * @param tenantCount 预估租户数量
     * @param securityLevel 安全级别 (1-低, 2-中, 3-高)
     * @param budgetFactor 预算因子 (1-预算充足, 2-预算适中, 3-预算有限)
     * @return 推荐的数据隔离模型
     */
    public DataIsolationModel selectModel(int tenantCount, int securityLevel, int budgetFactor) {
        logger.info("选择数据隔离模型 - 租户数量: {}, 安全级别: {}, 预算因子: {}", 
                tenantCount, securityLevel, budgetFactor);
        
        // 参数验证
        if (tenantCount <= 0) {
            tenantCount = 1;
        }
        if (securityLevel < 1 || securityLevel > 3) {
            securityLevel = 2; // 默认中级
        }
        if (budgetFactor < 1 || budgetFactor > 3) {
            budgetFactor = 2; // 默认适中
        }
        
        // 计算选择分数
        int sharedSchemaScore = calculateSharedSchemaScore(tenantCount, securityLevel, budgetFactor);
        int schemaPerTenantScore = calculateSchemaPerTenantScore(tenantCount, securityLevel, budgetFactor);
        int databasePerTenantScore = calculateDatabasePerTenantScore(tenantCount, securityLevel, budgetFactor);
        
        logger.debug("模型评分 - SHARED_SCHEMA: {}, SCHEMA_PER_TENANT: {}, DATABASE_PER_TENANT: {}", 
                sharedSchemaScore, schemaPerTenantScore, databasePerTenantScore);
        
        // 选择分数最高的模型
        DataIsolationModel selectedModel;
        if (sharedSchemaScore >= schemaPerTenantScore && sharedSchemaScore >= databasePerTenantScore) {
            selectedModel = DataIsolationModel.SHARED_SCHEMA;
        } else if (schemaPerTenantScore >= sharedSchemaScore && schemaPerTenantScore >= databasePerTenantScore) {
            selectedModel = DataIsolationModel.SCHEMA_PER_TENANT;
        } else {
            selectedModel = DataIsolationModel.DATABASE_PER_TENANT;
        }
        
        logger.info("推荐的数据隔离模型: {}", selectedModel.getName());
        return selectedModel;
    }
    
    /**
     * 计算共享表模型的评分
     */
    private int calculateSharedSchemaScore(int tenantCount, int securityLevel, int budgetFactor) {
        int score = 0;
        
        // 租户数量评分 (租户越多，共享表模型优势越明显)
        if (tenantCount > 1000) {
            score += 30;
        } else if (tenantCount > 100) {
            score += 20;
        } else if (tenantCount > 10) {
            score += 10;
        } else {
            score += 5;
        }
        
        // 安全级别评分 (安全级别越低，共享表模型越适合)
        if (securityLevel == 1) {
            score += 20;
        } else if (securityLevel == 2) {
            score += 10;
        } else {
            score += 0;
        }
        
        // 预算因子评分 (预算越有限，共享表模型越适合)
        if (budgetFactor == 3) {
            score += 30;
        } else if (budgetFactor == 2) {
            score += 20;
        } else {
            score += 10;
        }
        
        return score;
    }
    
    /**
     * 计算独立Schema模型的评分
     */
    private int calculateSchemaPerTenantScore(int tenantCount, int securityLevel, int budgetFactor) {
        int score = 0;
        
        // 租户数量评分 (中等数量的租户，独立Schema模型比较适合)
        if (tenantCount > 100 && tenantCount <= 1000) {
            score += 30;
        } else if (tenantCount > 10 && tenantCount <= 100) {
            score += 25;
        } else if (tenantCount <= 10) {
            score += 15;
        } else {
            score += 10;
        }
        
        // 安全级别评分 (中等安全级别，独立Schema模型比较适合)
        if (securityLevel == 2) {
            score += 30;
        } else if (securityLevel == 3) {
            score += 20;
        } else {
            score += 15;
        }
        
        // 预算因子评分 (中等预算，独立Schema模型比较适合)
        if (budgetFactor == 2) {
            score += 25;
        } else if (budgetFactor == 1) {
            score += 20;
        } else {
            score += 10;
        }
        
        return score;
    }
    
    /**
     * 计算独立数据库模型的评分
     */
    private int calculateDatabasePerTenantScore(int tenantCount, int securityLevel, int budgetFactor) {
        int score = 0;
        
        // 租户数量评分 (租户越少，独立数据库模型越适合)
        if (tenantCount <= 10) {
            score += 30;
        } else if (tenantCount <= 100) {
            score += 20;
        } else if (tenantCount <= 1000) {
            score += 10;
        } else {
            score += 5;
        }
        
        // 安全级别评分 (安全级别越高，独立数据库模型越适合)
        if (securityLevel == 3) {
            score += 35;
        } else if (securityLevel == 2) {
            score += 15;
        } else {
            score += 5;
        }
        
        // 预算因子评分 (预算越充足，独立数据库模型越适合)
        if (budgetFactor == 1) {
            score += 30;
        } else if (budgetFactor == 2) {
            score += 15;
        } else {
            score += 5;
        }
        
        return score;
    }
    
    /**
     * 根据配置获取当前系统使用的数据隔离模型
     * @return 当前配置的数据隔离模型
     */
    public DataIsolationModel getCurrentModelFromConfig() {
        DataIsolationModel isolationLevel = saasProperties.getMultiTenant().getIsolationLevel();
        logger.debug("从配置获取隔离级别: {}", isolationLevel);
        
        // 直接返回配置的模型，如果为null则返回默认模型
        return isolationLevel != null ? isolationLevel : DataIsolationModel.SHARED_SCHEMA;
    }
}
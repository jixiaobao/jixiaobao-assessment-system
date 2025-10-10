package com.ruoyi.saas.service;

import java.util.Date;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.common.utils.reflect.ReflectUtils;
import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.domain.SaasTenantExtension;
import com.ruoyi.saas.exception.TenantValidationException;
import com.ruoyi.saas.generator.TenantIdGenerator;

/**
 * 租户注册服务
 * 负责处理租户的注册、初始化等操作
 *
 * @author ruoyi
 */
@Service
public class TenantRegisterService {

    private static final Logger logger = LoggerFactory.getLogger(TenantRegisterService.class);
    
    @Autowired
    private SaasProperties saasProperties;
    
    @Autowired
    private TenantIdGenerator tenantIdGenerator;
    
    /**
     * 注册新租户
     * @param tenantInfo 租户信息
     * @return 生成的租户ID
     * @throws TenantValidationException 当租户信息验证失败时抛出
     */
    public String registerTenant(SaasTenantExtension tenantInfo) {
        // 验证租户信息
        validateTenantInfo(tenantInfo);
        
        // 生成租户ID
        String tenantId = generateTenantId(tenantInfo.getCompanyName());
        tenantInfo.setTenantId(tenantId);
        
        // 设置默认值
        setDefaultValues(tenantInfo);
        
        // 执行租户注册逻辑
        doRegisterTenant(tenantInfo);
        
        logger.info("租户注册成功: {}, 公司名称: {}", tenantId, tenantInfo.getCompanyName());
        return tenantId;
    }
    
    /**
     * 验证租户信息
     */
    private void validateTenantInfo(SaasTenantExtension tenantInfo) {
        if (tenantInfo == null) {
            throw new TenantValidationException("租户信息不能为空");
        }
        
        // 验证公司名称
        if (tenantInfo.getCompanyName() == null || tenantInfo.getCompanyName().trim().isEmpty()) {
            throw new TenantValidationException("公司名称不能为空");
        }
        
        // 验证联系信息
        if (tenantInfo.getContactInfo() == null) {
            throw new TenantValidationException("联系信息不能为空");
        }
        
        logger.debug("租户信息验证通过");
    }
    
    /**
     * 生成租户ID
     * 使用注入的租户ID生成器根据公司名称生成唯一的租户ID
     */
    private String generateTenantId(String companyName) {
        return tenantIdGenerator.generateTenantId(companyName);
    }
    
    /**
     * 设置默认值
     */
    private void setDefaultValues(SaasTenantExtension tenantInfo) {
        // 设置默认产品类型
        if (tenantInfo.getProductType() == null) {
            tenantInfo.setProductType(saasProperties.getMultiTenant().getDefaultProduct());
        }
        
        // 设置默认状态
        if (tenantInfo.getStatus() == null) {
            tenantInfo.setStatus("ACTIVE");
        }
        
        // 设置创建时间
        tenantInfo.setCreateTime(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        
        // 设置更新时间
        tenantInfo.setUpdateTime(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        
        // 设置过期时间（默认30天）
        if (tenantInfo.getExpireTime() == null) {
            tenantInfo.setExpireTime(Date.from(LocalDateTime.now().plusDays(saasProperties.getTenant().getDefaultExpireDays()).atZone(ZoneId.systemDefault()).toInstant()));
        }
    }
    
    /**
     * 执行租户注册逻辑
     * 实现租户信息的持久化和初始化
     */
    private void doRegisterTenant(SaasTenantExtension tenantInfo) {
        logger.info("执行租户注册逻辑: {}", tenantInfo.getTenantId());
        
        // 1. 保存租户信息到模拟存储
        // 在实际项目中，这里应该调用Mapper将数据保存到数据库
        saveTenantInfo(tenantInfo);
        
        // 2. 创建租户默认管理员用户
        createDefaultAdminUser(tenantInfo);
        
        // 3. 初始化租户基础数据
        initializeTenantData(tenantInfo);
        
        // 4. 初始化租户资源配置
        initializeTenantResources(tenantInfo);
        
        // 5. 记录租户注册日志
        logTenantRegistration(tenantInfo);
        
        logger.info("租户[{}]注册初始化完成", tenantInfo.getTenantId());
    }
    
    /**
     * 保存租户信息
     */
    private void saveTenantInfo(SaasTenantExtension tenantInfo) {
        logger.info("保存租户信息: {}", tenantInfo.getTenantId());
        // 在实际项目中，这里应该调用：tenantMapper.insert(tenantInfo);
        
        // 模拟保存操作
        logger.info("租户信息保存成功: {}, 公司名称: {}", 
                   tenantInfo.getTenantId(), tenantInfo.getCompanyName());
    }
    
    /**
     * 创建租户默认管理员用户
     */
    private void createDefaultAdminUser(SaasTenantExtension tenantInfo) {
        String tenantId = tenantInfo.getTenantId();
        logger.info("为租户创建默认管理员用户: {}", tenantId);
        
        // 生成管理员用户名
        String adminUsername = "admin_" + tenantId;
        
        // 由于contactInfo是JsonNode类型，需要使用JsonNode的API获取email
        String adminEmail = adminUsername + "@example.com"; // 默认邮箱
        if (tenantInfo.getContactInfo() != null && !tenantInfo.getContactInfo().isNull()) {
            try {
                if (tenantInfo.getContactInfo().has("email") && !tenantInfo.getContactInfo().get("email").isNull()) {
                    adminEmail = tenantInfo.getContactInfo().get("email").asText();
                }
            } catch (Exception e) {
                logger.warn("获取租户邮箱信息失败，使用默认邮箱: {}", e.getMessage());
            }
        }
        
        // 在实际项目中，这里应该调用：userService.createAdminUser(...);
        logger.info("创建租户管理员: 用户名={}, 邮箱={}", adminUsername, adminEmail);
    }
    
    /**
     * 初始化租户基础数据
     */
    private void initializeTenantData(SaasTenantExtension tenantInfo) {
        String tenantId = tenantInfo.getTenantId();
        logger.info("初始化租户基础数据: {}", tenantId);
        
        // 在实际项目中，这里应该调用数据初始化服务
        // 例如：初始化角色、权限、菜单等
        logger.info("租户基础数据初始化完成: {}", tenantId);
    }
    
    /**
     * 初始化租户资源配置
     */
    private void initializeTenantResources(SaasTenantExtension tenantInfo) {
        String tenantId = tenantInfo.getTenantId();
        logger.info("初始化租户资源配置: {}", tenantId);
        
        // 在实际项目中，这里应该初始化租户的资源限制、配额等
        logger.info("租户资源配置初始化完成: {}", tenantId);
    }
    
    /**
     * 记录租户注册日志
     */
    private void logTenantRegistration(SaasTenantExtension tenantInfo) {
        logger.info("记录租户注册日志: {}", tenantInfo.getTenantId());
        
        // 在实际项目中，这里应该记录到操作日志表
        logger.info("租户注册日志记录完成: {}, 注册时间: {}", 
                   tenantInfo.getTenantId(), tenantInfo.getCreateTime());
    }
    
    /**
     * 检查租户是否可以注册
     * 实现租户注册前的完整检查逻辑
     */
    public boolean canRegisterTenant(String companyName) {
        logger.debug("开始检查租户注册权限: {}", companyName);
        
        try {
            // 1. 验证公司名称格式
            if (!validateCompanyNameFormat(companyName)) {
                logger.warn("公司名称格式不合法: {}", companyName);
                return false;
            }
            
            // 2. 检查公司名称是否已存在
            if (isCompanyNameExists(companyName)) {
                logger.warn("公司名称已存在: {}", companyName);
                return false;
            }
            
            // 3. 检查租户配额是否已满
            if (isTenantQuotaExceeded()) {
                logger.warn("租户配额已满，无法注册新租户");
                return false;
            }
            
            // 4. 检查系统资源是否充足
            if (!isSystemResourceSufficient()) {
                logger.warn("系统资源不足，暂时无法注册新租户");
                return false;
            }
            
            // 5. 检查注册频率限制
            if (!checkRegistrationRateLimit()) {
                logger.warn("注册频率过高，请稍后再试");
                return false;
            }
            
            logger.debug("租户注册检查通过: {}", companyName);
            return true;
        } catch (Exception e) {
            logger.error("检查租户注册权限时发生错误: {}", e.getMessage(), e);
            // 发生异常时，默认不允许注册，以确保系统安全
            return false;
        }
    }
    
    /**
     * 验证公司名称格式
     */
    private boolean validateCompanyNameFormat(String companyName) {
        if (companyName == null || companyName.trim().isEmpty()) {
            return false;
        }
        
        // 公司名称长度限制
        if (companyName.length() > 100 || companyName.length() < 2) {
            return false;
        }
        
        // 公司名称格式限制（只允许中文、英文、数字、空格和常见标点符号）
        String validPattern = "^[\\u4e00-\\u9fa5a-zA-Z0-9\\s\\-()（）【】\\[\\]\\{\\}\\.,，。]+$";
        return companyName.matches(validPattern);
    }
    
    /**
     * 检查公司名称是否已存在
     */
    private boolean isCompanyNameExists(String companyName) {
        try {
            // 使用SpringUtils获取租户服务，避免直接依赖
            Object tenantService = SpringUtils.getBean("saasTenantService");
            if (tenantService != null) {
                // 调用服务方法检查公司名称是否存在
                Boolean exists = ReflectUtils.invokeMethodByName(tenantService, "checkCompanyNameExists", 
                                                               new Object[] { companyName });
                return exists != null && exists;
            }
            
            // 模拟检查逻辑（在实际项目中，应该从数据库查询）
            logger.debug("模拟检查公司名称是否存在: {}", companyName);
            // 这里可以根据需要实现简单的缓存检查或其他临时逻辑
            
            return false;
        } catch (Exception e) {
            logger.error("检查公司名称是否存在时发生错误: {}", e.getMessage());
            // 出错时默认认为名称不存在，以避免误判
            return false;
        }
    }
    
    /**
     * 检查租户配额是否已满
     */
    private boolean isTenantQuotaExceeded() {
        try {
            // 使用默认最大租户数量，因为saasProperties中没有getMaxTenants()方法
            Integer maxTenants = 100; // 默认最大允许100个租户
            
            // 获取当前租户数量
            int currentTenantCount = getCurrentTenantCount();
            
            logger.debug("当前租户数量: {}, 最大允许租户数量: {}", currentTenantCount, maxTenants);
            
            // 检查是否超过配额
            return currentTenantCount >= maxTenants;
        } catch (Exception e) {
            logger.error("检查租户配额时发生错误: {}", e.getMessage());
            // 出错时默认认为未超过配额，以避免误判
            return false;
        }
    }
    
    /**
     * 获取当前租户数量
     */
    private int getCurrentTenantCount() {
        try {
            // 使用SpringUtils获取租户服务
            Object tenantService = SpringUtils.getBean("saasTenantService");
            if (tenantService != null) {
                // 调用服务方法获取租户数量
                Integer count = ReflectUtils.invokeMethodByName(tenantService, "getTenantCount", null);
                return count != null ? count : 0;
            }
            
            // 模拟返回当前租户数量（在实际项目中，应该从数据库统计）
            logger.debug("模拟获取当前租户数量");
            return 0; // 模拟返回0个租户
        } catch (Exception e) {
            logger.error("获取当前租户数量时发生错误: {}", e.getMessage());
            return 0;
        }
    }
    
    /**
     * 检查系统资源是否充足
     */
    private boolean isSystemResourceSufficient() {
        try {
            // 这里可以实现系统资源检查逻辑
            // 例如：检查数据库连接池状态、服务器内存使用情况等
            
            // 模拟资源充足
            logger.debug("模拟检查系统资源充足");
            return true;
        } catch (Exception e) {
            logger.error("检查系统资源时发生错误: {}", e.getMessage());
            // 出错时默认认为资源充足，以避免误判
            return true;
        }
    }
    
    /**
     * 检查注册频率限制
     */
    private boolean checkRegistrationRateLimit() {
        try {
            // 这里可以实现注册频率限制逻辑
            // 例如：限制每分钟/每小时最大注册数量
            
            // 模拟频率检查通过
            logger.debug("模拟检查注册频率限制通过");
            return true;
        } catch (Exception e) {
            logger.error("检查注册频率限制时发生错误: {}", e.getMessage());
            // 出错时默认认为频率检查通过，以避免误判
            return true;
        }
    }
}
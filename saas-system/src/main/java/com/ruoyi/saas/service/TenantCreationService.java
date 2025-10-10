package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.TenantCreateRequest;
import com.ruoyi.saas.generator.TenantIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 租户创建服务
 * 整合租户ID生成、租户信息创建和管理员账号创建的完整流程
 * 
 * @author ruoyi
 */
@Service
public class TenantCreationService {

    private static final Logger log = LoggerFactory.getLogger(TenantCreationService.class);

    @Autowired
    private TenantIdGenerator tenantIdGenerator;

    @Autowired
    private ITenantService tenantService;

    @Autowired
    private TenantAdminAccountService tenantAdminAccountService;

    /**
     * 创建租户及管理员账号的完整流程
     * @param request 租户创建请求
     * @param adminUsername 管理员用户名
     * @param adminPassword 管理员密码
     * @return 生成的租户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public String createTenantWithAdmin(TenantCreateRequest request, String adminUsername, String adminPassword) {
        // 1. 生成租户ID
        String tenantId = generateTenantId(request.getCompanyName());
        log.info("生成租户ID: {}", tenantId);
        
        // 2. 设置租户ID到请求对象
        request.setTenantId(tenantId);
        
        // 3. 创建租户信息
        createTenant(request);
        
        // 4. 创建管理员账号
        createAdminAccount(tenantId, adminUsername, adminPassword, request.getContactEmail(), request.getContactPhone());
        
        log.info("租户及管理员账号创建成功，租户ID: {}", tenantId);
        return tenantId;
    }

    /**
     * 生成唯一的租户ID
     * @param companyName 公司名称
     * @return 唯一的租户ID
     */
    private String generateTenantId(String companyName) {
        if (companyName == null || companyName.trim().isEmpty()) {
            throw new IllegalArgumentException("公司名称不能为空");
        }
        
        // 使用租户ID生成器生成租户ID
        String tenantId = tenantIdGenerator.generateTenantId(companyName);
        
        // 验证生成的租户ID是否有效且唯一
        if (!tenantService.isValidTenantId(tenantId)) {
            throw new RuntimeException("生成的租户ID无效: " + tenantId);
        }
        
        return tenantId;
    }

    /**
     * 创建租户信息
     * @param request 租户创建请求
     */
    private void createTenant(TenantCreateRequest request) {
        try {
            tenantService.createTenant(request);
            log.info("租户信息创建成功，租户ID: {}", request.getTenantId());
        } catch (Exception e) {
            log.error("创建租户信息失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建租户信息失败: " + e.getMessage(), e);
        }
    }

    /**
     * 创建管理员账号
     * @param tenantId 租户ID
     * @param username 用户名
     * @param password 密码
     * @param email 邮箱
     * @param phone 手机号
     */
    private void createAdminAccount(String tenantId, String username, String password, String email, String phone) {
        try {
            tenantAdminAccountService.createTenantAdmin(tenantId, username, password, email, phone);
            log.info("租户管理员账号创建成功，租户ID: {}, 用户名: {}", tenantId, username);
        } catch (Exception e) {
            log.error("创建租户管理员账号失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建租户管理员账号失败: " + e.getMessage(), e);
        }
    }
}
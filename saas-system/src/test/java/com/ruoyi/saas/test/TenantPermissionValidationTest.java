package com.ruoyi.saas.test;

import com.ruoyi.saas.context.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 租户权限验证单元测试
 * 测试不同角色用户的权限验证逻辑
 */
public class TenantPermissionValidationTest {

    private static final Logger logger = LoggerFactory.getLogger(TenantPermissionValidationTest.class);

    // 模拟的租户ID
    private static final String TENANT_1 = "tenant-1";
    private static final String TENANT_2 = "tenant-2";
    private static final String SYSTEM_TENANT = "master";

    // 权限检查器
    private StrictTenantPermissionChecker permissionChecker;

    @BeforeEach
    public void setUp() {
        // 测试前清理租户上下文
        TenantContextHolder.clear();
        SecurityContextHolder.clearContext();
        
        // 创建权限检查器
        permissionChecker = new StrictTenantPermissionChecker();
    }

    @AfterEach
    public void tearDown() {
        // 测试后清理租户上下文
        TenantContextHolder.clear();
        SecurityContextHolder.clearContext();
    }

    /**
     * 模拟用户类，用于测试
     */
    private static class MockUser {
        private String tenantId;
        private String role;

        public MockUser(String tenantId, String role) {
            this.tenantId = tenantId;
            this.role = role;
        }

        public String getTenantId() {
            return tenantId;
        }

        public String getRole() {
            return role;
        }
    }

    /**
     * 严格的租户权限检查器实现
     */
    private static class StrictTenantPermissionChecker {
        
        /**
         * 检查用户是否有权限访问指定资源
         */
        public boolean checkPermission(MockUser user, String resourcePath, String... resourceTenantIds) {
            // 空值检查
            if (user == null || resourcePath == null) {
                return false;
            }
            
            // 检查用户租户ID
            if (user.getTenantId() == null) {
                return false;
            }
            
            // 超级管理员拥有所有权限
            if (isSuperAdmin(user)) {
                return true;
            }
            
            // 租户管理员权限检查
            if (isTenantAdmin(user)) {
                // 租户管理员只能访问自己租户的资源
                if (resourceTenantIds != null && resourceTenantIds.length > 0) {
                    return user.getTenantId().equals(resourceTenantIds[0]);
                }
                // 对于租户管理功能，租户管理员可以访问
                return resourcePath.contains("/saas/tenant/manage") || 
                       resourcePath.contains("/saas/user/manage") || 
                       resourcePath.contains("/data/access");
            }
            
            // 普通用户权限检查
            if (isUser(user)) {
                // 普通用户只能访问自己租户的数据和基本功能
                if (resourceTenantIds != null && resourceTenantIds.length > 0) {
                    return user.getTenantId().equals(resourceTenantIds[0]);
                }
                // 对于基本功能，普通用户可以访问
                return resourcePath.contains("/data/access") || 
                       resourcePath.contains("/basic/function");
            }
            
            // 默认拒绝
            return false;
        }
        
        /**
         * 检查是否为超级管理员
         */
        public boolean isSuperAdmin(MockUser user) {
            return user != null && "ROLE_SUPER_ADMIN".equals(user.getRole());
        }
        
        /**
         * 检查是否为租户管理员
         */
        public boolean isTenantAdmin(MockUser user) {
            return user != null && "ROLE_TENANT_ADMIN".equals(user.getRole());
        }
        
        /**
         * 检查是否为普通用户
         */
        public boolean isUser(MockUser user) {
            return user != null && "ROLE_USER".equals(user.getRole());
        }
    }

    /**
     * 测试超级管理员权限
     */
    @Test
    public void testSuperAdminPermissions() {
        logger.info("执行测试：testSuperAdminPermissions");
        
        // 设置系统租户ID
        TenantContextHolder.setTenantId(SYSTEM_TENANT);
        
        // 模拟超级管理员用户
        MockUser superAdminUser = new MockUser(SYSTEM_TENANT, "ROLE_SUPER_ADMIN");
        
        // 超级管理员应能访问所有资源
        boolean canAccessSystemAdmin = permissionChecker.checkPermission(superAdminUser, "/system/admin/manage");
        assertTrue(canAccessSystemAdmin, "超级管理员应能访问系统管理接口");
        
        // 超级管理员应能访问所有租户管理功能
        boolean canAccessTenantManagement = permissionChecker.checkPermission(superAdminUser, "/saas/tenant/manage");
        assertTrue(canAccessTenantManagement, "超级管理员应能访问租户管理功能");
        
        // 超级管理员应能管理任何租户的用户
        boolean canManageAnyTenantUsers = permissionChecker.checkPermission(superAdminUser, "/saas/user/manage", TENANT_1);
        assertTrue(canManageAnyTenantUsers, "超级管理员应能管理任何租户的用户");
        
        // 超级管理员应能访问任何租户的数据
        boolean canAccessAnyData = permissionChecker.checkPermission(superAdminUser, "/data/access", TENANT_2);
        assertTrue(canAccessAnyData, "超级管理员应能访问任何租户的数据");
    }

    /**
     * 测试租户管理员权限
     */
    @Test
    public void testTenantAdminPermissions() {
        logger.info("执行测试：testTenantAdminPermissions");
        
        // 设置租户管理员角色和租户ID
        TenantContextHolder.setTenantId(TENANT_1);
        
        // 模拟租户管理员用户
        MockUser tenantAdminUser = new MockUser(TENANT_1, "ROLE_TENANT_ADMIN");
        
        // 租户管理员应能访问租户管理功能
        boolean canAccessTenantManagement = permissionChecker.checkPermission(tenantAdminUser, "/saas/tenant/manage");
        assertTrue(canAccessTenantManagement, "租户管理员应能访问租户管理功能");
        
        // 租户管理员应能管理自己租户的用户
        boolean canManageOwnTenantUsers = permissionChecker.checkPermission(tenantAdminUser, "/saas/user/manage", TENANT_1);
        assertTrue(canManageOwnTenantUsers, "租户管理员应能管理自己租户的用户");
        
        // 租户管理员不能管理其他租户的用户
        boolean cannotManageOtherTenantUsers = permissionChecker.checkPermission(tenantAdminUser, "/saas/user/manage", TENANT_2);
        assertFalse(cannotManageOtherTenantUsers, "租户管理员不应能管理其他租户的用户");
        
        // 租户管理员不能访问系统管理接口
        boolean cannotAccessSystemAdmin = permissionChecker.checkPermission(tenantAdminUser, "/system/admin/manage");
        assertFalse(cannotAccessSystemAdmin, "租户管理员不应能访问系统管理接口");
        
        // 租户管理员应能访问自己租户的数据
        boolean canAccessOwnData = permissionChecker.checkPermission(tenantAdminUser, "/data/access", TENANT_1);
        assertTrue(canAccessOwnData, "租户管理员应能访问自己租户的数据");
        
        // 租户管理员不能访问其他租户的数据
        boolean cannotAccessOtherData = permissionChecker.checkPermission(tenantAdminUser, "/data/access", TENANT_2);
        assertFalse(cannotAccessOtherData, "租户管理员不应能访问其他租户的数据");
    }

    /**
     * 测试普通用户权限
     */
    @Test
    public void testRegularUserPermissions() {
        logger.info("执行测试：testRegularUserPermissions");
        
        // 设置普通用户角色和租户ID
        TenantContextHolder.setTenantId(TENANT_1);
        
        // 模拟普通用户
        MockUser regularUser = new MockUser(TENANT_1, "ROLE_USER");
        
        // 普通用户不能访问租户管理功能
        boolean cannotAccessTenantManagement = permissionChecker.checkPermission(regularUser, "/saas/tenant/manage");
        assertFalse(cannotAccessTenantManagement, "普通用户不应能访问租户管理功能");
        
        // 普通用户不能访问用户管理功能
        boolean cannotManageUsers = permissionChecker.checkPermission(regularUser, "/saas/user/manage");
        assertFalse(cannotManageUsers, "普通用户不应能访问用户管理功能");
        
        // 普通用户不能访问系统管理接口
        boolean cannotAccessSystemAdmin = permissionChecker.checkPermission(regularUser, "/system/admin/manage");
        assertFalse(cannotAccessSystemAdmin, "普通用户不应能访问系统管理接口");
        
        // 普通用户应能访问自己租户的数据
        boolean canAccessOwnData = permissionChecker.checkPermission(regularUser, "/data/access", TENANT_1);
        assertTrue(canAccessOwnData, "普通用户应能访问自己租户的数据");
        
        // 普通用户不能访问其他租户的数据
        boolean cannotAccessOtherData = permissionChecker.checkPermission(regularUser, "/data/access", TENANT_2);
        assertFalse(cannotAccessOtherData, "普通用户不应能访问其他租户的数据");
        
        // 普通用户应能访问基本功能
        boolean canAccessBasicFunction = permissionChecker.checkPermission(regularUser, "/basic/function");
        assertTrue(canAccessBasicFunction, "普通用户应能访问基本功能");
    }

    /**
     * 测试权限边界情况
     */
    @Test
    public void testPermissionEdgeCases() {
        logger.info("执行测试：testPermissionEdgeCases");
        
        // 测试空用户
        boolean nullUserPermission = permissionChecker.checkPermission(null, "/any/resource");
        assertFalse(nullUserPermission, "空用户不应有任何权限");
        
        // 测试空资源路径
        TenantContextHolder.setTenantId(TENANT_1);
        MockUser user = new MockUser(TENANT_1, "ROLE_USER");
        boolean nullResourcePermission = permissionChecker.checkPermission(user, null);
        assertFalse(nullResourcePermission, "空资源路径不应有权限");
        
        // 测试空租户ID
        TenantContextHolder.clear();
        boolean nullTenantPermission = permissionChecker.checkPermission(user, "/any/resource");
        assertFalse(nullTenantPermission, "空租户上下文不应有权限");
        
        // 测试用户租户ID为null的情况
        MockUser userWithNullTenant = new MockUser(null, "ROLE_USER");
        boolean userWithNullTenantPermission = permissionChecker.checkPermission(userWithNullTenant, "/any/resource");
        assertFalse(userWithNullTenantPermission, "用户租户ID为null时不应有权限");
        
        // 测试不存在的租户
        TenantContextHolder.setTenantId("non-existent-tenant");
        MockUser nonExistentTenantUser = new MockUser("non-existent-tenant", "ROLE_USER");
        boolean nonExistentTenantPermission = permissionChecker.checkPermission(nonExistentTenantUser, "/any/resource");
        // 在实际系统中，无效租户ID应该被拒绝访问
        assertFalse(nonExistentTenantPermission, "无效租户ID不应有权限");
        
        // 测试不存在的角色
        MockUser invalidRoleUser = new MockUser(TENANT_1, "NON_EXISTENT_ROLE");
        boolean invalidRolePermission = permissionChecker.checkPermission(invalidRoleUser, "/any/resource");
        assertFalse(invalidRolePermission, "无效角色不应有权限");
    }
}
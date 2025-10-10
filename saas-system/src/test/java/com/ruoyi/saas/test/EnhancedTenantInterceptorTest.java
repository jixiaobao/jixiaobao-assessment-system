package com.ruoyi.saas.test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;


import java.lang.reflect.Method;
import java.util.Properties;

import org.apache.ibatis.mapping.SqlCommandType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.model.DataIsolationModel;

import com.ruoyi.saas.permission.NonIntrusiveTenantInterceptor;

/**
 * 增强的租户SQL拦截器测试类
 * 用于测试不同数据隔离模型下的SQL处理逻辑
 */
public class EnhancedTenantInterceptorTest {

    @InjectMocks
    private NonIntrusiveTenantInterceptor tenantInterceptor;
    
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        // 清除租户上下文，确保测试环境干净
        TenantContextHolder.clear();
        // 设置测试租户ID
        TenantContextHolder.setTenantId("test-tenant-123");
    }
    
    /**
     * 测试SHARED_SCHEMA模式下的SQL过滤
     */
    @Test
    public void testSharedSchemaModel() {
        // 设置隔离模型为共享模式
        tenantInterceptor.setCurrentModel(DataIsolationModel.SHARED_SCHEMA);
        
        // 测试SELECT语句处理
        String originalSelectSql = "SELECT * FROM sys_user WHERE username = 'admin'";
        String tenantId = "test-tenant-123";
        
        // 验证shouldSkipTenantFilter返回false，表示需要进行过滤
        try {
            Method shouldSkipMethod = NonIntrusiveTenantInterceptor.class.getDeclaredMethod("shouldSkipTenantFilter", String.class, String.class, SqlCommandType.class);
            shouldSkipMethod.setAccessible(true);
            assertFalse((boolean) shouldSkipMethod.invoke(tenantInterceptor, 
                    "com.ruoyi.saas.mapper.UserMapper.selectUser", 
                    originalSelectSql, 
                    SqlCommandType.SELECT));
            
            // 验证SQL处理结果包含租户过滤条件
            Method processSelectMethod = NonIntrusiveTenantInterceptor.class.getDeclaredMethod("processSelectSql", String.class, String.class);
            processSelectMethod.setAccessible(true);
            String processedSql = (String) processSelectMethod.invoke(tenantInterceptor, originalSelectSql, tenantId);
            assertTrue(processedSql.contains("tenant_id"), "处理后的SQL应包含租户ID过滤条件");
            assertTrue(processedSql.contains("'test-tenant-123'"), "处理后的SQL应包含当前租户ID");
        } catch (Exception e) {
            fail("反射调用方法失败: " + e.getMessage());
        }
    }
    
    /**
     * 测试DATABASE_PER_TENANT模式下的SQL过滤
     */
    @Test
    public void testDatabasePerTenantModel() {
        // 设置隔离模型为数据库隔离模式
        tenantInterceptor.setCurrentModel(DataIsolationModel.DATABASE_PER_TENANT);
        
        // 测试SQL过滤跳过逻辑
        String sql = "SELECT * FROM sys_user";
        
        // 验证shouldSkipTenantFilter返回true，表示在数据库隔离模式下跳过SQL过滤
        try {
            Method shouldSkipMethod = NonIntrusiveTenantInterceptor.class.getDeclaredMethod("shouldSkipTenantFilter", String.class, String.class, SqlCommandType.class);
            shouldSkipMethod.setAccessible(true);
            assertTrue((boolean) shouldSkipMethod.invoke(tenantInterceptor, 
                    "com.ruoyi.saas.mapper.UserMapper.selectList", 
                    sql, 
                    SqlCommandType.SELECT));
        } catch (Exception e) {
            fail("反射调用shouldSkipTenantFilter失败: " + e.getMessage());
        }
    }
    
    /**
     * 测试SCHEMA_PER_TENANT模式下的SQL过滤
     */
    @Test
    public void testSchemaPerTenantModel() {
        // 设置隔离模型为Schema隔离模式
        tenantInterceptor.setCurrentModel(DataIsolationModel.SCHEMA_PER_TENANT);
        
        // 测试SQL过滤跳过逻辑
        String sql = "SELECT * FROM sys_role";
        
        // 验证shouldSkipTenantFilter返回true，表示在Schema隔离模式下跳过SQL过滤
        try {
            Method shouldSkipMethod = NonIntrusiveTenantInterceptor.class.getDeclaredMethod("shouldSkipTenantFilter", String.class, String.class, SqlCommandType.class);
            shouldSkipMethod.setAccessible(true);
            assertTrue((boolean) shouldSkipMethod.invoke(tenantInterceptor, 
                    "com.ruoyi.saas.mapper.RoleMapper.selectList", 
                    sql, 
                    SqlCommandType.SELECT));
        } catch (Exception e) {
            fail("反射调用shouldSkipTenantFilter失败: " + e.getMessage());
        }
    }
    
    /**
     * 测试从配置文件加载隔离模型
     */
    @Test
    public void testSetPropertiesWithModelConfig() {
        Properties properties = new Properties();
        properties.setProperty("isolation.model", "DATABASE_PER_TENANT");
        
        // 应用配置
        tenantInterceptor.setProperties(properties);
        
        // 验证隔离模型已更新
        assertEquals(DataIsolationModel.DATABASE_PER_TENANT, tenantInterceptor.getCurrentModel());
    }
    
    /**
     * 测试从配置文件加载隔离表列表
     */
    @Test
    public void testSetPropertiesWithTablesConfig() {
        Properties properties = new Properties();
        properties.setProperty("isolation.tables", "sys_user,sys_role,sys_menu");
        properties.setProperty("skip.filter.tables", "sys_dict,sys_config");
        
        // 应用配置
        tenantInterceptor.setProperties(properties);
        
        // 验证隔离表
        String sqlWithIsolationTable = "SELECT * FROM sys_user";
        try {
            Method shouldSkipMethod = NonIntrusiveTenantInterceptor.class.getDeclaredMethod("shouldSkipTenantFilter", String.class, String.class, SqlCommandType.class);
            shouldSkipMethod.setAccessible(true);
            assertFalse((boolean) shouldSkipMethod.invoke(tenantInterceptor, 
                    "testMapper.selectUser", 
                    sqlWithIsolationTable, 
                    SqlCommandType.SELECT));
        } catch (Exception e) {
            fail("反射调用shouldSkipTenantFilter失败: " + e.getMessage());
        }
        
        // 测试跳过过滤的表
        tenantInterceptor.setCurrentModel(DataIsolationModel.SHARED_SCHEMA);
        String sqlWithSkipTable = "SELECT * FROM sys_dict";
        try {
            Method shouldSkipMethod = NonIntrusiveTenantInterceptor.class.getDeclaredMethod("shouldSkipTenantFilter", String.class, String.class, SqlCommandType.class);
            shouldSkipMethod.setAccessible(true);
            assertTrue((boolean) shouldSkipMethod.invoke(tenantInterceptor, 
                    "testMapper.selectDict", 
                    sqlWithSkipTable, 
                    SqlCommandType.SELECT));
        } catch (Exception e) {
            fail("反射调用shouldSkipTenantFilter失败: " + e.getMessage());
        }
    }
    
    /**
     * 测试隔离模型切换功能
     */
    @Test
    public void testModelSwitching() {
        // 手动设置隔离模型为SCHEMA_PER_TENANT
        tenantInterceptor.setCurrentModel(DataIsolationModel.SCHEMA_PER_TENANT);
        
        // 验证模型已正确设置
        assertEquals(DataIsolationModel.SCHEMA_PER_TENANT, tenantInterceptor.getCurrentModel());
        
        // 验证在该模型下的SQL过滤行为
        String sql = "SELECT * FROM sys_user";
        try {
            Method shouldSkipMethod = NonIntrusiveTenantInterceptor.class.getDeclaredMethod("shouldSkipTenantFilter", String.class, String.class, SqlCommandType.class);
            shouldSkipMethod.setAccessible(true);
            assertTrue((boolean) shouldSkipMethod.invoke(tenantInterceptor, 
                    "testMapper.selectUser", 
                    sql, 
                    SqlCommandType.SELECT));
        } catch (Exception e) {
            fail("反射调用shouldSkipTenantFilter失败: " + e.getMessage());
        }
    }
    
    /**
     * 测试多表JOIN情况下的SQL处理
     */
    @Test
    public void testMultiTableJoin() {
        // 设置为共享模式以启用SQL过滤
        tenantInterceptor.setCurrentModel(DataIsolationModel.SHARED_SCHEMA);
        
        String joinSql = "SELECT u.*, r.* FROM sys_user u JOIN sys_role r ON u.role_id = r.id WHERE u.status = '0'";
        String tenantId = "test-tenant-123";
        
        // 验证SQL处理结果
        try {
            Method processSelectMethod = NonIntrusiveTenantInterceptor.class.getDeclaredMethod("processSelectSql", String.class, String.class);
            processSelectMethod.setAccessible(true);
            String processedSql = (String) processSelectMethod.invoke(tenantInterceptor, joinSql, tenantId);
            assertTrue(processedSql.contains("tenant_id"), "处理后的JOIN SQL应包含租户ID过滤条件");
        } catch (Exception e) {
            fail("反射调用方法失败: " + e.getMessage());
        }
    }
    
    /**
     * 测试增强多租户支持方法
     */
    @Test
    public void testEnhanceMultiTenantSupport() {
        // 验证enhanceMultiTenantSupport方法可以正常执行
        tenantInterceptor.enhanceMultiTenantSupport();
        // 由于这是一个简单的方法调用，没有返回值，只需验证它不抛出异常
        assertTrue(true, "方法调用成功");
    }
}
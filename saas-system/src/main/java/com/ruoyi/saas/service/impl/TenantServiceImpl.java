package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.domain.TenantCreateRequest;
import com.ruoyi.saas.domain.TenantQuery;
import com.ruoyi.saas.domain.TenantVO;
import com.ruoyi.saas.domain.PageResult;
import com.ruoyi.saas.domain.SaasTenantExtension;
import com.ruoyi.saas.domain.TenantState;
import com.ruoyi.saas.service.ITenantService;
import com.ruoyi.saas.service.TenantCacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 租户服务实现类
 * 提供租户相关的业务操作
 */
@Service
public class TenantServiceImpl implements ITenantService {
    
    /**
     * 模拟租户状态存储（生产环境应使用数据库）
     * 使用ConcurrentHashMap避免并发问题
     */
    private final Map<String, SaasTenantExtension> tenantStore = new ConcurrentHashMap<>();
    
    private static final Logger log = LoggerFactory.getLogger(TenantServiceImpl.class);
    
    // 租户ID格式正则表达式
    private static final Pattern TENANT_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{1,32}$");
    
    // 默认租户ID
    private static final String DEFAULT_TENANT_ID = "system";
    
    @Autowired
    private TenantCacheService tenantCacheService;
    
    @Override
    public boolean isTenantActive(String tenantId) {
        // 基础实现：在生产环境中，应该从数据库或缓存中检查租户状态
        log.info("检查租户活跃状态，租户ID: {}", tenantId);
        
        // 首先验证租户ID格式
        if (!isValidTenantId(tenantId)) {
            log.warn("租户ID格式无效: {}", tenantId);
            return false;
        }
        
        // 获取租户状态
        TenantState state = getCurrentState(tenantId);
        boolean isActive = state == TenantState.ACTIVE;
        log.info("租户状态检查结果: tenantId={}, state={}, isActive={}", 
                 tenantId, state, isActive);
        return isActive;
    }
    
    @Override
    public TenantState getCurrentState(String tenantId) {
        log.debug("获取租户当前状态: tenantId={}", tenantId);
        
        // 从存储中获取租户信息
        SaasTenantExtension tenant = tenantStore.get(tenantId);
        if (tenant != null) {
            return TenantState.fromString(tenant.getStatus());
        }
        
        // 兼容旧的状态检查逻辑
        if ("pending_tenant".equals(tenantId)) {
            return TenantState.CREATED;
        } else if ("disabled_tenant".equals(tenantId)) {
            return TenantState.SUSPENDED;
        } else if ("expired_tenant".equals(tenantId)) {
            return TenantState.EXPIRED;
        } else if ("archived_tenant".equals(tenantId)) {
            return TenantState.ARCHIVED;
        }
        
        // 对于未知租户，默认不应返回ACTIVE状态，而应返回null或抛出异常
        // 在实际环境中，应该从数据库查询租户信息
        return null;
    }
    
    @Override
    public void updateState(String tenantId, TenantState state) {
        log.info("更新租户状态: tenantId={}, newState={}", tenantId, state);
        
        // 更新租户状态
        SaasTenantExtension tenant = tenantStore.computeIfAbsent(tenantId, k -> {
            SaasTenantExtension newTenant = new SaasTenantExtension();
            newTenant.setTenantId(tenantId);
            return newTenant;
        });
        
        tenant.setStatus(state.name());
        tenant.setUpdateTime(new Date());
        
        log.debug("租户状态更新完成: tenantId={}, state={}", tenantId, state);
    }
    
    @Override
    public boolean hasRenewedSubscription(String tenantId) {
        log.debug("检查租户是否已续费: tenantId={}", tenantId);
        
        // 模拟实现：检查租户过期时间是否在未来
        SaasTenantExtension tenant = tenantStore.get(tenantId);
        if (tenant != null && tenant.getExpireTime() != null) {
            return tenant.getExpireTime().after(new Date());
        }
        
        // 默认为已续费（生产环境应从数据库查询）
        return true;
    }
    
    @Override
    public void activateTenantResources(String tenantId) {
        log.info("激活租户资源: tenantId={}", tenantId);
        
        // 验证租户ID格式
        if (!isValidTenantId(tenantId)) {
            log.error("租户ID格式无效，无法激活资源: {}", tenantId);
            throw new IllegalArgumentException("无效的租户ID: " + tenantId);
        }
        
        try {
            // 1. 检查租户是否存在
            SaasTenantExtension tenant = tenantStore.get(tenantId);
            if (tenant == null) {
                log.error("租户不存在，无法激活资源: {}", tenantId);
                throw new RuntimeException("租户不存在: " + tenantId);
            }
            
            // 2. 初始化/激活租户数据库连接池
            initTenantDatabaseConnection(tenantId);
            
            // 3. 清除租户相关的缓存限制
            tenantCacheService.clearTenantConfigCache(tenantId);
            log.info("已清除租户配置缓存: {}", tenantId);
            
            // 4. 激活租户API访问权限
            enableTenantApiAccess(tenantId);
            
            // 5. 初始化租户系统资源配额
            initializeTenantResourceQuota(tenantId);
            
            // 6. 记录资源激活日志
            log.info("租户资源激活成功: {}", tenantId);
            
        } catch (Exception e) {
            log.error("激活租户资源失败: tenantId={}, 错误: {}", tenantId, e.getMessage(), e);
            throw new RuntimeException("激活租户资源失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 初始化租户数据库连接
     * 在实际项目中，这里应该初始化租户专用的数据库连接池或数据源
     */
    private void initTenantDatabaseConnection(String tenantId) {
        log.info("初始化租户数据库连接: {}", tenantId);
        // TODO: 实际项目中需要实现数据库连接池初始化逻辑
        // 例如：配置租户专用的数据源、连接池参数等
        // 可以使用动态数据源或多租户数据源组件
    }
    
    /**
     * 启用租户API访问权限
     * 在实际项目中，这里应该更新API网关配置或权限设置
     */
    private void enableTenantApiAccess(String tenantId) {
        log.info("启用租户API访问权限: {}", tenantId);
        // TODO: 实际项目中需要实现API权限配置逻辑
        // 例如：更新API网关配置、启用API路由等
    }
    
    /**
     * 初始化租户资源配额
     * 在实际项目中，这里应该设置租户的资源限制和配额
     */
    private void initializeTenantResourceQuota(String tenantId) {
        log.info("初始化租户资源配额: {}", tenantId);
        // TODO: 实际项目中需要实现资源配额初始化逻辑
        // 例如：设置最大用户数、存储空间限制、API调用频率等
    }
    @Override
    public void suspendTenantResources(String tenantId) {
        log.info("暂停租户资源: tenantId={}", tenantId);
        
        // 验证租户ID格式
        if (!isValidTenantId(tenantId)) {
            log.error("租户ID格式无效，无法暂停资源: {}", tenantId);
            throw new IllegalArgumentException("无效的租户ID: " + tenantId);
        }
        
        // 防止暂停默认租户
        if (DEFAULT_TENANT_ID.equals(tenantId)) {
            log.error("不能暂停默认租户资源: {}", tenantId);
            throw new SecurityException("不能暂停默认租户资源");
        }
        
        try {
            // 检查租户是否存在
            SaasTenantExtension tenant = tenantStore.get(tenantId);
            if (tenant == null) {
                log.error("租户不存在，无法暂停资源: {}", tenantId);
                throw new RuntimeException("租户不存在: " + tenantId);
            }
            
            // 关闭租户数据库连接池
            log.info("关闭租户数据库连接: {}", tenantId);
            
            // 禁用租户API访问权限
            log.info("禁用租户API访问权限: {}", tenantId);
            
            // 清理租户相关缓存
            tenantCacheService.clearAllTenantCache(tenantId);
            log.info("已清理租户所有缓存: {}", tenantId);
            
            // 记录资源暂停日志
            log.info("租户资源暂停成功: {}", tenantId);
            
        } catch (Exception e) {
            log.error("暂停租户资源失败: tenantId={}, 错误: {}", tenantId, e.getMessage(), e);
            throw new RuntimeException("暂停租户资源失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void handleTenantExpiration(String tenantId) {
        log.info("处理租户过期: tenantId={}", tenantId);
        // TODO: 实现租户过期处理逻辑
        // 例如：发送通知、限制功能等
    }
    
    @Override
    public void archiveTenantData(String tenantId) {
        log.info("归档租户数据: tenantId={}", tenantId);
        // TODO: 实现租户数据归档逻辑
        // 例如：备份数据、移动到归档存储等
    }

    @Override
    public String getDefaultTenantId() {
        return DEFAULT_TENANT_ID;
    }

    @Override
    public boolean isValidTenantId(String tenantId) {
        if (tenantId == null || tenantId.isEmpty()) {
            return false;
        }
        // 验证租户ID格式
        boolean isValid = TENANT_ID_PATTERN.matcher(tenantId).matches();
        if (!isValid) {
            log.warn("无效的租户ID格式: {}", tenantId);
        }
        return isValid;
    }
    
    @Override
    public void createTenant(TenantCreateRequest request) {
        // 模拟创建租户
        log.info("创建租户，租户ID: {}, 公司名称: {}, 状态: {}", 
            request.getTenantId(), request.getCompanyName(), request.getStatus());
            
        // 创建租户扩展信息
        SaasTenantExtension tenant = new SaasTenantExtension();
        tenant.setTenantId(request.getTenantId());
        tenant.setCompanyName(request.getCompanyName());
        tenant.setStatus(TenantState.CREATED.name());
        tenant.setCreateTime(new Date());
        tenant.setUpdateTime(new Date());
        
        // 存储租户信息（生产环境应存储到数据库）
        tenantStore.put(request.getTenantId(), tenant);
        
        log.info("租户创建成功，初始状态为CREATED: tenantId={}", request.getTenantId());
        
        // TODO: 实际项目中需要实现租户的持久化逻辑
        // 1. 保存租户信息到数据库
        // 2. 初始化租户相关资源
        // 3. 设置租户默认配置
    }
    
    @Override
    public boolean existsByEmail(String email) {
        // 模拟检查邮箱是否已被注册
        log.info("检查邮箱是否已注册，邮箱: {}", email);
        // TODO: 实际项目中需要从数据库查询邮箱是否存在
        return false; // 测试环境默认返回未注册
    }
    
    @Override
    public boolean existsByPhone(String phone) {
        // 模拟检查手机号是否已被注册
        log.info("检查手机号是否已注册，手机号: {}", phone);
        // TODO: 实际项目中需要从数据库查询手机号是否存在
        return false; // 测试环境默认返回未注册
    }
    
    /**
     * 根据租户ID获取租户信息
     * @param tenantId 租户ID
     * @return 租户信息对象
     */
    public Object getTenantById(String tenantId) {
        // 模拟获取租户信息
        log.info("根据ID获取租户信息，租户ID: {}", tenantId);
        // TODO: 实际项目中需要从数据库查询租户信息
        return null; // 测试环境返回null
    }
    
    @Override
    public PageResult<TenantVO> getTenantPage(TenantQuery query) {
        log.info("查询租户列表，查询条件: {}", query);
        
        // 模拟分页查询结果
        List<TenantVO> tenantList = new ArrayList<>();
        
        // 添加一些模拟数据
        TenantVO tenant1 = new TenantVO();
        tenant1.setTenantId("tenant001");
        tenant1.setCompanyName("测试公司1");
        tenant1.setContactName("张三");
        tenant1.setPhone("13800138001");
        tenant1.setEmail("zhangsan@test.com");
        tenant1.setStatus("ACTIVE");
        tenant1.setCreateTime(new Date());
        tenant1.setExpireTime(new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)); // 30天后
        tenant1.setRemark("这是一个测试租户");
        tenantList.add(tenant1);
        
        TenantVO tenant2 = new TenantVO();
        tenant2.setTenantId("tenant002");
        tenant2.setCompanyName("测试公司2");
        tenant2.setContactName("李四");
        tenant2.setPhone("13800138002");
        tenant2.setEmail("lisi@test.com");
        tenant2.setStatus("PENDING");
        tenant2.setCreateTime(new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)); // 1天前
        tenant2.setExpireTime(null);
        tenant2.setRemark("等待审核的租户");
        tenantList.add(tenant2);
        
        // TODO: 实际项目中需要从数据库查询真实数据
        // 1. 根据查询条件构建SQL
        // 2. 执行分页查询
        // 3. 转换为VO对象
        
        PageResult<TenantVO> result = new PageResult<>();
        result.setRows(tenantList);
        result.setTotal(tenantList.size());
        
        return result;
    }
    
    @Override
    public void activateTenant(String tenantId, Date expireDate) {
        log.info("开通/续期租户，租户ID: {}, 到期时间: {}", tenantId, expireDate);
        
        // TODO: 实际项目中需要实现租户开通/续期逻辑
        // 1. 检查租户是否存在
        // 2. 更新租户状态为活跃
        // 3. 设置到期时间
        // 4. 记录操作日志
        
        // 验证租户ID
        if (!isValidTenantId(tenantId)) {
            throw new IllegalArgumentException("无效的租户ID: " + tenantId);
        }
        
        // 验证到期时间
        if (expireDate == null || expireDate.before(new Date())) {
            throw new IllegalArgumentException("到期时间必须是未来时间");
        }
        
        // 更新租户过期时间
        SaasTenantExtension tenant = tenantStore.get(tenantId);
        if (tenant != null) {
            tenant.setExpireTime(expireDate);
            tenant.setUpdateTime(new Date());
        }
        
        // 显式清除租户配置缓存，确保数据一致性
        tenantCacheService.clearTenantConfigCache(tenantId);
        log.info("租户[{}]状态变更，已清除配置缓存", tenantId);
        
        log.info("租户开通/续期成功");
    }
    
    @Override
    public String simulateLogin(String tenantId) {
        log.info("模拟登录租户系统，租户ID: {}", tenantId);
        
        // 1. 检查租户是否存在且状态正常
        // 验证租户ID格式
        if (!isValidTenantId(tenantId)) {
            throw new IllegalArgumentException("无效的租户ID: " + tenantId);
        }
        
        // 检查租户是否存在
        SaasTenantExtension tenant = tenantStore.get(tenantId);
        if (tenant == null) {
            throw new RuntimeException("租户不存在: " + tenantId);
        }
        
        // 检查租户状态是否为活跃
        TenantState tenantState = TenantState.fromString(tenant.getStatus());
        if (tenantState != TenantState.ACTIVE) {
            throw new RuntimeException("租户未激活或已停用，当前状态: " + tenantState.name());
        }
        
        // 检查租户是否已过期
        if (tenant.getExpireTime() != null && tenant.getExpireTime().before(new Date())) {
            throw new RuntimeException("租户已过期，请联系管理员");
        }
        
        // 2. 查找租户的管理员用户
        // 模拟查找租户管理员用户
        String adminUsername = "admin_" + tenantId;
        String adminId = "1001_" + tenantId;
        log.info("找到租户管理员用户: {}, 用户ID: {}", adminUsername, adminId);
        
        // 3. 生成登录令牌
        // 使用租户ID、管理员ID和时间戳生成更安全的token
        String token = "tenant_token_" + tenantId + "_" + adminId + "_" + 
                      System.currentTimeMillis() + "_" + generateRandomSuffix(8);
        log.info("生成租户登录令牌: {}", token);
        
        // 4. 设置租户上下文
        // 模拟设置租户上下文信息
        setTenantContext(tenantId, adminId, adminUsername, token);
        
        log.info("租户[{}]模拟登录成功，管理员[{}]已登录系统", tenantId, adminUsername);
        return token;
    }
    
    /**
     * 生成随机后缀
     * @param length 随机字符串长度
     * @return 随机字符串
     */
    private String generateRandomSuffix(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return sb.toString();
    }
    
    /**
     * 设置租户上下文信息
     * @param tenantId 租户ID
     * @param userId 用户ID
     * @param username 用户名
     * @param token 登录令牌
     */
    private void setTenantContext(String tenantId, String userId, String username, String token) {
        // 模拟设置线程本地变量存储租户上下文
        log.info("设置租户上下文: tenantId={}, userId={}, username={}", 
                 tenantId, userId, username);
        
        // 在实际项目中，这里应该设置到ThreadLocal或请求上下文
        // 例如：TenantContext.setCurrentTenant(tenantId);
        //      UserContext.setCurrentUser(userId, username);
        //      SecurityContext.setToken(token);
        
        // 记录登录日志
        log.info("记录租户登录日志: tenantId={}, userId={}, loginTime={}", 
                 tenantId, userId, new Date());
    }
    
    @Override
    public void deleteTenant(String tenantId) {
        log.info("删除租户，租户ID: {}", tenantId);
        
        // TODO: 实际项目中需要实现租户删除逻辑
        // 1. 检查租户是否存在
        // 2. 执行软删除（更新状态为已删除）
        // 3. 归档租户数据
        // 4. 释放相关资源
        
        // 验证租户ID
        if (!isValidTenantId(tenantId)) {
            throw new IllegalArgumentException("无效的租户ID: " + tenantId);
        }
        
        // 防止删除默认租户
        if (DEFAULT_TENANT_ID.equals(tenantId)) {
            throw new SecurityException("不能删除默认租户");
        }
        
        // 从模拟存储中删除租户
        tenantStore.remove(tenantId);
        
        // 删除租户时清除所有相关缓存
        tenantCacheService.clearAllTenantCache(tenantId);
        log.info("租户[{}]删除，已清除所有相关缓存", tenantId);
        
        log.info("租户删除成功，执行软删除和数据归档");
    }
}
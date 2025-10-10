非侵入式开发，非必要不动若依框架代码，只开发指令范围内代码，如下：

认真检查上述生成代码，是否存在与指令不符、是否有重复定义、重复注册、重复引用、代码冲突、逻辑错误等问题

重要：启动失败时，trae an AI先注释掉影响若依框架前后台启动的内容，然后逐步一项项放开，找出问题


# SaaS多租户开发计划（非侵入式架构）

## 非侵入式设计原则

### 核心设计理念
- **零核心修改**：不修改若依框架源码，只通过扩展实现
- **插件化集成**：所有多租户功能以插件形式存在
- **配置驱动**：通过配置文件启用/禁用多租户特性
- **热插拔设计**：可随时移除多租户功能而不影响核心业务
- **最小化实现**：只保留租户管理核心功能
- **简洁有效**：确保每个功能点都有明确的业务价值

## 多租户架构概述

### 核心设计理念
- **租户隔离模型**：基于新注册公司的业务数据完全隔离
- **角色分层设计**：超级管理员、租户管理员和普通用户三层角色体系
- **数据安全保障**：业务数据严格按租户隔离，防止跨租户访问
- **简化注册流程**：降低注册门槛，提高用户体验
- **扩展而非修改**：所有功能通过扩展实现，保持若依框架纯净

### 开发顺序原则
- **数据库扩展**：新增扩展表而非修改原表结构
- **配置驱动开发**：基于配置文件控制功能启用/禁用
- **身份认证优先**：实现多公司注册登录功能，建立租户身份识别基础设施
- **数据隔离随后**：使用MyBatis插件实现透明的数据隔离
- **管理功能完善**：开发独立的超级管理员后台模块

## 关键设计决策

### 1. 租户标识方案
- 使用company_name作为业务标识（用户可见）
- 内部使用tenant_id（companyName的MD5前8位 + 随机数）作为技术标识
- 注册时自动检查公司名称唯一性

### 2. 管理员权限设计
- 超级管理员：管理所有租户，可进入任何租户系统
- 租户管理员：只能管理自己租户内的用户和数据
- 普通用户：仅限业务操作

### 3. 数据清理策略
- 软删除：租户禁用后数据保留30天
- 数据归档：删除租户时重要业务数据归档存储
- 实时隔离：租户只能看到自己的数据

## 第一阶段：核心实现（步骤1-16）

### 步骤1：核心表结构设计（非侵入式）
**目标**：设计非侵入式的多租户核心表结构，不修改原表

**开发任务**：
- 创建租户扩展信息表
- 创建租户-用户关联表
- 保留原表结构不变，通过拦截器实现数据隔离

**参考代码**：
```sql
-- 独立的多租户扩展表（不修改若依原表）
CREATE TABLE `saas_tenant_extension` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` varchar(32) NOT NULL COMMENT '租户ID',
  `company_name` varchar(200) NOT NULL COMMENT '公司名称',
  `contact_info` json DEFAULT NULL COMMENT '联系信息JSON',
  `product_type` varchar(50) DEFAULT NULL COMMENT '产品类型',
  `status` varchar(20) DEFAULT 'PENDING' COMMENT '状态',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant` (`tenant_id`),
  UNIQUE KEY `uk_company` (`company_name`)
) ENGINE=InnoDB COMMENT='SaaS租户扩展表';

-- 租户-用户关联表（不修改sys_user表）
CREATE TABLE `saas_tenant_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` varchar(32) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `user_type` varchar(20) DEFAULT 'MEMBER' COMMENT '用户类型',
  `join_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_user` (`tenant_id`,`user_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB COMMENT='租户用户关联表';
```

**验证标准**：
- 表结构设计合理，字段定义准确
- 索引设计优化查询性能
- 外键关联确保数据完整性

### 步骤2：配置层扩展
**目标**：实现独立的多租户配置，支持功能开关和灵活配置

**开发任务**：
- 创建独立的多租户配置文件
- 实现条件化Bean加载
- 支持通过配置控制租户隔离级别

**参考代码**：
```yaml
# application-saas.yml (独立配置文件)
saas:
  enabled: true
  phase: 1  # 渐进式启用阶段：1-基础功能，2-高级功能，3-完整功能
  multi-tenant:
    enabled: true
    isolation-level: DATABASE  # DATABASE/SCHEMA/TABLE
    auto-register: true
    default-product: performance
    tenant-id-generator-type: SIMPLE  # SIMPLE或SECURE
  
  tenant:
    table-prefix: saas_
    system-tenant-id: system
    default-expire-days: 30
    isolation-tables: training_record,performance_item,business_data  # 需要租户隔离的业务表
  
  # 性能相关配置
  performance:
    tenant-interceptor: true  # 可关闭租户拦截器进行性能对比
    cache-optimization: true
    batch-operation-size: 1000
    query-timeout: 3000
    
  # 容错与回退配置
  fallback:
    enabled: true
    error-threshold: 5  # 错误阈值
    recovery-timeout: 30000  # 恢复超时时间(ms)
    fallback-to-single-tenant: true  # 出错时是否回退到单租户模式
```

```java
@Configuration
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true")
public class SaasAutoConfiguration {
    
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
    public TenantContextManager tenantContextManager() {
        // 创建完全独立的租户上下文管理器，不依赖若依SecurityUtils的修改
        return new TenantContextManager();
    }
    
    @Bean
    @ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
    public NonIntrusiveTenantInterceptor tenantInterceptor() {
        return new NonIntrusiveTenantInterceptor();
    }
}

/**
 * 渐进式多租户功能启用配置
 * 支持分阶段引入多租户功能，降低实施风险
 */
@Configuration
public class GradualSaasEnableConfig {
    
    // 第一阶段：只启用注册和基础隔离（必须）
    @Bean
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 1")
    public TenantRegisterService tenantRegisterService() {
        return new TenantRegisterService();
    }
    
    @Bean
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 1")
    public TenantContextFilter tenantContextFilter() {
        return new TenantContextFilter();
    }
    
    // 第二阶段：启用高级功能
    @Bean  
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 2")
    public AdvancedTenantQuotaManager quotaManager() {
        return new AdvancedTenantQuotaManager();
    }
    
    @Bean
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 2")
    public TenantMonitoringService monitoringService() {
        return new TenantMonitoringService();
    }
    
    // 第三阶段：启用完整功能
    @Bean
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 3")
    public TenantDataComplianceService complianceService() {
        return new TenantDataComplianceService();
    }
    
    @Bean
    @ConditionalOnExpression("${saas.enabled} && ${saas.phase} >= 3")
    public TenantFeatureFallback featureFallback() {
        return new TenantFeatureFallback();
    }
}```

**验证标准**：
- 配置文件能正确控制多租户功能的启用/禁用
- 条件化Bean加载正常工作
- 配置更改后无需重启即可生效

### 步骤3：租户上下文管理（完全独立）
**目标**：实现完全独立的租户上下文管理，不修改若依SecurityUtils

**开发任务**：
- 实现租户上下文管理器
- 支持多种租户ID获取方式
- 通过租户-用户关联表推导当前用户所属租户

**参考代码**：
```java
/**
 * 租户上下文类
 */
public class TenantContext {
    private String tenantId;
    
    public TenantContext(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public String getTenantId() {
        return tenantId;
    }
}

/**
 * 租户上下文管理器（独立于若依SecurityUtils）
 */
@Component
public class TenantContextManager {
    private static final ThreadLocal<TenantContext> CONTEXT = new ThreadLocal<>();
    
    @Autowired
    private TenantUserService tenantUserService;
    
    /**
     * 设置当前租户上下文（通过AOP自动调用）
     */
    public void setTenantContext(HttpServletRequest request) {
        // 1. 尝试从请求头获取租户ID
        String tenantId = request.getHeader("X-Tenant-Id");
        
        // 2. 从登录用户信息推导租户
        if (tenantId == null) {
            tenantId = deriveTenantFromUser();
        }
        
        // 3. 从URL路径提取租户信息
        if (tenantId == null) {
            tenantId = extractTenantFromPath(request);
        }
        
        TenantContext context = new TenantContext(tenantId);
        CONTEXT.set(context);
    }
    
    private String extractTenantFromPath(HttpServletRequest request) {
        String path = request.getRequestURI();
        // 从路径中提取租户信息，如 /tenant/{tenantId}/api/*
        String[] parts = path.split("/");
        if (parts.length >= 3 && "tenant".equals(parts[1])) {
            return parts[2];
        }
        return null;
    }
    
    /**
     * 从当前登录用户推导租户（不依赖若依用户表改造）
     */
    private String deriveTenantFromUser() {
        try {
            // 通过若依SecurityUtils获取当前用户（不修改若依代码）
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof LoginUser) {
                LoginUser loginUser = (LoginUser) principal;
                Long userId = loginUser.getUser().getUserId();
                
                // 查询租户关联表获取租户ID
                return tenantUserService.getTenantIdByUserId(userId);
            }
        } catch (Exception e) {
            // 忽略异常，返回默认租户
        }
        return "system";
    }
    
    public static String getCurrentTenantId() {
        TenantContext context = CONTEXT.get();
        return context != null ? context.getTenantId() : "system";
    }
    
    public static void clear() {
        CONTEXT.remove();
    }
    
    public static boolean isSystemTenant() {
        return "system".equals(getCurrentTenantId());
    }
}
```

**验证标准**：
- 租户上下文正确设置和获取
- 支持多种租户ID获取方式
- 不修改若依源码实现租户关联

### 步骤4：租户ID生成机制
**目标**：实现高效、唯一的租户ID生成策略

**开发任务**：
- 开发基于公司名称的租户ID生成器
- 实现租户ID唯一性校验
- 确保生成的租户ID简短且易于识别

**参考代码**：
```java
/**
 * 租户ID生成器工厂
 * 支持配置选择不同的租户ID生成策略
 */
@Configuration
public class TenantIdGeneratorConfig {
    
    @Value("${saas.multi-tenant.tenant-id-generator-type:SIMPLE}")
    private String generatorType;
    
    @Bean
    @ConditionalOnMissingBean
    public TenantIdGenerator tenantIdGenerator() {
        if ("SECURE".equalsIgnoreCase(generatorType)) {
            return new SecureTenantIdGenerator();
        } else {
            return new SimpleTenantIdGenerator();
        }
    }
}

/**
 * 租户ID生成器接口
 */
public interface TenantIdGenerator {
    String generateTenantId(String companyName);
}

/**
 * 简化版租户ID生成器
 * 适用于中小项目，生成简单易识别的租户ID
 */
@Component
public class SimpleTenantIdGenerator implements TenantIdGenerator {
    
    @Override
    public String generateTenantId(String companyName) {
        // 移除非字母数字字符并转为小写
        String base = companyName.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        // 限制长度，防止过长
        if (base.length() > 20) {
            base = base.substring(0, 20);
        }
        // 添加时间戳后4位作为唯一标识
        long timestampSuffix = System.currentTimeMillis() % 10000;
        return base + "-" + timestampSuffix;
    }
}

/**
 * 安全版租户ID生成器
 * 适用于对安全性要求较高的项目
 */
@Component
public class SecureTenantIdGenerator implements TenantIdGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();
    
    @Override
    public String generateTenantId(String companyName) {
        try {
            // 计算公司名称的MD5哈希
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(companyName.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            
            // 取前8位十六进制字符
            for (int i = 0; i < 4; i++) {
                sb.append(String.format("%02x", hashBytes[i]));
            }
            
            // 添加4位随机数
            int randomNum = RANDOM.nextInt(9000) + 1000;
            sb.append(randomNum);
            
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("生成租户ID失败", e);
        }
    }
}
```

**验证标准**：
- 生成的租户ID格式正确
- 相同公司名生成相同的基础前缀
- 租户ID具有足够的唯一性

### 步骤4.1：租户上下文错误处理与回退机制

**开发任务**：
- 实现租户上下文异常捕获和自动回退机制
- 添加错误阈值监控和熔断器保护
- 确保在极端情况下能够安全降级

**参考代码**：
```java
/**
 * 租户上下文错误处理与回退管理器
 */
@Configuration
public class TenantErrorHandlerConfig {
    
    @Value("${saas.fallback.error-threshold:5}")
    private int errorThreshold;
    
    @Value("${saas.fallback.fallback-to-single-tenant:false}")
    private boolean fallbackToSingleTenant;
    
    private AtomicInteger errorCount = new AtomicInteger(0);
    private AtomicBoolean fallbackMode = new AtomicBoolean(false);
    
    @Bean
    public TenantContextErrorHandler tenantContextErrorHandler() {
        final Logger log = LoggerFactory.getLogger(TenantErrorHandlerConfig.class);
        return new TenantContextErrorHandler() {
            @Override
            public boolean handleTenantContextError(Exception e) {
                log.error("租户上下文错误: {}", e.getMessage());
                
                // 增加错误计数
                int currentCount = errorCount.incrementAndGet();
                
                // 检查是否达到错误阈值
                if (currentCount >= errorThreshold) {
                    fallbackMode.set(true);
                    log.warn("达到错误阈值，进入租户降级模式");
                    
                    if (fallbackToSingleTenant) {
                        // 回退到单租户模式
                        TenantContext.clear();
                        log.warn("已回退到单租户模式，请检查系统配置");
                    }
                }
                
                // 30秒后重置错误计数
                if (currentCount % errorThreshold == 0) {
                    resetErrorCountWithDelay();
                }
                
                return fallbackMode.get();
            }
            
            @Override
            public boolean isFallbackMode() {
                return fallbackMode.get();
            }
            
            private void resetErrorCountWithDelay() {
                new Thread(() -> {
                    try {
                        Thread.sleep(30000);
                        errorCount.set(0);
                        if (fallbackMode.get()) {
                            log.info("尝试恢复正常模式");
                            fallbackMode.set(false);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            }
        };
    }
    
    @Bean
    public TenantFeatureFallback tenantFeatureFallback() {
        final Logger log = LoggerFactory.getLogger(TenantErrorHandlerConfig.class);
        return new TenantFeatureFallback() {
            @Override
            public Object fallbackFeature(String featureName, Object[] args) {
                log.warn("功能回退: {}, 参数: {}", featureName, Arrays.toString(args));
                // 为不同功能提供不同的回退策略
                switch (featureName) {
                    case "getTenantQuota":
                        return new TenantQuota();
                    case "checkResourceUsage":
                        return true; // 紧急情况下允许资源使用
                    default:
                        return null;
                }
            }
        };
    }
}

/**
 * 租户上下文错误处理器接口
 */
public interface TenantContextErrorHandler {
    boolean handleTenantContextError(Exception e);
    boolean isFallbackMode();
}

/**
 * 租户功能回退接口
 */
public interface TenantFeatureFallback {
    Object fallbackFeature(String featureName, Object[] args);
}```

### 步骤5：培训记录管理作为多租户测试模块
**目标**：将培训记录管理功能作为多租户隔离机制的测试模块，验证非侵入式架构设计的有效性

**开发任务**：
- 将培训记录表配置为租户隔离表
- 实现租户级别的培训记录CRUD操作
- 添加租户隔离验证测试用例
- 验证多租户环境下的数据隔离有效性

**配置说明**：
```yaml
# 在application-saas.yml中添加培训记录表到租户隔离配置
saas:
  tenant:
    isolation-tables: 
      - saas_training_record
      - sys_user  # 其他需要隔离的表
```

**参考代码**：
```java
/**
 * 多租户环境下的培训记录服务增强实现
 */
@Service
@Primary
public class MultiTenantTrainingRecordServiceImpl implements ISaasTrainingRecordService {
    
    @Autowired
    private SaasTrainingRecordMapper trainingRecordMapper;
    
    @Autowired
    private TenantContextErrorHandler errorHandler;
    
    @Override
    public List<SaasTrainingRecord> selectSaasTrainingRecordList(SaasTrainingRecord record) {
        try {
            // 自动注入当前租户ID，确保数据隔离
            String tenantId = TenantContextManager.getCurrentTenantId();
            
            // 如果是系统租户，不进行租户过滤（用于管理）
            if (!TenantContextManager.isSystemTenant()) {
                record.setTenantId(tenantId);
            }
            
            return trainingRecordMapper.selectSaasTrainingRecordList(record);
        } catch (Exception e) {
            // 使用错误处理和回退机制
            if (errorHandler.handleTenantContextError(e)) {
                // 回退模式：返回空列表或默认数据
                return Collections.emptyList();
            }
            throw e;
        }
    }
    
    @Override
    public int insertSaasTrainingRecord(SaasTrainingRecord record) {
        try {
            // 自动设置当前租户ID（使用字符串类型租户ID）
            String tenantId = TenantContextManager.getCurrentTenantId();
            record.setTenantId(tenantId);
            
            // 设置创建人信息
            record.setCreateBy(SecurityUtils.getUsername());
            record.setCreateTime(new Date());
            
            return trainingRecordMapper.insertSaasTrainingRecord(record);
        } catch (Exception e) {
            errorHandler.handleTenantContextError(e);
            throw e;
        }
    }
}

/**
 * 培训记录多租户测试用例
 */
@SpringBootTest
public class TrainingRecordMultiTenantTest {
    
    @Autowired
    private ISaasTrainingRecordService trainingRecordService;
    
    @Autowired
    private TenantContextManager tenantContextManager;
    
    @Test
    public void testTenantIsolation() {
        // 设置租户A
        tenantContextManager.setTenantContext(new TenantContext("tenantA"));
        
        // 为租户A创建培训记录
        SaasTrainingRecord recordA = new SaasTrainingRecord();
        recordA.setName("张三");
        recordA.setTrainingTime(new Date());
        recordA.setTrainingContent("安全培训");
        trainingRecordService.insertSaasTrainingRecord(recordA);
        
        // 切换到租户B
        tenantContextManager.setTenantContext(new TenantContext("tenantB"));
        
        // 为租户B创建培训记录
        SaasTrainingRecord recordB = new SaasTrainingRecord();
        recordB.setName("李四");
        recordB.setTrainingTime(new Date());
        recordB.setTrainingContent("产品培训");
        trainingRecordService.insertSaasTrainingRecord(recordB);
        
        // 验证租户B只能看到自己的数据
        List<SaasTrainingRecord> listB = trainingRecordService.selectSaasTrainingRecordList(new SaasTrainingRecord());
        assertEquals(1, listB.size());
        assertEquals("李四", listB.get(0).getName());
        
        // 切换回租户A验证数据隔离
        tenantContextManager.setTenantContext(new TenantContext("tenantA"));
        List<SaasTrainingRecord> listA = trainingRecordService.selectSaasTrainingRecordList(new SaasTrainingRecord());
        assertEquals(1, listA.size());
        assertEquals("张三", listA.get(0).getName());
    }
    
    @Test
    public void testErrorFallback() {
        // 测试错误处理和回退机制
        try {
            // 模拟异常场景
            tenantContextManager.clear();
            List<SaasTrainingRecord> result = trainingRecordService.selectSaasTrainingRecordList(new SaasTrainingRecord());
            // 验证系统是否正常处理并返回空列表
            assertTrue(result != null, "异常处理后应返回有效列表");
        } catch (Exception e) {
            System.out.println("异常处理测试通过: " + e.getMessage());
        }
    }
}

/**
 * 培训记录多租户测试控制器
 * 用于手动验证多租户隔离功能
 */
@RestController
@RequestMapping("/saas/test/training")
public class TrainingRecordTestController {
    
    @Autowired
    private ISaasTrainingRecordService trainingRecordService;
    
    @GetMapping("/verify-isolation")
    public AjaxResult verifyIsolation() {
        // 获取当前租户信息
        String tenantId = TenantContextManager.getCurrentTenantId();
        boolean isSystemTenant = TenantContextManager.isSystemTenant();
        
        // 获取当前租户的培训记录
        List<SaasTrainingRecord> records = trainingRecordService.selectSaasTrainingRecordList(new SaasTrainingRecord());
        
        Map<String, Object> result = new HashMap<>();
        result.put("currentTenantId", tenantId);
        result.put("isSystemTenant", isSystemTenant);
        result.put("recordCount", records.size());
        result.put("records", records);
        
        return AjaxResult.success("多租户隔离验证", result);
    }
    
    @PostMapping("/create-test-data")
    public AjaxResult createTestData() {
        // 创建测试数据，验证数据是否正确归属到当前租户
        SaasTrainingRecord record = new SaasTrainingRecord();
        record.setName("测试用户" + new Random().nextInt(1000));
        record.setTrainingTime(new Date());
        record.setTrainingContent("多租户测试内容");
        
        int result = trainingRecordService.insertSaasTrainingRecord(record);
        return AjaxResult.success("测试数据创建结果: " + result);
    }
}
```

**验证标准**：
1. 不同租户之间的培训记录数据完全隔离
2. 系统租户能够查看所有租户数据（用于管理）
3. 租户只能操作自己的数据，无法访问其他租户数据
4. 异常情况下能够正确触发回退机制
5. 非侵入式租户拦截器正确为培训记录表添加租户过滤条件
6. 培训记录的CRUD操作在多租户环境下正常工作

### 步骤6：租户注册API实现
**目标**：实现简化高效的租户注册API

**开发任务**：
- 实现租户注册Controller
- 开发灵活的验证方式（手机/邮箱二选一）
- 设置注册后状态为"待审核"
- 集成验证码服务
- 优化用户输入验证和错误提示
- 确保二选一验证逻辑的健壮性

**参考代码**：
```java
@RestController
@RequestMapping("/saas/tenant")
public class SaasTenantRegisterController {
    @Autowired
    private TenantService tenantService;
    
    @Autowired
    private TenantAdminAccountService tenantAdminAccountService;
    
    @Autowired
    private EmailVerificationService emailVerificationService;
    
    @Autowired
    private SmsVerificationService smsVerificationService;
    
    @Autowired
    private CaptchaService captchaService;
    
    @Autowired
    private TenantIdGenerator tenantIdGenerator;
    
    /**
     * 租户注册
     */
    @PostMapping("/register")
    public AjaxResult register(@Validated @RequestBody TenantRegisterDTO request) {
        // 验证图形验证码
        if (!captchaService.validateCaptcha(request.getCaptchaCode(), request.getCaptchaKey())) {
            return AjaxResult.error("图形验证码错误，请重新输入");
        }
        
        // 验证联系方式和验证码
        boolean isPhoneVerified = false;
        boolean isEmailVerified = false;
        
        // 手机号验证逻辑（如果提供了手机号）
        if (StringUtils.isNotEmpty(request.getContactPhone())) {
            // 验证手机号格式
            if (!PhoneUtils.isValid(request.getContactPhone())) {
                return AjaxResult.error("手机号格式不正确，请检查后重新输入");
            }
            
            // 如果提供了短信验证码，则验证
            if (StringUtils.isNotEmpty(request.getSmsCode())) {
                if (!smsVerificationService.verifyCode(request.getContactPhone(), request.getSmsCode())) {
                    return AjaxResult.error("短信验证码错误或已过期，请重新获取");
                }
                isPhoneVerified = true;
            } else {
                return AjaxResult.error("请输入短信验证码");
            }
        }
        
        // 邮箱验证逻辑（如果提供了邮箱）
        if (StringUtils.isNotEmpty(request.getContactEmail())) {
            // 验证邮箱格式
            if (!EmailUtils.isValid(request.getContactEmail())) {
                return AjaxResult.error("邮箱格式不正确，请检查后重新输入");
            }
            
            // 如果提供了邮箱验证码，则验证
            if (StringUtils.isNotEmpty(request.getEmailCode())) {
                if (!emailVerificationService.verifyCode(request.getContactEmail(), request.getEmailCode())) {
                    return AjaxResult.error("邮箱验证码错误或已过期，请重新获取");
                }
                isEmailVerified = true;
            } else {
                return AjaxResult.error("请输入邮箱验证码");
            }
        }
        
        // 确保至少有一种验证方式通过（二选一验证）
        if (!isPhoneVerified && !isEmailVerified) {
            return AjaxResult.error("请至少完成手机号或邮箱的验证码验证，支持二选一注册");
        }
        
        // 确保提供了完整的联系方式信息
        if (isPhoneVerified && StringUtils.isEmpty(request.getContactPhone())) {
            return AjaxResult.error("请提供手机号信息");
        }
        
        if (isEmailVerified && StringUtils.isEmpty(request.getContactEmail())) {
            return AjaxResult.error("请提供邮箱信息");
        }
        
        try {
            // 生成租户ID
            String tenantId = tenantIdGenerator.generateTenantId(request.getCompanyName());
            
            // 创建租户（状态为待审核）
            TenantCreateRequest tenantRequest = new TenantCreateRequest();
            tenantRequest.setTenantId(tenantId);
            tenantRequest.setCompanyName(request.getCompanyName());
            tenantRequest.setProductType(request.getProductType());
            tenantRequest.setContactName(request.getContactName());
            tenantRequest.setContactPhone(request.getContactPhone());
            tenantRequest.setContactEmail(request.getContactEmail());
            tenantRequest.setStatus("PENDING"); // 注册后状态为待审核
            
            tenantService.createTenant(tenantRequest);
            
            // 创建租户管理员账号
            String adminUsername = StringUtils.isNotEmpty(request.getContactPhone()) 
                ? request.getContactPhone() 
                : request.getContactEmail();
            
            tenantAdminAccountService.createTenantAdmin(
                tenantId,
                adminUsername,
                request.getPassword(),
                request.getContactEmail(),
                request.getContactPhone()
            );
            
            // 发送注册成功通知（待审核）
            String message = "注册成功，您的申请正在审核中，请等待管理员开通";
            
            if (isEmailVerified) {
                emailVerificationService.sendRegistrationPendingEmail(request.getContactEmail(), 
                    request.getCompanyName());
            } else if (isPhoneVerified) {
                smsVerificationService.sendRegistrationPendingSms(request.getContactPhone(), 
                    request.getCompanyName());
            }
            
            return AjaxResult.success(message).put("tenantId", tenantId);
        } catch (BusinessException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            log.error("租户注册失败", e);
            return AjaxResult.error("注册失败，请稍后重试");
        }
    }
    
    /**
     * 发送邮箱验证码
     */
    @PostMapping("/send-email-code")
    public AjaxResult sendEmailCode(@RequestBody EmailRequest request) {
        String email = request.getEmail();
        
        // 验证邮箱格式
        if (!EmailUtils.isValid(email)) {
            return AjaxResult.error("邮箱格式不正确");
        }
        
        // 检查邮箱是否已被注册
        if (tenantService.existsByEmail(email)) {
            return AjaxResult.error("该邮箱已被注册");
        }
        
        try {
            // 生成并发送验证码
            emailVerificationService.sendVerificationCode(email);
            return AjaxResult.success("验证码已发送，请注意查收");
        } catch (Exception e) {
            log.error("发送邮箱验证码失败", e);
            return AjaxResult.error("发送失败，请稍后重试");
        }
    }
    
    /**
     * 发送短信验证码
     */
    @PostMapping("/send-sms-code")
    public AjaxResult sendSmsCode(@RequestBody SmsRequest request) {
        String phone = request.getPhone();
        
        // 验证手机号格式
        if (!PhoneUtils.isValid(phone)) {
            return AjaxResult.error("手机号格式不正确");
        }
        
        // 检查手机号是否已被注册
        if (tenantService.existsByPhone(phone)) {
            return AjaxResult.error("该手机号已被注册");
        }
        
        try {
            // 生成并发送短信验证码
            smsVerificationService.sendVerificationCode(phone);
            return AjaxResult.success("验证码已发送，请注意查收");
        } catch (Exception e) {
            log.error("发送短信验证码失败", e);
            return AjaxResult.error("发送失败，请稍后重试");
        }
    }
}
```

**验证标准**：
- 支持手机号/邮箱二选一验证注册
- 注册后租户状态为"待审核"
- 成功发送注册待审核通知
- 注册信息正确保存到数据库

### 步骤7：超级管理员后台核心功能
**目标**：实现超级管理员对租户的管理功能

**开发任务**：
- 实现租户列表查询接口
- 开发租户开通/续期功能
- 实现超级管理员进入租户系统功能
- 开发租户删除功能

**参考代码**：
```java
@RestController
@RequestMapping("/super-admin")
public class SuperAdminController {
    @Autowired
    private TenantService tenantService;
    
    /**
     * 租户列表（分页+搜索）
     */
    @GetMapping("/tenants")
    public PageResult<TenantVO> getTenants(TenantQuery query) {
        return tenantService.getTenantPage(query);
    }
    
    /**
     * 开通/续期租户服务
     */
    @PostMapping("/tenant/{tenantId}/activate")
    public AjaxResult activateTenant(@PathVariable String tenantId, 
                                   @RequestParam String expireDate) {
        try {
            Date expire = DateUtils.parseDate(expireDate);
            tenantService.activateTenant(tenantId, expire);
            return AjaxResult.success("租户服务开通成功");
        } catch (Exception e) {
            log.error("开通租户失败", e);
            return AjaxResult.error("开通失败：" + e.getMessage());
        }
    }
    
    /**
     * 进入租户系统（模拟登录）
     */
    @PostMapping("/tenant/{tenantId}/access")
    public AjaxResult accessTenantSystem(@PathVariable String tenantId) {
        try {
            // 模拟登录到指定租户的管理员账号
            String token = tenantService.simulateLogin(tenantId);
            return AjaxResult.success().put("token", token);
        } catch (Exception e) {
            log.error("进入租户系统失败", e);
            return AjaxResult.error("操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除租户（软删除+数据归档）
     */
    @DeleteMapping("/tenant/{tenantId}")
    public AjaxResult deleteTenant(@PathVariable String tenantId) {
        try {
            tenantService.deleteTenant(tenantId);
            return AjaxResult.success("租户删除成功");
        } catch (Exception e) {
            log.error("删除租户失败", e);
            return AjaxResult.error("删除失败：" + e.getMessage());
        }
    }
}
```

**验证标准**：
- 超级管理员能查看所有租户列表
- 成功开通/续期租户服务
- 超级管理员能进入任意租户系统
- 租户删除时执行软删除和数据归档

### 步骤8：非侵入式数据隔离拦截器（基于JSqlParser）
**目标**：通过MyBatis插件实现透明的数据隔离，不修改原Mapper和SQL

**开发任务**：
- 开发基于JSqlParser的SQL安全修改机制
- 实现智能表识别和租户条件添加
- 配置需要隔离的业务表
- 确保系统租户能访问所有数据

**参考代码**：
```java
/**
 * 多租户数据隔离拦截器（完全独立，不修改若依Mapper）
 */
@Intercepts({
    @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class}),
    @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, 
                RowBounds.class, ResultHandler.class})
})
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
public class NonIntrusiveTenantInterceptor implements Interceptor {
    
    private static final Logger log = LoggerFactory.getLogger(NonIntrusiveTenantInterceptor.class);
    
    @Autowired
    private TenantContextErrorHandler tenantContextErrorHandler;
    
    // 需要租户隔离的业务表（通过配置读取）
    @Value("${saas.tenant.isolation-tables:}")
    private List<String> isolationTables;
    
    // 排除的表（系统表）
    private static final Set<String> EXCLUDE_TABLES = Set.of(
        "sys_tenant_extension", "saas_tenant_user", "sys_config", "sys_dict_type"
    );
    
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        try {
            // 检查是否处于回退模式
            if (tenantContextErrorHandler.isFallbackMode()) {
                // 回退模式下跳过租户过滤，使用默认租户
                return invocation.proceed();
            }
            
            // 系统租户不需要过滤
            if (TenantContextManager.isSystemTenant()) {
                return invocation.proceed();
            }
            
            Object[] args = invocation.getArgs();
            MappedStatement ms = (MappedStatement) args[0];
            String mapperId = ms.getId();
            
            // 排除租户相关Mapper
            if (mapperId.contains("TenantMapper") || mapperId.contains("Saas")) {
                return invocation.proceed();
            }
            
            // 检查是否需要租户隔离
            if (!needTenantIsolation(mapperId)) {
                return invocation.proceed();
            }
            
            // 动态修改SQL添加租户条件
            return processWithTenantFilter(invocation, ms, args);
        } catch (Exception e) {
            // 处理租户上下文错误
            boolean isFallbackMode = tenantContextErrorHandler.handleTenantContextError(e);
            if (isFallbackMode) {
                // 进入回退模式，使用默认租户继续执行
                return invocation.proceed();
            }
            // 未达到回退阈值，重新抛出异常
            throw e;
        }
    }
    
    private boolean needTenantIsolation(String mapperId) {
        // 通过方法名或表名判断是否需要租户隔离
        String tableName = extractTableName(mapperId);
        return isolationTables.contains(tableName) && 
               !EXCLUDE_TABLES.contains(tableName);
    }
    
    private String extractTableName(String mapperId) {
        // 从Mapper ID提取表名，如com.example.mapper.UserMapper.selectList -> user
        String[] parts = mapperId.split("\\.");
        if (parts.length > 1) {
            String mapperName = parts[parts.length - 2];
            // 移除Mapper后缀并转小写
            if (mapperName.endsWith("Mapper")) {
                String entityName = mapperName.substring(0, mapperName.length() - 6);
                // 转换为下划线命名法
                return CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, entityName);
            }
        }
        return null;
    }
    
    private Object processWithTenantFilter(Invocation invocation, MappedStatement ms, Object[] args) throws Throwable {
        try {
            Object parameter = args[1];
            BoundSql boundSql = ms.getBoundSql(parameter);
            String originalSql = boundSql.getSql();
            
            // 使用JSqlParser安全地修改SQL
            Statement statement = CCJSqlParserUtil.parse(originalSql);
            statement.accept(new TenantVisitor());
            
            String newSql = statement.toString();
            BoundSql newBoundSql = createNewBoundSql(ms, boundSql, newSql);
            MappedStatement newMs = createNewMappedStatement(ms, newBoundSql);
            args[0] = newMs;
            
            return invocation.proceed();
        } catch (Throwable t) {
            // SQL解析或租户过滤异常处理
            log.error("租户SQL处理异常: {}", t.getMessage());
            throw t;
        }
    }
    
    /**
     * SQL Visitor自动添加租户条件
     */
    private static class TenantVisitor extends StatementVisitorAdapter {
        @Override
        public void visit(Select select) {
            SelectBody selectBody = select.getSelectBody();
            if (selectBody instanceof PlainSelect) {
                PlainSelect plainSelect = (PlainSelect) selectBody;
                addTenantCondition(plainSelect);
            }
        }
        
        @Override
        public void visit(Update update) {
            // 为更新语句添加租户条件
            Expression where = update.getWhere();
            Expression tenantCondition = createTenantCondition(update.getTable());
            
            if (where == null) {
                update.setWhere(tenantCondition);
            } else {
                update.setWhere(new AndExpression(where, tenantCondition));
            }
        }
        
        @Override
        public void visit(Delete delete) {
            // 为删除语句添加租户条件
            Expression where = delete.getWhere();
            Expression tenantCondition = createTenantCondition(delete.getTable());
            
            if (where == null) {
                delete.setWhere(tenantCondition);
            } else {
                delete.setWhere(new AndExpression(where, tenantCondition));
            }
        }
        
        private void addTenantCondition(PlainSelect plainSelect) {
            // 智能识别主表并添加租户条件
            Table mainTable = (Table) plainSelect.getFromItem();
            String tableName = mainTable.getName();
            
            Expression tenantCondition = createTenantCondition(mainTable);
            
            if (plainSelect.getWhere() == null) {
                plainSelect.setWhere(tenantCondition);
            } else {
                plainSelect.setWhere(new AndExpression(plainSelect.getWhere(), tenantCondition));
            }
        }
        
        private Expression createTenantCondition(Table table) {
            return new EqualsTo(
                new Column(table, "tenant_id"),
                new StringValue(TenantContextManager.getCurrentTenantId())
            );
        }
    }
    
    private BoundSql createNewBoundSql(MappedStatement ms, BoundSql boundSql, String newSql) {
        BoundSql newBoundSql = new BoundSql(ms.getConfiguration(), newSql, 
            boundSql.getParameterMappings(), boundSql.getParameterObject());
        
        // 复制原始BoundSql的属性
        for (String paramName : boundSql.getAdditionalParameterNames()) {
            newBoundSql.setAdditionalParameter(paramName, boundSql.getAdditionalParameter(paramName));
        }
        
        return newBoundSql;
    }
    
    private MappedStatement createNewMappedStatement(MappedStatement ms, BoundSql newBoundSql) {
        MappedStatement.Builder builder = new MappedStatement.Builder(
            ms.getConfiguration(), ms.getId(), new BoundSqlSqlSource(newBoundSql), ms.getSqlCommandType());
        
        // 复制其他属性
        builder.resource(ms.getResource());
        builder.fetchSize(ms.getFetchSize());
        builder.statementType(ms.getStatementType());
        builder.keyGenerator(ms.getKeyGenerator());
        if (ms.getKeyProperties() != null && ms.getKeyProperties().length > 0) {
            builder.keyProperty(ms.getKeyProperties()[0]);
        }
        builder.timeout(ms.getTimeout());
        builder.parameterMap(ms.getParameterMap());
        builder.resultMaps(ms.getResultMaps());
        builder.resultSetType(ms.getResultSetType());
        builder.cache(ms.getCache());
        builder.flushCacheRequired(ms.isFlushCacheRequired());
        builder.useCache(ms.isUseCache());
        
        return builder.build();
    }
    
    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }
    
    @Override
    public void setProperties(Properties properties) {
        // 设置属性
    }
    
    // 内部类：SQL源码
    public static class BoundSqlSqlSource implements SqlSource {
        private BoundSql boundSql;
        
        public BoundSqlSqlSource(BoundSql boundSql) {
            this.boundSql = boundSql;
        }
        
        @Override
        public BoundSql getBoundSql(Object parameterObject) {
            return boundSql;
        }
    }
}

public class TenantContext {
    // 使用ThreadLocal存储当前线程的租户ID
    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();
    
    // 系统租户ID（用于系统表）
    public static final String SYSTEM_TENANT_ID = "system";
    
    /**
     * 设置当前租户ID
     */
    public static void setTenantId(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }
    
    /**
     * 获取当前租户ID
     */
    public static String getCurrentTenantId() {
        String tenantId = CURRENT_TENANT.get();
        return tenantId != null ? tenantId : SYSTEM_TENANT_ID;
    }
    
    /**
     * 清除当前租户ID
     */
    public static void clear() {
        CURRENT_TENANT.remove();
    }
    
    /**
     * 检查是否为系统租户
     */
    public static boolean isSystemTenant() {
        return SYSTEM_TENANT_ID.equals(getCurrentTenantId());
    }
}
```

**验证标准**：
- SQL自动添加租户ID过滤条件
- 不同租户只能访问自己的数据
- 系统租户能访问所有数据
- 性能影响在可接受范围内

### 步骤9：租户上下文管理机制
**目标**：实现租户上下文的统一管理和线程安全控制

**开发任务**：
- 实现租户上下文过滤器
- 确保多线程环境下的租户隔离
- 处理租户上下文的传递

**参考代码**：
```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TenantContextFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            // 从请求中提取租户ID
            String tenantId = extractTenantId(request);
            
            // 设置租户上下文
            if (StringUtils.isNotEmpty(tenantId)) {
                TenantContext.setTenantId(tenantId);
            }
            
            // 继续处理请求
            filterChain.doFilter(request, response);
        } finally {
            // 清除租户上下文，防止线程复用导致的租户混淆
            TenantContext.clear();
        }
    }
    
    private String extractTenantId(HttpServletRequest request) {
        // 从请求头获取租户ID
        String tenantId = request.getHeader("X-Tenant-Id");
        if (StringUtils.isNotEmpty(tenantId)) {
            return tenantId;
        }
        
        // 从请求参数获取租户ID
        tenantId = request.getParameter("tenantId");
        if (StringUtils.isNotEmpty(tenantId)) {
            return tenantId;
        }
        
        // 从用户会话获取租户ID
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)) {
            SysUser user = (SysUser) authentication.getPrincipal();
            if (user != null && StringUtils.isNotEmpty(user.getTenantId())) {
                return user.getTenantId();
            }
        }
        
        return null;
    }
}
```

**验证标准**：
- 正确从请求中提取租户ID
- 线程安全，不会出现租户信息混淆
- 请求结束后正确清理租户上下文
- 多线程环境下租户隔离正常

### 步骤10：租户登录验证增强
**目标**：增强登录验证机制，支持多租户身份认证

**开发任务**：
- 修改登录认证流程，支持租户ID识别
- 实现租户状态检查
- 确保登录成功后正确设置租户上下文

**参考代码**：
```java
@Service
public class TenantLoginAuthenticationProvider extends DaoAuthenticationProvider {
    @Autowired
    private TenantService tenantService;
    
    @Override
    protected Authentication authenticate(Authentication authentication) throws AuthenticationException {
        // 获取登录凭证
        String username = authentication.getName();
        String password = (String) authentication.getCredentials();
        String tenantId = null;
        
        // 检查用户名是否包含租户信息
        if (username.contains("@")) {
            String[] parts = username.split("@");
            if (parts.length == 2) {
                tenantId = parts[0];
                username = parts[1];
                authentication = new UsernamePasswordAuthenticationToken(username, password);
            }
        }
        
        // 如果没有从用户名中提取到租户ID，尝试从请求中获取
        if (tenantId == null) {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            tenantId = request.getParameter("tenantId");
        }
        
        // 验证租户状态
        if (StringUtils.isNotEmpty(tenantId)) {
            SaasTenant tenant = tenantService.getTenantById(tenantId);
            if (tenant == null) {
                throw new TenantNotFoundException("租户不存在");
            }
            
            if (!"ACTIVE".equals(tenant.getStatus())) {
                if ("PENDING".equals(tenant.getStatus())) {
                    throw new TenantPendingException("租户申请正在审核中，请等待管理员开通");
                } else if ("EXPIRED".equals(tenant.getStatus())) {
                    throw new TenantExpiredException("租户服务已过期，请联系管理员续费");
                } else if ("DISABLED".equals(tenant.getStatus())) {
                    throw new TenantDisabledException("租户已被禁用，请联系管理员");
                }
            }
            
            // 检查租户是否过期
            if (tenant.getExpireDate() != null && tenant.getExpireDate().before(new Date())) {
                tenantService.updateTenantStatus(tenantId, "EXPIRED");
                throw new TenantExpiredException("租户服务已过期，请联系管理员续费");
            }
            
            // 设置租户上下文
            TenantContext.setTenantId(tenantId);
        }
        
        try {
            // 调用父类进行密码验证
            Authentication auth = super.authenticate(authentication);
            
            // 登录成功后的处理
            SysUser user = (SysUser) auth.getPrincipal();
            
            // 如果用户有租户ID但登录时没有指定，使用用户的租户ID
            if (StringUtils.isEmpty(tenantId) && StringUtils.isNotEmpty(user.getTenantId())) {
                TenantContext.setTenantId(user.getTenantId());
            }
            
            // 记录登录日志
            recordLoginLog(user, TenantContext.getCurrentTenantId());
            
            return auth;
        } catch (BadCredentialsException e) {
            // 密码错误时，检查是否是租户不存在或状态异常
            if (StringUtils.isNotEmpty(tenantId)) {
                SaasTenant tenant = tenantService.getTenantById(tenantId);
                if (tenant == null) {
                    throw new TenantNotFoundException("租户不存在");
                }
            }
            throw e;
        }
    }
    
    private void recordLoginLog(SysUser user, String tenantId) {
        // 记录登录日志，包含租户信息
        LoginLog loginLog = new LoginLog();
        loginLog.setUserName(user.getUserName());
        loginLog.setTenantId(tenantId);
        loginLog.setIpaddr(IpUtils.getIpAddr());
        loginLog.setLoginLocation(AddressUtils.getRealAddressByIP(loginLog.getIpaddr()));
        loginLog.setBrowser(BrowserUtils.getBrowserName());
        loginLog.setOs(BrowserUtils.getOsName());
        loginLog.setLoginTime(new Date());
        loginLog.setMsg("登录成功");
        loginLog.setStatus(0); // 成功
        
        // 保存登录日志
        SpringUtils.getBean(LoginLogService.class).insertLoginLog(loginLog);
    }
}

@Component
public class TenantLoginFilter extends UsernamePasswordAuthenticationFilter {
    @Override
    protected String obtainUsername(HttpServletRequest request) {
        String username = request.getParameter(SPRING_SECURITY_FORM_USERNAME_KEY);
        String tenantId = request.getParameter("tenantId");
        
        // 如果请求中包含租户ID，构建租户@用户名格式
        if (StringUtils.isNotEmpty(tenantId) && StringUtils.isNotEmpty(username)) {
            return tenantId + "@" + username;
        }
        
        return username;
    }
}
```

**验证标准**：
- 登录时能正确识别租户ID
- 不同状态的租户有相应的错误提示
- 过期租户无法登录
- 登录成功后租户上下文设置正确

## 快速实现计划（30天）

### 第1周：基础框架（天数1-7）
- 数据库改造：所有业务表添加tenant_id字段 + 索引
- 租户注册API：实现手机/邮箱验证注册
- 租户上下文管理：ThreadLocal存储当前租户ID

### 第2周：管理后台（天数8-14）
- 超级管理员登录：特殊账号直接进入管理后台
- 租户列表页面：搜索、筛选、分页
- 租户操作功能：开通、续期、禁用、删除

### 第3周：数据隔离（天数15-21）
- SQL拦截器：自动添加租户过滤条件
- 登录验证增强：校验租户状态（是否过期）
- 缓存隔离：Redis key包含租户前缀

### 第4周：完善优化（天数22-30）
- 租户数据统计：在管理后台显示各租户数据量
- 系统入口切换：超级管理员直接进入任意租户
- 安全加固：API权限验证、操作日志

## 技术栈推荐
- 后端：Spring Boot + MyBatis Plus（内置多租户支持）
- 数据库：MySQL + Redis（租户隔离缓存）
- 前端：Vue 3 + Element Plus（管理后台界面）
- 安全：Spring Security + JWT（租户感知的认证）

## 验收标准（MVP版本）
- 新公司可通过网站完成注册（邮箱/手机验证）
- 超级管理员可审核开通租户服务
- 不同租户的业务数据完全隔离
- 管理员可设置服务期限和状态
- 支持超级管理员"进入"任意租户系统

## 实施策略
- 小步开发：每个功能点独立开发，确保专注性
- 小步核验：每个步骤完成后立即验证，确保质量
- 非侵入式开发：非必要不动若依框架代码，只开发指令范围内代码
```

**验证标准**：
- 登录时能正确识别租户ID
- 停用租户的用户无法登录
- 登录成功后租户上下文设置正确

### 步骤11：租户上下文管理机制优化
**目标**：实现租户上下文的统一管理和线程安全控制

**开发任务**：
- 设计租户上下文管理工具类
- 实现租户ID的线程安全存储与传递
- 开发租户上下文过滤器
- 确保多线程环境下的租户隔离

**参考代码**：
```java
public class TenantContext {
    // 使用ThreadLocal存储当前线程的租户ID
    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();
    
    // 系统租户ID（用于系统表）
    public static final String SYSTEM_TENANT_ID = "system";
    
    /**
     * 设置当前租户ID
     */
    public static void setTenantId(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }
    
    /**
     * 获取当前租户ID
     */
    public static String getCurrentTenantId() {
        String tenantId = CURRENT_TENANT.get();
        return tenantId != null ? tenantId : SYSTEM_TENANT_ID;
    }
    
    /**
     * 清除当前租户ID
     */
    public static void clear() {
        CURRENT_TENANT.remove();
    }
    
    /**
     * 检查是否为系统租户
     */
    public static boolean isSystemTenant() {
        return SYSTEM_TENANT_ID.equals(getCurrentTenantId());
    }
}

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TenantContextFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            // 从请求中提取租户ID
            String tenantId = extractTenantId(request);
            
            // 设置租户上下文
            if (StringUtils.isNotEmpty(tenantId)) {
                TenantContext.setTenantId(tenantId);
            }
            
            // 继续过滤器链
            filterChain.doFilter(request, response);
        } finally {
            // 清理租户上下文，防止内存泄漏
            TenantContext.clear();
        }
    }
    
    /**
     * 从请求中提取租户ID
     * 1. 从请求头中获取 X-Tenant-Id
     * 2. 从Cookie中获取 tenantId
     * 3. 从URL参数中获取 tenantId
     * 4. 从路径中提取 tenantId（如 /api/{tenantId}/users）
     */
    private String extractTenantId(HttpServletRequest request) {
        // 1. 从请求头获取
        String tenantId = request.getHeader("X-Tenant-Id");
        if (StringUtils.isNotEmpty(tenantId)) {
            return tenantId;
        }
        
        // 2. 从Cookie获取
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("tenantId".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        
        // 3. 从URL参数获取
        tenantId = request.getParameter("tenantId");
        if (StringUtils.isNotEmpty(tenantId)) {
            return tenantId;
        }
        
        // 4. 从路径中提取
        String path = request.getRequestURI();
        Pattern pattern = Pattern.compile("/api/([^/]+)/");
        Matcher matcher = pattern.matcher(path);
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        return null;
    }
}

/**
 * 多线程执行器中传递租户上下文的装饰器
 */
public class TenantAwareThreadPoolTaskExecutor extends ThreadPoolTaskExecutor {
    @Override
    protected void doExecute(Runnable task) {
        // 获取当前线程的租户上下文
        final String tenantId = TenantContext.getCurrentTenantId();
        
        // 包装任务，确保在子线程中也能保持租户上下文
        super.doExecute(() -> {
            try {
                TenantContext.setTenantId(tenantId);
                task.run();
            } finally {
                TenantContext.clear();
            }
        });
    }
}
```

**验证标准**：
- 租户上下文在不同请求间正确隔离
- 多线程环境下租户ID传递正确
- 每次请求结束后上下文被正确清理
        
        if (isValid) {
            attemptCache.remove(email); // 验证成功立即清除
        }
        
        return isValid;
    }
    
    private String generateSecureCode() {
        // 使用加密安全的随机数生成器
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000); // 6位数字
        return String.valueOf(code);
    }
}
```

**验证标准**：
- 短时间内重复发送被限制
- 验证码过期后失效
- 尝试次数超限被阻止

### 步骤12：租户初始化事务完整性
**目标**：确保多公司注册过程的事务完整性，支持失败回滚，为新注册公司自动创建完整的基础环境

**开发任务**：
- 实现`MultiTenantRegistrationService`服务，关联租户创建与管理员账号生成
- 确保公司注册的所有操作在同一事务中执行
- 实现注册失败时的完整回滚机制
- 自动为新注册公司创建管理员账号和基础角色体系
- 关联公司注册与租户初始化流程，确保数据一致性

**参考代码**：
```java
@Service
@Transactional(rollbackFor = Exception.class)
public class MultiTenantRegistrationService {
    
    /**
     * 处理多公司注册请求，确保事务完整性
     */
    public TenantRegistrationResult registerCompany(TenantRegisterRequest request) {
        // 1. 验证注册请求合法性
        validateRegistrationRequest(request);
        
        String tenantId = null;
        try {
            // 2. 生成租户ID
            tenantId = generateUniqueTenantId(request.getCompanyName());
            
            // 3. 创建租户记录
            createTenantRecord(tenantId, request);
            
            // 4. 创建租户角色体系
            Long adminRoleId = createTenantAdminRole(tenantId);
            Long userRoleId = createTenantUserRole(tenantId);
            
            // 5. 创建租户管理员用户
            Long adminUserId = createAdminUser(tenantId, request, adminRoleId);
            
            // 6. 初始化租户默认配置
            initializeTenantConfig(tenantId);
            
            // 7. 发送注册成功通知
            sendRegistrationSuccessNotification(tenantId, request.getContactEmail());
            
            // 8. 记录注册审计日志
            auditService.logCompanyRegistered(tenantId, request);
            
            return new TenantRegistrationResult(tenantId, adminUserId, true, "注册成功");
        } catch (Exception e) {
            // 事务自动回滚，记录失败日志
            log.error("公司注册失败: {}", e.getMessage(), e);
            
            // 如果租户ID已生成但发生异常，尝试手动清理
            if (tenantId != null) {
                cleanupFailedRegistration(tenantId);
            }
            
            return new TenantRegistrationResult(null, null, false, e.getMessage());
        }
    }
    
    /**
     * 生成唯一租户ID
     */
    private String generateUniqueTenantId(String companyName) {
        // 生成基于公司名称的唯一ID，确保不重复
        String baseId = companyName.toLowerCase().replaceAll("\\s+", "-");
        String tenantId = baseId;
        int counter = 1;
        
        // 检查是否已存在
        while (tenantService.existsByTenantId(tenantId)) {
            tenantId = baseId + "-" + counter++;
        }
        
        return tenantId;
    }
    
    /**
     * 创建租户管理员角色
     */
    private Long createTenantAdminRole(String tenantId) {
        SysRole adminRole = new SysRole();
        adminRole.setRoleName("公司管理员");
        adminRole.setRoleKey("COMPANY_ADMIN");
        adminRole.setRoleSort(1);
        adminRole.setTenantId(tenantId);
        adminRole.setMenuCheckStrictly(true);
        adminRole.setDataScope("1"); // 全部数据权限
        roleService.insertRole(adminRole);
        
        // 分配管理员权限
        roleService.insertRoleMenu(adminRole.getRoleId(), getAdminMenuIds());
        return adminRole.getRoleId();
    }
    
    /**
     * 清理失败的注册数据
     */
    private void cleanupFailedRegistration(String tenantId) {
        log.warn("清理失败的注册数据: {}", tenantId);
        try {
            // 清理顺序：用户 -> 角色 -> 租户配置 -> 租户记录
            userService.deleteUsersByTenantId(tenantId);
            roleService.deleteRolesByTenantId(tenantId);
            configService.deleteConfigByTenantId(tenantId);
            tenantService.deleteTenantById(tenantId);
        } catch (Exception e) {
            log.error("清理失败注册数据时出错", e);
            alertService.sendCleanupFailureAlert(tenantId, e);
        }
    }
```

**验证标准**：
- 公司注册失败时所有创建的数据自动回滚
- 注册过程中出现异常有完整的错误处理和日志记录
- 新注册公司自动拥有管理员账号和默认角色体系
- 注册成功后管理员可直接登录系统
- 注册失败时有告警机制通知管理员

### 步骤13：租户登录安全增强
**目标**：增强多租户环境下的登录安全机制，防止恶意攻击和未授权访问

**开发任务**：
- 实现租户感知的登录安全拦截器
- 增强登录参数验证和过滤
- 实现多租户环境下的登录失败限制
- 添加租户级别登录IP白名单机制
- 实现登录行为异常检测

**参考代码**：
```java
@Component
public class TenantLoginSecurityInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取租户ID
        String tenantId = TenantContext.getTenantId(request);
        
        // 验证租户状态
        if (!tenantService.isTenantActive(tenantId)) {
            throw new TenantNotActiveException("租户账号未激活或已被禁用");
        }
        
        // 检查登录失败次数
        String username = request.getParameter("username");
        if (loginAttemptService.hasExceededMaxAttempts(tenantId, username)) {
            throw new AccountLockedException("登录失败次数过多，账号已临时锁定");
        }
        
        // 检查IP白名单（如果租户配置了）
        if (ipWhitelistService.isEnabledForTenant(tenantId) && 
            !ipWhitelistService.isIpAllowed(tenantId, getClientIp(request))) {
            throw new IpNotAllowedException("当前IP地址不允许登录该租户账号");
        }
        
        // 检查异常登录模式
        if (anomalyDetectionService.detectLoginAnomaly(tenantId, username, getClientIp(request))) {
            // 记录但允许继续，由后续逻辑决定是否阻止
            alertService.sendLoginAnomalyAlert(tenantId, username, getClientIp(request));
        }
        
        return true;
    }
    
    @Component
    public class LoginAttemptService {
        private final Map<String, Integer> loginAttempts = new ConcurrentHashMap<>();
        
        public boolean hasExceededMaxAttempts(String tenantId, String username) {
            String key = tenantId + ":" + username;
            Integer attempts = loginAttempts.getOrDefault(key, 0);
            return attempts >= getMaxAttempts(tenantId);
        }
        
        public void recordFailedAttempt(String tenantId, String username) {
            String key = tenantId + ":" + username;
            loginAttempts.compute(key, (k, v) -> (v == null) ? 1 : v + 1);
            
            // 记录到持久化存储
            tenantLoginLogService.logFailedAttempt(tenantId, username, getClientIp());
        }
        
        public void resetAttempts(String tenantId, String username) {
            String key = tenantId + ":" + username;
            loginAttempts.remove(key);
        }
    }
}
```

**验证标准**：
- 禁用状态的租户无法登录
- 登录失败次数过多时账号被临时锁定
- 不在IP白名单内的地址无法访问已配置白名单的租户
- 异常登录行为被检测并告警
- 安全拦截不影响正常登录流程

### 步骤14：租户上下文切换功能
**目标**：实现多租户环境下的上下文切换功能，支持系统管理员在不同租户间快速切换

**开发任务**：
- 实现租户上下文切换组件
- 配置系统管理员多租户访问权限
- 实现租户切换审计日志
- 开发租户切换UI界面
- 确保切换过程中的数据安全隔离

**参考代码**：
```java
@Service
public class TenantSwitchService {
    
    /**
     * 系统管理员切换租户上下文
     */
    @Transactional(readOnly = true)
    public TenantSwitchResult switchToTenant(String targetTenantId, SysUser adminUser) {
        // 验证管理员权限
        if (!userService.hasRole(adminUser.getUserId(), "SYS_ADMIN")) {
            throw new AccessDeniedException("只有系统管理员可以切换租户上下文");
        }
        
        // 验证目标租户存在且有效
        Tenant targetTenant = tenantService.getTenantById(targetTenantId);
        if (targetTenant == null) {
            throw new TenantNotFoundException("目标租户不存在");
        }
        
        if (!TenantStatus.ACTIVE.equals(targetTenant.getStatus())) {
            throw new TenantNotActiveException("目标租户未激活或已被禁用");
        }
        
        // 记录切换操作
        TenantSwitchLog switchLog = new TenantSwitchLog();
        switchLog.setOperatorId(adminUser.getUserId());
        switchLog.setOperatorName(adminUser.getUserName());
        switchLog.setFromTenantId(TenantContext.getCurrentTenantId());
        switchLog.setToTenantId(targetTenantId);
        switchLog.setSwitchTime(new Date());
        switchLog.setIpAddr(ServletUtils.getClientIP());
        tenantSwitchLogService.save(switchLog);
        
        // 设置新的租户上下文
        TenantContext.setTenantId(targetTenantId);
        
        return new TenantSwitchResult(true, targetTenantId, targetTenant.getCompanyName());
    }
    
    /**
     * 返回系统租户上下文
     */
    public void switchToSystemTenant() {
        TenantContext.setTenantId(TenantContext.SYSTEM_TENANT_ID);
        
        // 记录返回系统租户的操作
        TenantSwitchLog switchLog = new TenantSwitchLog();
        switchLog.setOperatorId(SecurityUtils.getUserId());
        switchLog.setOperatorName(SecurityUtils.getUsername());
        switchLog.setFromTenantId(TenantContext.getCurrentTenantId());
        switchLog.setToTenantId(TenantContext.SYSTEM_TENANT_ID);
        switchLog.setSwitchTime(new Date());
        switchLog.setIpAddr(ServletUtils.getClientIP());
        tenantSwitchLogService.save(switchLog);
    }
}

@Component
public class TenantSwitchInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头或参数中获取目标租户ID
        String targetTenantId = request.getHeader("X-Tenant-Switch");
        if (StringUtils.isEmpty(targetTenantId)) {
            targetTenantId = request.getParameter("targetTenantId");
        }
        
        if (StringUtils.isNotEmpty(targetTenantId) && SecurityUtils.isAdmin()) {
            // 执行租户切换
            tenantSwitchService.switchToTenant(targetTenantId, SecurityUtils.getLoginUser().getUser());
            
            // 设置切换后的租户ID到响应头
            response.setHeader("X-Current-Tenant", targetTenantId);
        }
        
        return true;
    }
}
```

**验证标准**：
- 系统管理员可以成功切换到不同租户上下文
- 租户切换操作有完整的审计日志
- 切换后的数据访问严格限定在目标租户范围内
- 非管理员用户无法执行租户切换操作
- 切换过程中出现错误时能正确处理和回滚

### 步骤15：多租户登录会话管理
**目标**：实现多租户环境下的安全会话管理，确保会话隔离和安全

**开发任务**：
- 实现租户感知的会话管理器
- 配置会话超时策略
- 实现会话并发控制
- 开发会话管理UI（系统管理员视角）
- 增强会话安全，防止会话劫持

**参考代码**：
```java
@Component
public class TenantSessionManager {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 创建租户用户会话
     */
    public String createSession(SysUser user, String tenantId) {
        // 生成安全的会话ID
        String sessionId = generateSecureSessionId();
        
        // 创建会话信息
        TenantSessionInfo sessionInfo = new TenantSessionInfo();
        sessionInfo.setSessionId(sessionId);
        sessionInfo.setUserId(user.getUserId());
        sessionInfo.setUsername(user.getUserName());
        sessionInfo.setTenantId(tenantId);
        sessionInfo.setCreateTime(new Date());
        sessionInfo.setLastAccessTime(new Date());
        sessionInfo.setIpAddr(ServletUtils.getClientIP());
        sessionInfo.setUserAgent(ServletUtils.getHeader("User-Agent"));
        
        // 检查并发会话限制
        if (hasExceededConcurrentSessions(user.getUserId(), tenantId)) {
            // 根据策略处理：拒绝新会话或踢掉旧会话
            handleConcurrentSessionLimit(user.getUserId(), tenantId);
        }
        
        // 存储会话信息
        String sessionKey = "tenant:session:" + tenantId + ":" + sessionId;
        redisTemplate.opsForValue().set(sessionKey, sessionInfo, getSessionTimeout(tenantId), TimeUnit.SECONDS);
        
        // 记录用户活跃会话
        String userSessionsKey = "tenant:user:sessions:" + tenantId + ":" + user.getUserId();
        redisTemplate.opsForSet().add(userSessionsKey, sessionId);
        
        return sessionId;
    }
    
    /**
     * 验证会话有效性
     */
    public boolean validateSession(String sessionId, String tenantId) {
        String sessionKey = "tenant:session:" + tenantId + ":" + sessionId;
        TenantSessionInfo sessionInfo = (TenantSessionInfo) redisTemplate.opsForValue().get(sessionKey);
        
        if (sessionInfo == null) {
            return false;
        }
        
        // 更新最后访问时间
        sessionInfo.setLastAccessTime(new Date());
        redisTemplate.opsForValue().set(sessionKey, sessionInfo, getSessionTimeout(tenantId), TimeUnit.SECONDS);
        
        return true;
    }
    
    /**
     * 销毁会话
     */
    public void invalidateSession(String sessionId, String tenantId) {
        String sessionKey = "tenant:session:" + tenantId + ":" + sessionId;
        TenantSessionInfo sessionInfo = (TenantSessionInfo) redisTemplate.opsForValue().get(sessionKey);
        
        if (sessionInfo != null) {
            // 从用户会话集合中移除
            String userSessionsKey = "tenant:user:sessions:" + tenantId + ":" + sessionInfo.getUserId();
            redisTemplate.opsForSet().remove(userSessionsKey, sessionId);
            
            // 删除会话信息
            redisTemplate.delete(sessionKey);
            
            // 记录会话结束日志
            logSessionEnd(sessionInfo);
        }
    }
    
    /**
     * 获取租户会话超时时间
     */
    private int getSessionTimeout(String tenantId) {
        // 可以从租户配置中获取自定义超时时间
        TenantConfig config = tenantConfigService.getByTenantId(tenantId);
        return config != null && config.getSessionTimeout() > 0 ? 
               config.getSessionTimeout() : DEFAULT_SESSION_TIMEOUT;
    }
}
```

**验证标准**：
- 不同租户的会话严格隔离
- 会话超时机制正常工作
- 并发会话控制有效
- 系统管理员可以查看和管理所有租户的活跃会话
- 会话安全措施能有效防止会话劫持

### 步骤16：租户注册与登录完成验证
**目标**：全面验证多公司注册与登录功能的完整性和安全性

**开发任务**：
- 实现端到端的注册流程测试
- 配置登录流程安全测试
- 验证租户数据隔离有效性
- 测试不同角色权限边界
- 执行压力测试，验证系统在多租户登录场景下的性能

**参考代码**：
```java
@SpringBootTest
@ActiveProfiles("test")
public class TenantRegistrationAndLoginIntegrationTest {
    
    @Autowired
    private MultiTenantRegistrationService registrationService;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private TenantService tenantService;
    
    @Autowired
    private UserService userService;
    
    @Test
    public void testCompleteRegistrationAndLoginFlow() {
        // 1. 准备注册数据
        TenantRegisterRequest request = new TenantRegisterRequest();
        request.setCompanyName("测试公司" + System.currentTimeMillis());
        request.setAdminUserName("testadmin");
        request.setAdminPassword("Test@123");
        request.setContactName("联系人");
        request.setContactPhone("13800138000");
        request.setContactEmail("test@example.com");
        
        // 2. 执行注册
        TenantRegistrationResult result = registrationService.registerCompany(request);
        assertTrue("注册应成功", result.isSuccess());
        assertNotNull("租户ID应被创建", result.getTenantId());
        
        // 3. 验证租户已创建
        Tenant tenant = tenantService.getTenantById(result.getTenantId());
        assertNotNull("租户记录应存在", tenant);
        assertEquals("租户状态应为活跃", TenantStatus.ACTIVE, tenant.getStatus());
        
        // 4. 验证管理员用户已创建
        SysUser adminUser = userService.selectUserByUserName(request.getAdminUserName());
        assertNotNull("管理员用户应存在", adminUser);
        assertEquals("用户应关联到正确的租户", result.getTenantId(), adminUser.getTenantId());
        
        // 5. 尝试使用创建的账号登录
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
            request.getAdminUserName(), request.getAdminPassword());
        
        // 设置租户上下文用于登录
        TenantContext.setTenantId(result.getTenantId());
        
        // 执行认证
        Authentication authentication = authenticationManager.authenticate(authToken);
        assertTrue("认证应成功", authentication.isAuthenticated());
        
        // 6. 验证登录后上下文
        SysUser authenticatedUser = (SysUser) authentication.getPrincipal();
        assertEquals("登录用户ID应匹配", adminUser.getUserId(), authenticatedUser.getUserId());
        
        // 7. 清理测试数据
        tenantService.deleteTenantById(result.getTenantId());
    }
    
    @Test
    public void testTenantDataIsolation() {
        // 测试多个租户间的数据隔离
        // ... 实现租户数据隔离测试逻辑
    }
    
    @Test
    public void testConcurrentLoginPerformance() {
        // 测试并发登录性能
        // ... 实现并发登录测试逻辑
    }
}
```

**验证标准**：
- 完整的注册流程能成功执行并创建有效租户
- 新注册租户的管理员账号能成功登录系统
- 不同租户间的数据严格隔离
- 租户管理员和普通用户的权限边界清晰
- 系统在并发多租户登录场景下性能稳定
- 所有第一阶段功能通过集成测试

## 第二阶段：数据隔离与性能优化（步骤17-27）

### 步骤17：数据隔离模型选择与实现
**目标**：明确多租户数据隔离模型，选择最适合业务需求的隔离策略，并实现核心的数据隔离机制

**开发任务**：
- 评估不同数据隔离模型的优缺点
- 基于业务需求选择合适的隔离模型
- 实现核心的数据隔离机制
- 确保隔离实现的安全性和性能

**参考代码**：
```java
/**
 * 数据隔离模型枚举
 */
public enum IsolationModel {
    /**
     * 共享数据库共享Schema - 所有租户共享相同数据库和表结构
     * 优点：成本最低，维护简单，扩展性好
     * 缺点：隔离性较弱，需要严格的应用层控制
     * 适用场景：租户数量多，数据量相对较小，安全要求适中
     */
    SHARED_SCHEMA,
    
    /**
     * 共享数据库独立Schema - 共享数据库实例，但每个租户拥有独立schema
     * 优点：隔离性中等，维护相对简单
     * 缺点：数据库实例资源共享，扩展性有限
     * 适用场景：租户数量适中，需要一定的数据隔离，预算有限
     */
    SCHEMA_PER_TENANT,
    
    /**
     * 独立数据库 - 每个租户拥有专属数据库实例
     * 优点：隔离性最高，安全合规性好，可独立优化
     * 缺点：成本最高，维护复杂，扩展性受限制
     * 适用场景：租户数量少，数据量大，安全合规要求高
     */
    DATABASE_PER_TENANT;
}

/**
 * 隔离模型选择工具
 */
@Component
public class IsolationModelSelector {
    
    /**
     * 根据业务需求选择合适的数据隔离模型
     */
    public IsolationModel selectModel(int estimatedTenantCount, 
                                     int securityLevel, 
                                     double budgetFactor) {
        // 安全级别：1-低，2-中，3-高
        // 预算因子：0-有限预算，1-中等预算，2-充足预算
        
        if (securityLevel >= 3 || (estimatedTenantCount < 10 && budgetFactor >= 1.5)) {
            // 高安全需求或租户少但预算充足，选择独立数据库
            return IsolationModel.DATABASE_PER_TENANT;
        } else if (securityLevel == 2 && estimatedTenantCount < 50) {
            // 中等安全需求且租户数量适中，选择共享数据库独立Schema
            return IsolationModel.SCHEMA_PER_TENANT;
        } else {
            // 其他情况选择共享数据库共享Schema
            return IsolationModel.SHARED_SCHEMA;
        }
    }
}

/**
 * 增强的非侵入式MyBatis租户SQL拦截器
 */
@Intercepts({
    @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
    @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class}),
    @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
@Component
@ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
public class EnhancedTenantSqlInterceptor implements Interceptor {
    
    // 配置需要隔离的业务表
    @Value("${saas.tenant.isolation-tables:}")
    private List<String> isolationTables;
    
    // 租户ID字段名
    @Value("${saas.tenant.id-column:tenant_id}")
    private String tenantIdColumn;
    
    // 排除的系统表
    private static final Set<String> EXCLUDE_TABLES = Set.of(
        "sys_tenant_extension", "saas_tenant_user", "sys_config", "sys_dict_type"
    );
    
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 系统租户不需要过滤
        if (TenantContextManager.isSystemTenant()) {
            return invocation.proceed();
        }
        
        // 获取当前租户ID
        String tenantId = TenantContextManager.getCurrentTenantId();
        if (StringUtils.isBlank(tenantId)) {
            return invocation.proceed();
        }
        
        // 处理不同类型的SQL执行
        if (invocation.getArgs().length == 2) {
            // update方法
            return processUpdate(invocation, tenantId);
        } else {
            // query方法
            return processQuery(invocation, tenantId);
        }
    }
    
    private Object processUpdate(Invocation invocation, String tenantId) throws Throwable {
        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        Object parameter = invocation.getArgs()[1];
        
        // 检查是否需要租户隔离
        if (!needTenantFilter(ms.getId())) {
            return invocation.proceed();
        }
        
        // 使用JSqlParser安全修改SQL
        BoundSql boundSql = ms.getBoundSql(parameter);
        Statement statement = CCJSqlParserUtil.parse(boundSql.getSql());
        
        // 应用租户过滤条件
        applyTenantFilter(statement, tenantId);
        
        // 创建新的执行参数
        String newSql = statement.toString();
        BoundSql newBoundSql = createNewBoundSql(ms, boundSql, newSql);
        MappedStatement newMs = createNewMappedStatement(ms, newBoundSql);
        
        invocation.getArgs()[0] = newMs;
        return invocation.proceed();
    }
    
    private Object processQuery(Invocation invocation, String tenantId) throws Throwable {
        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        Object parameter = invocation.getArgs()[1];
        
        // 检查是否需要租户隔离
        if (!needTenantFilter(ms.getId())) {
            return invocation.proceed();
        }
        
        // 获取BoundSql
        BoundSql boundSql;
        if (invocation.getArgs().length == 6) {
            boundSql = (BoundSql) invocation.getArgs()[5];
        } else {
            boundSql = ms.getBoundSql(parameter);
        }
        
        // 使用JSqlParser安全修改SQL
        Statement statement = CCJSqlParserUtil.parse(boundSql.getSql());
        
        // 应用租户过滤条件
        applyTenantFilter(statement, tenantId);
        
        // 创建新的执行参数
        String newSql = statement.toString();
        BoundSql newBoundSql = createNewBoundSql(ms, boundSql, newSql);
        
        if (invocation.getArgs().length == 6) {
            invocation.getArgs()[5] = newBoundSql;
        } else {
            MappedStatement newMs = createNewMappedStatement(ms, newBoundSql);
            invocation.getArgs()[0] = newMs;
        }
        
        return invocation.proceed();
    }
    
    private void applyTenantFilter(Statement statement, String tenantId) {
        statement.accept(new TenantFilterVisitor(tenantId));
    }
    
    private class TenantFilterVisitor extends StatementVisitorAdapter {
        private final String tenantId;
        
        public TenantFilterVisitor(String tenantId) {
            this.tenantId = tenantId;
        }
        
        @Override
        public void visit(Select select) {
            // 处理查询语句
            SelectBody selectBody = select.getSelectBody();
            if (selectBody instanceof PlainSelect) {
                handlePlainSelect((PlainSelect) selectBody);
            }
        }
        
        @Override
        public void visit(Update update) {
            // 处理更新语句
            Table table = update.getTable();
            if (shouldApplyFilter(table.getName())) {
                Expression where = update.getWhere();
                Expression tenantCondition = createTenantCondition(table);
                
                if (where == null) {
                    update.setWhere(tenantCondition);
                } else {
                    update.setWhere(new AndExpression(where, tenantCondition));
                }
            }
        }
        
        @Override
        public void visit(Delete delete) {
            // 处理删除语句
            Table table = delete.getTable();
            if (shouldApplyFilter(table.getName())) {
                Expression where = delete.getWhere();
                Expression tenantCondition = createTenantCondition(table);
                
                if (where == null) {
                    delete.setWhere(tenantCondition);
                } else {
                    delete.setWhere(new AndExpression(where, tenantCondition));
                }
            }
        }
        
        private void handlePlainSelect(PlainSelect plainSelect) {
            // 处理简单查询
            FromItem fromItem = plainSelect.getFromItem();
            if (fromItem instanceof Table) {
                Table table = (Table) fromItem;
                if (shouldApplyFilter(table.getName())) {
                    Expression where = plainSelect.getWhere();
                    Expression tenantCondition = createTenantCondition(table);
                    
                    if (where == null) {
                        plainSelect.setWhere(tenantCondition);
                    } else {
                        plainSelect.setWhere(new AndExpression(where, tenantCondition));
                    }
                }
            }
            
            // 处理多表连接
            if (plainSelect.getJoins() != null) {
                for (Join join : plainSelect.getJoins()) {
                    if (join.getRightItem() instanceof Table) {
                        Table joinTable = (Table) join.getRightItem();
                        if (shouldApplyFilter(joinTable.getName())) {
                            // 为连接表添加租户条件
                            Expression joinCondition = join.getOnExpression();
                            Expression tenantCondition = createTenantCondition(joinTable);
                            
                            if (joinCondition == null) {
                                join.setOnExpression(tenantCondition);
                            } else {
                                join.setOnExpression(new AndExpression(joinCondition, tenantCondition));
                            }
                        }
                    }
                }
            }
        }
        
        private boolean shouldApplyFilter(String tableName) {
            // 判断表是否需要应用租户过滤
            return isolationTables.contains(tableName) && 
                   !EXCLUDE_TABLES.contains(tableName);
        }
        
        private Expression createTenantCondition(Table table) {
            // 创建租户条件表达式
            return new EqualsTo(
                new Column(table, tenantIdColumn),
                new StringValue(tenantId)
            );
        }
    }
    
    private boolean needTenantFilter(String mapperId) {
        // 判断Mapper是否需要租户过滤
        if (mapperId.contains("Tenant") || mapperId.contains("Saas")) {
            return false;
        }
        
        String tableName = extractTableName(mapperId);
        return tableName != null && 
               isolationTables.contains(tableName) && 
               !EXCLUDE_TABLES.contains(tableName);
    }
    
    private String extractTableName(String mapperId) {
        // 从Mapper ID提取表名
        String[] parts = mapperId.split("\\.");
        if (parts.length > 1) {
            String mapperName = parts[parts.length - 2];
            if (mapperName.endsWith("Mapper")) {
                String entityName = mapperName.substring(0, mapperName.length() - 6);
                return CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, entityName);
            }
        }
        return null;
    }
    
    private BoundSql createNewBoundSql(MappedStatement ms, BoundSql boundSql, String newSql) {
        BoundSql newBoundSql = new BoundSql(ms.getConfiguration(), newSql, 
            boundSql.getParameterMappings(), boundSql.getParameterObject());
        
        // 复制原始BoundSql的属性
        for (String paramName : boundSql.getAdditionalParameterNames()) {
            newBoundSql.setAdditionalParameter(paramName, boundSql.getAdditionalParameter(paramName));
        }
        
        return newBoundSql;
    }
    
    private MappedStatement createNewMappedStatement(MappedStatement ms, BoundSql newBoundSql) {
        MappedStatement.Builder builder = new MappedStatement.Builder(
            ms.getConfiguration(), ms.getId(), new BoundSqlSqlSource(newBoundSql), ms.getSqlCommandType());
        
        // 复制其他属性
        builder.resource(ms.getResource());
        builder.fetchSize(ms.getFetchSize());
        builder.statementType(ms.getStatementType());
        builder.keyGenerator(ms.getKeyGenerator());
        if (ms.getKeyProperties() != null && ms.getKeyProperties().length > 0) {
            builder.keyProperty(ms.getKeyProperties()[0]);
        }
        builder.timeout(ms.getTimeout());
        builder.parameterMap(ms.getParameterMap());
        builder.resultMaps(ms.getResultMaps());
        builder.resultSetType(ms.getResultSetType());
        builder.cache(ms.getCache());
        builder.flushCacheRequired(ms.isFlushCacheRequired());
        builder.useCache(ms.isUseCache());
        
        return builder.build();
    }
    
    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }
    
    @Override
    public void setProperties(Properties properties) {
        // 设置属性
    }
    
    public static class BoundSqlSqlSource implements SqlSource {
        private BoundSql boundSql;
        
        public BoundSqlSqlSource(BoundSql boundSql) {
            this.boundSql = boundSql;
        }
        
        @Override
        public BoundSql getBoundSql(Object parameterObject) {
            return boundSql;
        }
    }
}
```

**验证标准**：
- 正确选择适合业务需求的数据隔离模型
- 租户间数据完全隔离，无法互相访问
- SQL拦截器能正确添加租户过滤条件
- 特殊操作（如系统管理）不受租户过滤影响
- 性能影响在可接受范围内

### 步骤18：全量表索引优化
**目标**：确保所有租户相关表有适当的索引，优化查询性能，特别是针对业务数据表

**开发任务**：
- 创建租户相关的复合索引
- 优化常用查询的索引结构
- 实现索引监控
- 为新注册公司的业务数据表添加特定索引

**参考代码**：
```sql
-- 系统强制要求的核心索引
CREATE INDEX idx_tenant_created ON saas_training_record(tenant_id, create_time);
CREATE INDEX idx_tenant_status ON saas_training_record(tenant_id, status);
CREATE INDEX idx_tenant_user ON sys_user(tenant_id, user_name);
CREATE INDEX idx_tenant_dept ON sys_dept(tenant_id, parent_id, dept_id);
CREATE INDEX idx_tenant_role ON sys_role(tenant_id, role_key);
CREATE INDEX idx_tenant_menu ON sys_menu(tenant_id, parent_id, menu_id);

-- 性能监控表
CREATE TABLE saas_performance_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id VARCHAR(32) NOT NULL,
    query_type VARCHAR(50) NOT NULL,
    execution_time INT NOT NULL,
    record_count INT NOT NULL,
    executed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tenant_perf (tenant_id, executed_at)
);
```

**验证标准**：
- 所有租户表包含必要的索引
- 索引使用情况被监控
- 查询性能符合预期

### 步骤19：强制缓存键隔离
**目标**：确保不同租户的缓存数据严格隔离

**开发任务**：
- 实现`StrictMultiTenantCacheConfig`配置
- 缓存键自动包含租户ID
- 配置不同缓存的过期策略

**参考代码**：
```java
@Configuration
@ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
public class NonIntrusiveMultiTenantCacheConfig {
    
    /**
     * 配置多租户缓存管理器，不修改原缓存逻辑，而是通过租户前缀实现隔离
     */
    @Bean
    public CacheManager multiTenantCacheManager(RedisConnectionFactory factory) {
        // 基础配置
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(2))
            .computePrefixWith(new TenantAwareCacheKeyPrefix());
        
        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(createCacheConfigurations())
                .withCacheConfiguration("system_*", RedisCacheConfiguration.defaultCacheConfig()
                    .computePrefixWith(cacheName -> "system:" + cacheName + ":"))
                .build();
    }
    
    private Map<String, RedisCacheConfiguration> createCacheConfigurations() {
        Map<String, RedisCacheConfiguration> configMap = new HashMap<>();
        
        // 租户配置缓存
        configMap.put("tenant_config", 
            RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(new TenantAwareCacheKeyPrefix())
                .entryTtl(Duration.ofDays(1)));
        
        // 用户权限缓存
        configMap.put("user_permissions",
            RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(new TenantAwareCacheKeyPrefix())
                .entryTtl(Duration.ofMinutes(30)));
                
        // 字典缓存（需要租户隔离）
        configMap.put("dict",
            RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(new TenantAwareCacheKeyPrefix())
                .entryTtl(Duration.ofHours(1)));
                
        return configMap;
    }
    
    /**
     * 租户感知的缓存键前缀生成器
     */
    public static class TenantAwareCacheKeyPrefix implements CacheKeyPrefix {
        @Override
        public String compute(String cacheName) {
            // 使用TenantContextManager而非直接依赖TenantContext
            String tenantId = TenantContextManager.getCurrentTenantId();
            String prefix = tenantId != null && !tenantId.isEmpty() ? tenantId : "system";
            return "saas:" + prefix + ":" + cacheName + ":";
        }
    }
    
    /**
     * 租户缓存清理服务
     */
    @Component
    public static class TenantCacheManager {
        
        @Autowired
        private RedisTemplate<String, Object> redisTemplate;
        
        /**
         * 清除指定租户的所有缓存
         */
        public void clearTenantCache(String tenantId) {
            if (tenantId == null || tenantId.isEmpty()) {
                return;
            }
            
            // 使用SCAN命令安全地扫描并删除租户缓存
            String pattern = "saas:" + tenantId + ":*";
            Set<String> keys = scanKeys(pattern);
            
            if (!keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        }
        
        /**
         * 清除指定租户的特定缓存
         */
        public void clearTenantCache(String tenantId, String cacheName) {
            if (tenantId == null || tenantId.isEmpty() || cacheName == null) {
                return;
            }
            
            String pattern = "saas:" + tenantId + ":" + cacheName + ":*";
            Set<String> keys = scanKeys(pattern);
            
            if (!keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        }
        
        private Set<String> scanKeys(String pattern) {
            Set<String> keys = new HashSet<>();
            redisTemplate.execute((RedisCallback<Set<String>>) connection -> {
                Cursor<byte[]> cursor = connection.scan(ScanOptions.scanOptions().match(pattern).build());
                while (cursor.hasNext()) {
                    keys.add(new String(cursor.next(), StandardCharsets.UTF_8));
                }
                return keys;
            });
            return keys;
        }
    }
}
```

**验证标准**：
- 租户A的缓存不影响租户B
- 缓存过期机制正常工作
- 缓存清理不影响其他租户

### 步骤20：缓存清除机制实现
**目标**：确保租户数据更新时缓存正确清除

**开发任务**：
- 实现租户级缓存清除服务
- 配置数据变更的缓存清除触发器
- 确保缓存一致性

**验证标准**：
- 数据更新后缓存立即失效
- 缓存清除不影响其他租户
- 缓存一致性得到保证

### 步骤21：文件存储隔离
**目标**：确保不同租户的文件存储严格隔离

**开发任务**：
- 实现租户级文件存储服务
- 配置文件路径包含租户ID
- 实现文件权限验证

**验证标准**：
- 租户只能访问自己的文件
- 文件路径包含租户标识
- 文件操作有访问控制

### 步骤22：定时任务租户隔离
**目标**：确保定时任务按租户隔离执行，不相互影响

**开发任务**：
- 实现租户级定时任务调度器
- 配置任务执行时的租户上下文
- 监控任务执行状态

**验证标准**：
- 定时任务在正确的租户上下文中执行
- 任务失败不影响其他租户
- 任务执行状态可监控

### 步骤23：查询优化---进度
**目标**：优化多租户场景下的查询性能

**开发任务**：
- 实现租户查询优化器
- 配置查询超时和分页策略
- 监控查询性能

**验证标准**：
- 查询响应时间符合预期
- 大租户查询不影响小租户
- 查询性能可监控

### 步骤24：批量操作性能提升
**目标**：提升多租户场景下的批量操作性能

**开发任务**：
- 实现租户批量操作优化器
- 配置批量操作的资源限制
- 监控批量操作性能

**验证标准**：
- 批量操作性能符合预期
- 批量操作不影响系统稳定性
- 批量操作可监控

### 步骤25：数据库连接池优化
**目标**：优化多租户场景下的数据库连接池配置

**开发任务**：
- 配置租户级连接池参数
- 实现连接池监控和告警
- 配置连接池回收策略

**验证标准**：
- 连接池资源合理分配
- 连接泄漏被及时发现
- 连接池监控正常工作

### 步骤26：资源配额监控与控制（AdvancedTenantQuotaManager）
**目标**：实现轻量级、可配置的租户资源使用监控与控制，支持按需启用，确保基础应用不受影响

**开发任务**：
- 开发模块化的AdvancedTenantQuotaManager服务，支持功能级开关
- 设计可扩展的资源配额模型，基础应用仅需启用核心指标
- 实现基于Redis的高效资源使用计数器
- 开发可选的API拦截器，支持按模块或接口精细化控制
- 提供简单的配额管理界面，支持超级管理员动态调整
- 实现可配置的配额预警和超限处理机制，避免不必要的系统干预

**参考代码**：
```java
/**
 * 资源类型枚举 - 区分核心指标和扩展指标
 */
public enum ResourceType {
    // 核心指标 - 基础应用推荐使用
    API_CALLS("API调用次数", "次/天", "api_calls", true),
    CONCURRENT_USERS("并发用户数", "人", "concurrent_users", true),
    
    // 扩展指标 - 高级应用按需启用
    CPU_USAGE("CPU使用率", "百分比", "cpu_usage", false),
    MEMORY_USAGE("内存使用", "MB", "memory_usage", false),
    STORAGE_USAGE("存储空间", "MB", "storage_usage", false),
    DATA_RECORDS("数据记录数", "条", "data_records", false),
    ATTACHMENT_SIZE("附件总大小", "MB", "attachment_size", false);
    
    private final String name;
    private final String unit;
    private final String redisKeyPrefix;
    private final boolean isCoreMetric; // 是否为核心指标
    
    ResourceType(String name, String unit, String redisKeyPrefix, boolean isCoreMetric) {
        this.name = name;
        this.unit = unit;
        this.redisKeyPrefix = redisKeyPrefix;
        this.isCoreMetric = isCoreMetric;
    }
    
    // Getters
    public String getName() { return name; }
    public String getUnit() { return unit; }
    public String getRedisKeyPrefix() { return redisKeyPrefix; }
    public boolean isCoreMetric() { return isCoreMetric; }
    
    // 获取所有核心指标
    public static List<ResourceType> getCoreMetrics() {
        return Arrays.stream(values())
                    .filter(ResourceType::isCoreMetric)
                    .collect(Collectors.toList());
    }
}

/**
 * 资源配额配置类
 */
@ConfigurationProperties(prefix = "saas.resource-quota")
@Data
public class ResourceQuotaProperties {
    private boolean enabled = false; // 资源配额功能开关，默认关闭
    private boolean coreMetricsOnly = true; // 是否仅启用核心指标
    private boolean strictMode = false; // 是否严格模式（超过配额时拒绝请求）
    private int warningThresholdPercent = 80; // 预警阈值百分比
    private boolean sendWarningNotifications = true; // 是否发送预警通知
    
    // 默认配额配置
    private DefaultQuotas defaultQuotas = new DefaultQuotas();
    
    @Data
    public static class DefaultQuotas {
        private int apiCalls = 100000; // 默认API调用次数（提高默认值，减少对基础应用的影响）
        private int concurrentUsers = 50; // 默认并发用户数（提高默认值）
        private int cpuUsage = 100; // 默认CPU使用率100%（基础应用不限制）
        private int memoryUsage = Integer.MAX_VALUE; // 默认内存不限制
        private int storageUsage = Integer.MAX_VALUE; // 默认存储不限制
        private int dataRecords = Integer.MAX_VALUE; // 默认数据记录不限制
        private int attachmentSize = Integer.MAX_VALUE; // 默认附件大小不限制
    }
}

/**
 * 租户资源配额实体类
 */
@Data
@TableName("saas_tenant_quota")
public class TenantQuota {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private Integer cpuQuota;      // CPU使用率上限百分比
    private Integer memoryQuota;   // 内存使用上限(MB)
    private Integer storageQuota;  // 存储空间上限(MB)
    private Integer dailyApiQuota; // 每日API调用限额
    private Integer concurrentUserQuota; // 并发用户数限额
    private Integer dataRecordsQuota;    // 数据记录数限额
    private Integer attachmentQuota;     // 附件总大小限额(MB)
    private Boolean isEnabled = true;    // 该租户的配额控制是否启用
    private Date createTime;
    private Date updateTime;
}

/**
 * 高级租户配额管理器配置类
 */
@Configuration
@ConditionalOnProperty(name = "saas.enabled", havingValue = "true")
public class TenantQuotaConfig {
    
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(name = "saas.resource-quota.enabled", havingValue = "true")
    public ResourceQuotaProperties resourceQuotaProperties() {
        return new ResourceQuotaProperties();
    }
    
    @Bean
    @ConditionalOnProperty(name = "saas.resource-quota.enabled", havingValue = "true")
    public AdvancedTenantQuotaManager advancedTenantQuotaManager(
            ResourceQuotaProperties properties,
            RedisTemplate<String, Integer> redisTemplate,
            TenantQuotaMapper tenantQuotaMapper) {
        return new AdvancedTenantQuotaManager(properties, redisTemplate, tenantQuotaMapper);
    }
    
    @Bean
    @ConditionalOnProperty(name = {"saas.resource-quota.enabled", "saas.resource-quota.api-interceptor-enabled"},
            havingValue = "true")
    public ApiResourceInterceptor apiResourceInterceptor(AdvancedTenantQuotaManager quotaManager) {
        return new ApiResourceInterceptor(quotaManager);
    }
}

/**
 * 高级租户配额管理器 - 轻量级设计，支持按需功能
 */
@Service
@ConditionalOnProperty(name = "saas.resource-quota.enabled", havingValue = "true")
public class AdvancedTenantQuotaManager {
    private static final Logger log = LoggerFactory.getLogger(AdvancedTenantQuotaManager.class);
    
    private final ResourceQuotaProperties properties;
    private final RedisTemplate<String, Integer> redisTemplate;
    private final TenantQuotaMapper tenantQuotaMapper;
    
    // 缓存过期时间：API调用计数器每天重置
    private static final long API_COUNTER_EXPIRE_TIME = 24 * 60 * 60 * 1000;
    
    public AdvancedTenantQuotaManager(ResourceQuotaProperties properties,
                                     RedisTemplate<String, Integer> redisTemplate,
                                     TenantQuotaMapper tenantQuotaMapper) {
        this.properties = properties;
        this.redisTemplate = redisTemplate;
        this.tenantQuotaMapper = tenantQuotaMapper;
        
        // 记录功能启用状态
        log.info("Tenant resource quota management enabled, coreMetricsOnly={}, strictMode={}",
                properties.isCoreMetricsOnly(), properties.isStrictMode());
    }
    
    /**
     * 获取租户资源配额
     */
    public TenantQuota getTenantQuota(String tenantId) {
        TenantQuota quota = tenantQuotaMapper.selectByTenantId(tenantId);
        if (quota == null) {
            // 返回默认配额
            quota = createDefaultQuota(tenantId);
        }
        return quota;
    }
    
    /**
     * 创建默认配额配置
     */
    private TenantQuota createDefaultQuota(String tenantId) {
        TenantQuota quota = new TenantQuota();
        quota.setTenantId(tenantId);
        quota.setIsEnabled(true);
        
        // 使用配置中的默认值
        ResourceQuotaProperties.DefaultQuotas defaults = properties.getDefaultQuotas();
        
        // 根据是否仅启用核心指标设置默认值
        if (properties.isCoreMetricsOnly()) {
            // 核心模式：仅设置核心指标，其他设为无限制
            quota.setDailyApiQuota(defaults.getApiCalls());
            quota.setConcurrentUserQuota(defaults.getConcurrentUsers());
            // 扩展指标设为无限制
            quota.setCpuQuota(Integer.MAX_VALUE);
            quota.setMemoryQuota(Integer.MAX_VALUE);
            quota.setStorageQuota(Integer.MAX_VALUE);
            quota.setDataRecordsQuota(Integer.MAX_VALUE);
            quota.setAttachmentQuota(Integer.MAX_VALUE);
        } else {
            // 完整模式：设置所有指标
            quota.setCpuQuota(defaults.getCpuUsage());
            quota.setMemoryQuota(defaults.getMemoryUsage());
            quota.setStorageQuota(defaults.getStorageUsage());
            quota.setDailyApiQuota(defaults.getApiCalls());
            quota.setConcurrentUserQuota(defaults.getConcurrentUsers());
            quota.setDataRecordsQuota(defaults.getDataRecords());
            quota.setAttachmentQuota(defaults.getAttachmentSize());
        }
        
        return quota;
    }
    
    /**
     * 更新租户资源配额
     */
    @Transactional
    public boolean updateTenantQuota(TenantQuota quota) {
        quota.setUpdateTime(new Date());
        int result = tenantQuotaMapper.updateByTenantId(quota);
        if (result == 0) {
            // 如果不存在则插入
            quota.setCreateTime(new Date());
            result = tenantQuotaMapper.insert(quota);
        }
        return result > 0;
    }
    
    /**
     * 检查资源使用是否超过配额
     * 注意：在非严格模式下，即使超过配额也返回true，仅记录警告
     */
    public boolean checkResourceLimit(String tenantId, ResourceType resourceType, int usage) {
        // 快速路径：如果是扩展指标且仅启用核心指标，则直接返回允许
        if (!resourceType.isCoreMetric() && properties.isCoreMetricsOnly()) {
            return true;
        }
        
        TenantQuota quota = getTenantQuota(tenantId);
        
        // 如果租户配额控制未启用，则直接允许
        if (quota.getIsEnabled() != Boolean.TRUE) {
            return true;
        }
        
        int limit = getQuotaByResourceType(quota, resourceType);
        boolean exceed = usage > limit;
        
        if (exceed) {
            log.warn("[资源监控] 租户 {} 的 {} 超过限制: 使用={}, 限制={}", 
                     tenantId, resourceType.getName(), usage, limit);
            
            // 发送资源超限通知
            if (properties.isSendWarningNotifications()) {
                sendQuotaExceedNotification(tenantId, resourceType, usage, limit);
            }
            
            // 在非严格模式下，即使超过配额也允许继续使用
            return !properties.isStrictMode();
        } else {
            // 检查是否达到预警阈值
            checkQuotaWarning(tenantId, resourceType, usage, limit);
        }
        
        return true;
    }
    
    /**
     * 增加API调用计数 - 轻量级实现，优化Redis操作
     */
    public boolean incrementApiCallCount(String tenantId) {
        // 快速路径：如果仅核心指标且API调用不是核心指标，直接返回
        if (properties.isCoreMetricsOnly() && !ResourceType.API_CALLS.isCoreMetric()) {
            return true;
        }
        
        String key = ResourceType.API_CALLS.getRedisKeyPrefix() + ":" + tenantId + ":" + 
                    DateUtils.formatDate(new Date(), "yyyyMMdd");
        
        // 使用Redis原子操作增加计数
        long currentCount = redisTemplate.opsForValue().increment(key, 1);
        
        // 设置过期时间（如果是新创建的key）
        if (currentCount == 1) {
            redisTemplate.expire(key, API_COUNTER_EXPIRE_TIME, TimeUnit.MILLISECONDS);
        }
        
        // 检查是否超过配额
        return checkResourceLimit(tenantId, ResourceType.API_CALLS, (int) currentCount);
    }
    
    /**
     * 获取当前API调用次数
     */
    public int getCurrentApiCallCount(String tenantId) {
        String key = ResourceType.API_CALLS.getRedisKeyPrefix() + ":" + tenantId + ":" + 
                    DateUtils.formatDate(new Date(), "yyyyMMdd");
        
        Integer count = redisTemplate.opsForValue().get(key);
        return count != null ? count : 0;
    }
    
    /**
     * 更新并发用户数
     */
    public void updateConcurrentUsers(String tenantId, int currentUsers) {
        // 快速路径：如果仅核心指标且并发用户数不是核心指标，直接返回
        if (properties.isCoreMetricsOnly() && !ResourceType.CONCURRENT_USERS.isCoreMetric()) {
            return;
        }
        
        String key = ResourceType.CONCURRENT_USERS.getRedisKeyPrefix() + ":" + tenantId;
        redisTemplate.opsForValue().set(key, currentUsers);
        
        // 检查是否超过并发用户数限制（非阻塞，只做监控）
        checkResourceLimit(tenantId, ResourceType.CONCURRENT_USERS, currentUsers);
    }
    
    /**
     * 检查配额预警
     */
    private void checkQuotaWarning(String tenantId, ResourceType resourceType, int usage, int limit) {
        // 如果未启用通知或限制为无限制，则跳过
        if (!properties.isSendWarningNotifications() || limit == Integer.MAX_VALUE) {
            return;
        }
        
        // 计算使用百分比
        double usagePercent = (double) usage / limit * 100;
        
        // 使用配置的预警阈值
        int warningThreshold = properties.getWarningThresholdPercent();
        if (usagePercent >= warningThreshold && usagePercent < 100) {
            String warningKey = "quota_warning:" + tenantId + ":" + DateUtils.formatDate(new Date(), "yyyyMMdd");
            
            // 每天只发送一次预警通知
            Boolean sent = redisTemplate.opsForValue().get(warningKey);
            if (sent == null || !sent) {
                log.warn("[资源预警] 租户 {} 的 {} 使用率达到 {}%", 
                         tenantId, resourceType.getName(), usagePercent);
                
                // 发送预警通知
                sendQuotaWarningNotification(tenantId, resourceType, usage, limit, usagePercent);
                
                // 标记今日已发送预警
                redisTemplate.opsForValue().set(warningKey, true, 24, TimeUnit.HOURS);
            }
        }
    }
    
    /**
     * 发送配额预警通知
     */
    private void sendQuotaWarningNotification(String tenantId, ResourceType resourceType, 
                                            int usage, int limit, double usagePercent) {
        try {
            // 这里可以集成邮件、短信等通知渠道
            String message = String.format(
                "【资源预警】租户 %s 的 %s 已使用 %.1f%% (已用: %d%s, 限额: %d%s)",
                tenantId, resourceType.getName(), usagePercent, 
                usage, resourceType.getUnit(), limit, resourceType.getUnit());
            
            // 获取租户联系信息并发送通知
            // send notification...
            
            log.info("资源预警通知已发送给租户 {}", tenantId);
        } catch (Exception e) {
            // 通知失败不影响主流程
            log.error("发送资源预警通知失败", e);
        }
    }
    
    /**
     * 发送配额超限通知
     */
    private void sendQuotaExceedNotification(String tenantId, ResourceType resourceType, 
                                           int usage, int limit) {
        try {
            // 这里可以集成邮件、短信等通知渠道
            String message = String.format(
                "【资源超限】租户 %s 的 %s 已超过限额 (已用: %d%s, 限额: %d%s)",
                tenantId, resourceType.getName(), 
                usage, resourceType.getUnit(), limit, resourceType.getUnit());
            
            // 获取租户联系信息并发送通知
            // send notification...
            
            log.info("资源超限通知已发送给租户 {}", tenantId);
        } catch (Exception e) {
            // 通知失败不影响主流程
            log.error("发送资源超限通知失败", e);
        }
    }
    
    /**
     * 根据资源类型获取对应的配额值
     */
    private int getQuotaByResourceType(TenantQuota quota, ResourceType resourceType) {
        switch (resourceType) {
            case CPU_USAGE: return getValueOrDefault(quota.getCpuQuota(), Integer.MAX_VALUE);
            case MEMORY_USAGE: return getValueOrDefault(quota.getMemoryQuota(), Integer.MAX_VALUE);
            case STORAGE_USAGE: return getValueOrDefault(quota.getStorageQuota(), Integer.MAX_VALUE);
            case API_CALLS: return getValueOrDefault(quota.getDailyApiQuota(), 
                                                   properties.getDefaultQuotas().getApiCalls());
            case CONCURRENT_USERS: return getValueOrDefault(quota.getConcurrentUserQuota(), 
                                                          properties.getDefaultQuotas().getConcurrentUsers());
            case DATA_RECORDS: return getValueOrDefault(quota.getDataRecordsQuota(), Integer.MAX_VALUE);
            case ATTACHMENT_SIZE: return getValueOrDefault(quota.getAttachmentQuota(), Integer.MAX_VALUE);
            default: return Integer.MAX_VALUE;
        }
    }
    
    /**
     * 获取值或默认值
     */
    private int getValueOrDefault(Integer value, int defaultValue) {
        return value != null ? value : defaultValue;
    }
}

/**
 * API资源限制拦截器 - 可配置启用，支持精细化控制
 */
@Component
@ConditionalOnProperty(name = {"saas.resource-quota.enabled", "saas.resource-quota.api-interceptor-enabled"},
        havingValue = "true")
public class ApiResourceInterceptor implements HandlerInterceptor {
    
    private static final Logger log = LoggerFactory.getLogger(ApiResourceInterceptor.class);
    private final AdvancedTenantQuotaManager quotaManager;
    
    public ApiResourceInterceptor(AdvancedTenantQuotaManager quotaManager) {
        this.quotaManager = quotaManager;
    }
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, 
                           Object handler) throws Exception {
        String tenantId = TenantContext.getCurrentTenantId();
        
        // 系统租户或公开接口不受限制
        if (StringUtils.isEmpty(tenantId) || TenantContext.isSystemTenant()) {
            return true;
        }
        
        try {
            // 增加API调用计数并检查限制
            return quotaManager.incrementApiCallCount(tenantId);
        } catch (Exception e) {
            // 配额检查失败不应影响主业务流程
            log.error("API资源配额检查失败，允许请求继续执行", e);
            return true;
        }
    }
}

/**
 * 租户资源使用统计控制器 - 简化版，专注于核心功能
 */
@RestController
@RequestMapping("/api/admin/tenant-resource")
@ConditionalOnProperty(name = "saas.resource-quota.enabled", havingValue = "true")
public class TenantResourceController {
    
    private final AdvancedTenantQuotaManager quotaManager;
    
    public TenantResourceController(AdvancedTenantQuotaManager quotaManager) {
        this.quotaManager = quotaManager;
    }
    
    /**
     * 获取租户资源配额
     */
    @GetMapping("/quota/{tenantId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AjaxResult getTenantQuota(@PathVariable String tenantId) {
        TenantQuota quota = quotaManager.getTenantQuota(tenantId);
        return AjaxResult.success(quota);
    }
    
    /**
     * 更新租户资源配额
     */
    @PutMapping("/quota")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AjaxResult updateTenantQuota(@RequestBody TenantQuota quota) {
        boolean success = quotaManager.updateTenantQuota(quota);
        return success ? AjaxResult.success() : AjaxResult.error();
    }
    
    /**
     * 获取租户当前资源使用情况
     */
    @GetMapping("/usage/{tenantId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AjaxResult getTenantResourceUsage(@PathVariable String tenantId) {
        Map<String, Object> usageInfo = new HashMap<>();
        
        // 获取API调用次数
        int apiCalls = quotaManager.getCurrentApiCallCount(tenantId);
        usageInfo.put("apiCalls", apiCalls);
        
        // 这里可以获取其他资源使用情况
        // ...
        
        return AjaxResult.success(usageInfo);
    }
}
```

**验证标准**：
- 正确监控和记录各租户资源使用情况
- API调用次数准确计数并在每日重置
- 并发用户数实时监控和限制
- 资源使用达到80%时自动发送预警通知
- 超过配额时拒绝请求并发送超限通知
- 超级管理员可通过界面动态调整租户配额
- 配额调整后立即生效
- 监控系统性能开销小，不影响主业务运行

### 步骤27：系统性能基准测试
**目标**：建立性能基准，确保系统在多租户场景下性能稳定

**开发任务**：
- 实现性能基准测试框架
- 执行多租户性能测试
- 分析性能瓶颈并优化

**验证标准**：
- 性能指标达到预期目标
- 高并发场景下系统稳定
- 性能测试结果可复现

## 第三阶段：核心功能实现（步骤28-38）

### 步骤28：租户数据加密与合规性保障
**目标**：实现租户敏感数据加密存储和传输，确保符合数据保护法规要求，增强SaaS平台的数据安全合规性

**开发任务**：
- 实现租户级别独立加密密钥管理机制
- 配置TLS 1.3传输加密确保数据传输安全
- 实现个人身份信息(PII)数据特殊保护机制
- 建立全面的数据访问审计日志系统
- 开发租户数据导出与删除功能
- 实现数据泄露应急响应机制

**参考代码**：
```java
// 租户加密服务
@Component
public class TenantEncryptionService {
    @Autowired
    private KeyManager keyManager;
    @Autowired
    private TenantContextHolder tenantContext;
    
    // 获取租户专属加密密钥
    private SecretKey getTenantEncryptionKey() {
        String tenantId = tenantContext.getCurrentTenantId();
        return keyManager.getKeyForTenant(tenantId);
    }
    
    // 加密敏感数据
    public String encryptSensitiveData(String plainText) {
        SecretKey key = getTenantEncryptionKey();
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] iv = new byte[12];
            new SecureRandom().nextBytes(iv);
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);
            
            byte[] encryptedData = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + encryptedData.length);
            byteBuffer.put(iv);
            byteBuffer.put(encryptedData);
            
            return Base64.getEncoder().encodeToString(byteBuffer.array());
        } catch (Exception e) {
            throw new EncryptionException("加密失败", e);
        }
    }
    
    // 解密敏感数据
    public String decryptSensitiveData(String encryptedText) {
        SecretKey key = getTenantEncryptionKey();
        try {
            byte[] encryptedData = Base64.getDecoder().decode(encryptedText);
            ByteBuffer byteBuffer = ByteBuffer.wrap(encryptedData);
            
            byte[] iv = new byte[12];
            byteBuffer.get(iv);
            
            byte[] cipherText = new byte[byteBuffer.remaining()];
            byteBuffer.get(cipherText);
            
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);
            
            byte[] decryptedData = cipher.doFinal(cipherText);
            return new String(decryptedData, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new EncryptionException("解密失败", e);
        }
    }
}

// 数据访问审计服务
@Service
public class DataAccessAuditService {
    @Autowired
    private AuditLogRepository auditLogRepository;
    @Autowired
    private TenantContextHolder tenantContext;
    @Autowired
    private UserContextHolder userContext;
    
    public void logDataAccess(String resourceType, String resourceId, String action, Map<String, Object> details) {
        AuditLog log = new AuditLog();
        log.setTenantId(tenantContext.getCurrentTenantId());
        log.setUserId(userContext.getCurrentUserId());
        log.setUsername(userContext.getCurrentUsername());
        log.setResourceType(resourceType);
        log.setResourceId(resourceId);
        log.setAction(action);
        log.setIpAddress(userContext.getCurrentIpAddress());
        log.setUserAgent(userContext.getCurrentUserAgent());
        log.setDetails(convertMapToJson(details));
        log.setTimestamp(LocalDateTime.now());
        
        auditLogRepository.save(log);
    }
    
    private String convertMapToJson(Map<String, Object> map) {
        try {
            return new ObjectMapper().writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}

// 租户数据合规服务
@Service
public class TenantDataComplianceService {
    @Autowired
    private DataExportRepository dataExportRepository;
    @Autowired
    private TenantEncryptionService encryptionService;
    
    // 导出租户所有数据
    @Transactional
    public ExportTask exportTenantData(String tenantId) {
        ExportTask task = new ExportTask();
        task.setTenantId(tenantId);
        task.setStatus(ExportStatus.PENDING);
        task.setCreatedAt(LocalDateTime.now());
        task.setRequestId(UUID.randomUUID().toString());
        
        // 异步执行导出任务
        exportTaskExecutor.execute(() -> {
            try {
                // 1. 收集租户数据
                Map<String, List<?>> tenantData = collectTenantData(tenantId);
                
                // 2. 加密数据
                String encryptedData = encryptionService.encryptSensitiveData(
                    new ObjectMapper().writeValueAsString(tenantData));
                
                // 3. 生成下载链接
                String downloadUrl = generateSecureDownloadUrl(tenantId, task.getRequestId());
                
                // 4. 更新任务状态
                task.setStatus(ExportStatus.COMPLETED);
                task.setDownloadUrl(downloadUrl);
                task.setCompletedAt(LocalDateTime.now());
                dataExportRepository.save(task);
                
                // 5. 通知租户
                notificationService.sendExportCompleteNotification(tenantId, downloadUrl);
            } catch (Exception e) {
                task.setStatus(ExportStatus.FAILED);
                task.setErrorMessage(e.getMessage());
                dataExportRepository.save(task);
            }
        });
        
        return dataExportRepository.save(task);
    }
    
    // 删除租户所有数据（数据擦除）
    @Transactional
    public void deleteTenantData(String tenantId) {
        // 1. 创建删除记录
        createDeletionRecord(tenantId);
        
        // 2. 执行级联删除
        tenantDataRepository.deleteByTenantId(tenantId);
        
        // 3. 清除相关缓存
        cacheManager.evictTenantCache(tenantId);
        
        // 4. 记录审计日志
        auditLogService.logTenantDataDeletion(tenantId);
    }
}

// 数据访问审计拦截器
@Component
public class DataAccessAuditInterceptor implements HandlerInterceptor {
    @Autowired
    private DataAccessAuditService auditService;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 记录数据访问前操作
        String resourceType = extractResourceType(request);
        String resourceId = extractResourceId(request);
        String action = extractAction(request);
        
        if (resourceType != null && isSensitiveResource(resourceType)) {
            Map<String, Object> details = new HashMap<>();
            details.put("requestUri", request.getRequestURI());
            details.put("requestMethod", request.getMethod());
            details.put("queryParams", request.getQueryString());
            
            auditService.logDataAccess(resourceType, resourceId, action, details);
        }
        
        return true;
    }
    
    private boolean isSensitiveResource(String resourceType) {
        // 定义敏感资源类型列表
        Set<String> sensitiveResources = Set.of("user", "payment", "profile", "confidential");
        return sensitiveResources.contains(resourceType.toLowerCase());
    }
}
```

**验证标准**：
- 每个租户拥有独立的加密密钥，密钥安全存储
- 所有数据传输强制使用TLS 1.3加密
- PII数据在存储和处理过程中得到特殊保护
- 所有敏感数据访问生成完整审计记录
- 租户可以完整导出和删除自己的数据
- 系统符合GDPR、CCPA等主要数据保护法规要求
- 支持加密密钥定期轮换，无需停机

### 步骤29：租户状态机严格实现
**目标**：实现严格的租户状态管理，确保状态转换合法，影响新注册公司的业务数据访问权限

**开发任务**：
- 实现`StrictTenantStateMachine`服务
- 定义租户状态和转换规则
- 实现状态转换验证
- 确保状态变更正确影响业务数据访问权限

**参考代码**：
```java
@Component
public class StrictTenantStateMachine {
    
    private final Map<TenantState, Set<TenantState>> allowedTransitions = Map.of(
        TenantState.CREATED, Set.of(TenantState.ACTIVE, TenantState.REJECTED),
        TenantState.ACTIVE, Set.of(TenantState.SUSPENDED, TenantState.EXPIRED),
        TenantState.SUSPENDED, Set.of(TenantState.ACTIVE, TenantState.EXPIRED),
        TenantState.EXPIRED, Set.of(TenantState.ACTIVE, TenantState.ARCHIVED),
        TenantState.ARCHIVED, Set.of() // 终态，不允许转换
    );
    
    @Transactional
    public void transitionState(String tenantId, TenantState newState, String reason) {
        TenantState currentState = tenantService.getCurrentState(tenantId);
        
        // 1. 验证状态转换是否允许
        if (!isTransitionAllowed(currentState, newState)) {
            throw new IllegalStateException(
                String.format("不允许从状态 %s 转换到 %s", currentState, newState));
        }
        
        // 2. 执行状态转换前验证
        validatePreConditions(tenantId, currentState, newState);
        
        // 3. 执行状态转换
        tenantService.updateState(tenantId, newState);
        
        // 4. 执行状态转换后操作
        executePostTransitionActions(tenantId, currentState, newState);
        
        // 5. 记录状态转换审计
        auditService.logStateTransition(tenantId, currentState, newState, reason);
    }
    
    private boolean isTransitionAllowed(TenantState from, TenantState to) {
        return allowedTransitions.getOrDefault(from, Set.of()).contains(to);
    }
}
```

**验证标准**：
- 非法状态转换被阻止
- 状态转换有完整日志
- 状态转换符合业务规则

### 步骤30：强制配额限制执行
**目标**：确保租户资源使用不超过配额限制

**开发任务**：
- 实现`StrictQuotaEnforcementService`服务
- 添加`@QuotaCheck`注解支持
- 实现配额使用监控

**参考代码**：
```java
@Service
public class StrictQuotaEnforcementService {
    
    @Around("@annotation(quotaCheck)")
    public Object enforceQuota(ProceedingJoinPoint joinPoint, QuotaCheck quotaCheck) throws Throwable {
        String tenantId = TenantContext.getCurrentTenantId();
        String resourceType = quotaCheck.resourceType();
        
        // 1. 检查当前使用量
        long currentUsage = quotaService.getCurrentUsage(tenantId, resourceType);
        long quotaLimit = quotaService.getQuotaLimit(tenantId, resourceType);
        
        // 2. 预检查是否超限
        if (currentUsage >= quotaLimit) {
            throw new QuotaExceededException(
                String.format("资源 %s 使用已达上限 %d", resourceType, quotaLimit));
        }
        
        // 3. 执行操作
        Object result = joinPoint.proceed();
        
        // 4. 更新使用量
        long increment = calculateUsageIncrement(joinPoint, result);
        quotaService.incrementUsage(tenantId, resourceType, increment);
        
        // 5. 再次检查是否超限（防止并发问题）
        currentUsage = quotaService.getCurrentUsage(tenantId, resourceType);
        if (currentUsage > quotaLimit) {
            // 执行补偿操作
            executeCompensationAction(joinPoint, result);
            throw new QuotaExceededException("操作后资源使用超限，已回滚");
        }
        
        return result;
    }
}
```

**验证标准**：
- 配额超限时操作被阻止
- 配额使用情况准确记录
- 并发操作下配额控制有效

### 步骤31：租户数据备份与恢复
**目标**：实现租户级数据备份和恢复功能

**开发任务**：
- 实现租户备份服务
- 配置自动备份策略
- 实现备份数据恢复功能

**验证标准**：
- 备份数据完整可用
- 恢复过程安全可靠
- 备份操作不影响系统运行

### 步骤32：全局异常处理增强
**目标**：实现统一的异常处理，确保异常信息安全且有用

**开发任务**：
- 实现租户级全局异常处理器
- 配置异常日志记录
- 实现异常告警机制
- **实现异常聚合分析**：定期分析异常模式，提前识别潜在问题

**验证标准**：
- 异常被正确捕获和处理
- 错误信息不泄露敏感数据
- 异常告警及时触发
- 异常分析报告生成正常

### 步骤32.1：系统崩溃恢复机制
**目标**：确保系统崩溃时数据安全，并能快速恢复服务

**开发任务**：
- 实现关键数据持久化机制
- 配置自动重启策略
- 实现会话恢复功能
- 建立崩溃诊断分析工具

**参考代码**：
```java
@Component
public class SystemCrashRecoveryManager {
    
    // 系统启动时执行崩溃恢复检查
    @PostConstruct
    public void initCrashRecovery() {
        if (detectPreviousCrash()) {
            log.warn("检测到系统异常关闭，开始恢复流程");
            performRecovery();
        }
    }
    
    private boolean detectPreviousCrash() {
        // 检查崩溃标记或事务日志完整性
        try (Statement stmt = dataSource.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM saas_transaction_log WHERE status = 'IN_PROGRESS'")
        ) {
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            log.error("检查崩溃状态失败", e);
            return false;
        }
    }
    
    private void performRecovery() {
        // 1. 恢复未完成的事务
        recoveryService.rollbackIncompleteTransactions();
        
        // 2. 重置会话状态
        sessionManager.invalidateAllSessions();
        
        // 3. 重建缓存
        cacheManager.rebuildCriticalCaches();
        
        // 4. 记录恢复日志
        auditService.logSystemRecovery("系统崩溃恢复完成");
        
        // 5. 发送恢复通知
        notificationService.sendSystemRecoveryAlert();
    }
    
    // 系统正常关闭钩子
    @PreDestroy
    public void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            // 记录正常关闭标记
            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("UPDATE saas_system_status SET last_shutdown = NOW(), status = 'CLOSED'");
            } catch (SQLException e) {
                log.error("记录关闭状态失败", e);
            }
        }));
    }
}
```

**验证标准**：
- 系统崩溃后能自动恢复
- 事务数据完整性得到保证
- 恢复过程有完整日志记录
- 恢复时间在可接受范围内

### 步骤33：多语言支持（可选功能，优先级低）
**目标**：支持多语言环境，适应国际化需求

**开发任务**：
- 实现租户级多语言配置
- 配置语言资源文件
- 实现语言切换功能

**验证标准**：
- 不同语言环境显示正确
- 语言切换功能正常
- 租户可独立配置默认语言

> **注意**：本功能为可选功能，可在核心功能稳定后再考虑实现

### 步骤34：SaaS产品使用周期管理与超管功能
**目标**：实现SaaS产品使用周期管理，包括开通时长设置、到期提醒、自动续费及超级管理员维护租户系统入口

**开发任务**：
- 实现`SaaSTenantLifecycleManager`服务，管理租户使用周期
- 开发到期提醒和续费通知系统
- 实现超级管理员租户维护管理界面
- 配置租户开通时长和到期策略

**参考代码**：
```java
@Service
public class SaaSTenantLifecycleManager {
    
    @Autowired
    private SaasTenantMapper tenantMapper;
    
    @Autowired
    private StrictTenantStateMachine stateMachine;
    
    @Autowired
    private NotificationService notificationService;
    
    // 设置租户使用期限
    @Transactional
    public void setTenantExpiry(String tenantId, Date expiryDate, String planName) {
        SaasTenant tenant = tenantMapper.selectById(tenantId);
        if (tenant != null) {
            tenant.setExpireTime(expiryDate);
            tenantMapper.updateById(tenant);
            
            // 记录期限设置日志
            auditService.logTenantLifecycleEvent(tenantId, "EXPIRY_SET", 
                "设置租户使用期限为" + expiryDate + ", 套餐: " + planName);
        }
    }
    
    // 延长租户使用期限
    @Transactional
    public void extendTenantExpiry(String tenantId, int months) {
        SaasTenant tenant = tenantMapper.selectById(tenantId);
        if (tenant != null) {
            Date currentExpiry = tenant.getExpireTime() != null ? 
                tenant.getExpireTime() : new Date();
            
            Calendar cal = Calendar.getInstance();
            cal.setTime(currentExpiry);
            cal.add(Calendar.MONTH, months);
            
            tenant.setExpireTime(cal.getTime());
            tenantMapper.updateById(tenant);
            
            // 记录续费日志
            auditService.logTenantLifecycleEvent(tenantId, "EXPIRY_EXTENDED", 
                "租户续费" + months + "个月，新到期日: " + tenant.getExpireTime());
        }
    }
    
    // 到期检查任务（定时执行）
    @Scheduled(cron = "0 0 9 * * ?") // 每天上午9点检查
    @Transactional
    public void checkTenantExpirations() {
        Date now = new Date();
        // 检查30天内将要到期的租户
        Calendar warningDate = Calendar.getInstance();
        warningDate.add(Calendar.DAY_OF_MONTH, 30);
        
        List<SaasTenant> warningTenants = tenantMapper.selectExpiringTenants(now, warningDate.getTime());
        for (SaasTenant tenant : warningTenants) {
            // 发送到期提醒
            notificationService.sendExpiryWarning(tenant);
        }
        
        // 检查已过期租户
        List<SaasTenant> expiredTenants = tenantMapper.selectExpiredTenants(now);
        for (SaasTenant tenant : expiredTenants) {
            // 更新租户状态为过期
            stateMachine.transitionState(tenant.getTenantId(), TenantState.EXPIRED, "订阅到期");
            
            // 发送过期通知
            notificationService.sendExpiryNotification(tenant);
        }
    }
}

// 超级管理员租户管理控制器
@RestController
@RequestMapping("/saas/admin/tenant")
public class SuperAdminTenantController {
    
    @Autowired
    private SaaSTenantLifecycleManager lifecycleManager;
    
    @Autowired
    private SaasTenantMapper tenantMapper;
    
    // 超级管理员查看所有租户列表
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('saas:admin:tenant:list')")
    public TableDataInfo list(SaasTenant tenant) {
        startPage();
        List<SaasTenant> list = tenantMapper.selectAllTenants(tenant);
        return getDataTable(list);
    }
    
    // 超级管理员设置租户使用期限
    @PutMapping("/setExpiry")
    @PreAuthorize("@ss.hasPermi('saas:admin:tenant:edit')")
    @Transactional
    public AjaxResult setExpiry(@RequestBody TenantExpiryDTO dto) {
        lifecycleManager.setTenantExpiry(dto.getTenantId(), dto.getExpiryDate(), dto.getPlanName());
        return AjaxResult.success("设置成功");
    }
    
    // 超级管理员强制停用/启用租户
    @PutMapping("/{tenantId}/status")
    @PreAuthorize("@ss.hasPermi('saas:admin:tenant:status')")
    @Transactional
    public AjaxResult updateStatus(@PathVariable String tenantId, String status) {
        SaasTenant tenant = tenantMapper.selectById(tenantId);
        if (tenant != null) {
            tenant.setStatus(status);
            tenantMapper.updateById(tenant);
            
            // 根据状态更新状态机
            if ("0".equals(status)) {
                stateMachine.transitionState(tenantId, TenantState.CREATED, "超级管理员操作");
            } else if ("1".equals(status)) {
                stateMachine.transitionState(tenantId, TenantState.ACTIVE, "超级管理员操作");
            } else if ("2".equals(status)) {
                stateMachine.transitionState(tenantId, TenantState.SUSPENDED, "超级管理员操作");
            }
            return AjaxResult.success("状态更新成功");
        }
        return AjaxResult.error("租户不存在");
    }
    
    // 超级管理员重置租户密码
    @PutMapping("/{tenantId}/resetPwd")
    @PreAuthorize("@ss.hasPermi('saas:admin:tenant:reset')")
    @Transactional
    public AjaxResult resetPwd(@PathVariable String tenantId) {
        // 实现管理员密码重置逻辑
        return AjaxResult.success("密码重置成功");
    }
}
```

**验证标准**：
- 超级管理员可以查看和管理所有租户
- 租户使用期限设置功能正常
- 到期提醒通知准确发送
- 到期后租户状态自动变更
- 续费操作能正确延长使用期限

### 步骤35：登录与身份验证
**目标**：实现租户感知的登录和身份验证功能

**开发任务**：
- 实现租户登录页面
- 配置身份验证流程
- 实现记住我功能

**验证标准**：
- 登录验证安全可靠
- 租户信息正确识别
- 登录失败有适当提示

### 步骤36：前端路由权限控制
**目标**：实现前端路由的权限控制，确保租户用户只能访问有权限的页面

**开发任务**：
- 配置路由权限验证
- 实现动态路由加载
- 配置菜单权限控制

**验证标准**：
- 无权限页面无法访问
- 路由权限动态更新
- 菜单显示符合权限

### 步骤37：消息通知隔离
**目标**：确保消息通知按租户隔离，不相互干扰

**开发任务**：
- 实现租户级消息通知服务
- 配置消息发送策略
- 实现消息接收和展示

**验证标准**：
- 消息只发送到目标租户
- 消息接收正常
- 消息状态可追踪

### 步骤38：数据导出控制（优化）
**目标**：控制数据导出操作，确保数据安全

**开发任务**：
- 实现租户数据导出服务
- 配置导出权限控制
- 实现导出日志记录
- **添加导出数据量限制**：防止大量数据导出导致系统负载过高

**验证标准**：
- 导出操作有完整日志
- 无权限用户无法导出
- 导出数据包含租户标识
- 大量数据导出请求被正确拒绝或异步处理

## 第四阶段：测试与部署（步骤39-49）

### 步骤39：多租户单元测试
**目标**：为多租户功能编写单元测试，确保功能正确性

**开发任务**：
- 编写租户上下文测试
- 实现权限验证测试
- 编写数据隔离测试

**验证标准**：
- 测试覆盖率达到80%以上
- 所有测试用例通过
- 测试结果可重现

### 步骤40：多租户集成测试
**目标**：进行多租户功能的集成测试，确保各组件协同工作

**开发任务**：
- 实现集成测试环境
- 编写端到端测试用例
- 执行集成测试

**验证标准**：
- 所有集成测试用例通过
- 组件间交互正常
- 测试环境与生产环境一致

### 步骤41：多租户安全测试
**目标**：进行多租户安全测试，确保系统安全可靠

**开发任务**：
- 执行渗透测试
- 测试数据隔离有效性
- 验证权限控制严格性

**参考代码**：
```java
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CriticalSecurityTests {
    
    @Test
    void testTenantDataIsolation() {
        // 测试租户A无法访问租户B的数据
        String tenantA = "tenant-a";
        String tenantB = "tenant-b";
        
        // 创建测试数据
        createTestData(tenantA, "Data for Tenant A");
        createTestData(tenantB, "Data for Tenant B");
        
        // 验证隔离
        runAsTenant(tenantA, () -> {
            List<String> data = dataService.getAllData();
            assertThat(data).hasSize(1);
            assertThat(data.get(0)).isEqualTo("Data for Tenant A");
        });
        
        runAsTenant(tenantB, () -> {
            List<String> data = dataService.getAllData();
            assertThat(data).hasSize(1);
            assertThat(data.get(0)).isEqualTo("Data for Tenant B");
        });
    }
    
    @Test
    void testPreventCrossTenantAccess() {
        // 测试防止跨租户访问
        String tenantA = "tenant-a";
        String tenantB = "tenant-b";
        
        String dataId = createTestData(tenantA, "Sensitive Data");
        
        // 尝试从租户B访问租户A的数据
        assertThatThrownBy(() -> {
            runAsTenant(tenantB, () -> {
                dataService.getDataById(dataId); // 应该抛出异常
            });
        }).isInstanceOf(AccessDeniedException.class);
    }
}
```

**验证标准**：
- 安全测试无严重漏洞
- 数据隔离测试通过
- 权限控制有效

### 步骤42：多租户性能测试
**目标**：进行多租户性能测试，确保系统在高负载下稳定运行

**开发任务**：
- 配置性能测试环境
- 编写性能测试脚本
- 执行性能测试

**验证标准**：
- 性能指标达到预期
- 高并发场景下系统稳定
- 资源使用合理

### 步骤43：部署前自动化检查
**目标**：实现部署前的自动化检查，确保部署环境符合要求

**开发任务**：
- 实现`PreDeploymentValidator`服务
- 配置数据库检查、配置检查等
- 生成检查报告

**参考代码**：
```java
@Component
public class PreDeploymentValidator {
    
    public ValidationResult validateDeployment() {
        List<ValidationCheck> checks = Arrays.asList(
            new DatabaseSchemaCheck(),
            new TenantDataConsistencyCheck(),
            new ConfigurationValidationCheck(),
            new IndexIntegrityCheck(),
            new CacheHealthCheck()
        );
        
        ValidationResult result = new ValidationResult();
        
        for (ValidationCheck check : checks) {
            try {
                CheckResult checkResult = check.execute();
                result.addCheckResult(checkResult);
                
                if (!checkResult.isPassed()) {
                    log.error("部署前检查失败: {}", checkResult.getMessage());
                }
            } catch (Exception e) {
                result.addError(check.getName(), "检查执行失败: " + e.getMessage());
            }
        }
        
        return result;
    }
}

// 具体的检查实现
@Component
public class DatabaseSchemaCheck implements ValidationCheck {
    
    @Override
    public CheckResult execute() {
        List<String> errors = new ArrayList<>();
        
        // 检查必要的表是否存在
        if (!tableExists("saas_tenant")) {
            errors.add("缺少租户表 saas_tenant");
        }
        
        // 检查必要的字段是否存在
        if (!columnExists("sys_user", "tenant_id")) {
            errors.add("sys_user 表缺少 tenant_id 字段");
        }
        
        // 检查索引是否存在
        if (!indexExists("idx_tenant_created", "saas_training_record")) {
            errors.add("缺少索引 idx_tenant_created");
        }
        
        return errors.isEmpty() ? 
            CheckResult.passed("数据库 schema 检查通过") :
            CheckResult.failed("数据库 schema 检查失败: " + String.join(", ", errors));
    }
}
```

**验证标准**：
- 检查覆盖所有关键项
- 问题被准确识别
- 检查报告清晰易懂

### 步骤44：部署验证清单
**目标**：创建部署验证清单，确保部署后的系统正常运行

**开发任务**：
- 编写部署验证步骤
- 配置验证脚本
- 实现验证结果记录

**验证标准**：
- 验证覆盖所有关键功能
- 问题被及时发现
- 验证结果可追踪

### 步骤45：数据迁移工具
**目标**：实现数据迁移工具，支持系统升级和数据迁移

**开发任务**：
- 实现租户数据迁移服务
- 配置迁移策略
- 实现迁移验证

**验证标准**：
- 迁移过程安全可靠
- 数据完整性得到保证
- 迁移失败可回滚

### 步骤46：系统降级与崩溃防护策略
**目标**：实现系统降级策略和崩溃防护，确保在极端情况下系统仍能提供核心功能

**开发任务**：
- 配置系统降级规则
- 实现降级触发机制
- 测试降级效果
- **实现熔断器模式**：防止级联故障
- **配置自动限流保护**：防止系统过载崩溃

**参考代码**：
```java
@Configuration
public class SystemProtectionConfig {
    
    @Bean
    public Resilience4JCircuitBreakerFactory circuitBreakerFactory() {
        CircuitBreakerConfig circuitBreakerConfig = CircuitBreakerConfig.custom()
            .failureRateThreshold(50) // 失败率超过50%触发熔断
            .waitDurationInOpenState(Duration.ofMillis(1000))
            .permittedNumberOfCallsInHalfOpenState(5)
            .minimumNumberOfCalls(10)
            .slidingWindowSize(20)
            .build();
        
        Customizer<Resilience4JCircuitBreakerFactory> defaultCustomizer = factory -> 
            factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
                .circuitBreakerConfig(circuitBreakerConfig)
                .build());
        
        Resilience4JCircuitBreakerFactory factory = new Resilience4JCircuitBreakerFactory();
        factory.addCircuitBreakerCustomizer(defaultCustomizer);
        return factory;
    }
    
    @Bean
    public RateLimiter rateLimiter() {
        RateLimiterConfig config = RateLimiterConfig.custom()
            .limitRefreshPeriod(Duration.ofMinutes(1))
            .limitForPeriod(10000) // 每分钟最多10000个请求
            .timeoutDuration(Duration.ofMillis(500))
            .build();
        
        return RateLimiter.of("systemRateLimiter", config);
    }
}

@RestControllerAdvice
public class CircuitBreakerExceptionHandler {
    
    @ExceptionHandler(CircuitBreakerOpenException.class)
    public ResponseEntity<ErrorResponse> handleCircuitBreakerOpen(CircuitBreakerOpenException ex) {
        ErrorResponse error = new ErrorResponse("SERVICE_TEMPORARILY_UNAVAILABLE", 
            "服务暂时不可用，请稍后再试");
        return new ResponseEntity<>(error, HttpStatus.SERVICE_UNAVAILABLE);
    }
    
    @ExceptionHandler(RequestNotPermitted.class)
    public ResponseEntity<ErrorResponse> handleRateLimitExceeded(RequestNotPermitted ex) {
        ErrorResponse error = new ErrorResponse("RATE_LIMIT_EXCEEDED", 
            "请求频率过高，请稍后再试");
        return new ResponseEntity<>(error, HttpStatus.TOO_MANY_REQUESTS);
    }
}
```

**验证标准**：
- 降级触发条件合理
- 降级后核心功能可用
- 降级状态可监控
- 熔断器能有效防止级联故障
- 限流保护能防止系统过载崩溃

### 步骤47：租户级监控与智能告警系统
**目标**：实现多维度的租户级监控体系和智能告警机制，实时发现并预警潜在问题，提升系统可观测性和故障响应速度

**开发任务**：
- 构建租户级指标收集系统（资源使用、API调用、业务量等）
- 实现智能异常检测算法（基于历史模式识别异常）
- 开发多渠道告警通知机制（邮件、短信、企业微信、钉钉等）
- 建立告警分级与静默策略
- 实现告警根因分析辅助功能
- 开发租户自监控仪表盘

**参考代码**：
```java
// 租户监控服务
@Service
public class TenantMonitoringService {
    @Autowired
    private MetricsCollector metricsCollector;
    @Autowired
    private AlertService alertService;
    @Autowired
    private AnomalyDetectionService anomalyDetector;
    
    // 收集租户指标
    public void collectTenantMetrics(String tenantId) {
        // 1. 收集资源使用指标
        ResourceMetrics resourceMetrics = collectResourceMetrics(tenantId);
        
        // 2. 收集API调用指标
        ApiMetrics apiMetrics = collectApiMetrics(tenantId);
        
        // 3. 收集业务指标
        BusinessMetrics businessMetrics = collectBusinessMetrics(tenantId);
        
        // 4. 存储指标数据
        metricsRepository.save(tenantId, resourceMetrics, apiMetrics, businessMetrics);
        
        // 5. 检测异常
        detectAnomalies(tenantId, resourceMetrics, apiMetrics, businessMetrics);
    }
    
    // 检测异常
    private void detectAnomalies(String tenantId, 
                                ResourceMetrics resourceMetrics,
                                ApiMetrics apiMetrics,
                                BusinessMetrics businessMetrics) {
        // 检测资源使用异常
        List<AnomalyEvent> anomalies = new ArrayList<>();
        
        // CPU使用率异常检测
        if (anomalyDetector.isAnomaly(tenantId, "cpu_usage", resourceMetrics.getCpuUsage())) {
            anomalies.add(new AnomalyEvent(
                tenantId, "CPU_OVERUSE", 
                String.format("CPU使用率异常: %.2f%%", resourceMetrics.getCpuUsage()),
                AnomalySeverity.WARNING
            ));
        }
        
        // 内存使用率异常检测
        if (anomalyDetector.isAnomaly(tenantId, "memory_usage", resourceMetrics.getMemoryUsage())) {
            anomalies.add(new AnomalyEvent(
                tenantId, "MEMORY_OVERUSE", 
                String.format("内存使用率异常: %.2f%%", resourceMetrics.getMemoryUsage()),
                AnomalySeverity.WARNING
            ));
        }
        
        // API错误率异常检测
        if (anomalyDetector.isAnomaly(tenantId, "api_error_rate", apiMetrics.getErrorRate())) {
            anomalies.add(new AnomalyEvent(
                tenantId, "API_ERROR_RATE_HIGH", 
                String.format("API错误率异常: %.2f%%", apiMetrics.getErrorRate()),
                AnomalySeverity.CRITICAL
            ));
        }
        
        // 发送告警
        for (AnomalyEvent anomaly : anomalies) {
            alertService.sendAlert(anomaly);
        }
    }
}

// 异常检测服务
@Service
public class AnomalyDetectionService {
    @Autowired
    private MetricsRepository metricsRepository;
    
    // 基于历史数据的异常检测
    public boolean isAnomaly(String tenantId, String metricName, double currentValue) {
        // 获取该租户该指标的历史数据
        List<Double> historicalValues = metricsRepository.getHistoricalValues(
            tenantId, metricName, 7, ChronoUnit.DAYS);
        
        if (historicalValues.size() < 10) {
            // 数据不足，使用静态阈值检测
            return checkStaticThreshold(metricName, currentValue);
        }
        
        // 计算均值和标准差
        double mean = calculateMean(historicalValues);
        double stdDev = calculateStandardDeviation(historicalValues, mean);
        
        // 使用3σ原则检测异常
        double lowerBound = mean - 3 * stdDev;
        double upperBound = mean + 3 * stdDev;
        
        return currentValue < lowerBound || currentValue > upperBound;
    }
    
    // 静态阈值检查
    private boolean checkStaticThreshold(String metricName, double value) {
        Map<String, Double> thresholds = Map.of(
            "cpu_usage", 85.0,        // CPU使用率超过85%
            "memory_usage", 90.0,     // 内存使用率超过90%
            "api_error_rate", 5.0,    // API错误率超过5%
            "response_time", 2.0,     // 平均响应时间超过2秒
            "request_rate", 1000.0    // 请求率超过阈值
        );
        
        Double threshold = thresholds.get(metricName);
        if (threshold != null) {
            return value > threshold;
        }
        
        return false;
    }
}

// 告警服务
@Service
public class AlertService {
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private AlertRepository alertRepository;
    
    // 发送告警
    public void sendAlert(AnomalyEvent anomaly) {
        // 检查是否在静默期
        if (isInSilencePeriod(anomaly.getTenantId(), anomaly.getType())) {
            return;
        }
        
        // 创建告警记录
        Alert alert = new Alert();
        alert.setTenantId(anomaly.getTenantId());
        alert.setAlertType(anomaly.getType());
        alert.setMessage(anomaly.getMessage());
        alert.setSeverity(anomaly.getSeverity());
        alert.setStatus(AlertStatus.NEW);
        alert.setCreatedAt(LocalDateTime.now());
        alert.setId(UUID.randomUUID().toString());
        
        // 保存告警
        alertRepository.save(alert);
        
        // 根据严重程度发送不同渠道的通知
        sendNotifications(alert);
        
        // 记录告警事件
        auditService.logAlertEvent(alert);
    }
    
    // 发送多渠道通知
    private void sendNotifications(Alert alert) {
        // 构建通知内容
        NotificationContent content = buildNotificationContent(alert);
        
        // 获取接收人列表
        List<NotificationRecipient> recipients = 
            recipientService.getRecipientsForAlert(alert);
        
        // 发送通知
        for (NotificationRecipient recipient : recipients) {
            switch (recipient.getChannel()) {
                case EMAIL:
                    notificationService.sendEmail(
                        recipient.getContactInfo(), 
                        content.getSubject(), 
                        content.getBody());
                    break;
                case SMS:
                    notificationService.sendSms(
                        recipient.getContactInfo(), 
                        content.getSmsContent());
                    break;
                case WECHAT:
                    notificationService.sendWechatMessage(
                        recipient.getContactInfo(), 
                        content.getSubject(), 
                        content.getBody());
                    break;
                case DINGTALK:
                    notificationService.sendDingtalkMessage(
                        recipient.getContactInfo(), 
                        content.getSubject(), 
                        content.getBody());
                    break;
            }
        }
    }
}

// 租户自监控仪表盘控制器
@RestController
@RequestMapping("/api/tenant/monitoring")
public class TenantMonitoringController {
    @Autowired
    private TenantMonitoringService monitoringService;
    @Autowired
    private MetricsRepository metricsRepository;
    @Autowired
    private AlertRepository alertRepository;
    
    // 获取租户仪表盘数据
    @GetMapping("/dashboard")
    public DashboardData getDashboardData(Pageable pageable) {
        String tenantId = tenantContext.getCurrentTenantId();
        
        // 获取资源使用概览
        ResourceOverview resourceOverview = metricsRepository.getLatestResourceOverview(tenantId);
        
        // 获取API调用统计
        ApiStatistics apiStats = metricsRepository.getApiStatistics(tenantId, LocalDate.now().minusDays(7), LocalDate.now());
        
        // 获取最近告警
        Page<Alert> recentAlerts = alertRepository.findRecentByTenantId(tenantId, pageable);
        
        // 获取业务指标
        BusinessKpi businessKpi = metricsRepository.getBusinessKpi(tenantId);
        
        return new DashboardData(resourceOverview, apiStats, recentAlerts, businessKpi);
    }
    
    // 设置监控告警规则
    @PostMapping("/alert-rules")
    public ResponseEntity<AlertRule> createAlertRule(@RequestBody AlertRuleRequest request) {
        String tenantId = tenantContext.getCurrentTenantId();
        
        AlertRule rule = alertRuleService.createRule(tenantId, request);
        return ResponseEntity.ok(rule);
    }
}
```

**验证标准**：
- 系统能够按租户维度收集和展示资源使用、API调用、业务量等关键指标
- 异常检测算法能够准确识别租户行为异常，误报率低于5%
- 告警能够通过多种渠道及时送达相关人员
- 告警分级明确，不同严重程度的问题有对应的处理流程
- 租户可以查看自己的监控仪表盘和历史告警记录
- 支持租户自定义监控指标和告警阈值
- 系统能自动关联相关日志和事件，辅助根因分析

### 步骤48：运维手册与崩溃恢复指南
**目标**：编写详细的运维手册和崩溃恢复指南，指导运维人员日常操作和应急处理

**开发任务**：
- 编写故障处理流程
- 配置日常维护检查清单
- 编写故障恢复预案
- **编写系统崩溃恢复详细指南**：包含不同场景下的恢复步骤
- **建立故障决策树**：指导快速定位和解决问题

**参考内容**：
```markdown
# 系统崩溃恢复指南

## 1. 崩溃类型识别

### 1.1 应用服务器崩溃
- 症状：服务不可用，日志显示OOM或其他致命错误
- 恢复步骤：
  1. 检查JVM内存配置
  2. 分析GC日志
  3. 重启应用服务器
  4. 验证服务可用性

### 1.2 数据库崩溃
- 症状：大量数据库连接错误，查询失败
- 恢复步骤：
  1. 检查数据库进程状态
  2. 执行数据库恢复命令
  3. 验证数据完整性
  4. 逐步恢复应用连接

### 1.3 网络故障
- 症状：间歇性连接失败，延迟高
- 恢复步骤：
  1. 检查网络拓扑
  2. 重启网络设备
  3. 验证连通性

## 2. 数据恢复流程

### 2.1 事务日志恢复
```sql
-- PostgreSQL事务日志恢复示例
SELECT pg_wal_replay_resume();

-- MySQL事务日志恢复示例
SET GLOBAL innodb_force_recovery = 0;
```

### 2.2 备份恢复
```bash
# 从最近备份恢复
pg_restore -U admin -d saas_system latest_backup.dump
```

## 3. 恢复后验证

### 3.1 系统完整性检查
- 验证核心表数据一致性
- 检查索引完整性
- 验证关键配置

### 3.2 功能验证清单
- 租户登录功能
- 数据CRUD操作
- 权限验证
- 定时任务执行
```

**验证标准**：
- 手册内容完整详细
- 操作步骤清晰明确
- 包含必要的故障处理流程
- 崩溃恢复指南覆盖所有可能场景
- 故障决策树能有效指导问题排查

### 步骤49：开发规范文档
**目标**：制定多租户开发规范，确保后续开发遵循统一标准

**开发任务**：
- 编写多租户开发指南
- 配置代码审查标准
- 制定测试规范

**验证标准**：
- 规范内容全面
- 标准明确可执行
- 覆盖开发、测试、部署全流程

## 实施建议

### 优先级安排（按开发逻辑顺序）
1. **第一阶段：多公司注册与登录**（步骤1-10）：
   - 实现租户注册基础架构和API
   - 开发租户管理员账号创建和角色分配
   - 增强租户登录验证和会话管理
   - 实现租户上下文管理和切换功能
   - 完成端到端的注册与登录测试

2. **第二阶段：数据隔离与性能优化**（步骤11-20）：
   - 优化全量表索引
   - 实现缓存键隔离和清除机制
   - 配置文件存储和定时任务隔离
   - 优化查询性能和批量操作
   - 实现资源配额监控

3. **第三阶段：核心功能实现**（步骤21-24.1）：
   - 实现租户状态机严格管理
   - 配置强制配额限制执行
   - 开发租户数据备份与恢复功能
   - 增强全局异常处理
   - 实现系统崩溃恢复机制

4. **核心功能扩展**（步骤25-30）：
   - 实现租户管理界面
   - 配置前端路由权限控制
   - 开发消息通知隔离
   - 控制数据导出操作

5. **第四阶段：测试与部署**（步骤39-49）：
   - 执行全面的单元测试和集成测试
   - 进行安全测试和性能测试
   - 配置部署前检查和验证清单
   - 准备运维手册和崩溃恢复指南

### 开发策略
1. **身份认证优先原则**：
   - 先确保多公司能成功注册并登录
   - 在用户身份明确后再实现数据隔离
   - 以登录流程为核心，向外扩展功能

2. **渐进式开发方法**：
   - 每个步骤独立开发，确保专注性
   - 每天完成1-2个步骤，确保进度可控
   - 每周进行一次代码审查和进度评估
   - 注册登录功能完成后进行一次完整的集成测试

3. **安全层层把关**：
   - 在注册环节实现防刷和验证机制
   - 在登录环节加强身份验证和异常检测
   - 在数据访问环节严格控制权限边界
   - 在系统管理环节实现审计和监控

### 验证策略
- 每个步骤完成后立即进行单元测试
- 第一阶段完成后进行端到端的注册登录流程测试
- 每个阶段结束后进行集成测试
- 关键功能增加手动测试验证
- **崩溃恢复测试**：每个核心功能完成后，模拟崩溃场景验证恢复能力

### 风险管理
- 每个步骤都制定回滚方案
- 定期进行代码备份
- 建立问题跟踪和解决机制
- **身份认证风险评估**：注册登录相关功能实现前重点评估安全风险
- **崩溃风险评估**：每个功能实现前评估潜在崩溃风险

### 系统崩溃恢复最佳实践
1. **预防性措施**：
   - 实现完善的事务管理，确保数据一致性
   - 配置合理的资源限制，防止资源耗尽
   - 实现熔断和限流机制，防止级联故障

2. **监控与告警**：
   - 实时监控系统健康状态
   - 设置关键指标告警阈值
   - 建立24/7监控机制
   - 特别关注注册登录相关服务的可用性

3. **恢复机制**：
   - 实现自动重启和恢复流程
   - 定期备份关键数据
   - 建立明确的故障恢复流程和责任分工
   - 优先恢复注册登录核心服务

4. **崩溃演练**：
   - 定期进行崩溃恢复演练
   - 测试各种故障场景的恢复效果
   - 不断优化恢复流程

### 团队协作
- 明确分工，责任到人
- 每日站会同步进度
- 建立技术难题讨论机制
- 共享故障处理经验
- 注册登录功能实现阶段增加沟通频率

---

本开发计划基于第五版SaaS多租户开发计划，扩展为49个核心步骤，强调小步开发和核验，确保每个功能都能高质量完成。计划特别增强了以下关键方面：

1. **身份认证优先策略**：优先实现多公司注册与登录功能，确保用户身份明确后再处理数据隔离，建立安全可靠的租户访问基础
2. **租户角色体系**：每个新注册公司（租户）自动创建管理员和一般用户两种角色，并明确权限边界
3. **业务数据隔离**：严格确保不同公司的业务数据完全隔离，防止跨租户访问
4. **系统崩溃恢复机制**：确保系统在面临故障时能够快速恢复并保证数据安全

本计划严格按照"身份认证优先、数据隔离随后、安全层层把关"的开发顺序原则，将41个核心步骤重新组织为更符合开发逻辑的阶段。每个步骤都有明确的目标、开发任务和验证标准，便于团队协作和进度跟踪。通过严格遵循本计划，可以确保SaaS多租户系统的安全性、稳定性和可维护性。

**重要提示**：
- 开发过程中应严格遵循身份认证优先原则，先完成多公司注册登录功能
- 系统崩溃恢复能力应作为开发过程中的核心关注点之一
- 每个开发阶段都应包含相应的崩溃恢复测试
- 注册登录功能完成后应进行完整的端到端测试，确保多租户隔离正确
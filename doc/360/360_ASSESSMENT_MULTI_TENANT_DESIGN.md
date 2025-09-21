# 360度绩效考评系统 SaaS多租户设计方案

## 1. 概述
本文档详细描述360度绩效考评系统的SaaS多租户设计方案，包括多租户架构设计、数据隔离方案、MyBatis-Plus多租户插件集成、安全设计等内容。本方案旨在确保系统能够在SaaS模式下为多个租户提供安全、可靠、高效的服务。

## 2. 多租户架构设计

### 2.1 架构概述
系统采用"共享数据库、共享表"的多租户架构模式，通过租户ID（Tenant ID）进行数据隔离。

### 2.2 核心设计原则
- **数据隔离**：确保不同租户的数据相互隔离，防止数据泄露和混淆
- **性能优化**：在保证数据隔离的同时，优化查询性能
- **扩展性**：支持未来租户数量和数据量的快速增长
- **安全性**：实现租户级别的安全访问控制

## 3. 数据模型设计

### 3.1 租户标识设计
- **全局租户ID**：使用`tenant_id`字段作为租户标识
- **数据类型**：采用UUID或自增ID作为租户唯一标识符
- **字段长度**：建议使用36位UUID或18位自增ID

### 3.2 表结构设计
所有需要租户隔离的表都需要添加`tenant_id`字段：
```sql
-- 示例：评估方案表
CREATE TABLE `asmt_plan` (
  `plan_id` bigint NOT NULL AUTO_INCREMENT,
  `plan_name` varchar(255) NOT NULL COMMENT '方案名称',
  `description` text COMMENT '方案描述',
  `tenant_id` varchar(36) NOT NULL COMMENT '租户ID',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`plan_id`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.3 索引优化
在包含`tenant_id`字段的表上，建议创建以下索引：
- 单列索引：`idx_tenant_id`，用于快速过滤单个租户的数据
- 复合索引：`idx_tenant_xxx`（结合业务字段），用于优化常用查询

## 4. MyBatis-Plus多租户插件集成

### 4.1 插件配置
在Spring Boot配置类中集成MyBatis-Plus多租户插件：

```java
@Configuration
public class MyBatisPlusConfig {
    
    /**
     * 多租户插件配置
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        
        // 创建租户插件
        TenantLineInnerInterceptor tenantInterceptor = new TenantLineInnerInterceptor();
        
        // 设置租户处理器
        tenantInterceptor.setTenantLineHandler(new TenantLineHandler() {
            @Override
            public Expression getTenantId() {
                // 从上下文获取当前租户ID
                return new StringValue(getCurrentTenantId());
            }
            
            @Override
            public String getTenantIdColumn() {
                // 租户字段名
                return "tenant_id";
            }
            
            @Override
            public boolean ignoreTable(String tableName) {
                // 指定不需要租户隔离的表
                List<String> ignoreTables = Arrays.asList(
                    "sys_dict_type",
                    "sys_dict_data",
                    "sys_config",
                    "sys_log"
                );
                return ignoreTables.contains(tableName);
            }
        });
        
        // 添加租户插件到拦截器链
        interceptor.addInnerInterceptor(tenantInterceptor);
        
        // 添加分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        
        return interceptor;
    }
    
    /**
     * 获取当前租户ID
     */
    private String getCurrentTenantId() {
        // 实际实现中应从当前线程上下文或用户会话中获取租户ID
        return TenantContextHolder.getTenantId();
    }
}
```

### 4.2 租户上下文管理
创建租户上下文管理类，用于存储和获取当前线程的租户信息：

```java
public class TenantContextHolder {
    private static final ThreadLocal<String> TENANT_ID_HOLDER = new ThreadLocal<>();
    
    /**
     * 设置租户ID
     */
    public static void setTenantId(String tenantId) {
        TENANT_ID_HOLDER.set(tenantId);
    }
    
    /**
     * 获取租户ID
     */
    public static String getTenantId() {
        return TENANT_ID_HOLDER.get();
    }
    
    /**
     * 清除租户ID
     */
    public static void clear() {
        TENANT_ID_HOLDER.remove();
    }
}
```

### 4.3 拦截器实现
创建租户信息拦截器，在请求处理前设置当前租户ID：

```java
@Component
public class TenantInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 从请求头或Token中获取租户ID
        String tenantId = request.getHeader("X-Tenant-ID");
        
        // 如果未提供租户ID，使用默认租户ID
        if (StringUtils.isEmpty(tenantId)) {
            tenantId = "default-tenant";
        }
        
        // 设置租户ID到上下文
        TenantContextHolder.setTenantId(tenantId);
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清理租户上下文，防止内存泄漏
        TenantContextHolder.clear();
    }
}
```

## 5. 业务模块改造

### 5.1 实体类改造
所有需要租户隔离的实体类都需要添加`tenantId`字段：

```java
@Data
public class AsmtPlan {
    private Long planId;
    private String planName;
    private String description;
    
    // 租户ID字段
    private String tenantId;
    
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
}
```

### 5.2 Service层改造
在Service层，确保所有业务操作都考虑租户隔离：

```java
@Service
public class AsmtPlanServiceImpl extends ServiceImpl<AsmtPlanMapper, AsmtPlan> implements IAsmtPlanService {
    
    @Override
    public List<AsmtPlan> selectPlanList(AsmtPlan plan) {
        // MyBatis-Plus会自动注入租户ID条件
        return baseMapper.selectList(new QueryWrapper<>(plan));
    }
    
    @Override
    public boolean insertPlan(AsmtPlan plan) {
        // 设置创建者和创建时间
        plan.setCreateBy(SecurityUtils.getUsername());
        plan.setCreateTime(new Date());
        
        // 租户ID由插件自动注入
        return save(plan);
    }
    
    // 其他方法类似...
}
```

### 5.3 Mapper层改造
Mapper层不需要特殊改造，MyBatis-Plus会自动处理租户条件：

```java
public interface AsmtPlanMapper extends BaseMapper<AsmtPlan> {
    // 自定义SQL时需要注意租户隔离
    @Select("SELECT * FROM asmt_plan WHERE plan_name = #{planName} AND tenant_id = #{tenantId}")
    AsmtPlan selectByPlanNameAndTenantId(@Param("planName") String planName, @Param("tenantId") String tenantId);
}
```

## 6. 安全设计

### 6.1 租户数据访问控制
- 实现基于租户的RBAC权限模型
- 确保用户只能访问所属租户的数据
- 防止跨租户数据访问和修改

### 6.2 租户资源隔离
- 实现租户级别的资源配额管理
- 限制单个租户的最大数据量和并发请求数
- 实现租户资源使用监控和告警

### 6.3 敏感数据保护
- 对租户敏感数据进行加密存储
- 实现数据脱敏功能
- 提供数据备份和恢复机制

## 7. 系统集成与部署

### 7.1 API网关配置
在API网关层配置租户ID识别和路由规则：
- 从请求头中提取租户ID
- 根据租户ID进行请求路由和限流控制
- 实现租户级别的API调用统计

### 7.2 部署架构优化
- 采用微服务架构，支持租户级别的弹性伸缩
- 实现租户数据分片存储，提高系统性能和可用性
- 配置租户级别的日志隔离和监控

## 8. 性能优化

### 8.1 数据库优化
- 对包含`tenant_id`的查询创建复合索引
- 实现租户级别的数据归档和清理策略
- 配置合适的数据库连接池参数

### 8.2 缓存优化
- 实现租户级别的缓存隔离
- 优化缓存键的设计，包含租户ID前缀
- 配置合理的缓存过期策略

## 9. 测试策略

### 9.1 单元测试
- 测试租户隔离功能的正确性
- 测试租户上下文的设置和清理
- 测试异常情况下的租户处理逻辑

### 9.2 集成测试
- 测试多租户环境下的业务流程完整性
- 测试跨租户数据访问的安全性
- 测试系统在多租户场景下的性能表现

### 9.3 性能测试
- 模拟多租户并发访问场景
- 测试系统在不同租户数量下的响应时间和吞吐量
- 测试系统资源占用情况

## 10. 实施计划

### 10.1 阶段一：基础架构改造
- 完成MyBatis-Plus多租户插件集成
- 改造数据库表结构，添加租户ID字段
- 实现租户上下文管理和拦截器

### 10.2 阶段二：业务模块改造
- 改造实体类，添加租户ID属性
- 更新Service层和Mapper层代码
- 确保所有业务操作都考虑租户隔离

### 10.3 阶段三：安全与性能优化
- 实现基于租户的权限控制
- 优化数据库查询和索引设计
- 配置缓存策略和资源隔离

### 10.4 阶段四：测试与上线
- 执行多租户功能测试和性能测试
- 部署测试环境进行验证
- 正式上线并监控系统运行情况

## 11. 附录

### 11.1 术语表
- **SaaS**：Software as a Service，软件即服务
- **多租户**：指一个软件实例可以为多个客户（租户）提供服务
- **租户ID**：用于唯一标识每个租户的字符串或数字

### 11.2 参考资料
- MyBatis-Plus官方文档：https://baomidou.com/
- Spring Boot官方文档：https://spring.io/projects/spring-boot
- 多租户架构设计最佳实践

### 11.3 常见问题解答
- **问**：如何处理没有租户ID的数据？
  **答**：系统会为这类数据分配一个默认租户ID，但不建议在生产环境中使用。
  
- **问**：如何实现跨租户数据查询？
  **答**：需要通过特殊的管理接口，并进行严格的权限控制。
  
- **问**：多租户模式会影响系统性能吗？
  **答**：合理的设计和优化可以将性能影响降到最低，系统架构设计时已充分考虑性能因素。
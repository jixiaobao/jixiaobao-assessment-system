# 非侵入式SaaS开发指南：避免修改若依核心代码

## 一、开发原则

### 1.1 核心原则
- **绝不修改**：坚决不修改若依框架的核心代码文件
- **扩展优先**：所有功能通过扩展而非修改实现
- **配置驱动**：尽量通过配置文件调整行为，而非代码修改
- **隔离开发**：在独立模块中完成SaaS相关功能开发
- **插件思想**：采用插件化、钩子式的开发方式

### 1.2 关键策略
- 使用继承而非修改现有类
- 利用Spring的AOP和拦截器机制增强功能
- 采用事件监听器模式处理业务扩展
- 实现自定义注解和过滤器进行功能增强
- 使用组合而非继承实现代码复用

## 二、具体实现方法

### 2.1 后端开发非侵入式方法

#### 2.1.1 控制器层扩展
```java
// 错误示例：直接修改若依的Controller类
// 修改 ruoyi-system/src/main/java/com/ruoyi/system/controller/SysUserController.java

// 正确示例：创建扩展控制器
@RestController
@RequestMapping("/saas/tenant")
public class SaasTenantController extends BaseController {
    // SaaS租户相关功能，与若依原有Controller完全隔离
}
```

#### 2.1.2 服务层扩展
```java
// 使用组合方式扩展服务功能
@Service
public class SaasUserServiceImpl implements ISaasUserService {
    @Autowired
    private ISysUserService sysUserService; // 注入若依原生服务
    
    @Override
    public List<SysUser> selectUserListByTenant(SysUser user, Long tenantId) {
        // 在调用原生服务前添加租户过滤
        // 注意：不修改原生selectUserList方法的实现
        List<SysUser> users = sysUserService.selectUserList(user);
        return filterUsersByTenant(users, tenantId);
    }
}
```

#### 2.1.3 数据源隔离方式
```java
// 使用Spring的AOP实现数据源切换，不修改原有的数据源配置
@Aspect
@Component
public class TenantDataSourceAspect {
    @Before("execution(* com.ruoyi..service.*.*(..)) && @annotation(com.saas.annotation.TenantDataFilter)")
    public void before(JoinPoint joinPoint) {
        // 根据当前租户ID切换数据源或添加过滤条件
        Long tenantId = TenantContext.getTenantId();
        if (tenantId != null) {
            // 设置租户上下文或数据源标识
            DataSourceContextHolder.setDataSource("tenant_" + tenantId);
        }
    }
    
    @After("execution(* com.ruoyi..service.*.*(..)) && @annotation(com.saas.annotation.TenantDataFilter)")
    public void after(JoinPoint joinPoint) {
        // 清理上下文，避免线程池复用导致的问题
        DataSourceContextHolder.clearDataSource();
    }
}
```

#### 2.1.4 自定义注解实现租户过滤
```java
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TenantDataFilter {
    /** 是否忽略租户过滤 */
    boolean ignore() default false;
}
```

### 2.2 前端开发非侵入式方法

#### 2.2.1 路由扩展而非修改
```javascript
// 在独立的路由文件中扩展路由，不修改若依原有的router配置
// saas/router.js
import Layout from '@/layout'

export default [
  {
    path: '/saas',
    component: Layout,
    redirect: '/saas/tenant',
    name: 'Saas',
    meta: { title: 'SaaS管理', icon: 'example' },
    children: [
      {
        path: 'tenant',
        name: 'Tenant',
        component: () => import('@/views/saas/tenant/index'),
        meta: { title: '租户管理', icon: 'table' }
      }
    ]
  }
]

// 在main.js中合并路由
import saasRoutes from './saas/router'
router.options.routes = router.options.routes.concat(saasRoutes)
router.addRoutes(saasRoutes)
```

#### 2.2.2 API请求拦截增强
```javascript
// 在独立的插件中增强axios，不修改若依原有的request.js
// saas/plugins/tenant.js
import axios from 'axios'

// 创建一个独立的axios实例
const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API,
  timeout: 10000
})

// 请求拦截器
const saasRequestInterceptor = service.interceptors.request.use(
  config => {
    // 在请求头中添加租户ID
    const tenantId = getTenantId()
    if (tenantId) {
      config.headers['X-Tenant-Id'] = tenantId
    }
    return config
  },
  error => {
    console.error('SaaS请求错误:', error)
    return Promise.reject(error)
  }
)

export default { service, saasRequestInterceptor }
```

#### 2.2.3 组件覆盖而非修改
```javascript
// 使用Vue.component覆盖原组件，保持原组件代码不变
// 注意：仅在必要时使用，优先选择新建组件
import { ElDialog } from 'element-ui'

const OriginalElDialog = ElDialog

// 创建扩展版本
const ExtendedElDialog = {
  ...OriginalElDialog,
  mounted() {
    // 调用原始的mounted方法
    OriginalElDialog.mounted && OriginalElDialog.mounted.call(this)
    // 添加SaaS特定的逻辑
    console.log('SaaS增强的Dialog组件')
  }
}

// 覆盖原组件
Vue.component('ElDialog', ExtendedElDialog)
```

## 三、目录结构规范

```
saas-system/            # SaaS功能独立模块
  ├── src/main/java/com/saas/
  │   ├── annotation/     # 自定义注解
  │   ├── aspect/         # AOP切面
  │   ├── config/         # 配置类
  │   ├── controller/     # 控制器
  │   ├── filter/         # 过滤器
  │   ├── interceptor/    # 拦截器
  │   ├── service/        # 服务层
  │   ├── mapper/         # 数据访问层
  │   ├── domain/         # 实体类
  │   ├── context/        # 上下文管理
  │   └── utils/          # 工具类
  ├── src/main/resources/
  │   ├── mapper/         # MyBatis映射文件
  │   └── application.yml # 配置文件
  ├── src/main/vue/       # 前端代码
  │   ├── components/     # 组件
  │   ├── views/          # 页面
  │   ├── api/            # API调用
  │   ├── store/          # Vuex状态管理
  │   └── router/         # 路由配置
  └── pom.xml             # Maven依赖
```

## 四、多租户数据隔离方案

### 4.1 数据库表扩展方式
```sql
-- 为需要进行租户隔离的表添加租户ID字段
-- 注意：使用ALTER TABLE而不是直接修改若依的SQL脚本
ALTER TABLE sys_user ADD COLUMN tenant_id BIGINT DEFAULT 0 COMMENT '租户ID';
ALTER TABLE sys_role ADD COLUMN tenant_id BIGINT DEFAULT 0 COMMENT '租户ID';

-- 创建索引以提高查询性能
CREATE INDEX idx_tenant_id ON sys_user(tenant_id);
CREATE INDEX idx_tenant_id ON sys_role(tenant_id);
```

### 4.2 MyBatis拦截器实现数据过滤
```java
@Intercepts({
    @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
    @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class})
})
@Component
public class TenantSqlInterceptor implements Interceptor {
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 获取当前租户ID
        Long tenantId = TenantContext.getTenantId();
        if (tenantId != null && tenantId > 0) {
            // 处理SQL，添加租户过滤条件
            // 注意：不修改原始的Mapper文件
            Object[] args = invocation.getArgs();
            MappedStatement ms = (MappedStatement) args[0];
            BoundSql boundSql = (BoundSql) args[5];
            
            // 构建新的SQL，添加租户过滤条件
            String newSql = addTenantFilterToSql(boundSql.getSql(), tenantId);
            
            // 使用反射创建新的BoundSql对象
            // ...
        }
        return invocation.proceed();
    }
    
    private String addTenantFilterToSql(String sql, Long tenantId) {
        // 实现SQL解析和租户条件添加的逻辑
        // ...
    }
}
```

## 五、开发工作流程

### 5.1 标准开发流程
1. **功能分析**：明确需要实现的SaaS功能
2. **隔离设计**：设计如何在不修改核心代码的情况下实现功能
3. **独立实现**：在saas-system模块中完成所有代码开发
4. **集成测试**：测试功能与若依系统的集成情况
5. **性能验证**：验证实现是否会对系统性能产生负面影响
6. **版本控制**：确保所有修改都有清晰的版本记录

### 5.2 日常检查清单
- [ ] 代码只提交到saas-system模块或新建的独立模块
- [ ] 没有修改任何ruoyi-*前缀的模块代码
- [ ] 所有功能都通过扩展而非修改实现
- [ ] 定期备份开发环境
- [ ] 每日验证系统核心功能仍然正常运行

## 六、常见陷阱与规避策略

### 6.1 容易误修改的区域
- **配置文件**：避免直接修改application.yml，应在独立的配置文件中覆盖配置
- **安全框架**：不要修改Spring Security的核心配置，通过扩展配置类实现定制
- **权限管理**：避免修改原有的权限验证逻辑，应扩展权限检查点
- **核心Service**：不修改若依的基础服务类，应创建新的服务类或使用AOP增强

### 6.2 规避策略
- 使用IDE的搜索功能定期检查是否修改了ruoyi-*目录下的文件
- 开发前创建代码仓库的分支，确保主分支保持干净
- 实现自动化测试，定期验证核心功能
- 采用增量开发，每完成一小部分功能就进行测试验证
- 建立代码审查机制，确保没有触碰核心代码

## 七、紧急回滚方案

### 7.1 快速回滚流程
1. **识别问题**：确认系统问题是否由修改引起
2. **定位修改**：找到导致问题的代码修改
3. **临时隔离**：如可能，暂时禁用新增功能
4. **代码回滚**：回滚到修改前的稳定版本
5. **重启验证**：重启系统并验证核心功能

### 7.2 预防措施
- 使用Docker容器进行开发，出现问题时可以快速重建环境
- 维护详细的修改日志，包括修改内容和影响范围
- 定期导出数据库结构和重要数据，以便快速恢复
- 实现功能开关机制，允许在线启用/禁用新增功能

## 八、最佳实践

### 8.1 代码组织最佳实践
- 所有SaaS相关代码都放置在独立的包路径下
- 遵循"高内聚、低耦合"原则设计模块
- 使用统一的命名规范，如所有租户相关类都以Tenant开头
- 编写详细的代码注释，说明功能实现方式和注意事项

### 8.2 性能优化最佳实践
- 缓存频繁访问的租户配置信息
- 优化数据库查询，避免全表扫描
- 使用异步处理耗时操作，避免阻塞主线程
- 监控系统性能指标，及时发现性能问题

### 8.3 安全最佳实践
- 实现严格的租户隔离机制，防止数据泄露
- 对所有租户相关操作进行权限验证
- 敏感操作记录详细的审计日志
- 定期进行安全检查，确保没有安全漏洞

## 九、总结

非侵入式开发是保证若依框架稳定性和可维护性的关键。通过遵循本文档提供的原则和方法，可以在不修改核心代码的情况下，成功实现SaaS多租户功能，同时最大限度地降低系统崩溃和功能异常的风险。

记住：好的架构应该允许系统在不修改核心代码的情况下进行功能扩展和定制。
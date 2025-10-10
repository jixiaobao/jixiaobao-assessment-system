# 360度绩效考评系统 命名规范文档

## 1. 概述
本文档定义360度绩效考评系统的命名规范，确保所有相关文件、数据库表、代码单元等都采用统一的命名标准，提高系统的可维护性和一致性。

## 2. 目录结构规范

### 2.1 文档目录
所有360度绩效考评系统相关文档统一存放在`doc/360/`目录下，文件命名格式为`360_模块名称_文档类型.md`。

```
doc/
└── 360/
    ├── 360_ASSESSMENT_SYSTEM_REQUIREMENTS.md      # 系统需求文档
    ├── 360_ASSESSMENT_DATABASE_DESIGN.md          # 数据库设计文档
    ├── 360_ASSESSMENT_MODULE_DESIGN.md            # 模块设计文档
    ├── 360_ASSESSMENT_API_DESIGN.md               # API设计文档
    ├── 360_ASSESSMENT_FRONTEND_DESIGN.md          # 前端设计文档
    ├── 360_ASSESSMENT_DEPLOYMENT.md               # 部署运维文档
    ├── 360_ASSESSMENT_USER_MANUAL.md              # 用户手册
    ├── 360_ASSESSMENT_AI_ADAPTATION.md            # AI环境适配方案
    ├── 360_ASSESSMENT_NO_AI_IMPLEMENTATION.md     # 无AI环境实现方案
    ├── 360_ASSESSMENT_MULTI_TENANT_DESIGN.md      # SaaS多租户设计方案
    ├── 360_ASSESSMENT_DEVELOPMENT_PLAN.md         # 开发计划文档
    └── 360_ASSESSMENT_NAMING_CONVENTION.md        # 命名规范文档
```

### 2.2 代码目录
在若依框架基础上，新增`ruoyi-360assessment`模块，包含以下核心组件：

```
ruoyi-360assessment/
├── src/main/java/com/ruoyi/assessment/
│   ├── domain/           # 实体类
│   ├── mapper/           # MyBatis映射接口
│   ├── service/          # 业务逻辑层
│   │   └── impl/         # 业务逻辑实现
│   ├── controller/       # 控制器层
│   ├── utils/            # 工具类
│   └── config/           # 模块配置
└── pom.xml               # Maven配置文件
```

## 3. 数据库命名规范

### 3.1 表名规范
所有360度绩效考评系统相关的数据表统一使用`360_`前缀，命名格式为`360_模块名称_表功能`。

示例：
```sql
-- 评估方案表
CREATE TABLE `360_assessment_plan` (
  -- 表结构...
);

-- 评价关系表
CREATE TABLE `360_assessment_relation` (
  -- 表结构...
);

-- 问卷模板表
CREATE TABLE `360_questionnaire_template` (
  -- 表结构...
);
```

### 3.2 字段名规范
- 采用小写字母和下划线组合
- 保持字段名简洁明了，不使用拼音或缩写
- 主键字段统一使用`id`或`表名_id`格式
- 外键字段使用`关联表名_id`格式

## 4. 代码命名规范

### 4.1 实体类命名
所有360度绩效考评系统相关的实体类统一使用`360`作为前缀，命名格式为`360实体名称`。

示例：
```java
// 评估方案实体
public class 360AssessPlan extends BaseEntity {
    // 类结构...
}

// 评价关系实体
public class 360AssessRelation extends BaseEntity {
    // 类结构...
}

// 问卷模板实体
public class 360QuestionnaireTemplate extends BaseEntity {
    // 类结构...
}
```

### 4.2 Mapper接口命名
Mapper接口命名格式为`360实体名称Mapper`。

示例：
```java
// 评估方案Mapper
public interface 360AssessPlanMapper extends BaseMapper<360AssessPlan> {
    // 接口方法...
}

// 评价关系Mapper
public interface 360AssessRelationMapper extends BaseMapper<360AssessRelation> {
    // 接口方法...
}
```

### 4.3 Service接口命名
Service接口命名格式为`I360实体名称Service`。

示例：
```java
// 评估方案Service
public interface I360AssessPlanService extends IService<360AssessPlan> {
    // 接口方法...
}

// 评价关系Service
public interface I360AssessRelationService extends IService<360AssessRelation> {
    // 接口方法...
}
```

### 4.4 Service实现类命名
Service实现类命名格式为`360实体名称ServiceImpl`。

示例：
```java
// 评估方案ServiceImpl
@Service
public class 360AssessPlanServiceImpl extends ServiceImpl<360AssessPlanMapper, 360AssessPlan> implements I360AssessPlanService {
    // 实现方法...
}

// 评价关系ServiceImpl
@Service
public class 360AssessRelationServiceImpl extends ServiceImpl<360AssessRelationMapper, 360AssessRelation> implements I360AssessRelationService {
    // 实现方法...
}
```

### 4.5 Controller命名
Controller命名格式为`360模块名称Controller`。

示例：
```java
// 评估方案Controller
@RestController
@RequestMapping("/360/assessment/plan")
public class 360AssessPlanController extends BaseController {
    // 控制器方法...
}

// 评价关系Controller
@RestController
@RequestMapping("/360/assessment/relation")
public class 360AssessRelationController extends BaseController {
    // 控制器方法...
}
```

### 4.6 工具类命名
工具类命名格式为`360工具功能Util`。

示例：
```java
// 评估数据工具类
public class 360AssessDataUtil {
    // 工具方法...
}

// 评估报告工具类
public class 360ReportUtil {
    // 工具方法...
}
```

## 5. API接口命名规范

### 5.1 接口路径
所有360度绩效考评系统相关的API接口统一使用`/360/`作为前缀，路径格式为`/360/模块名称/功能`。

示例：
```
// 评估方案相关接口
GET    /360/assessment/plan/list
GET    /360/assessment/plan/{planId}
POST   /360/assessment/plan
PUT    /360/assessment/plan
DELETE /360/assessment/plan/{planIds}

// 评价关系相关接口
GET    /360/assessment/relation/list
POST   /360/assessment/relation
DELETE /360/assessment/relation/{relationIds}
```

### 5.2 请求参数
- 参数名采用小驼峰命名法
- 分页参数统一使用`pageNum`和`pageSize`
- 排序参数统一使用`orderByColumn`和`isAsc`

### 5.3 响应数据
- 统一使用`R`对象作为响应包装类
- 数据字段采用小驼峰命名法
- 错误码统一使用`360xxx`格式

## 6. 前端命名规范

### 6.1 组件命名
前端组件命名格式为`360组件名称.vue`。

示例：
```
360AssessPlanList.vue    // 评估方案列表组件
360AssessPlanForm.vue    // 评估方案表单组件
360AssessRelationList.vue // 评价关系列表组件
```

### 6.2 API文件命名
API请求文件命名格式为`360模块名称.js`。

示例：
```
360AssessPlan.js    // 评估方案API
360AssessRelation.js // 评价关系API
360Questionnaire.js  // 问卷相关API
```

### 6.3 路由命名
路由路径统一使用`/360/`作为前缀，路由名称格式为`360模块名称_功能`。

示例：
```javascript
{
  path: '/360/assessment/plan',
  component: Layout,
  hidden: true,
  children: [
    {
      path: 'list',
      name: '360AssessPlanList',
      component: () => import('@/views/360/assessment/plan/list'),
      meta: { title: '评估方案', icon: 'plan' }
    }
  ]
}
```

## 7. 配置和资源命名规范

### 7.1 配置文件
配置文件命名格式为`360_模块名称.yml`或`360_模块名称.properties`。

示例：
```
360_assessment.yml      // 评估模块主配置
360_assessment_dev.yml  // 评估模块开发环境配置
```

### 7.2 资源文件
资源文件命名格式为`360_资源类型_资源名称`。

示例：
```
360_icon_plan.png       // 评估方案图标
360_template_report.xlsx // 报告模板
```

## 8. 日志和异常命名规范

### 8.1 日志记录
日志记录时，使用`360-模块名称`作为日志标识。

示例：
```java
log.info("360-Assessment: 创建评估方案成功，方案ID: {}", planId);
log.error("360-Assessment: 创建评估方案失败，错误信息: {}", e.getMessage());
```

### 8.2 异常类
异常类命名格式为`360异常类型Exception`。

示例：
```java
public class 360AssessmentException extends RuntimeException {
    // 异常结构...
}

public class 360DataValidationException extends RuntimeException {
    // 异常结构...
}
```

## 9. 文档更新要求
所有相关设计文档需要按照本命名规范进行更新，确保文档与实际代码实现保持一致。

## 10. 实施计划

### 10.1 阶段一：文档更新
- 更新所有设计文档中的命名规范
- 确保文档中的示例代码和表结构符合新规范

### 10.2 阶段二：代码结构调整
- 创建统一的`ruoyi-360assessment`模块
- 调整包结构和目录组织

### 10.3 阶段三：代码单元重命名
- 重命名实体类、Mapper、Service、Controller等代码单元
- 确保所有代码引用都正确更新

### 10.4 阶段四：数据库调整
- 确保所有数据库表都使用`360_`前缀
- 更新数据库脚本和配置

## 11. 附则
本命名规范自发布之日起执行，所有360度绩效考评系统相关的开发工作都必须遵循本规范。规范的更新和调整需要经过项目组讨论并发布新版本。
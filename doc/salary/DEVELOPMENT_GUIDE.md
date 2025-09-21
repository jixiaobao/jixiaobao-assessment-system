# 若依框架自定义模块开发指南

特别注意：若依框架的所有代码文件都不允许修改，若依框架的所有自带数据库都不允许修改。


## 一、项目结构说明

本文件夹 `ruoyi-custom` 用于存放基于若依框架开发的自定义业务模块。

### 目录结构
```
ruoyi-custom/
├── src/                          # 源代码目录
│   ├── main/                     # 主代码目录
│   │   ├── java/com/ruoyi/custom/# Java源代码
│   │   │   ├── controller/       # 控制器层
│   │   │   ├── service/          # 服务层
│   │   │   ├── mapper/           # 数据访问层
│   │   │   └── domain/           # 实体类
│   │   └── resources/            # 资源文件目录
│   │       └── mapper/           # MyBatis映射文件
│   └── test/                     # 测试代码目录
├── pom.xml                       # Maven项目配置文件
└── DEVELOPMENT_GUIDE.md          # 开发指南文档
```

## 二、开发规则

### 1. 命名规范

- **包命名**：使用小写字母，如 `com.ruoyi.custom.module`
- **类命名**：使用大驼峰命名法，如 `ProductController`
- **方法命名**：使用小驼峰命名法，如 `selectProductList`
- **变量命名**：使用小驼峰命名法，如 `productName`
- **常量命名**：使用大写字母加下划线，如 `MAX_PAGE_SIZE`
- **数据库表命名**：使用小写字母加下划线，如 `custom_product`

### 2. 后端开发规范

#### Controller层
- 继承 `BaseController` 类
- 使用 `@RestController` 和 `@RequestMapping` 注解
- 使用 `@PreAuthorize` 注解进行权限控制，权限标识格式：`module:business:operation`
- 统一返回 `AjaxResult` 或 `TableDataInfo` 对象
- 使用 `@Log` 注解记录操作日志

示例：
```java
@RestController
@RequestMapping("/custom/product")
public class ProductController extends BaseController {
    
    @Autowired
    private IProductService productService;
    
    @PreAuthorize("@ss.hasPermi('custom:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(Product product) {
        startPage();
        List<Product> list = productService.selectProductList(product);
        return getDataTable(list);
    }
    
    // 其他方法...
}
```

#### Service层
- 定义接口和实现类分离
- 接口命名：`IProductService`
- 实现类命名：`ProductServiceImpl`
- 使用 `@Service` 注解标记实现类
- 业务逻辑应在此层实现

示例：
```java
public interface IProductService {
    List<Product> selectProductList(Product product);
    Product selectProductById(Long productId);
    int insertProduct(Product product);
    int updateProduct(Product product);
    int deleteProductByIds(Long[] productIds);
}

@Service
public class ProductServiceImpl implements IProductService {
    @Autowired
    private ProductMapper productMapper;
    
    @Override
    public List<Product> selectProductList(Product product) {
        return productMapper.selectProductList(product);
    }
    
    // 其他方法实现...
}
```

#### Mapper层
- 使用MyBatis注解或XML配置SQL
- 接口命名：`ProductMapper`
- XML文件命名：`ProductMapper.xml`
- 保持SQL简洁高效

示例：
```java
public interface ProductMapper {
    List<Product> selectProductList(Product product);
    Product selectProductById(Long productId);
    int insertProduct(Product product);
    int updateProduct(Product product);
    int deleteProductById(Long productId);
    int deleteProductByIds(Long[] productIds);
}
```

#### Domain层
- 实体类命名：`Product`
- 继承 `BaseEntity` 类以获取通用字段
- 使用 `@TableField` 注解标记非表字段
- 使用 `@Excel` 注解标记Excel导出字段

示例：
```java
public class Product extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    /** 产品ID */
    private Long productId;
    
    /** 产品名称 */
    private String productName;
    
    /** 产品价格 */
    private BigDecimal price;
    
    /** 产品库存 */
    private Integer stock;
    
    /** 产品描述 */
    private String description;
    
    /** 产品状态 */
    private String status;
    
    // getter和setter方法...
}
```

### 3. 前端开发规范

#### 目录结构
前端代码应放在 `ruoyi-ui/src/views/custom/` 目录下
```
ruoyi-ui/src/views/custom/
├── product/                      # 产品模块
│   ├── index.vue                 # 列表页面
│   ├── add.vue                   # 添加页面
│   └── edit.vue                  # 编辑页面
└── api/                          # API接口定义
    └── product.js                # 产品相关API
```

#### 页面开发
- 使用Element UI组件库
- 遵循Vue组件化开发规范
- 统一使用axios进行HTTP请求
- 遵循框架的权限控制机制
- 使用i18n进行国际化处理

#### API接口定义
- 创建独立的API文件
- 统一处理请求和响应
- 使用`@/utils/request`封装的axios实例

示例：
```javascript
import request from '@/utils/request'

// 查询产品列表
export function listProduct(query) {
  return request({
    url: '/custom/product/list',
    method: 'get',
    params: query
  })
}

// 查询产品详细
export function getProduct(productId) {
  return request({
    url: '/custom/product/' + productId,
    method: 'get'
  })
}

// 新增产品
export function addProduct(data) {
  return request({
    url: '/custom/product',
    method: 'post',
    data: data
  })
}

// 修改产品
export function updateProduct(data) {
  return request({
    url: '/custom/product',
    method: 'put',
    data: data
  })
}

// 删除产品
export function deleteProduct(productId) {
  return request({
    url: '/custom/product/' + productId,
    method: 'delete'
  })
}
```

## 三、开发流程

### 1. 需求分析与设计
- 明确业务需求和功能点
- 设计数据模型和数据库表结构
- 设计页面原型和交互流程
- 定义前后端接口规范

### 2. 创建数据库表
- 编写SQL脚本创建表结构
- 遵循若依框架的数据规范
- 添加必要的索引和约束

### 3. 初始化模块结构
- 创建后端代码目录结构
- 创建前端页面目录结构
- 配置Maven依赖

### 4. 开发后端代码
- 创建实体类（Domain）
- 创建Mapper接口和XML文件
- 创建Service接口和实现类
- 创建Controller类

### 5. 开发前端代码
- 创建API接口文件
- 创建列表页面
- 创建添加/编辑页面
- 配置路由

### 6. 菜单与权限配置
- 在系统管理 → 菜单管理中添加新模块的菜单
- 在系统管理 → 角色管理中配置权限
- 测试权限控制是否正确

### 7. 测试与上线
- 进行单元测试和集成测试
- 修复bug和优化性能
- 部署到测试环境进行验证
- 正式上线

## 四、代码生成器使用

若依框架提供了强大的代码生成器，可以快速生成基础代码：

1. 登录系统，进入`系统工具` → `代码生成`页面
2. 点击`导入表`按钮，选择要生成代码的数据库表
3. 点击`编辑`按钮，配置代码生成参数：
   - 包名：`com.ruoyi.custom`
   - 模块名：`custom`
   - 业务名：根据实际业务填写，如`product`
   - 功能名：根据实际功能填写，如`产品管理`
4. 点击`生成代码`按钮，下载生成的代码
5. 将生成的代码部署到对应的目录

## 五、注意事项

1. **代码规范**：严格遵守若依框架的代码规范和命名约定
2. **安全机制**：遵循框架的权限控制和安全机制
3. **事务管理**：对需要事务支持的业务方法添加`@Transactional`注解
4. **异常处理**：统一的异常处理机制，使用`GlobalExceptionHandler`
5. **日志记录**：关键操作添加日志记录，使用`@Log`注解
6. **缓存使用**：合理使用Redis缓存提升性能
7. **性能优化**：注意SQL优化和代码性能
8. **备份机制**：定期备份代码和数据库

## 六、扩展功能

1. **定时任务**：如需定时任务功能，可继承`QuartzJobBean`类
2. **数据导入导出**：使用框架提供的Excel工具类实现
3. **文件上传下载**：使用框架提供的文件处理工具类
4. **消息通知**：集成消息通知功能
5. **报表生成**：根据业务需求生成各类报表

## 七、与若依框架核心功能集成

要使自定义模块与若依框架的组织架构、权限、菜单等基础功能紧密结合，需要从多个维度进行集成设计。以下是具体的集成方案：

### 1. 组织架构集成

若依框架的组织架构主要通过部门（dept）、用户（user）和岗位（post）表实现。要将自定义模块与组织架构集成，可以：

#### 数据层面关联

在产品表中添加与组织架构相关的字段：

```sql
-- 修改产品表，添加部门ID字段
ALTER TABLE `custom_product` 
ADD COLUMN `dept_id` bigint(20) NULL COMMENT '所属部门ID' AFTER `remark`,
ADD COLUMN `create_dept` bigint(20) NULL COMMENT '创建部门' AFTER `dept_id`;
```

#### 实体类中添加关联关系

```java
// 在Product实体类中添加部门关联
public class Product extends BaseEntity {
    // ... 现有字段
    
    /** 所属部门ID */
    private Long deptId;
    
    /** 所属部门名称 */
    @TableField(exist = false)
    private String deptName;
    
    /** 创建部门 */
    private Long createDept;
    
    // getter和setter方法
}
```

#### 业务逻辑中集成

在Service层实现根据部门查询产品等功能：

```java
@Override
public List<Product> selectProductListByDept(Product product, Long deptId) {
    // 根据部门ID查询产品
    product.setDeptId(deptId);
    return productMapper.selectProductList(product);
}
```

### 2. 权限系统集成

若依框架使用基于RBAC（角色权限控制）的权限系统，自定义模块应遵循这一机制：

#### 权限标识设计

为自定义模块设计符合框架规范的权限标识：

```
custom:product:list    # 产品列表查看权限
custom:product:add     # 产品新增权限
custom:product:edit    # 产品编辑权限
custom:product:remove  # 产品删除权限
custom:product:export  # 产品导出权限
```

#### Controller层权限控制

使用`@PreAuthorize`注解进行权限控制：

```java
@PreAuthorize("@ss.hasPermi('custom:product:list')")
@GetMapping("/list")
public TableDataInfo list(Product product) {
    // 业务逻辑
}
```

#### 前端页面权限控制

在Vue组件中使用`v-hasPermi`指令控制按钮显示：

```vue
<el-button 
  type="primary" 
  icon="el-icon-plus" 
  size="mini" 
  @click="handleAdd" 
  v-hasPermi="['custom:product:add']"
>新增</el-button>
```

### 3. 菜单系统集成

将自定义模块的功能集成到系统菜单中：

#### 菜单添加方式

有两种方式添加菜单：

##### 方式一：数据库脚本添加

使用SQL脚本在`sys_menu`表中添加菜单记录：

```sql
-- 添加自定义模块父菜单
INSERT INTO `sys_menu` VALUES (118, '自定义模块', '3', '4', 'custom', NULL, '', '', 1, 0, 'M', '0', '0', '', 'tool', 'admin', NOW(), '', NULL, '自定义业务模块');
-- 添加产品管理子菜单
INSERT INTO `sys_menu` VALUES (119, '产品管理', '118', '1', 'product', 'custom/product/index', '', '', 1, 0, 'C', '0', '0', 'custom:product:list', 'product', 'admin', NOW(), '', NULL, '产品管理菜单');
-- 添加产品管理按钮权限
INSERT INTO `sys_menu` VALUES (1000, '产品查询', '119', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'custom:product:query', '#', 'admin', NOW(), '', NULL, '');
```

##### 方式二：系统界面添加

1. 登录系统，进入`系统管理` -> `菜单管理`
2. 点击`新增`按钮，添加模块菜单
3. 配置菜单名称、图标、路由等信息
4. 配置权限标识

#### 前端路由配置

确保前端路由配置正确，通常通过组件动态加载，无需手动配置

#### 薪酬管理系统菜单层级结构

薪酬管理系统的菜单结构设计如下：

```text
主类目 (ID: 117)
├── 薪酬管理 (ID: 120)
│   ├── 薪酬项目设置 (ID: 自动生成)
│   ├── 员工薪酬标准管理 (ID: 自动生成)
│   ├── 员工薪酬档案 (ID: 自动生成)
│   ├── 薪酬计算与生成 (ID: 自动生成)
│   ├── 薪酬审核与发放 (ID: 自动生成)
│   ├── 工资条查询 (ID: 自动生成)
│   └── 统计报表 (ID: 自动生成)
│       ├── 部门薪酬汇总表 (ID: 自动生成)
│       ├── 个人年度收入一览 (ID: 自动生成)
│       └── 薪酬变动分析 (ID: 自动生成)
└── [其他系统模块] (ID: 自动生成)
```

**说明**：系统提供了两种菜单层级结构配置方式：

1. 默认结构（主类目 -> 自定义模块 -> 薪酬管理）：通过<mcfile name="adjust_menu_hierarchy.sql" path="ruoyi-custom/db/adjust_menu_hierarchy.sql"></mcfile>脚本实现
2. 简化结构（主类目 -> 薪酬管理）：通过<mcfile name="set_salary_menu_directly_under_main.sql" path="ruoyi-custom/db/set_salary_menu_directly_under_main.sql"></mcfile>脚本实现



#### 使用Java工具类直接修改菜单层级

如果您无法直接执行SQL脚本，可以使用我们提供的Java工具类来调整菜单层级结构：

1. 工具类位置：`ruoyi-admin/src/test/java/com/ruoyi/tool/MenuHierarchyAdjuster.java`
2. 使用方法：
   - 确保数据库连接信息正确（工具类中已配置默认信息）
   - 运行此类的main方法
   - 程序会自动执行菜单层级调整并显示结果

#### 工具类功能说明

该Java工具类可以：
- 自动创建"主类目"菜单（如果不存在）
- 将"薪酬管理"直接设置为"主类目"的子菜单
- 确保"薪酬项目设置"是"薪酬管理"的子菜单
- 调整所有薪酬管理相关子菜单的层级关系
- 显示调整后的菜单层级结构

### 数据权限集成

若依框架提供了基于部门的数据权限控制机制，自定义模块可以通过以下方式集成：

#### 使用数据权限注解

在Service层方法上添加`@DataScope`注解：

```java
@Service
public class ProductServiceImpl implements IProductService {
    
    @Override
    @DataScope(deptAlias = "d")
    public List<Product> selectProductList(Product product) {
        return productMapper.selectProductList(product);
    }
}
```

#### Mapper层支持

在Mapper XML中添加数据权限过滤条件：

```xml
<select id="selectProductList" parameterType="Product" resultMap="ProductResult">
    <include refid="selectProductVo" />
    <where>
        <!-- 其他条件 -->
        
        <!-- 数据范围过滤 -->
        ${params.dataScope}
    </where>
</select>
```

### 5. 其他集成点

#### 日志记录

使用`@Log`注解记录操作日志：

```java
@PreAuthorize("@ss.hasPermi('custom:product:add')")
@Log(title = "产品管理", businessType = BusinessType.INSERT)
@PostMapping
public AjaxResult add(@RequestBody Product product) {
    // 业务逻辑
}
```

#### 缓存使用

利用框架提供的缓存工具类缓存常用数据：

```java
@Autowired
private RedisCache redisCache;

// 缓存产品分类
public List<String> getProductCategories() {
    String cacheKey = "product:categories";
    List<String> categories = redisCache.getCacheObject(cacheKey);
    if (StringUtils.isEmpty(categories)) {
        categories = productMapper.selectProductCategories();
        redisCache.setCacheObject(cacheKey, categories, 30, TimeUnit.MINUTES);
    }
    return categories;
}
```

#### 字典表集成

对于产品分类等固定数据，可以使用字典表管理：

```sql
-- 添加产品分类字典类型
INSERT INTO `sys_dict_type` VALUES ('product_category', '产品分类', '0', 'admin', NOW(), '', NULL, '产品分类字典');
-- 添加字典数据
INSERT INTO `sys_dict_data` VALUES (1, '电子产品', '0', 'product_category', '1', 'admin', NOW(), '', NULL, '');
INSERT INTO `sys_dict_data` VALUES (2, '电脑配件', '1', 'product_category', '1', 'admin', NOW(), '', NULL, '');
```

在前端页面中使用字典组件：

```vue
<el-form-item label="产品分类" prop="category">
  <el-select v-model="form.category" placeholder="请选择产品分类">
    <el-option v-for="dict in dict.type.product_category" :key="dict.value" :label="dict.label" :value="dict.value" />
  </el-select>
</el-form-item>
```

### 6. 集成验证

完成集成后，需要进行以下验证：

1. 确认菜单正确显示在系统菜单中
2. 验证不同角色的权限控制是否生效
3. 测试数据权限过滤是否按预期工作
4. 检查操作日志是否正常记录
5. 验证缓存功能是否正常使用

通过遵循本指南，可以确保自定义模块与若依框架保持一致的开发风格和质量标准，提高开发效率，减少维护成本。

## 八、薪酬管理系统 - 功能模块介绍

本系统基于 若依（RuoYi-Vue） 前后端分离框架构建，旨在实现企业薪酬计算的数字化、自动化和流程化管理，确保薪酬数据的准确性和保密性。

### 1. 系统基础模块（由若依框架直接提供或稍加改造）

这些是若依框架自带的功能，您可以直接使用或通过代码生成器快速修改。

#### 组织架构管理

功能：管理公司的部门结构和员工信息。

若依利用：直接使用 系统管理 -> 部门管理 和 系统管理 -> 用户管理 模块。

关联性：薪酬计算的基础，用于确定员工的所属部门、岗位等。

#### 权限与角色管理

功能：严格控制不同角色人员的数据访问和操作权限（如：普通员工只能看自己的工资条，HR专员可录入数据，财务专员可审核发放，部门经理可查看本部门报表）。

若依利用：直接使用 系统管理 -> 角色管理 和 系统管理 -> 菜单管理 进行配置。

#### 数据字典

功能：统一管理系统中的固定分类和选项，如 薪酬类型、发放状态、学历分类 等。

若依利用：直接使用 系统管理 -> 字典管理。

### 2. 核心业务模块（需重点开发的功能）

这些是薪酬系统的核心，需要您利用 Trae CN 和若依的代码生成器进行主要开发。

#### 薪酬项目设置

功能描述：这是薪酬体系的基础，用于定义构成员工工资的各个组成项。可灵活定义基本工资、岗位津贴、绩效奖金、交通补贴等项目。

细节：
- 可设置每个项目的计算规则（固定值、公式计算）
- 可配置项目类型（固定项/计算项）、是否计税、项目性质（收入项/扣款项）
- 支持项目编码校验（只允许英文、数字、下划线）
- 已被薪酬方案引用的项目不可删除，只能设置为"停用"状态
- 列表页提供【导出Excel】按钮

#### 员工薪酬标准管理

功能描述：定义公司内不同岗位、职级对应的薪酬标准，通常与组织架构中的岗位关联。为员工薪酬档案提供标准化的薪酬数据基础。

**核心功能点**：
- 薪酬标准的增删改查操作
- 薪酬标准明细的管理（添加、删除、修改）
- 标准状态管理（草稿、生效中、已失效）
- 与岗位管理和薪酬项目设置的集成
- 数据导出功能

**数据库设计**：
- 主表：salary_standard（薪酬标准主表）
- 明细表：salary_standard_detail（薪酬标准明细表）
- 主表与明细表为一对多关系

**主要字段**：
- 主表：标准ID、标准名称、关联岗位ID、岗位名称、生效日期、失效日期、状态、备注等
- 明细表：明细ID、标准ID、项目ID、项目名称、项目编码、项目值等

**状态流转规则**：
- 新建时状态为"草稿"，可编辑所有内容
- 提交后状态变为"生效中"，生效中不可编辑，只能查看或作废
- 达到失效日期后状态自动变为"已失效"（需定时任务支持）

**后端实现**：
- Service层：ISalaryStandardService接口及SalaryStandardServiceImpl实现类
- 支持事务管理，确保主表和明细表数据一致性
- 提供标准名称唯一性校验
- 支持批量操作和明细数据处理

**前端实现**：
- 页面路径：src/views/custom/salary/standard/index.vue
- 支持标准列表展示、搜索、新增、修改、删除、导出等功能
- 明细编辑区域采用动态表格，支持添加、删除明细行
- 提供明细查看功能

**接口说明**：
- 查询列表：/custom/standard/list
- 获取详情：/custom/standard/{standardId}
- 新增：/custom/standard
- 修改：/custom/standard
- 删除：/custom/standard/{standardIds}
- 导出：/custom/standard/export
- 获取生效标准：/custom/standard/effective

**数据字典**：
- 标准状态：salary_standard_status（0生效中 1已失效 2草稿）

**注意事项**：
- 标准名称必须唯一
- 已被员工薪酬档案引用的标准不可删除
- 明细项至少需要添加一条
- 生效日期必须早于或等于失效日期（如果设置了失效日期）

#### 员工薪酬档案

功能描述：为每位员工建立独立的薪酬档案，关联其银行账号、社保账号、计税方式等核心信息，并确定其适用的薪酬项目及金额/公式。

细节：
- 列表页支持按部门筛选
- 可查看历史调薪记录
- 支持选择员工、选择薪酬标准并进行个性化调整

#### 薪酬计算与生成

功能描述：核心计算功能。选择计薪周期和部门，系统自动根据预设规则计算应发工资、社保公积金扣除、个税和实发工资。

细节：
- 生成一张"薪酬批次"记录，状态为 计算中/待审核
- 支持计算前预览和计算后明细查看
- 支持手动调整特殊项（如特殊补贴或扣款）

#### 薪酬审核与发放

功能描述：对计算生成的薪酬批次进行多级审核流程管理，审核通过后，标记为"已发放"，并生成发放记录。

细节：流程可配置（例如：HR专员生成 -> 部门经理确认 -> 财务审核 -> 发放）

#### 工资条查询（员工自助）

功能描述：员工登录系统后，可在自己的权限范围内查看历月的电子工资条。

细节：支持PDF导出或在线详细查看，数据安全，员工只能查看自己的信息。

#### 统计报表

功能描述：为管理者和财务人员提供多维度数据统计和分析。

常见报表：

- 部门薪酬汇总表：按部门统计薪酬总额、平均工资。
- 个人年度收入一览：查看员工全年收入及纳税情况。
- 薪酬变动分析：对比不同时期薪酬变化趋势。

### 3. 菜单层级结构

薪酬管理系统的标准菜单结构设计如下：

```text
主类目 (ID: 117)
├── 薪酬管理 (ID: 120)
│   ├── 薪酬项目设置 (ID: 自动生成)
│   ├── 员工薪酬标准管理 (ID: 自动生成)
│   ├── 员工薪酬档案 (ID: 自动生成)
│   ├── 薪酬计算与生成 (ID: 自动生成)
│   ├── 薪酬审核与发放 (ID: 自动生成)
│   ├── 工资条查询 (ID: 自动生成)
│   └── 统计报表 (ID: 自动生成)
│       ├── 部门薪酬汇总表 (ID: 自动生成)
│       ├── 个人年度收入一览 (ID: 自动生成)
│       └── 薪酬变动分析 (ID: 自动生成)
└── [其他系统模块] (ID: 自动生成)
```

**说明**：此为系统默认采用的菜单结构，可通过<mcfile name="set_salary_menu_directly_under_main.sql" path="ruoyi-custom/db/set_salary_menu_directly_under_main.sql"></mcfile>脚本实现配置。


# 薪酬项目设置页面404错误修复经验

在开发薪酬管理系统过程中，我们遇到了"薪酬项目设置"菜单点击后显示404错误页面的问题。通过深入分析和修复，我们总结了以下经验，希望能帮助开发者快速解决类似问题。

## 问题原因

经过全面排查，我们发现了以下几个导致404错误的关键问题：

1. **Vue Router路径格式错误**：
   - 浏览器控制台显示错误：`[vue-router] Non-nested routes must include a leading slash character`
   - 系统中存在没有前导斜杠的路由路径，如 `salary/item`

2. **链接格式问题**：
   - 系统中存在多种不同格式的链接路径，如带index前缀的路径 `http://localhost:81/index#/custom/salary/item/index`
   - 缺少对不同路径格式的统一处理

3. **菜单配置问题**：
   - 菜单的"是否外链"设置不正确
   - 路由地址配置可能存在格式问题

## 核心修复内容

### 1. 前端路由配置修复

需要在 `ruoyi-ui/src/router/customRoutes.js` 文件中添加完整的路由配置和多个重定向规则：

```javascript
// 自定义模块路由配置
import Layout from '@/layout'

const customRoutes = [
  {
    path: '/salary',
    component: Layout,
    redirect: '/salary/item',
    name: 'Salary',
    meta: {
      title: '薪酬管理',
      icon: 'money'
    },
    children: [
      {
        path: 'item',
        name: 'SalaryItem',
        component: () => import('@/views/custom/salary/item/index'),
        meta: {
          title: '薪酬项目设置',
          icon: 'edit'
        }
      }
    ]
  },
  // 直接可访问的薪酬项目设置路由，用于解决404问题
  {
    path: '/salary/item',
    component: Layout,
    name: 'SalaryItemDirect',
    meta: {
      title: '薪酬项目设置(直接访问)',
      icon: 'edit',
      hidden: true
    },
    children: [
      {
        path: '',
        component: () => import('@/views/custom/salary/item/index'),
        name: 'SalaryItemIndex',
        meta: {
          title: '薪酬项目设置',
          hidden: false
        }
      }
    ]
  },
  // 额外的重定向路由，处理可能的路径格式问题
  {
    path: '/custom/salary/item/index',
    redirect: '/salary/item',
    hidden: true
  },
  // 处理带尾部斜杠的情况
  {
    path: '/salary/item/',
    redirect: '/salary/item',
    hidden: true
  },
  // 处理首页路径后直接跟#号的情况
  {
    path: '/index#/custom/salary/item/index',
    redirect: '/salary/item',
    hidden: true
  },
  // 处理首页路径后直接跟#号带斜杠的情况
  {
    path: '/index#/salary/item',
    redirect: '/salary/item',
    hidden: true
  }
]

export default customRoutes

export const simpleRoutes = customRoutes
```

### 2. 数据库菜单配置修复

确保数据库中的菜单配置正确，特别是以下几个关键设置：

1. **确保菜单的"是否外链"设置为"否"**
2. **路由地址配置为"item"**
3. **组件路径配置为"custom/salary/item/index"**
4. **权限字符配置为"custom:salary:item:list"**

可以使用以下SQL脚本进行修复：

```sql
-- 确保菜单的"是否外链"设置为"否"
UPDATE sys_menu SET is_frame = '0' WHERE name = '薪酬项目设置';

-- 确保路由地址配置正确
UPDATE sys_menu SET path = 'item' WHERE name = '薪酬项目设置';

-- 确保组件路径配置正确
UPDATE sys_menu SET component = 'custom/salary/item/index' WHERE name = '薪酬项目设置';

-- 确保权限字符配置正确
UPDATE sys_menu SET perms = 'custom:salary:item:list' WHERE name = '薪酬项目设置';
```

### 3. 验证方法

在浏览器控制台运行以下脚本，检查路由配置是否正确加载：

```javascript
// 薪酬管理路由验证脚本
console.log('====== 薪酬管理路由配置验证 ======');

// 检查Vue实例和router对象是否存在
if (typeof window !== 'undefined' && window.app && window.app.$router) {
    const router = window.app.$router;
    console.log('Vue Router实例已找到');
    
    // 检查是否包含薪酬管理相关路由
    const routes = router.options.routes;
    let salaryRouteFound = false;
    let salaryItemRouteFound = false;
    let salaryItemDirectRouteFound = false;
    
    function checkRoutes(routeArray) {
        routeArray.forEach(route => {
            if (route.path === '/salary') {
                salaryRouteFound = true;
                console.log('✓ 找到薪酬管理主路由:', route);
            }
            
            if (route.path === '/salary/item') {
                salaryItemDirectRouteFound = true;
                console.log('✓ 找到薪酬项目设置直接路由:', route);
            }
            
            if (route.children && route.children.length > 0) {
                route.children.forEach(child => {
                    if (child.path === 'item' && child.name === 'SalaryItem') {
                        salaryItemRouteFound = true;
                        console.log('✓ 找到薪酬项目设置子路由:', child);
                    }
                });
                checkRoutes(route.children);
            }
        });
    }
    
    checkRoutes(routes);
    
    console.log('\n====== 验证结果汇总 ======');
    if (salaryRouteFound && salaryItemRouteFound) {
        console.log('✓ 成功：薪酬管理路由配置已正确加载！');
    } else if (salaryItemDirectRouteFound) {
        console.log('✓ 部分成功：找到了直接访问路由');
        console.log('请尝试直接访问：http://localhost:81/#/salary/item');
    } else {
        console.log('✗ 失败：未找到薪酬管理相关路由配置');
    }
}
```

### 4. 最佳实践总结

1. **统一路由格式**：确保所有路由路径格式一致，非嵌套路由必须包含前导斜杠
2. **添加重定向规则**：为可能出现的不同路径格式添加重定向规则
3. **正确配置菜单**：特别注意菜单的"是否外链"设置和路由地址格式
4. **使用测试工具**：开发专用的测试页面和验证脚本，快速定位和解决问题
5. **重启服务验证**：修改配置后，确保重启前端服务并完全退出系统重新登录，以刷新缓存

通过这些经验和方法，可以快速解决若依框架中自定义模块的路由和菜单问题，确保系统正常运行。
# 培训记录功能多步调试指南

本文档提供了一个系统性的多步调试方法，通过断点和测试页面来诊断和解决培训记录列表不显示的问题。

## 调试环境准备

### 1. 前端调试工具配置

1. **浏览器开发者工具**：
   - 按 `F12` 打开开发者工具
   - 切换到 `Console` 标签，开启日志记录
   - 切换到 `Network` 标签，确保保留所有请求记录

2. **前端代码调试配置**：
   - 确保前端服务已启动：`npm run dev`
   - 访问 `http://localhost:80` 登录系统

## 多步调试流程

### 步骤1: 访问调试专用页面

1. **直接访问调试页面**：
   - 登录系统后，在浏览器地址栏输入：`http://localhost:80/#/saas/debug/training`
   - 或者在系统中通过菜单访问调试功能

2. **调试页面功能介绍**：
   - 页面包含5个关键步骤的验证：Token检查、API路径验证、权限检查、数据获取、数据显示
   - 提供一键诊断功能和详细的诊断报告

### 步骤2: Token有效性检查

1. **手动检查Token**：
   - 在调试页面点击「检查Token」按钮
   - 观察Token信息面板，确认Token是否存在且有效

2. **浏览器Cookie检查**：
   - 在开发者工具中，切换到 `Application` 或 `Storage` 标签
   - 查看 `Cookies` 中的 `Admin-Token` 是否存在

3. **前端代码断点调试**：
   - 在 `ruoyi-ui/src/utils/auth.js` 文件中，为 `getToken()` 函数添加断点
   - 刷新页面，观察Token获取过程

### 步骤3: API路径与权限验证

1. **API路径验证**：
   - 在调试页面输入API路径，点击「验证路径」
   - 观察响应状态码和错误信息

2. **权限检查**：
   - 点击「检查权限」按钮
   - 确认用户是否拥有 `saas:training:list` 权限

3. **权限模块断点**：
   - 在 `ruoyi-ui/src/store/modules/permission.js` 中的 `GenerateRoutes` 方法添加断点
   - 监控权限加载和路由生成过程

### 步骤4: 数据获取调试

1. **API调用调试**：
   - 在 `ruoyi-ui/src/api/saas/training.js` 中，为 `listTraining` 函数添加断点
   - 观察请求参数、请求头和响应数据

2. **模拟租户ID查询**：
   - 在调试页面输入租户ID，点击「获取数据」
   - 观察数据获取过程和错误信息

3. **网络请求分析**：
   - 在Network标签中，找到 `/saas/training/list` 请求
   - 检查请求头中的Authorization字段是否正确
   - 分析响应状态码和响应体内容

### 步骤5: 数据显示验证

1. **表格数据绑定检查**：
   - 确认培训列表数组是否被正确赋值
   - 检查表格组件的数据绑定是否正确

2. **一键诊断功能**：
   - 点击「一键诊断」按钮，执行完整的诊断流程
   - 查看诊断报告，定位具体问题

## 常见问题断点设置指南

### 1. 认证问题断点

在以下位置设置断点，追踪认证流程：

- `ruoyi-ui/src/utils/auth.js`：`getToken()`, `setToken()` 函数
- `ruoyi-ui/src/utils/request.js`：请求拦截器中设置Authorization头的部分
- `ruoyi-ui/src/permission.js`：路由守卫中的认证检查逻辑

### 2. 权限问题断点

- `ruoyi-ui/src/store/modules/permission.js`：`GenerateRoutes` 方法
- `ruoyi-ui/src/api/menu.js`：`getRouters()` 函数
- 后端 `SaasTrainingRecordController.java`：方法上的 `@RequiresPermissions` 注解

### 3. 数据获取问题断点

- `ruoyi-ui/src/api/saas/training.js`：`listTraining()` 函数
- 前端组件中的数据加载方法
- 后端 `ISaasTrainingRecordService`：`selectSaasTrainingRecordList()` 方法

## 调试日志分析指南

### 前端日志解读

1. **API调用日志**：
   - 查找格式为 `【调试信息】listTraining API调用` 的日志
   - 分析请求参数、时间戳、响应状态等信息

2. **错误日志分析**：
   - 查找 `【调试信息】listTraining API调用失败` 相关日志
   - 注意错误码、错误消息和响应内容

### 后端日志解读

1. **认证失败日志**：
   - 查找包含 `401`、`Unauthorized` 的日志
   - 检查Token验证失败的具体原因

2. **权限拒绝日志**：
   - 查找包含 `403`、`Forbidden` 的日志
   - 确认缺失的具体权限

3. **数据过滤日志**：
   - 检查多租户过滤条件是否正确应用
   - 观察SQL查询语句中的tenant_id过滤条件

## 调试结果处理指南

### 根据诊断报告解决问题

1. **Token问题**：
   - 重新登录系统获取有效Token
   - 检查Token过期时间和刷新机制

2. **权限问题**：
   - 使用管理员账号为当前用户分配所需权限
   - 权限项：`saas:training:list`, `saas:training:query`, `saas:training:add`

3. **路径问题**：
   - 确认API路径是否正确：`/saas/training/list`
   - 检查后端Controller的`@RequestMapping`注解

4. **多租户问题**：
   - 确认当前租户ID是否有对应的数据
   - 检查TenantContextHolder的设置是否正确

### 验证修复结果

1. **重新访问调试页面**：
   - 再次执行一键诊断
   - 确认所有步骤都显示为成功

2. **访问正式页面**：
   - 导航到培训记录管理页面
   - 确认数据列表正常显示

3. **功能完整性验证**：
   - 测试添加、编辑、删除等功能
   - 确认所有操作都能正常执行

## 高级调试技巧

### 1. 模拟请求测试

使用Postman或curl模拟请求，测试API在不同条件下的响应：

```bash
# 带Token的请求示例
curl -X GET "http://localhost:8080/saas/training/list?pageNum=1&pageSize=10" \
  -H "Authorization: Bearer {your-token}" \
  -H "Content-Type: application/json"
```

### 2. 数据库直接查询

直接在数据库中执行查询，验证数据是否存在且符合条件：

```sql
-- 检查培训记录数据
SELECT * FROM saas_training_record WHERE tenant_id = 1 LIMIT 10;

-- 检查用户权限配置
SELECT * FROM sys_role_permission rp 
JOIN sys_permission p ON rp.permission_id = p.permission_id 
WHERE rp.role_id = (SELECT role_id FROM sys_user_role WHERE user_id = (SELECT user_id FROM sys_user WHERE user_name = 'admin'));
```

### 3. 前后端联调技巧

- 使用相同的租户ID在前后端进行测试
- 保持前端开发者工具开启，实时监控请求响应
- 后端添加详细日志，记录每个关键步骤的执行情况

---

通过本指南提供的多步调试方法，您应该能够系统地定位和解决培训记录列表不显示的问题。如果问题仍然存在，请检查是否有其他配置或环境因素影响了系统的正常运行。
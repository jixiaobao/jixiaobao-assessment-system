# 360度绩效考评系统API设计文档

## 版本信息
- 版本号：V1.1
- 发布日期：2024-XX-XX
- 更新内容：增加无AI实现替代方案、完善数据字典、细化部分接口设计
- 编写人：系统管理员

## 1. API概述
本文档详细描述360度绩效考评系统的API设计，包括接口定义、参数规范、返回格式等内容。系统API基于RESTful风格设计，确保接口简洁、规范、易用。

### 1.1 API设计原则
- 前后端分离：前端负责展示和交互，后端负责数据处理和业务逻辑
- RESTful规范：使用HTTP方法表示操作类型，使用URL表示资源
- 无状态设计：每个请求都是独立的，不依赖于之前的请求状态
- 统一响应格式：所有接口返回统一格式的数据

### 1.2 API分层说明
系统API分为以下几个层次：
- 核心业务API：提供评估方案、评价关系、问卷模板、评估任务等核心业务功能
- AI增强API（可选）：提供AI辅助分析、智能建议等增强功能
- 系统集成API：提供与其他系统的数据对接和集成功能
- 系统管理API：提供用户、权限、参数等系统管理功能

### 1.3 无AI实现方案说明
- 基础功能API可独立使用，不依赖AI功能
- AI相关接口作为可选模块，在无AI环境下可以跳过
- 提供对应的人工分析和处理流程作为AI功能的替代方案

## 2. 基础规范

### 2.1 统一响应格式
所有API接口返回统一格式的数据，包括状态码、消息和数据三部分：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {}
}
```

### 2.2 错误码规范
- 200：成功
- 400：请求参数错误
- 401：未授权
- 403：权限不足
- 404：资源不存在
- 500：服务器内部错误
- 501：未实现的功能

### 2.3 分页参数规范
```json
{
  "pageNum": 1,      // 当前页码
  "pageSize": 10,    // 每页记录数
  "orderByColumn": "create_time", // 排序字段
  "isAsc": "desc"    // 排序方式（asc/desc）
}
```

### 2.4 分页响应格式
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "total": 100,         // 总记录数
    "rows": [],           // 数据列表
    "pageNum": 1,         // 当前页码
    "pageSize": 10,       // 每页记录数
    "totalPages": 10,     // 总页数
    "hasNextPage": true,  // 是否有下一页
    "hasPreviousPage": false // 是否有上一页
  }
}
```

## 3. API接口设计

### 3.1 评估方案管理API

#### 3.1.1 获取评估方案列表
- **接口路径**：`/360/assessment/plan/list`
- **请求方法**：GET
- **请求参数**：
  - `planName`：方案名称（模糊搜索）
  - `status`：方案状态（0：草稿，1：启用，2：停用）
  - 分页参数
- **返回数据**：评估方案列表（分页）

#### 3.1.2 获取评估方案详情
- **接口路径**：`/360/assessment/plan/{planId}`
- **请求方法**：GET
- **请求参数**：
  - `planId`：方案ID
- **返回数据**：评估方案详情

#### 3.1.3 创建评估方案
- **接口路径**：`/360/assessment/plan`
- **请求方法**：POST
- **请求参数**：
```json
{
  "planName": "方案名称",
  "planDesc": "方案描述",
  "status": 0,        // 方案状态
  "startTime": "2023-01-01",
  "endTime": "2023-01-31"
}
```
- **返回数据**：新创建的方案ID

#### 3.1.4 更新评估方案
- **接口路径**：`/360/assessment/plan`
- **请求方法**：PUT
- **请求参数**：
```json
{
  "planId": "方案ID",
  "planName": "方案名称",
  "planDesc": "方案描述",
  "status": 0,        // 方案状态
  "startTime": "2023-01-01",
  "endTime": "2023-01-31"
}
```
- **返回数据**：操作结果

#### 3.1.5 删除评估方案
- **接口路径**：`/360/assessment/plan/{planId}`
- **请求方法**：DELETE
- **请求参数**：
  - `planId`：方案ID
- **返回数据**：操作结果

#### 3.1.6 批量删除评估方案
- **接口路径**：`/360/assessment/plan/batch`
- **请求方法**：DELETE
- **请求参数**：
  - `planIds`：方案ID列表（JSON数组）
- **返回数据**：操作结果

#### 3.1.7 启用/停用评估方案
- **接口路径**：`/360/assessment/plan/changeStatus`
- **请求方法**：PUT
- **请求参数**：
```json
{
  "planId": "方案ID",
  "status": 1        // 1：启用，2：停用
}
```
- **返回数据**：操作结果

### 3.2 评价关系管理API

#### 3.2.1 获取评价关系列表
- **接口路径**：`/360/assessment/relation/list`
- **请求方法**：GET
- **请求参数**：
  - `planId`：方案ID
  - `evaluatorId`：评价人ID
  - `evaluateeId`：被评价人ID
  - `relationType`：关系类型（1：上级，2：同级，3：下级，4：自评，5：客户，6：其他）
  - 分页参数
- **返回数据**：评价关系列表（分页）

#### 3.2.2 获取评价关系详情
- **接口路径**：`/360/assessment/relation/{relationId}`
- **请求方法**：GET
- **请求参数**：
  - `relationId`：关系ID
- **返回数据**：评价关系详情

#### 3.2.3 创建评价关系
- **接口路径**：`/360/assessment/relation`
- **请求方法**：POST
- **请求参数**：
```json
{
  "planId": "方案ID",
  "evaluatorId": "评价人ID",
  "evaluateeId": "被评价人ID",
  "relationType": 1,    // 关系类型
  "weight": 40,         // 权重（百分比）
  "status": 1           // 状态（1：启用，0：禁用）
}
```
- **返回数据**：新创建的关系ID

#### 3.2.4 更新评价关系
- **接口路径**：`/360/assessment/relation`
- **请求方法**：PUT
- **请求参数**：
```json
{
  "relationId": "关系ID",
  "planId": "方案ID",
  "evaluatorId": "评价人ID",
  "evaluateeId": "被评价人ID",
  "relationType": 1,    // 关系类型
  "weight": 40,         // 权重（百分比）
  "status": 1           // 状态（1：启用，0：禁用）
}
```
- **返回数据**：操作结果

#### 3.2.5 删除评价关系
- **接口路径**：`/360/assessment/relation/{relationId}`
- **请求方法**：DELETE
- **请求参数**：
  - `relationId`：关系ID
- **返回数据**：操作结果

#### 3.2.6 批量删除评价关系
- **接口路径**：`/360/assessment/relation/batch`
- **请求方法**：DELETE
- **请求参数**：
  - `relationIds`：关系ID列表（JSON数组）
- **返回数据**：操作结果

#### 3.2.7 导入评价关系
- **接口路径**：`/360/assessment/relation/import`
- **请求方法**：POST
- **请求参数**：
  - `planId`：方案ID
  - `file`：Excel文件（multipart/form-data）
- **返回数据**：导入结果（成功/失败数量、失败原因）

#### 3.2.8 导出评价关系模板
- **接口路径**：`/360/assessment/relation/exportTemplate`
- **请求方法**：GET
- **请求参数**：无
- **返回数据**：Excel文件（下载）

#### 3.2.9 检测评价关系冲突
- **接口路径**：`/360/assessment/relation/checkConflict`
- **请求方法**：POST
- **请求参数**：评价关系列表（JSON数组）
- **返回数据**：冲突检测结果

#### 3.2.10 AI推荐评价关系
- **接口路径**：`/360/assessment/relation/aiRecommend`
- **请求方法**：POST
- **请求参数**：
```json
{
  "planId": "方案ID",
  "deptId": "部门ID",
  "positionLevel": "岗位级别"
}
```
- **返回数据**：推荐的评价关系列表

#### 3.2.11 批量生成评价关系（无AI替代方案）
- **接口路径**：`/360/assessment/relation/batchGenerate`
- **请求方法**：POST
- **请求参数**：
```json
{
  "planId": "方案ID",
  "deptIds": ["部门ID1", "部门ID2"],
  "generateRule": 1, // 1：按部门层级，2：按岗位关联，3：按自定义规则
  "relationTemplates": [
    {
      "relationType": 1, // 关系类型
      "weight": 40,      // 权重
      "isRequired": true // 是否必需
    }
  ]
}
```
- **返回数据**：生成的评价关系列表

### 3.3 问卷模板管理API

#### 3.3.1 获取问卷模板列表
- **接口路径**：`/360/assessment/template/list`
- **请求方法**：GET
- **请求参数**：
  - `templateName`：模板名称（模糊搜索）
  - `scope`：适用范围
  - 分页参数
- **返回数据**：问卷模板列表（分页）

#### 3.3.2 获取问卷模板详情
- **接口路径**：`/360/assessment/template/{templateId}`
- **请求方法**：GET
- **请求参数**：
  - `templateId`：模板ID
- **返回数据**：问卷模板详情（含维度和问题）

#### 3.3.3 创建问卷模板
- **接口路径**：`/360/assessment/template`
- **请求方法**：POST
- **请求参数**：
```json
{
  "templateName": "模板名称",
  "templateDesc": "模板描述",
  "scope": "适用范围",
  "dimensions": [
    {
      "dimensionName": "维度名称",
      "dimensionWeight": 30,
      "questions": [
        {
          "questionText": "问题文本",
          "questionType": 1,  // 1：评分题，2：单选题，3：多选题，4：开放题
          "questionWeight": 100, // 问题在维度内的权重
          "options": ["选项1", "选项2", "选项3"]
        }
        // 更多问题...
      ]
    }
    // 更多维度...
  ]
}
```
- **返回数据**：新创建的模板ID

#### 3.3.4 更新问卷模板
- **接口路径**：`/360/assessment/template`
- **请求方法**：PUT
- **请求参数**：问卷模板完整数据（同创建）
- **返回数据**：操作结果

#### 3.3.5 删除问卷模板
- **接口路径**：`/360/assessment/template/{templateId}`
- **请求方法**：DELETE
- **请求参数**：
  - `templateId`：模板ID
- **返回数据**：操作结果

#### 3.3.6 复制问卷模板
- **接口路径**：`/360/assessment/template/copy/{templateId}`
- **请求方法**：POST
- **请求参数**：
  - `templateId`：模板ID
  - `newTemplateName`：新模板名称
- **返回数据**：新模板ID

#### 3.3.7 导入问卷模板
- **接口路径**：`/360/assessment/template/import`
- **请求方法**：POST
- **请求参数**：
  - `file`：Excel/Word文件（multipart/form-data）
- **返回数据**：导入结果

#### 3.3.8 导出问卷模板
- **接口路径**：`/360/assessment/template/export/{templateId}`
- **请求方法**：GET
- **请求参数**：
  - `templateId`：模板ID
- **返回数据**：Excel文件（下载）

### 3.4 评估任务管理API

#### 3.4.1 获取评估任务列表
- **接口路径**：`/360/assessment/task/list`
- **请求方法**：GET
- **请求参数**：
  - `taskName`：任务名称（模糊搜索）
  - `planId`：方案ID
  - `status`：任务状态（1：未开始，2：进行中，3：已完成，4：已暂停）
  - 分页参数
- **返回数据**：评估任务列表（分页）

#### 3.4.2 获取评估任务详情
- **接口路径**：`/360/assessment/task/{taskId}`
- **请求方法**：GET
- **请求参数**：
  - `taskId`：任务ID
- **返回数据**：评估任务详情

#### 3.4.3 创建评估任务
- **接口路径**：`/360/assessment/task`
- **请求方法**：POST
- **请求参数**：
```json
{
  "taskName": "任务名称",
  "planId": "方案ID",
  "templateId": "模板ID",
  "startTime": "2023-01-01 00:00:00",
  "endTime": "2023-01-31 23:59:59",
  "status": 1,         // 任务状态
  "sendType": 1,       // 发放方式（1：短信，2：邮件，3：系统消息，4：多渠道）
  "remindRule": {
    "remindCount": 3,  // 提醒次数
    "remindInterval": 24 // 提醒间隔（小时）
  }
}
```
- **返回数据**：新创建的任务ID

#### 3.4.4 更新评估任务
- **接口路径**：`/360/assessment/task`
- **请求方法**：PUT
- **请求参数**：评估任务完整数据（同创建）
- **返回数据**：操作结果

#### 3.4.5 删除评估任务
- **接口路径**：`/360/assessment/task/{taskId}`
- **请求方法**：DELETE
- **请求参数**：
  - `taskId`：任务ID
- **返回数据**：操作结果

#### 3.4.6 开始评估任务
- **接口路径**：`/360/assessment/task/start/{taskId}`
- **请求方法**：POST
- **请求参数**：
  - `taskId`：任务ID
- **返回数据**：操作结果

#### 3.4.7 暂停评估任务
- **接口路径**：`/360/assessment/task/pause/{taskId}`
- **请求方法**：POST
- **请求参数**：
  - `taskId`：任务ID
- **返回数据**：操作结果

#### 3.4.8 结束评估任务
- **接口路径**：`/360/assessment/task/end/{taskId}`
- **请求方法**：POST
- **请求参数**：
  - `taskId`：任务ID
- **返回数据**：操作结果

#### 3.4.9 获取任务进度
- **接口路径**：`/360/assessment/task/progress/{taskId}`
- **请求方法**：GET
- **请求参数**：
  - `taskId`：任务ID
  - `deptId`：部门ID（可选）
- **返回数据**：任务进度详情（总体进度、各部门进度等）

#### 3.4.10 手动催办评估任务
- **接口路径**：`/360/assessment/task/remind/{taskId}`
- **请求方法**：POST
- **请求参数**：
  - `taskId`：任务ID
  - `userIds`：用户ID列表（可选，为空时提醒所有未完成用户）
- **返回数据**：操作结果

### 3.5 问卷填写API

#### 3.5.1 获取待填写问卷
- **接口路径**：`/360/assessment/answer/waiting`
- **请求方法**：GET
- **请求参数**：
  - `userId`：用户ID（可选，默认当前用户）
  - 分页参数
- **返回数据**：待填写问卷列表（分页）

#### 3.5.2 获取问卷详情（用于填写）
- **接口路径**：`/360/assessment/answer/questionnaire/{taskId}`
- **请求方法**：GET
- **请求参数**：
  - `taskId`：任务ID
  - `evaluateeId`：被评价人ID
- **返回数据**：问卷详情（含维度、问题、草稿答案）

#### 3.5.3 保存问卷草稿
- **接口路径**：`/360/assessment/answer/draft`
- **请求方法**：POST
- **请求参数**：
```json
{
  "taskId": "任务ID",
  "evaluateeId": "被评价人ID",
  "answers": [
    {
      "questionId": "问题ID",
      "answerValue": "答案值",
      "answerText": "开放题文本答案"
    }
    // 更多答案...
  ]
}
```
- **返回数据**：操作结果

#### 3.5.4 提交问卷答案
- **接口路径**：`/360/assessment/answer/submit`
- **请求方法**：POST
- **请求参数**：
```json
{
  "taskId": "任务ID",
  "evaluateeId": "被评价人ID",
  "answers": [
    {
      "questionId": "问题ID",
      "answerValue": "答案值",
      "answerText": "开放题文本答案"
    }
    // 更多答案...
  ]
}
```
- **返回数据**：操作结果

#### 3.5.5 获取已完成问卷
- **接口路径**：`/360/assessment/answer/completed`
- **请求方法**：GET
- **请求参数**：
  - `userId`：用户ID（可选，默认当前用户）
  - 分页参数
- **返回数据**：已完成问卷列表（分页）

### 3.6 评估报告管理API

#### 3.6.1 获取评估报告列表
- **接口路径**：`/360/assessment/report/list`
- **请求方法**：GET
- **请求参数**：
  - `reportName`：报告名称（模糊搜索）
  - `reportType`：报告类型（1：个人报告，2：部门报告，3：对比报告）
  - `taskId`：任务ID
  - `status`：报告状态（1：生成中，2：已完成，3：生成失败）
  - 分页参数
- **返回数据**：评估报告列表（分页）

#### 3.6.2 获取评估报告详情
- **接口路径**：`/360/assessment/report/{reportId}`
- **请求方法**：GET
- **请求参数**：
  - `reportId`：报告ID
- **返回数据**：评估报告详情（含评分数据、图表数据、文字分析）

#### 3.6.3 生成评估报告
- **接口路径**：`/360/assessment/report/generate`
- **请求方法**：POST
- **请求参数**：
```json
{
  "reportName": "报告名称",
  "reportType": 1,     // 报告类型
  "taskId": "任务ID",
  "targetId": "目标ID（用户ID或部门ID）",
  "compareTargetIds": ["对比目标ID1", "对比目标ID2"] // 可选，对比目标
}
```
- **返回数据**：生成的报告ID

#### 3.6.4 删除评估报告
- **接口路径**：`/360/assessment/report/{reportId}`
- **请求方法**：DELETE
- **请求参数**：
  - `reportId`：报告ID
- **返回数据**：操作结果

#### 3.6.5 下载评估报告
- **接口路径**：`/360/assessment/report/download/{reportId}`
- **请求方法**：GET
- **请求参数**：
  - `reportId`：报告ID
  - `format`：报告格式（pdf、excel、word）
- **返回数据**：报告文件（下载）

#### 3.6.6 AI分析报告
- **接口路径**：`/360/assessment/report/aiAnalysis/{reportId}`
- **请求方法**：POST
- **请求参数**：
  - `reportId`：报告ID
  - `analysisType`：分析类型（1：发展建议，2：团队洞察，3：人才盘点）
- **返回数据**：AI分析结果

#### 3.6.7 获取报告模板（无AI替代方案）
- **接口路径**：`/360/assessment/report/getTemplate/{templateType}`
- **请求方法**：GET
- **请求参数**：
  - `templateType`：模板类型（1：个人发展建议模板，2：团队分析模板，3：人才盘点模板）
- **返回数据**：报告模板内容

#### 3.6.8 保存人工分析结果
- **接口路径**：`/360/assessment/report/saveManualAnalysis`
- **请求方法**：POST
- **请求参数**：
```json
{
  "reportId": "报告ID",
  "analysisType": 1, // 分析类型
  "analysisContent": "人工分析内容",
  "analystId": "分析人员ID"
}
```
- **返回数据**：操作结果

### 3.7 可选扩展功能API

**注意：本部分API为可选功能模块，当前无AI环境实现方案不使用这些API。它们被保留作为未来扩展的接口定义。**

#### 3.7.1 AI智能分析开放题
- **接口路径**：`/360/assessment/ai/analyzeOpenQuestions`
- **请求方法**：POST
- **请求参数**：
```json
{
  "taskId": "任务ID",
  "questionIds": ["问题ID1", "问题ID2"],
  "analysisType": 1    // 1：情感分析，2：主题提取，3：关键词聚类
}
```
- **返回数据**：分析结果

#### 3.7.2 AI生成个性化发展建议
- **接口路径**：`/360/assessment/ai/generateSuggestions`
- **请求方法**：POST
- **请求参数**：
```json
{
  "userId": "用户ID",
  "taskId": "任务ID",
  "reportId": "报告ID",
  "dimensions": [{"dimensionId": "维度ID", "score": 60}]
}
```
- **返回数据**：发展建议内容

#### 3.7.3 AI校准评分建议
- **接口路径**：`/360/assessment/ai/calibrationSuggestion`
- **请求方法**：POST
- **请求参数**：
```json
{
  "taskId": "任务ID",
  "userId": "用户ID" // 可选，为空时分析所有评价人
}
```
- **返回数据**：校准建议

### 3.8 系统集成API

#### 3.8.1 发送邀请链接
- **接口路径**：`/360/assessment/integration/sendInvitation`
- **请求方法**：POST
- **请求参数**：
```json
{
  "taskId": "任务ID",
  "userId": "用户ID",
  "sendType": 1,       // 1：短信，2：邮件，3：企业微信，4：钉钉
  "templateId": "模板ID" // 可选，消息模板ID
}
```
- **返回数据**：发送结果

#### 3.8.2 导入用户数据
- **接口路径**：`/360/assessment/integration/importUsers`
- **请求方法**：POST
- **请求参数**：
  - `file`：Excel文件（multipart/form-data）
  - `deptId`：部门ID（可选）
- **返回数据**：导入结果

#### 3.8.3 同步用户数据
- **接口路径**：`/360/assessment/integration/syncUsers`
- **请求方法**：POST
- **请求参数**：
```json
{
  "sourceSystem": "HRM", // 数据源系统
  "syncType": 1         // 1：全量同步，2：增量同步
}
```
- **返回数据**：同步结果

## 4. 安全与权限

### 4.1 API权限控制
- 基于JWT令牌认证
- 细粒度的API权限控制（基于角色和权限点）
- API访问日志记录

### 4.2 数据安全
- 敏感数据加密存储
- 数据传输加密（HTTPS）
- 定期数据备份

## 5. 附录

### 5.1 数据字典

#### 5.1.1 方案状态
- 0：草稿
- 1：启用
- 2：停用

#### 5.1.2 关系类型
- 1：上级
- 2：同级
- 3：下级
- 4：自评
- 5：客户
- 6：其他

#### 5.1.3 问题类型
- 1：评分题
- 2：单选题
- 3：多选题
- 4：开放题

#### 5.1.4 任务状态
- 1：未开始
- 2：进行中
- 3：已完成
- 4：已暂停

#### 5.1.5 发放方式
- 1：短信
- 2：邮件
- 3：系统消息
- 4：多渠道

#### 5.1.6 报告类型
- 1：个人报告
- 2：部门报告
- 3：对比报告

#### 5.1.7 报告状态
- 1：生成中
- 2：已完成
- 3：生成失败

#### 5.1.8 分析类型
- 1：发展建议
- 2：团队洞察
- 3：人才盘点

#### 5.1.9 开放题分析类型
- 1：情感分析
- 2：主题提取
- 3：关键词聚类

#### 5.1.10 同步类型
- 1：全量同步
- 2：增量同步

### 5.2 API变更历史

#### 5.2.1 版本V1.1（2024-XX-XX）
- 新增：批量生成评价关系接口（无AI替代方案）
- 新增：获取报告模板接口（无AI替代方案）
- 新增：保存人工分析结果接口（无AI替代方案）
- 完善：增加API设计原则和分层说明
- 完善：增加无AI实现方案说明
- 完善：数据字典详细内容

#### 5.2.2 版本V1.0（2024-XX-XX）
- 初始版本：包含评估方案、评价关系、问卷模板、评估任务、问卷填写、评估报告、AI功能和系统集成等核心API
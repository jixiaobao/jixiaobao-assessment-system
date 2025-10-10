# 360度绩效考评系统模块设计文档

## 1. 系统概述
本文档详细描述360度绩效考评系统的模块设计，包括系统架构、模块划分、各模块功能说明、接口设计等内容。系统基于若依前后端分离框架开发，采用模块化设计思想，确保系统的可扩展性和可维护性。

## 2. 系统整体架构

### 2.1 技术架构
- 前端：Vue.js + Element UI
- 后端：Spring Boot + Spring Security + Redis + JWT
- 数据库：MySQL
- AI能力：集成大模型API
- 移动端：基于Uni-App开发

### 2.2 模块架构
系统整体分为以下几个核心模块：
- 绩效核心模块：负责评估方案、评价关系、问卷管理、任务管理等核心业务逻辑
- 数据分析与报告模块：负责数据处理、报告生成和人工分析支持等功能
- 移动端适配模块：负责移动端应用的开发和适配
- 集成中心模块：负责与其他系统的集成和数据交换
- 系统管理模块：负责用户、权限、配置等基础功能

## 3. 核心模块设计

### 3.1 绩效核心模块

#### 3.1.1 评估方案管理
- **功能描述**：负责评估方案的创建、编辑、删除、查询等功能
- **核心功能点**：
  - 方案列表展示与搜索
  - 方案创建与编辑
  - 方案删除（支持批量删除）
  - 方案详情查看
- **接口设计**：
  - 查询方案列表：`GET /assessment/plan/list`
  - 查询方案详情：`GET /assessment/plan/{planId}`
  - 创建方案：`POST /assessment/plan`
  - 更新方案：`PUT /assessment/plan`
  - 删除方案：`DELETE /assessment/plan/{planIds}`

#### 3.1.2 评价关系管理
- **功能描述**：负责评价关系的配置和管理
- **核心功能点**：
  - 评价关系列表展示与搜索
  - 评价关系创建与编辑
  - 评价关系批量导入/导出
  - 评价关系智能查错
  - AI辅助关系推荐
- **接口设计**：
  - 查询评价关系列表：`GET /assessment/relation/list`
  - 创建评价关系：`POST /assessment/relation`
  - 批量创建评价关系：`POST /assessment/relation/batch`
  - 更新评价关系：`PUT /assessment/relation`
  - 删除评价关系：`DELETE /assessment/relation/{relationIds}`
  - 导入评价关系：`POST /assessment/relation/import`
  - 导出评价关系：`GET /assessment/relation/export`
  - 智能查错：`POST /assessment/relation/check`
  - 批量生成评价关系：`POST /assessment/relation/batchGenerate`

#### 3.1.3 问卷模板管理
- **功能描述**：负责问卷模板的创建、编辑、管理等功能
- **核心功能点**：
  - 模板列表展示与搜索
  - 模板创建与编辑
  - 模板删除
  - 模板复制
  - 模板详情查看
- **接口设计**：
  - 查询模板列表：`GET /assessment/template/list`
  - 查询模板详情：`GET /assessment/template/{templateId}`
  - 创建模板：`POST /assessment/template`
  - 更新模板：`PUT /assessment/template`
  - 删除模板：`DELETE /assessment/template/{templateIds}`
  - 复制模板：`POST /assessment/template/copy/{templateId}`

#### 3.1.4 问卷维度与问题管理
- **功能描述**：负责问卷维度和问题的创建、编辑、管理等功能
- **核心功能点**：
  - 维度列表展示与管理（支持层级结构）
  - 问题列表展示与管理
  - 问题类型支持（评分、单选、多选、开放题等）
  - 选项管理
  - 从Word/Excel导入题库
- **接口设计**：
  - 查询维度列表：`GET /assessment/dimension/list`
  - 创建维度：`POST /assessment/dimension`
  - 更新维度：`PUT /assessment/dimension`
  - 删除维度：`DELETE /assessment/dimension/{dimensionIds}`
  - 查询问题列表：`GET /assessment/question/list`
  - 创建问题：`POST /assessment/question`
  - 更新问题：`PUT /assessment/question`
  - 删除问题：`DELETE /assessment/question/{questionIds}`
  - 创建选项：`POST /assessment/option`
  - 更新选项：`PUT /assessment/option`
  - 删除选项：`DELETE /assessment/option/{optionIds}`
  - 导入题库：`POST /assessment/question/import`

#### 3.1.5 评估任务管理
- **功能描述**：负责评估任务的创建、编辑、管理等功能
- **核心功能点**：
  - 任务列表展示与搜索
  - 任务创建与编辑
  - 任务状态管理（开始、暂停、结束）
  - 任务进度监控
  - 任务催办
- **接口设计**：
  - 查询任务列表：`GET /assessment/task/list`
  - 查询任务详情：`GET /assessment/task/{taskId}`
  - 创建任务：`POST /assessment/task`
  - 更新任务：`PUT /assessment/task`
  - 删除任务：`DELETE /assessment/task/{taskIds}`
  - 开始任务：`POST /assessment/task/start/{taskId}`
  - 暂停任务：`POST /assessment/task/pause/{taskId}`
  - 结束任务：`POST /assessment/task/end/{taskId}`
  - 查询任务进度：`GET /assessment/task/progress/{taskId}`
  - 催办任务：`POST /assessment/task/remind/{taskId}`

#### 3.1.6 答卷管理
- **功能描述**：负责用户答卷的管理和统计
- **核心功能点**：
  - 答卷列表展示与搜索
  - 答卷详情查看
  - 答卷状态管理
  - 答卷数据统计
- **接口设计**：
  - 查询答卷列表：`GET /assessment/record/list`
  - 查询答卷详情：`GET /assessment/record/{recordId}`
  - 提交答卷：`POST /assessment/record/submit`
  - 查询答题详情：`GET /assessment/answer/detail/{recordId}`
  - 统计答卷数据：`GET /assessment/record/statistics/{taskId}`

### 3.2 数据分析与报告模块

#### 3.2.1 数据分析引擎
- **功能描述**：负责评估数据的处理和分析，提供标准化的分析结果
- **核心功能点**：
  - 数据预处理
  - 评分校准
  - 异常值检测
  - 趋势分析
- **接口设计**：
  - 分析评估数据：`POST /assessment/ai/analyze`
  - 校准评分数据：`POST /assessment/ai/calibrate`
  - 检测异常值：`POST /assessment/ai/detectAnomaly`

#### 3.2.2 自然语言处理（NLP）
- **功能描述**：负责开放题答案的智能分析和处理
- **核心功能点**：
  - 情感分析
  - 主题提取
  - 关键词聚类
  - 文本摘要生成
- **接口设计**：
  - 分析开放题答案：`POST /assessment/ai/nlp/analyze`
  - 生成文本摘要：`POST /assessment/ai/nlp/summarize`

#### 3.2.3 智能报告生成
- **功能描述**：负责自动生成评估报告和个性化建议
- **核心功能点**：
  - 个人报告生成
  - 部门报告生成
  - AI智能解读
  - 个性化发展建议
- **接口设计**：
  - 生成个人报告：`POST /assessment/ai/report/generatePersonal`
  - 生成部门报告：`POST /assessment/ai/report/generateDepartment`
  - 获取报告详情：`GET /assessment/ai/report/{reportId}`

### 3.3 移动端适配模块

#### 3.3.1 移动应用前端
- **功能描述**：负责移动端应用的界面展示和用户交互
- **核心功能点**：
  - 待办任务列表
  - 问卷填写
  - 断点续评
  - 离线评价
  - 个人报告查看
- **技术选型**：Uni-App框架

#### 3.3.2 移动应用后端接口
- **功能描述**：为移动端应用提供专用的API接口
- **核心功能点**：
  - 用户认证与授权
  - 待办任务查询
  - 问卷数据获取
  - 答卷提交
  - 报告数据获取
- **接口设计**：
  - 移动端登录：`POST /assessment/mobile/login`
  - 查询待办任务：`GET /assessment/mobile/task/todo`
  - 获取问卷数据：`GET /assessment/mobile/questionnaire/{taskId}`
  - 提交答卷：`POST /assessment/mobile/answer/submit`
  - 查询个人报告：`GET /assessment/mobile/report/personal`

### 3.4 集成中心模块

#### 3.4.1 第三方系统集成
- **功能描述**：负责与其他系统（如OA、HRM、钉钉、企业微信等）的集成
- **核心功能点**：
  - 用户同步
  - 组织架构同步
  - 消息推送
  - 数据导入/导出
- **接口设计**：
  - 同步用户数据：`POST /assessment/integration/syncUser`
  - 同步组织架构：`POST /assessment/integration/syncOrg`
  - 推送消息：`POST /assessment/integration/pushMessage`

#### 3.4.2 API网关
- **功能描述**：提供标准化的API接口，供第三方系统调用
- **核心功能点**：
  - API接口管理
  - 接口权限控制
  - 接口调用统计
  - 接口文档自动生成
- **接口设计**：
  - 开放API接口列表：`GET /assessment/api/list`
  - API调用授权：`POST /assessment/api/authorize`

### 3.5 系统管理模块

#### 3.5.1 用户与权限管理
- **功能描述**：负责系统用户、角色、权限的管理
- **核心功能点**：
  - 用户管理
  - 角色管理
  - 权限管理
  - 部门管理
- **接口设计**：复用若依框架现有接口

#### 3.5.2 系统配置管理
- **功能描述**：负责系统运行参数的配置和管理
- **核心功能点**：
  - 系统参数配置
  - 字典管理
  - 日志管理
- **接口设计**：
  - 查询系统配置：`GET /assessment/system/config/list`
  - 更新系统配置：`PUT /assessment/system/config`
  - 查询字典数据：`GET /assessment/system/dict/data/{dictType}`
  - 查询系统日志：`GET /assessment/system/log/list`

## 4. 数据库访问层设计
- 采用MyBatis-Plus框架，简化数据库操作
- 每个业务模块对应独立的Mapper接口和XML文件
- 实现数据访问层与业务逻辑层的解耦
- 支持多租户数据隔离

## 5. 业务逻辑层设计
- 采用Service层+ServiceImpl层的设计模式
- 每个业务模块对应独立的Service接口和ServiceImpl实现类
- 实现业务逻辑的封装和复用
- 加入事务管理，确保数据一致性

## 6. 控制器层设计
- 采用RestController设计模式，提供RESTful API接口
- 每个业务模块对应独立的Controller类
- 实现请求参数验证、业务逻辑调用、响应结果封装等功能
- 加入统一的异常处理机制

## 7. 前端模块设计
- 采用Vue组件化开发方式
- 每个业务模块对应独立的页面组件
- 实现路由配置、菜单配置、权限控制等功能
- 加入统一的样式管理和组件库

## 8. 系统集成与部署
- 采用Docker容器化部署，简化部署流程
- 支持集群部署，提高系统可用性和性能
- 实现CI/CD自动化部署流程
- 提供详细的部署文档和操作指南

## 9. 安全性设计
- 采用Spring Security + JWT实现认证和授权
- 实现细粒度的数据权限控制
- 对敏感数据进行加密存储和传输
- 实现操作日志记录和审计功能
- 加入防SQL注入、XSS攻击等安全防护措施

## 10. 性能优化设计
- 实现数据缓存机制，提高数据访问效率
- 优化数据库查询语句，建立合理的索引
- 实现异步处理机制，提高系统响应速度
- 对大文件和批量操作进行优化处理
- 加入系统监控和性能分析工具
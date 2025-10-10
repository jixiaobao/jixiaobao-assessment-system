# 工具脚本目录说明

本目录包含了项目开发和维护过程中使用的各种工具脚本，主要用于MySQL数据库操作、系统检查等功能。

## 脚本列表

### MySQL相关脚本

1. **test_mysql_connection.js**
   - 用途：测试MySQL数据库连接是否正常
   - 功能：连接MySQL服务器并显示所有可用的数据库列表
   - 使用方法：`node tools/test_mysql_connection.js`

2. **query_project_database.js**
   - 用途：查询项目数据库（ry-vue）的表结构和数据
   - 功能：连接ry-vue数据库，显示所有表列表，查询用户表数据，统计用户数量
   - 使用方法：`node tools/query_project_database.js`
   - 注意：已预配置正确的MySQL连接信息

3. **create_training_table.js**
   - 用途：创建培训记录表
   - 功能：在数据库中创建saas_training_record表及其相关结构

4. **mysql_mcp_server.js**
   - 用途：MySQL连接池配置
   - 功能：提供数据库连接池管理功能，用于高效管理数据库连接

5. **check_training_table.js**
   - 用途：检查培训记录表状态
   - 功能：验证saas_training_record表是否存在及其结构是否正确

### 系统检查脚本

6. **check_server_status.js**
   - 用途：检查服务器状态
   - 功能：监控系统运行状态和服务可用性

7. **read_error_log.js**
   - 用途：读取错误日志
   - 功能：解析和显示系统错误日志信息

## 使用环境要求

- Node.js环境
- 已安装必要的npm依赖：`mysql` 和 `mysql2`
- 正确配置的MySQL连接信息（主机、端口、用户名、密码、数据库名）

## 如何安装依赖

如果依赖未安装，可以通过以下命令安装：

```bash
npm install
```

## 配置说明

- 所有MySQL相关脚本使用相同的连接配置
- 默认连接信息已配置为：
  - 主机：localhost
  - 端口：3306
  - 用户名：root
  - 密码：dianjisoft
  - 数据库：ry-vue
- 如需修改配置，请直接编辑对应脚本中的连接参数

## 注意事项

- 使用前确保MySQL服务正在运行
- 执行脚本时，请确保您有权限访问相应的数据库和表
- 对于生产环境，请谨慎使用这些工具脚本，避免意外修改或删除数据
# 培训记录权限修复快速指南

## 问题说明
当前系统缺少以下必需的权限，导致培训记录菜单不显示或无法正常使用：
- `system:training:list`
- `system:training:query`
- `system:training:add`

## 立即修复步骤

### 方法一：直接执行SQL脚本（推荐）

1. **打开数据库工具**（如Navicat、DBeaver、MySQL Workbench等）
2. **连接到项目数据库**（默认数据库名：ry-vue）
3. **打开并执行**以下SQL文件：
   - `d:\RuoYi-Vue-master\tools\simple_training_permissions.sql`

### 方法二：使用命令行执行（如果有MySQL客户端）

打开命令提示符，运行：
```
mysql -u root -p ry-vue < d:\RuoYi-Vue-master\tools\simple_training_permissions.sql
```
输入密码后等待执行完成。

## 执行后操作

1. **重启后端服务**：
   - 找到运行中的Java进程（PID 43180，端口8080）
   - 停止该进程
   - 重新启动ruoyi-admin服务

2. **重新登录系统**：
   - 退出当前登录
   - 使用相同账号重新登录

3. **验证权限**：
   - 检查左侧菜单中是否显示"培训记录"
   - 访问调试页面：http://localhost:81/#/saas/debug/training
   - 运行第一步权限检查，确认权限已添加

## 手动验证权限是否生效

如果执行SQL后菜单仍未显示，可以通过以下方式手动验证：

1. 执行以下SQL查询，确认权限已添加：
```sql
SELECT * FROM sys_menu WHERE perms LIKE 'system:training:%';
SELECT * FROM sys_role_menu rm JOIN sys_menu m ON rm.menu_id = m.menu_id WHERE m.perms LIKE 'system:training:%';
```

2. 检查用户是否有这些权限：
```sql
SELECT DISTINCT m.perms FROM sys_user_role ur 
JOIN sys_role_menu rm ON ur.role_id = rm.role_id 
JOIN sys_menu m ON rm.menu_id = m.menu_id 
WHERE ur.user_id = (SELECT user_id FROM sys_user WHERE user_name = 'admin');
```

## 注意事项

- 脚本已使用`INSERT ... SELECT ... WHERE NOT EXISTS`语法，重复执行不会产生错误
- 如果使用其他用户账号登录，确保该用户所属角色也分配了这些权限
- 权限添加后必须重启后端服务并重新登录才能生效
# 培训记录权限修复指南

## 问题分析
根据权限检查，当前系统缺少以下权限：
- system:training:list
- system:training:query
- system:training:add
- system:training:edit
- system:training:remove
- system:training:export

## 解决方案

### 方法一：执行SQL脚本（推荐）

1. 将生成的SQL语句复制到数据库管理工具（如Navicat、DBeaver等）
2. 确保已登录具有管理员权限的数据库用户
3. 执行SQL脚本，添加缺失的权限
4. 重启后端服务使权限生效
5. 重新登录系统，检查菜单是否显示

### 方法二：手动添加权限

1. 登录系统，进入【系统管理】-【菜单管理】
2. 找到【培训记录】菜单，点击【新增】子菜单
3. 逐个添加以下权限：
   - 菜单名称：培训记录列表，权限标识：system:training:list，菜单类型：按钮
   - 菜单名称：培训记录查询，权限标识：system:training:query，菜单类型：按钮
   - 菜单名称：培训记录新增，权限标识：system:training:add，菜单类型：按钮
   - 菜单名称：培训记录修改，权限标识：system:training:edit，菜单类型：按钮
   - 菜单名称：培训记录删除，权限标识：system:training:remove，菜单类型：按钮
   - 菜单名称：培训记录导出，权限标识：system:training:export，菜单类型：按钮
4. 添加完成后，进入【系统管理】-【角色管理】
5. 编辑【超级管理员】角色，分配新增的权限
6. 重新登录系统

## 验证步骤

1. 执行权限修复后，刷新页面
2. 检查【培训记录】菜单是否显示
3. 访问调试页面：http://localhost:81/#/saas/debug/training
4. 运行第一步权限检查，确认所有权限已添加

## 注意事项

- 请确保在执行SQL前备份数据库
- 如果使用手动添加方式，请仔细核对权限标识的正确性
- 权限添加后需要重新登录系统才能生效

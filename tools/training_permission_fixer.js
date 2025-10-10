// 培训记录权限管理工具
// 用于添加缺失的system:training权限

import fs from 'fs';
import path from 'path';

// 缺失的权限列表
const missingPermissions = [
  'system:training:list',
  'system:training:query',
  'system:training:add',
  'system:training:edit',
  'system:training:remove',
  'system:training:export'
];

// 生成权限SQL插入语句
function generatePermissionSQL() {
  const sqlStatements = [];
  const now = new Date().toISOString().slice(0, 19).replace('T', ' ');
  
  missingPermissions.forEach(permission => {
    const permissionName = permission.split(':').pop();
    let permissionDesc = '';
    
    switch(permissionName) {
      case 'list': permissionDesc = '培训记录列表'; break;
      case 'query': permissionDesc = '培训记录查询'; break;
      case 'add': permissionDesc = '培训记录新增'; break;
      case 'edit': permissionDesc = '培训记录修改'; break;
      case 'remove': permissionDesc = '培训记录删除'; break;
      case 'export': permissionDesc = '培训记录导出'; break;
      default: permissionDesc = permissionName;
    }
    
    sqlStatements.push(`INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('${permissionDesc}', (SELECT menu_id FROM sys_menu WHERE menu_name = '培训记录'), 1, '', '', 1, 0, 'F', '0', '0', '${permission}', 'el-icon-document', 'admin', '${now}', 'admin', '${now}', '培训记录${permissionDesc}权限');`);
  });
  
  return sqlStatements.join('\n\n');
}

// 生成管理员角色权限SQL
function generateRolePermissionSQL() {
  const sqlStatements = [];
  
  missingPermissions.forEach(permission => {
    sqlStatements.push(`INSERT INTO sys_role_menu
SELECT r.role_id, m.menu_id FROM sys_role r, sys_menu m
WHERE r.role_name = '超级管理员' AND m.perms = '${permission}';`);
  });
  
  return sqlStatements.join('\n\n');
}

// 生成权限修复说明
function generatePermissionGuide() {
  return `# 培训记录权限修复指南

## 问题分析
根据权限检查，当前系统缺少以下权限：
${missingPermissions.map(p => `- ${p}`).join('\n')}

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
`;
}

// 生成所有内容并保存到文件
function generateFiles() {
  const sqlContent = `-- 培训记录权限添加SQL脚本
-- 执行前请确保数据库已备份

-- 添加菜单权限
${generatePermissionSQL()}

-- 为超级管理员角色分配权限
${generateRolePermissionSQL()}
`;
  
  const guideContent = generatePermissionGuide();
  
  // 在Windows上使用相对路径或正确处理绝对路径
  const sqlFilePath = './tools/training_permissions.sql';
  fs.writeFileSync(sqlFilePath, sqlContent, 'utf8');
  console.log(`权限SQL脚本已生成: ${sqlFilePath}`);
  
  const guideFilePath = './tools/training_permission_guide.md';
  fs.writeFileSync(guideFilePath, guideContent, 'utf8');
  console.log(`权限修复指南已生成: ${guideFilePath}`);
  
  // 显示权限列表
  console.log('\n缺失的权限列表:');
  missingPermissions.forEach(p => console.log(`- ${p}`));
  
  console.log('\n权限修复文件已生成，请按照指南操作');
}

// 运行工具
generateFiles();

// 导出为命令行工具
if (import.meta.url === new URL(import.meta.url).href) {
  console.log('培训记录权限修复工具运行中...');
  generateFiles();
}
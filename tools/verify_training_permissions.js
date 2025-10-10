// 培训记录权限验证脚本
// 用于检查system:training权限是否已成功添加

import fs from 'fs';
import path from 'path';

// 需要验证的权限列表
const requiredPermissions = [
  'system:training:list',
  'system:training:query',
  'system:training:add'
];

// 创建验证SQL脚本
function createVerificationSQL() {
  const sql = `-- 培训记录权限验证脚本
-- 执行此脚本可以检查权限是否已正确添加

-- 1. 检查权限菜单是否存在
SELECT menu_id, menu_name, perms, visible FROM sys_menu WHERE perms LIKE 'system:training:%';

-- 2. 检查超级管理员是否拥有这些权限
SELECT r.role_name, m.perms, m.menu_name 
FROM sys_role r 
JOIN sys_role_menu rm ON r.role_id = rm.role_id 
JOIN sys_menu m ON rm.menu_id = m.menu_id 
WHERE r.role_name = '超级管理员' 
AND m.perms LIKE 'system:training:%';

-- 3. 检查培训记录主菜单是否存在
SELECT menu_id, menu_name, path, visible, perms FROM sys_menu WHERE menu_name = '培训记录';

-- 4. 检查admin用户是否拥有这些权限
SELECT u.user_name, m.perms, m.menu_name 
FROM sys_user u 
JOIN sys_user_role ur ON u.user_id = ur.user_id 
JOIN sys_role_menu rm ON ur.role_id = rm.role_id 
JOIN sys_menu m ON rm.menu_id = m.menu_id 
WHERE u.user_name = 'admin' 
AND m.perms LIKE 'system:training:%';
`;
  
  return sql;
}

// 创建权限验证指南
function createVerificationGuide() {
  const guide = `# 培训记录权限验证指南

## 验证步骤

1. **执行验证SQL脚本**：
   - 在数据库工具中打开并执行 \`verify_training_permissions.sql\`
   - 查看查询结果，确认所有权限都已正确添加

2. **检查权限添加状态**：
   - 第一个查询应返回至少3条记录（list、query、add权限）
   - 第二个查询应显示超级管理员已分配这些权限
   - 第三个查询应确认培训记录主菜单存在
   - 第四个查询应确认admin用户拥有这些权限

3. **重启服务并验证**：
   - 重启后端服务
   - 重新登录系统
   - 检查左侧菜单是否显示"培训记录"

## 常见问题排查

### 如果权限已添加但菜单仍不显示

1. **检查权限缓存**：
   - 确认已完全重启后端服务
   - 尝试清除浏览器缓存

2. **检查用户角色**：
   - 确认登录用户属于超级管理员角色
   - 或已为当前用户的角色分配了这些权限

3. **检查菜单状态**：
   - 确认菜单的visible字段值为'0'（显示）而不是'1'（隐藏）

4. **检查前端路由配置**：
   - 确保路由配置正确指向了正确的组件路径
   - 检查权限标识是否与后端一致

## 额外验证方法

可以通过浏览器开发者工具检查：
1. 登录系统后，打开浏览器控制台
2. 输入以下命令检查用户权限：
   // 控制台命令
   // console.log(window.permissions);
   // 或
   // console.log(JSON.parse(localStorage.getItem('permissions')));
3. 确认输出中包含'system:training:list'等权限

如果所有检查都通过但菜单仍不显示，可能需要检查前端代码中的菜单生成逻辑。`;
  
  return guide;
}

// 保存文件
function saveFiles() {
  try {
    // 保存SQL验证脚本
    const sqlContent = createVerificationSQL();
    const sqlPath = './tools/verify_training_permissions.sql';
    fs.writeFileSync(sqlPath, sqlContent, 'utf8');
    console.log(`✅ 权限验证SQL脚本已生成: ${sqlPath}`);
    
    // 保存验证指南
    const guideContent = createVerificationGuide();
    const guidePath = './tools/verify_training_permissions_guide.md';
    fs.writeFileSync(guidePath, guideContent, 'utf8');
    console.log(`✅ 权限验证指南已生成: ${guidePath}`);
    
    console.log('\n========================================');
    console.log('权限验证文件生成完成！');
    console.log('请使用这些文件来确认权限是否已正确添加。');
    console.log('========================================');
    
  } catch (error) {
    console.error('❌ 保存文件失败:', error.message);
  }
}

// 运行验证工具
saveFiles();
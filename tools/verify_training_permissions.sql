-- 培训记录权限验证脚本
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

-- 培训记录权限添加SQL脚本
-- 执行前请确保数据库已备份

-- 添加菜单权限
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('培训记录列表', (SELECT menu_id FROM sys_menu WHERE menu_name = '培训记录'), 1, '', '', 1, 0, 'F', '0', '0', 'system:training:list', 'el-icon-document', 'admin', '2025-09-27 15:50:45', 'admin', '2025-09-27 15:50:45', '培训记录培训记录列表权限');

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('培训记录查询', (SELECT menu_id FROM sys_menu WHERE menu_name = '培训记录'), 1, '', '', 1, 0, 'F', '0', '0', 'system:training:query', 'el-icon-document', 'admin', '2025-09-27 15:50:45', 'admin', '2025-09-27 15:50:45', '培训记录培训记录查询权限');

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('培训记录新增', (SELECT menu_id FROM sys_menu WHERE menu_name = '培训记录'), 1, '', '', 1, 0, 'F', '0', '0', 'system:training:add', 'el-icon-document', 'admin', '2025-09-27 15:50:45', 'admin', '2025-09-27 15:50:45', '培训记录培训记录新增权限');

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('培训记录修改', (SELECT menu_id FROM sys_menu WHERE menu_name = '培训记录'), 1, '', '', 1, 0, 'F', '0', '0', 'system:training:edit', 'el-icon-document', 'admin', '2025-09-27 15:50:45', 'admin', '2025-09-27 15:50:45', '培训记录培训记录修改权限');

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('培训记录删除', (SELECT menu_id FROM sys_menu WHERE menu_name = '培训记录'), 1, '', '', 1, 0, 'F', '0', '0', 'system:training:remove', 'el-icon-document', 'admin', '2025-09-27 15:50:45', 'admin', '2025-09-27 15:50:45', '培训记录培训记录删除权限');

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('培训记录导出', (SELECT menu_id FROM sys_menu WHERE menu_name = '培训记录'), 1, '', '', 1, 0, 'F', '0', '0', 'system:training:export', 'el-icon-document', 'admin', '2025-09-27 15:50:45', 'admin', '2025-09-27 15:50:45', '培训记录培训记录导出权限');

-- 为超级管理员角色分配权限
INSERT INTO sys_role_menu
SELECT r.role_id, m.menu_id FROM sys_role r, sys_menu m
WHERE r.role_name = '超级管理员' AND m.perms = 'system:training:list';

INSERT INTO sys_role_menu
SELECT r.role_id, m.menu_id FROM sys_role r, sys_menu m
WHERE r.role_name = '超级管理员' AND m.perms = 'system:training:query';

INSERT INTO sys_role_menu
SELECT r.role_id, m.menu_id FROM sys_role r, sys_menu m
WHERE r.role_name = '超级管理员' AND m.perms = 'system:training:add';

INSERT INTO sys_role_menu
SELECT r.role_id, m.menu_id FROM sys_role r, sys_menu m
WHERE r.role_name = '超级管理员' AND m.perms = 'system:training:edit';

INSERT INTO sys_role_menu
SELECT r.role_id, m.menu_id FROM sys_role r, sys_menu m
WHERE r.role_name = '超级管理员' AND m.perms = 'system:training:remove';

INSERT INTO sys_role_menu
SELECT r.role_id, m.menu_id FROM sys_role r, sys_menu m
WHERE r.role_name = '超级管理员' AND m.perms = 'system:training:export';

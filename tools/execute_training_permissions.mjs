import mysql from 'mysql2/promise';

// 数据库配置 - 使用项目中的实际配置
const config = {
  host: 'localhost',
  user: 'root',
  password: 'dianjisoft',
  database: 'ry-vue'
};

// 权限SQL语句
const sqlStatements = `
-- 简化版培训记录权限添加脚本
-- 只包含检查到的缺失权限

-- 1. 先检查培训记录菜单是否存在，如果不存在则创建
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT '培训记录', 0, 1, 'training', 'system/training/index', 1, 0, 'C', '0', '0', 'system:training:view', 'el-icon-menu', 'admin', NOW(), 'admin', NOW(), '培训记录菜单'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_name = '培训记录');

-- 2. 添加缺失的三个核心权限
-- 培训记录列表权限
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT '培训记录列表', (SELECT menu_id FROM sys_menu WHERE menu_name = '培训记录'), 1, '', '', 1, 0, 'F', '0', '0', 'system:training:list', 'el-icon-document', 'admin', NOW(), 'admin', NOW(), '培训记录列表权限'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'system:training:list');

-- 培训记录查询权限
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT '培训记录查询', (SELECT menu_id FROM sys_menu WHERE menu_name = '培训记录'), 2, '', '', 1, 0, 'F', '0', '0', 'system:training:query', 'el-icon-search', 'admin', NOW(), 'admin', NOW(), '培训记录查询权限'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'system:training:query');

-- 培训记录新增权限
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT '培训记录新增', (SELECT menu_id FROM sys_menu WHERE menu_name = '培训记录'), 3, '', '', 1, 0, 'F', '0', '0', 'system:training:add', 'el-icon-plus', 'admin', NOW(), 'admin', NOW(), '培训记录新增权限'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'system:training:add');

-- 3. 为超级管理员角色分配这些权限
-- 先确保角色存在
INSERT INTO sys_role_menu
SELECT r.role_id, m.menu_id 
FROM sys_role r, sys_menu m
WHERE r.role_name = '超级管理员' 
AND m.perms IN ('system:training:list', 'system:training:query', 'system:training:add')
AND NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = r.role_id AND menu_id = m.menu_id);
`;

async function executeSqlStatements() {
  let connection;
  try {
    console.log('正在连接数据库...');
    connection = await mysql.createConnection(config);
    console.log('数据库连接成功！');

    console.log('开始执行权限SQL语句...');
    // 分割SQL语句并逐个执行
    const statements = sqlStatements.split(';').filter(Boolean);
    
    for (const statement of statements) {
      const trimmedStatement = statement.trim();
      if (trimmedStatement && !trimmedStatement.startsWith('--')) {
        console.log(`执行: ${trimmedStatement.substring(0, 50)}...`);
        await connection.execute(trimmedStatement);
      }
    }

    console.log('✅ 权限添加成功！');
    console.log('请重启服务并重新登录系统以应用新权限。');
  } catch (error) {
    console.error('❌ 执行失败:', error.message);
  } finally {
    if (connection) {
      await connection.end();
    }
  }
}

executeSqlStatements();
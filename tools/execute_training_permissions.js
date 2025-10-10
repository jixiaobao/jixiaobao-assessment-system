// 执行培训记录权限SQL脚本
// 用于自动添加缺失的system:training权限

import mysql from 'mysql2/promise';
import fs from 'fs';
import path from 'path';

// 数据库配置
const dbConfig = {
  host: 'localhost',
  user: 'root',
  password: 'password', // 默认密码，实际使用时请修改
  database: 'ry-vue',
  port: 3306
};

// 读取SQL文件
async function readSqlFile() {
  try {
    const sqlFilePath = './tools/training_permissions.sql';
    const sqlContent = fs.readFileSync(sqlFilePath, 'utf8');
    console.log('成功读取SQL脚本文件');
    return sqlContent;
  } catch (error) {
    console.error('读取SQL文件失败:', error.message);
    return null;
  }
}

// 执行SQL脚本
async function executeSqlScript(sqlContent) {
  let connection = null;
  
  try {
    // 连接数据库
    connection = await mysql.createConnection(dbConfig);
    console.log('成功连接到数据库');
    
    // 分割SQL语句（按分号分隔）
    const sqlStatements = sqlContent.split(';')
      .map(statement => statement.trim())
      .filter(statement => statement.length > 0);
    
    console.log(`准备执行 ${sqlStatements.length} 条SQL语句`);
    
    // 开始事务
    await connection.beginTransaction();
    
    // 逐条执行SQL语句
    for (let i = 0; i < sqlStatements.length; i++) {
      const statement = sqlStatements[i];
      console.log(`执行语句 ${i + 1}: ${statement.substring(0, 50)}...`);
      await connection.execute(statement);
    }
    
    // 提交事务
    await connection.commit();
    console.log('✅ 权限添加成功！所有system:training权限已添加到数据库');
    
    // 提示重启服务和重新登录
    console.log('\n📢 操作提示：');
    console.log('1. 请重启后端服务使权限生效');
    console.log('2. 重新登录系统后，培训记录菜单应该可以正常显示');
    console.log('3. 如有问题，请查看 training_permission_guide.md 指南');
    
  } catch (error) {
    if (connection) {
      await connection.rollback();
    }
    console.error('❌ 执行SQL失败:', error.message);
    console.log('\n🔍 错误分析：');
    console.log('- 可能是数据库连接信息不正确');
    console.log('- 请检查数据库配置中的用户名和密码');
    console.log('- 或者手动执行 training_permissions.sql 文件');
  } finally {
    if (connection) {
      await connection.end();
    }
  }
}

// 运行主程序
async function main() {
  console.log('====================================');
  console.log('    培训记录权限添加工具            ');
  console.log('====================================');
  
  // 检查是否安装了mysql2
  try {
    require.resolve('mysql2');
  } catch (e) {
    console.log('❌ 缺少mysql2依赖，请先安装：');
    console.log('   npm install mysql2');
    return;
  }
  
  const sqlContent = await readSqlFile();
  if (sqlContent) {
    await executeSqlScript(sqlContent);
  }
}

// 运行程序
main();
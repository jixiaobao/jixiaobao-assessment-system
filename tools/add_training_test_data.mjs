import mysql from 'mysql2/promise';
import fs from 'fs';
import path from 'path';

// 简单的数据库配置
const config = {
  host: 'localhost',
  user: 'root',
  password: 'password',
  database: 'ry-vue'
};

async function addTestData() {
  let connection;
  
  try {
    // 尝试连接数据库
    connection = await mysql.createConnection(config);
    console.log('数据库连接成功！');
    
    // 读取SQL文件
    const sqlPath = path.join(import.meta.url.replace('file:///', ''), '..', 'insert_training_test_data.sql');
    const sqlContent = fs.readFileSync(sqlPath, 'utf8');
    
    // 执行SQL语句
    console.log('正在执行SQL语句...');
    await connection.query(sqlContent);
    console.log('测试数据添加成功！');
    
    // 查询插入的数据
    const [rows] = await connection.query('SELECT * FROM saas_training_record');
    console.log('\n插入的测试数据：');
    console.table(rows);
    
  } catch (error) {
    console.error('操作失败:', error.message);
    console.log('\n请手动执行SQL脚本：');
    console.log(`insert_training_test_data.sql`);
  } finally {
    if (connection) {
      await connection.end();
    }
  }
}

// 运行脚本
addTestData().catch(console.error);
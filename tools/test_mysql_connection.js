import mysql from 'mysql2/promise';

async function testMysqlConnection() {
  console.log('开始测试MySQL连接...');
  
  try {
    // 测试模块导入是否成功
    console.log('mysql2模块导入成功！');
    
    // 尝试创建连接
    const connection = await mysql.createConnection({
      host: 'localhost',
      user: 'root',
      password: 'dianjisoft',
      database: 'ry-vue',
      port: 3306
    });
    
    console.log('成功连接到MySQL数据库！');
    
    // 执行简单查询测试
    const [rows] = await connection.execute('SELECT DATABASE() as db_name');
    console.log('当前数据库:', rows[0].db_name);
    
    // 关闭连接
    await connection.end();
    console.log('数据库连接已关闭');
    console.log('MySQL连接测试成功！');
    
  } catch (error) {
    console.error('MySQL连接测试失败:', error.message);
    process.exit(1);
  }
}

testMysqlConnection();
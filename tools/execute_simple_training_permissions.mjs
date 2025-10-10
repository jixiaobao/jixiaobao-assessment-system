import mysql from 'mysql2/promise';
import fs from 'fs';
import path from 'path';

// 数据库配置
const dbConfig = {
  host: 'localhost',
  user: 'root',
  password: 'dianjisoft', // 从application-druid.yml中获取的密码
  database: 'ry-vue', // 从application-druid.yml中获取的数据库名
  port: 3306
};

async function executeSqlScript() {
  let connection;
  try {
    // 读取SQL文件
    const sqlFilePath = path.join(process.cwd(), 'tools', 'simple_training_permissions.sql');
    const sqlScript = fs.readFileSync(sqlFilePath, 'utf8');
    
    // 连接数据库
    console.log('正在连接数据库...');
    connection = await mysql.createConnection(dbConfig);
    console.log('数据库连接成功！');
    
    // 执行SQL脚本
    console.log('开始执行权限SQL脚本...');
    
    // 移除注释并分割SQL语句
    const statements = sqlScript
      .split(';')
      .map(statement => {
        // 移除行注释
        return statement
          .split('\n')
          .filter(line => !line.trim().startsWith('--'))
          .join(' ')
          .trim();
      })
      .filter(statement => statement.length > 0);
    
    // 逐个执行SQL语句
    for (const statement of statements) {
      try {
        await connection.query(statement);
        console.log('SQL语句执行成功');
      } catch (err) {
        console.warn(`执行SQL语句时出错，但继续执行: ${err.message}`);
      }
    }
    
    console.log('权限SQL脚本执行完成！');
    console.log('提示：请重启服务并重新登录系统以应用新权限。');
  } catch (error) {
    console.error('执行过程中出现错误：', error.message);
  } finally {
    if (connection) {
      await connection.end();
      console.log('数据库连接已关闭。');
    }
  }
}

// 执行脚本
executeSqlScript();
import mysql from 'mysql2/promise';
import fs from 'fs';
import path from 'path';

// 读取配置文件
function readConfig() {
  try {
    const configPath = path.join(process.cwd(), 'ruoyi-admin', 'src', 'main', 'resources', 'application-druid.yml');
    const content = fs.readFileSync(configPath, 'utf8');
    
    // 简单解析YAML配置
    const urlMatch = content.match(/url: '(.*?)'/);
    const usernameMatch = content.match(/username: '(.*?)'/);
    const passwordMatch = content.match(/password: '(.*?)'/);
    
    if (urlMatch && usernameMatch && passwordMatch) {
      return {
        url: urlMatch[1],
        user: usernameMatch[1],
        password: passwordMatch[1]
      };
    }
    
    // 默认配置
    return {
      host: 'localhost',
      user: 'root',
      password: 'password',
      database: 'ry-vue'
    };
  } catch (error) {
    console.error('读取配置失败，使用默认配置:', error.message);
    return {
      host: 'localhost',
      user: 'root',
      password: 'password',
      database: 'ry-vue'
    };
  }
}

async function checkTrainingTable() {
  const config = readConfig();
  
  try {
    // 创建连接池
    const pool = mysql.createPool({
      host: config.host || config.url.split('/')[2].split(':')[0],
      user: config.user,
      password: config.password,
      database: config.database || config.url.split('/').pop(),
      waitForConnections: true,
      connectionLimit: 10,
      queueLimit: 0
    });

    // 获取连接
    const connection = await pool.getConnection();
    
    console.log('\n=== 检查培训记录表结构 ===');
    // 查询表结构
    const [columns] = await connection.execute(
      "SHOW COLUMNS FROM saas_training_record"
    );
    console.log('表结构:');
    columns.forEach(col => {
      console.log(`- ${col.Field}: ${col.Type} ${col.Null === 'NO' ? '(NOT NULL)' : ''}`);
    });

    console.log('\n=== 检查培训记录数据 ===');
    // 查询数据
    const [rows] = await connection.execute(
      "SELECT COUNT(*) as count FROM saas_training_record"
    );
    console.log(`总记录数: ${rows[0].count}`);

    if (rows[0].count > 0) {
      console.log('\n前5条记录:');
      const [dataRows] = await connection.execute(
        "SELECT * FROM saas_training_record LIMIT 5"
      );
      console.log(JSON.stringify(dataRows, null, 2));
    } else {
      console.log('\n提示: 表中没有数据，请先添加测试数据');
    }

    // 释放连接
    connection.release();
    await pool.end();
  } catch (error) {
    console.error('数据库连接失败:', error.message);
    console.log('尝试直接测试API响应...');
    
    // 如果数据库连接失败，提供API测试建议
    console.log('\n请尝试使用以下命令测试API响应:');
    console.log('curl -X GET http://localhost:8080/saas/training/list');
    console.log('\n或使用Postman测试API接口');
  }
}

checkTrainingTable().catch(console.error);
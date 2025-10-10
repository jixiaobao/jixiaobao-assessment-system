import mysql from 'mysql2/promise';

// 简单的数据库配置
const config = {
  host: 'localhost',
  user: 'root',
  password: 'password',
  database: 'ry-vue'
};

async function checkTrainingTable() {
  let connection;
  
  try {
    // 尝试连接数据库
    connection = await mysql.createConnection(config);
    console.log('数据库连接成功！');
    
    // 检查表是否存在
    const [tables] = await connection.query(
      "SHOW TABLES LIKE 'saas_training_record'"
    );
    
    if (tables.length === 0) {
      console.log('错误: 表 saas_training_record 不存在！');
      console.log('\n请执行以下SQL创建表：');
      console.log(`
CREATE TABLE saas_training_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL,
  training_time DATETIME,
  training_content TEXT,
  create_by VARCHAR(64),
  create_time DATETIME,
  PRIMARY KEY (id),
  INDEX idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;`);
      
      return;
    }
    
    // 检查表结构
    console.log('\n表 saas_training_record 存在，检查表结构：');
    const [columns] = await connection.query(
      "SHOW COLUMNS FROM saas_training_record"
    );
    
    console.log('表结构:');
    columns.forEach(col => {
      console.log(`- ${col.Field}: ${col.Type} ${col.Null === 'NO' ? '(NOT NULL)' : ''}`);
    });
    
    // 检查数据
    const [rows] = await connection.query(
      "SELECT COUNT(*) as count FROM saas_training_record"
    );
    console.log(`\n表中数据条数: ${rows[0].count}`);
    
    if (rows[0].count > 0) {
      console.log('\n前3条数据:');
      const [data] = await connection.query(
        "SELECT id, tenant_id, name, training_time FROM saas_training_record LIMIT 3"
      );
      console.table(data);
    }
    
  } catch (error) {
    console.error('数据库操作失败:', error.message);
    console.log('\n建议手动检查数据库连接和表结构。');
  } finally {
    if (connection) {
      await connection.end();
    }
  }
}

// 运行脚本
checkTrainingTable().catch(console.error);
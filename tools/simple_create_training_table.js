import mysql from 'mysql2/promise';

async function createTrainingTable() {
  console.log('开始创建培训记录表...');
  
  let connection;
  try {
    // 创建数据库连接
    connection = await mysql.createConnection({
      host: 'localhost',
      user: 'root',
      password: 'dianjisoft',
      database: 'ry-vue',
      port: 3306
    });
    
    console.log('成功连接到MySQL数据库！');
    
    // 创建表的SQL语句
    const createTableSql = `CREATE TABLE IF NOT EXISTS \`saas_training_record\` (
      \`id\` bigint(20) NOT NULL AUTO_INCREMENT,
      \`tenant_id\` bigint(20) NOT NULL COMMENT '租户ID',
      \`name\` varchar(50) NOT NULL COMMENT '姓名',
      \`training_time\` datetime NOT NULL COMMENT '培训时间',
      \`training_content\` varchar(500) NOT NULL COMMENT '培训内容',
      \`create_by\` varchar(64) DEFAULT '' COMMENT '创建者',
      \`create_time\` datetime DEFAULT NULL COMMENT '创建时间',
      \`update_by\` varchar(64) DEFAULT '' COMMENT '更新者',
      \`update_time\` datetime DEFAULT NULL COMMENT '更新时间',
      \`remark\` varchar(500) DEFAULT NULL COMMENT '备注',
      PRIMARY KEY (\`id\`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='saas培训记录表';`;
    
    // 执行创建表的SQL
    await connection.execute(createTableSql);
    console.log('表创建成功！');
    
    // 插入一些测试数据
    const insertTestDataSql = `
      INSERT INTO saas_training_record (tenant_id, name, training_time, training_content, create_by, create_time, update_by, update_time)
      VALUES 
      (1, '张三', '2024-01-15 10:00:00', '安全培训课程', 'admin', NOW(), 'admin', NOW()),
      (1, '李四', '2024-01-16 14:00:00', '产品知识培训', 'admin', NOW(), 'admin', NOW()),
      (1, '王五', '2024-01-17 09:30:00', '技术研讨会', 'admin', NOW(), 'admin', NOW())
      ON DUPLICATE KEY UPDATE update_time = NOW();
    `;
    
    await connection.execute(insertTestDataSql);
    console.log('测试数据插入成功！');
    
    // 验证表是否创建成功
    const [results] = await connection.execute('SELECT * FROM saas_training_record');
    console.log('验证查询结果: 表中有', results.length, '条记录');
    console.log('表结构验证成功！');
    
    // 添加索引
    const createIndexSql = `
      CREATE INDEX IF NOT EXISTS idx_tenant_created ON saas_training_record(tenant_id, create_time);
    `;
    await connection.execute(createIndexSql);
    console.log('索引创建成功！');
    
  } catch (error) {
    console.error('操作失败:', error.message);
    process.exit(1);
  } finally {
    if (connection) {
      await connection.end();
      console.log('已关闭数据库连接');
    }
  }
}

createTrainingTable();
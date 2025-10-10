import mysql from 'mysql2/promise';

// 数据库连接配置 - 使用从配置文件中获取的正确参数
const dbConfig = {
  host: 'localhost',
  user: 'root',
  password: 'dianjisoft',
  database: 'ry-vue',
  port: 3306
};

async function initTrainingDatabase() {
  let connection = null;
  
  try {
    console.log('[培训记录] 开始初始化数据库...');
    
    // 创建数据库连接
    connection = await mysql.createConnection(dbConfig);
    console.log('[培训记录] 数据库连接成功！');
    
    // 检查并创建表
    const createTableSql = `
      CREATE TABLE IF NOT EXISTS saas_training_record (
        id bigint NOT NULL AUTO_INCREMENT,
        tenant_id bigint NOT NULL COMMENT '租户ID',
        name varchar(50) NOT NULL COMMENT '姓名',
        training_time datetime NOT NULL COMMENT '培训时间',
        training_content varchar(500) NOT NULL COMMENT '培训内容',
        create_by varchar(64) DEFAULT '' COMMENT '创建者',
        create_time datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        update_by varchar(64) DEFAULT '' COMMENT '更新者',
        update_time datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
        remark varchar(500) DEFAULT NULL COMMENT '备注',
        PRIMARY KEY (id)
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='saas培训记录表';
    `;
    
    await connection.execute(createTableSql);
    console.log('[培训记录] 培训记录表创建/检查成功！');
    
    // 检查是否已有数据
    const [countResult] = await connection.execute('SELECT COUNT(*) as count FROM saas_training_record');
    const count = countResult[0].count;
    
    if (count === 0) {
      console.log('[培训记录] 开始插入测试数据...');
      
      // 准备测试数据
      const testData = [
        [1, '张三', '2024-01-15 10:00:00', '安全培训课程', 'admin', 'admin', '企业安全意识培训'],
        [1, '李四', '2024-01-16 14:00:00', '产品知识培训', 'admin', 'admin', '新产品功能培训'],
        [1, '王五', '2024-01-17 09:30:00', '技术研讨会', 'admin', 'admin', '技术架构讨论']
      ];
      
      // 批量插入数据
      const insertSql = `
        INSERT INTO saas_training_record 
        (tenant_id, name, training_time, training_content, create_by, update_by, remark)
        VALUES (?, ?, ?, ?, ?, ?, ?)
      `;
      
      for (const data of testData) {
        await connection.execute(insertSql, data);
      }
      
      console.log('[培训记录] 测试数据插入成功！共插入3条记录。');
    } else {
      console.log(`[培训记录] 培训记录表已有${count}条数据，跳过数据插入。`);
    }
    
    // 验证数据
    const [records] = await connection.execute('SELECT * FROM saas_training_record');
    console.log(`[培训记录] 验证成功！当前共有${records.length}条培训记录。`);
    console.log('[培训记录] 初始化完成！');
    
  } catch (error) {
    console.error('[培训记录] 初始化失败:', error.message);
    process.exit(1);
  } finally {
    // 关闭连接
    if (connection) {
      try {
        await connection.end();
        console.log('[培训记录] 数据库连接已关闭。');
      } catch (err) {
        console.error('[培训记录] 关闭连接失败:', err.message);
      }
    }
  }
}

// 执行初始化
initTrainingDatabase();
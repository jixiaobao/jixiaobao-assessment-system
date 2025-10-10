const mysql = require('mysql2');

console.log('开始创建培训记录表...');

// 创建数据库连接
const connection = mysql.createConnection({
  host: 'localhost',
  user: 'root',
  password: 'root',
  database: 'ry-vue',
  port: 3306
});

// 连接数据库
connection.connect((error) => {
  if (error) {
    console.error('连接失败:', error.message);
    process.exit(1);
  }
  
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
  connection.query(createTableSql, (error) => {
    if (error) {
      console.error('创建表失败:', error.message);
      connection.end();
      process.exit(1);
    }
    
    console.log('表创建成功！');
    
    // 插入一些测试数据
    const insertTestDataSql = `
      INSERT INTO saas_training_record (tenant_id, name, training_time, training_content, create_by, create_time, update_by, update_time, remark)
      VALUES 
      (1, '张三', '2024-01-15 10:00:00', '安全培训课程', 'admin', NOW(), 'admin', NOW(), '企业安全意识培训'),
      (1, '李四', '2024-01-16 14:00:00', '产品知识培训', 'admin', NOW(), 'admin', NOW(), '新产品功能培训'),
      (1, '王五', '2024-01-17 09:30:00', '技术研讨会', 'admin', NOW(), 'admin', NOW(), '技术架构讨论')
      ON DUPLICATE KEY UPDATE update_time = NOW();
    `;
    
    connection.query(insertTestDataSql, (error, results) => {
      if (error) {
        console.error('插入测试数据失败:', error.message);
      } else {
        console.log('测试数据插入成功！');
      }
      
      // 验证表是否创建成功
      connection.query('SELECT * FROM saas_training_record', (error, results) => {
        if (error) {
          console.error('验证查询失败:', error.message);
        } else {
          console.log('验证查询结果: 表中有', results.length, '条记录');
          console.log('表结构验证成功！');
        }
    
        // 关闭连接
        connection.end((error) => {
          if (error) {
            console.error('关闭连接失败:', error.message);
          } else {
            console.log('已关闭数据库连接');
          }
        });
      });
    });
  });
});
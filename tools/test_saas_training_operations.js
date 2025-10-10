// 测试saas_training_record表的基础操作：插入、查询、删除
const mysql = require('mysql2/promise');

// 连接配置
const config = {
  host: 'localhost',
  user: 'root',
  password: 'dianjisoft',
  database: 'ry-vue'
};

// 打印分隔线，增强可读性
function printSeparator() {
  console.log('\n' + '='.repeat(60) + '\n');
}

// 执行SQL操作并显示结果
async function testOperations() {
  let connection;
  
  try {
    // 1. 连接到数据库
    console.log('📋 连接到MySQL数据库...');
    console.log('配置信息:', {
      host: config.host,
      user: config.user,
      database: config.database,
      password: '******' // 隐藏密码
    });
    
    connection = await mysql.createConnection(config);
    console.log('✅ 数据库连接成功！');
    
    // 2. 先检查表的实际结构
    printSeparator();
    console.log('📋 检查表结构以确定正确的列名');
    const describeSql = `DESCRIBE saas_training_record`;
    const [columns] = await connection.execute(describeSql);
    console.log('✅ 表结构信息:');
    columns.forEach(col => {
      console.log(`  ${col.Field}: ${col.Type} ${col.Key === 'PRI' ? '(主键)' : ''}`);
    });
    
    // 3. 执行插入测试数据（使用正确的列名）
    printSeparator();
    console.log('📋 第1步：插入测试数据');
    // 根据表结构信息，使用正确的列名
    // 表中没有training_time，而是有start_time和end_time
    const insertSql = `INSERT INTO saas_training_record (tenant_id, name, description, start_time, end_time, status) 
                      VALUES (1001, '测试用户', '这是一个测试培训内容', NOW(), DATE_ADD(NOW(), INTERVAL 2 HOUR), 1)`;
    
    console.log('执行SQL:', insertSql);
    const [insertResult] = await connection.execute(insertSql);
    console.log('✅ 插入结果:', {
      affectedRows: insertResult.affectedRows,
      insertId: insertResult.insertId
    });
    
    // 4. 查询确认数据插入成功
    printSeparator();
    console.log('📋 第2步：查询确认数据插入成功');
    const selectSql = `SELECT * FROM saas_training_record WHERE tenant_id = 1001 AND name = '测试用户'`;
    
    console.log('执行SQL:', selectSql);
    const [rows] = await connection.execute(selectSql);
    console.log(`✅ 查询到 ${rows.length} 条记录`);
    if (rows.length > 0) {
      console.log('查询结果:');
      rows.forEach((row, index) => {
        console.log(`  记录 ${index + 1}:`);
        // 打印所有可用的列
        Object.keys(row).forEach(key => {
          console.log(`    ${key}: ${row[key]}`);
        });
      });
    }
    
    // 5. 删除测试数据
    printSeparator();
    console.log('📋 第3步：删除测试数据');
    const deleteSql = `DELETE FROM saas_training_record WHERE tenant_id = 1001 AND name = '测试用户'`;
    
    console.log('执行SQL:', deleteSql);
    const [deleteResult] = await connection.execute(deleteSql);
    console.log('✅ 删除结果:', {
      affectedRows: deleteResult.affectedRows
    });
    
    // 6. 验证数据已删除
    printSeparator();
    console.log('📋 验证数据已删除');
    const verifySql = `SELECT COUNT(*) as count FROM saas_training_record WHERE tenant_id = 1001 AND name = '测试用户'`;
    const [verifyResult] = await connection.execute(verifySql);
    console.log(`✅ 验证结果：表中符合条件的记录数 = ${verifyResult[0].count}`);
    
    printSeparator();
    console.log('🎉 测试完成！所有操作执行成功！');
    
  } catch (error) {
    console.error('❌ 操作失败:', error.message);
    console.error('错误详情:', {
      code: error.code,
      errno: error.errno,
      sqlState: error.sqlState
    });
  } finally {
    // 关闭数据库连接
    if (connection) {
      await connection.end();
      console.log('✅ 数据库连接已关闭');
    }
  }
}

// 运行测试
testOperations();
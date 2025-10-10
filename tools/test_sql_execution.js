import mysql from 'mysql2/promise';

async function testSqlExecution() {
  console.log('开始测试SQL语句执行...');
  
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
    
    // 测试1：查询数据库中的所有表
    console.log('\n测试1: 查询数据库中的表列表');
    const [tables] = await connection.execute(
      "SHOW TABLES LIKE 'saas%';"
    );
    console.log('找到的SaaS相关表:', tables.length, '个');
    tables.forEach((table, index) => {
      console.log(`${index + 1}.`, Object.values(table)[0]);
    });
    
    // 测试2：执行一个简单的SELECT查询
    console.log('\n测试2: 执行简单查询');
    const [databases] = await connection.execute('SELECT DATABASE() as db_name, VERSION() as mysql_version');
    console.log('数据库信息:', databases[0]);
    
    // 测试3：尝试创建一个临时表
    console.log('\n测试3: 创建临时表');
    await connection.execute(`
      CREATE TEMPORARY TABLE IF NOT EXISTS temp_test (
        id INT,
        name VARCHAR(50)
      )
    `);
    console.log('临时表创建成功！');
    
    // 测试4：插入数据
    console.log('\n测试4: 插入测试数据');
    await connection.execute(
      'INSERT INTO temp_test (id, name) VALUES (1, ?)',
      ['测试数据']
    );
    console.log('数据插入成功！');
    
    // 测试5：查询插入的数据
    console.log('\n测试5: 查询插入的数据');
    const [data] = await connection.execute('SELECT * FROM temp_test');
    console.log('查询结果:', data);
    
    // 关闭连接
    await connection.end();
    console.log('\n数据库连接已关闭');
    console.log('SQL语句执行测试成功完成！');
    
  } catch (error) {
    console.error('SQL执行测试失败:', error.message);
    process.exit(1);
  }
}

testSqlExecution();
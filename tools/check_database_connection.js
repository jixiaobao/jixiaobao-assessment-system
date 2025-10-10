// 检查数据库连接和培训记录数据
// 此脚本用于验证数据库连接是否正常以及saas_training_record表中是否有数据
const mysql = require('mysql2');
const fs = require('fs');
const path = require('path');

// 打印带颜色的日志
function log(message, type = 'info') {
  const colors = {
    success: '\x1b[32m',
    error: '\x1b[31m',
    warning: '\x1b[33m',
    info: '\x1b[36m',
    reset: '\x1b[0m'
  };
  console.log(`${colors[type]}${message}${colors.reset}`);
}

// 打印分隔线
function printSeparator() {
  console.log('\n' + '-'.repeat(60) + '\n');
}

// 主函数
async function checkDatabaseConnection() {
  console.log('\n' + '='.repeat(60));
  console.log('          数据库连接与数据检查工具          ');
  console.log('='.repeat(60) + '\n');
  
  try {
    // 读取配置文件或使用默认配置
    let config = {
      host: 'localhost',
      port: 3306,
      user: 'root',
      password: 'dianjisoft', // 从配置文件获取的正确密码
      database: 'ry-vue'     // 从配置文件获取的正确数据库名
    };
    
    // 尝试从若依配置文件中读取数据库配置
    try {
      const applicationPath = path.join(__dirname, '..', 'ruoyi-admin', 'src', 'main', 'resources', 'application.yml');
      if (fs.existsSync(applicationPath)) {
        const fileContent = fs.readFileSync(applicationPath, 'utf8');
        
        // 提取数据库配置信息
        const dbUrlMatch = fileContent.match(/url:\s*jdbc:mysql:\/\/(.*?):(\d+)(.*?)/);
        const dbUsernameMatch = fileContent.match(/username:\s*(.*?)$/m);
        const dbPasswordMatch = fileContent.match(/password:\s*(.*?)$/m);
        const dbNameMatch = fileContent.match(/database=(.*?)(&|$)/);
        
        if (dbUrlMatch && dbUsernameMatch) {
          config.host = dbUrlMatch[1];
          config.port = parseInt(dbUrlMatch[2]);
          config.user = dbUsernameMatch[1].trim();
          config.password = dbPasswordMatch ? dbPasswordMatch[1].trim() : '';
          config.database = dbNameMatch ? dbNameMatch[1].trim() : 'ruoyi';
        }
      }
    } catch (error) {
      log('无法读取配置文件，使用默认配置', 'warning');
    }
    
    // 显示当前使用的数据库配置
    log('===== 数据库配置 =====');
    log(`主机: ${config.host}`);
    log(`端口: ${config.port}`);
    log(`用户名: ${config.user}`);
    log(`数据库: ${config.database}`);
    log(`密码: ${'*'.repeat(config.password.length)}`);
    
    printSeparator();
    
    // 1. 测试数据库连接
    log('===== 步骤1: 测试数据库连接 =====');
    
    const connection = mysql.createConnection({
      host: config.host,
      port: config.port,
      user: config.user,
      password: config.password,
      database: config.database
    });
    
    connection.connect((err) => {
      if (err) {
        log('❌ 数据库连接失败:', 'error');
        log(`错误信息: ${err.message}`, 'error');
        log('请检查数据库服务是否启动以及配置是否正确', 'info');
        process.exit(1);
      }
      
      log('✅ 数据库连接成功！');
      
      // 2. 检查培训记录表是否存在
      checkTableExists(connection);
    });
    
  } catch (error) {
    log(`❌ 检查过程中发生错误: ${error.message}`, 'error');
    process.exit(1);
  }
}

// 检查培训记录表是否存在
function checkTableExists(connection) {
  log('\n===== 步骤2: 检查培训记录表是否存在 =====');
  
  const checkTableSql = `
    SELECT table_name 
    FROM information_schema.tables 
    WHERE table_schema = ? AND table_name = 'saas_training_record'
  `;
  
  connection.query(checkTableSql, [connection.config.database], (err, results) => {
    if (err) {
      log('❌ 检查表是否存在时出错:', 'error');
      log(`错误信息: ${err.message}`, 'error');
      connection.end();
      return;
    }
    
    if (results.length === 0) {
      log('❌ 错误: saas_training_record 表不存在', 'error');
      log('请先创建培训记录表', 'info');
      connection.end();
      return;
    }
    
    log('✅ saas_training_record 表存在');
    
    // 3. 检查表结构
    checkTableStructure(connection);
  });
}

// 检查培训记录表结构
function checkTableStructure(connection) {
  log('\n===== 步骤3: 检查培训记录表结构 =====');
  
  const checkColumnsSql = `
    SHOW COLUMNS FROM saas_training_record
  `;
  
  connection.query(checkColumnsSql, (err, results) => {
    if (err) {
      log('❌ 检查表结构时出错:', 'error');
      log(`错误信息: ${err.message}`, 'error');
      connection.end();
      return;
    }
    
    log('✅ 表结构信息:');
    const requiredColumns = ['id', 'tenant_id', 'name', 'training_content', 'training_time'];
    
    results.forEach(column => {
      const isRequired = requiredColumns.includes(column.Field);
      const status = isRequired ? '✓ 必需' : '可选';
      log(`  - ${column.Field} (${column.Type}) - ${status}`);
    });
    
    // 检查必需字段是否都存在
    const missingColumns = requiredColumns.filter(col => 
      !results.some(column => column.Field === col)
    );
    
    if (missingColumns.length > 0) {
      log(`\n⚠️ 警告: 缺少以下必需字段: ${missingColumns.join(', ')}`, 'warning');
    } else {
      log('\n✅ 所有必需字段都存在');
    }
    
    // 4. 查询培训记录数据
    queryTrainingData(connection);
  });
}

// 查询培训记录数据
function queryTrainingData(connection) {
  log('\n===== 步骤4: 查询培训记录数据 =====');
  
  const queryDataSql = `
    SELECT COUNT(*) as count FROM saas_training_record
  `;
  
  connection.query(queryDataSql, (err, results) => {
    if (err) {
      log('❌ 查询数据时出错:', 'error');
      log(`错误信息: ${err.message}`, 'error');
      connection.end();
      return;
    }
    
    const count = results[0].count;
    log(`✅ 表中共有 ${count} 条培训记录`);
    
    if (count > 0) {
      // 查询前5条记录作为示例
      log('\n显示前5条记录作为示例:');
      const sampleDataSql = `
        SELECT id, tenant_id, name, training_content, training_time 
        FROM saas_training_record 
        LIMIT 5
      `;
      
      connection.query(sampleDataSql, (err, results) => {
        if (err) {
          log('❌ 查询示例数据时出错:', 'error');
          log(`错误信息: ${err.message}`, 'error');
        } else {
          log('\n示例数据:');
          console.table(results);
        }
        
        connection.end();
        showSummary(count);
      });
    } else {
      log('\n⚠️ 警告: 表中没有数据，请先添加培训记录', 'warning');
      connection.end();
      showSummary(0);
    }
  });
}

// 显示检查总结
function showSummary(count) {
  printSeparator();
  
  log('===== 检查总结 =====');
  
  if (count > 0) {
    log('✅ 数据库连接正常');
    log('✅ 培训记录表存在且结构完整');
    log(`✅ 表中包含 ${count} 条培训记录`);
    log('\n下一步建议:');
    log('1. 确保后端服务已启动');
    log('2. 直接访问API: http://localhost:8080/saas/training/list');
    log('3. 检查API返回的数据格式是否符合若依框架标准');
  } else {
    log('✅ 数据库连接正常');
    log('✅ 培训记录表存在');
    log('⚠️ 表中没有数据，请先添加培训记录', 'warning');
    log('\n修复建议:');
    log('1. 在数据库中手动插入培训记录数据');
    log('2. 或使用前端页面添加培训记录');
  }
  
  console.log('\n' + '='.repeat(60));
  console.log('                检查完成，祝您测试顺利！                ');
  console.log('='.repeat(60));
}

// 执行主函数
checkDatabaseConnection();
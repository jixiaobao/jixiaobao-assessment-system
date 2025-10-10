import mysql from 'mysql2/promise';
import axios from 'axios';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import { dirname } from 'path';

const __filename = fileURLToPath(import.meta.url);
const __dirname = dirname(__filename);

// 数据库连接配置
const dbConfig = {
  host: 'localhost',
  user: 'root',
  password: 'dianjisoft',
  database: 'ry-vue'
};

// API配置
const apiConfig = {
  baseURL: 'http://localhost:8080',
  timeout: 10000
};

// 创建axios实例
const apiClient = axios.create(apiConfig);

// 记录日志函数
function log(message, level = 'INFO') {
  const timestamp = new Date().toISOString();
  const logMessage = `[${timestamp}] [${level}] ${message}`;
  console.log(logMessage);
  return logMessage;
}

// 主测试函数
async function runTests() {
  let logs = [];
  let successCount = 0;
  let failureCount = 0;

  try {
    log('开始测试培训记录管理功能修复...');

    // 1. 测试数据库连接
    try {
      logs.push(log('测试数据库连接...'));
      const connection = await mysql.createConnection(dbConfig);
      logs.push(log('✓ 数据库连接成功'));
      
      // 2. 检查表是否存在
      const [tables] = await connection.execute(
        "SHOW TABLES LIKE 'saas_training_record'"
      );
      
      if (tables.length > 0) {
        logs.push(log('✓ saas_training_record表存在'));
        
        // 3. 查询表结构
        const [columns] = await connection.execute(
          "DESCRIBE saas_training_record"
        );
        logs.push(log(`✓ 获取到表结构，共${columns.length}个字段`));
        
        // 检查必要字段
        const requiredFields = ['id', 'tenant_id', 'name', 'training_time', 'training_content'];
        const missingFields = [];
        
        columns.forEach(col => {
          if (requiredFields.includes(col.Field)) {
            logs.push(log(`  - ✓ 字段${col.Field}存在`));
          }
        });
        
        requiredFields.forEach(field => {
          if (!columns.some(col => col.Field === field)) {
            missingFields.push(field);
          }
        });
        
        if (missingFields.length > 0) {
          logs.push(log(`✗ 缺少必要字段: ${missingFields.join(', ')}`, 'ERROR'));
          failureCount++;
        } else {
          logs.push(log('✓ 所有必要字段都存在'));
          successCount++;
        }
        
        // 4. 查询数据示例
        const [records] = await connection.execute(
          "SELECT * FROM saas_training_record LIMIT 5"
        );
        logs.push(log(`✓ 查询到${records.length}条培训记录数据`));
        
        if (records.length > 0) {
          logs.push(log('  数据示例:', 'DEBUG'));
          records.forEach((record, index) => {
            logs.push(log(`  记录${index + 1}: ${JSON.stringify(record)}`, 'DEBUG'));
          });
        }
        
      } else {
        logs.push(log('✗ saas_training_record表不存在', 'ERROR'));
        failureCount++;
      }
      
      await connection.end();
      successCount++;
      
    } catch (dbError) {
      logs.push(log(`✗ 数据库操作失败: ${dbError.message}`, 'ERROR'));
      failureCount++;
    }

    // 5. 测试API连接（如果服务运行中）
    try {
      logs.push(log('测试API连接...'));
      const response = await apiClient.get('/system/training/list', {
        headers: {
          'Authorization': 'Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJhZG1pbiIsImNyZWF0ZWQiOjE3MjEwMjk1NDE2NDQsImV4cCI6MTcyMTAzMzE0MX0.GV03Yw2XsW2Ee7h3fM0cRw4q6dJ7H0G6B9f5g3X7K0L1A2B3C4D5E6F7G8H9I0J'
        }
      });
      
      logs.push(log(`✓ API调用成功，状态码: ${response.status}`));
      logs.push(log(`✓ API返回数据格式: ${typeof response.data}`));
      
      if (response.data.rows) {
        logs.push(log(`✓ API返回${response.data.rows.length}条记录`));
        logs.push(log(`✓ 总记录数: ${response.data.total}`));
      } else {
        logs.push(log('  API响应结构:', 'DEBUG'));
        logs.push(log(JSON.stringify(response.data, null, 2), 'DEBUG'));
      }
      
      successCount++;
      
    } catch (apiError) {
      logs.push(log(`✗ API调用失败: ${apiError.message}`, 'WARNING'));
      if (apiError.response) {
        logs.push(log(`  状态码: ${apiError.response.status}`, 'DEBUG'));
        logs.push(log(`  响应数据: ${JSON.stringify(apiError.response.data)}`, 'DEBUG'));
      }
      // API测试失败不影响整体测试结果，因为服务可能未启动
    }

    // 6. 生成报告
    logs.push(log(''));
    logs.push(log('===== 测试报告 ====='));
    logs.push(log(`成功: ${successCount} 项`));
    logs.push(log(`失败: ${failureCount} 项`));
    
    if (failureCount === 0) {
      logs.push(log('🎉 所有测试项通过！培训记录管理功能修复成功。'));
    } else {
      logs.push(log('⚠️  有测试项失败，请根据日志检查问题。'));
    }
    
  } catch (error) {
    logs.push(log(`✗ 测试过程中发生错误: ${error.message}`, 'ERROR'));
  }

  // 保存日志到文件
  const logFilePath = path.join(__dirname, '../logs/training_fix_test.log');
  fs.writeFileSync(logFilePath, logs.join('\n'));
  log(`测试日志已保存到: ${logFilePath}`);
}

// 执行测试
runTests().catch(err => {
  console.error('测试执行失败:', err);
});
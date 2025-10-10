// 租户性能综合验证脚本
// 验证内容：
// 1. 查询响应时间符合预期
// 2. 大租户查询不影响小租户
// 3. 查询性能可监控

import http from 'http';
import mysql from 'mysql2/promise';

// 数据库配置
const dbConfig = {
  host: 'localhost',
  port: 3306,
  user: 'root',
  password: 'dianjisoft',
  database: 'ry-vue'
};

// API配置
const API_CONFIG = {
  hostname: 'localhost',
  port: 8080
};

// 性能基准
const PERFORMANCE_THRESHOLDS = {
  maxResponseTime: 1000, // 最大响应时间(ms)
  acceptableLoadImpact: 1.5 // 可接受的负载影响倍数
};

// 测试租户ID
const TENANTS = {
  small: 1001,
  large: 1002
};

// 测试ID（用于数据标识）
const testId = Date.now();
const timeStr = new Date().toISOString().replace('Z', '').replace('T', ' ');

// 响应时间测试函数
async function testResponseTime(tenantId, testName) {
  console.log(`\n📊 ${testName} - 响应时间测试 (租户ID: ${tenantId})`);
  
  return new Promise((resolve) => {
    const startTime = Date.now();
    
    const options = {
      ...API_CONFIG,
      path: `/saas/training/list?tenantId=${tenantId}`,
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer test-token' // 假设的token
      }
    };

    const req = http.request(options, (res) => {
      let data = '';
      
      res.on('data', (chunk) => {
        data += chunk;
      });

      res.on('end', () => {
        const endTime = Date.now();
        const responseTime = endTime - startTime;
        
        try {
          const jsonData = JSON.parse(data);
          console.log(`  ✅ 状态码: ${res.statusCode}`);
          console.log(`  ⏱️  响应时间: ${responseTime}ms`);
          console.log(`  📋 返回记录数: ${jsonData.rows ? jsonData.rows.length : 0}`);
          
          const performanceAcceptable = responseTime < PERFORMANCE_THRESHOLDS.maxResponseTime;
          console.log(`  📈 性能验收: ${performanceAcceptable ? '通过' : '未通过'}`);
          
          resolve({
            success: true,
            responseTime,
            acceptable: performanceAcceptable,
            recordCount: jsonData.rows ? jsonData.rows.length : 0
          });
        } catch (error) {
          console.log(`  ❌ 响应解析失败: ${error.message}`);
          resolve({
            success: false,
            responseTime,
            acceptable: false
          });
        }
      });
    });

    req.on('error', (error) => {
      const endTime = Date.now();
      const responseTime = endTime - startTime;
      console.log(`  ❌ 请求失败: ${error.message}`);
      resolve({
        success: false,
        responseTime,
        acceptable: false,
        error: error.message
      });
    });

    req.end();
  });
}

// 租户隔离性测试
async function testTenantIsolation() {
  console.log('\n🔒 租户隔离性测试');
  
  let connection = null;
  try {
    // 建立数据库连接
    connection = await mysql.createConnection(dbConfig);
    
    // 清理之前的测试数据
    await connection.execute(
      'DELETE FROM saas_training_record WHERE name LIKE ?', 
      [`%性能测试_${testId}%`]
    );
    
    // 为小租户插入少量数据
    const smallTenantCount = 10;
    for (let i = 0; i < smallTenantCount; i++) {
      await connection.execute(
        'INSERT INTO saas_training_record (name, tenant_id, create_by, create_time) VALUES (?, ?, ?, ?)',
        [`性能测试_${testId}_小租户_${i}`, TENANTS.small, 'system', timeStr]
      );
    }
    console.log(`  ✅ 小租户数据插入成功: ${smallTenantCount}条`);
    
    // 为大租户插入大量数据
    const largeTenantCount = 1000;
    for (let i = 0; i < largeTenantCount; i++) {
      await connection.execute(
        'INSERT INTO saas_training_record (name, tenant_id, create_by, create_time) VALUES (?, ?, ?, ?)',
        [`性能测试_${testId}_大租户_${i}`, TENANTS.large, 'system', timeStr]
      );
    }
    console.log(`  ✅ 大租户数据插入成功: ${largeTenantCount}条`);
    
    // 测试小租户在无负载情况下的响应时间
    const smallTenantBaseline = await testResponseTime(TENANTS.small, '小租户基准测试');
    
    // 同时进行大租户查询（模拟负载）和小租户查询
    console.log('\n⚡ 模拟多租户并发查询...');
    
    // 创建大租户并发查询
    const largeTenantQueryPromise = new Promise((resolve) => {
      setTimeout(async () => {
        const result = await testResponseTime(TENANTS.large, '大租户高负载查询');
        resolve(result);
      }, 100);
    });
    
    // 立即执行小租户查询（模拟受影响情况）
    const smallTenantUnderLoad = await testResponseTime(TENANTS.small, '小租户受负载影响测试');
    const largeTenantResult = await largeTenantQueryPromise;
    
    // 计算影响比率
    const impactRatio = smallTenantBaseline.responseTime > 0 
      ? smallTenantUnderLoad.responseTime / smallTenantBaseline.responseTime 
      : 1;
    
    console.log('\n📊 隔离性测试结果分析:');
    console.log(`  ⏱️  小租户基准响应时间: ${smallTenantBaseline.responseTime}ms`);
    console.log(`  ⏱️  小租户负载下响应时间: ${smallTenantUnderLoad.responseTime}ms`);
    console.log(`  📈 性能影响比率: ${impactRatio.toFixed(2)}x`);
    
    const isolationPassed = impactRatio < PERFORMANCE_THRESHOLDS.acceptableLoadImpact;
    console.log(`  🔒 租户隔离性验收: ${isolationPassed ? '通过' : '未通过'}`);
    
    if (!isolationPassed) {
      console.log('  ⚠️  建议: 检查数据库连接池配置、添加索引或优化查询');
    }
    
    return {
      passed: isolationPassed,
      impactRatio,
      baselineResponseTime: smallTenantBaseline.responseTime,
      underLoadResponseTime: smallTenantUnderLoad.responseTime
    };
    
  } catch (error) {
    console.error(`\n❌ 隔离性测试失败: ${error.message}`);
    return {
      passed: false,
      error: error.message
    };
  } finally {
    // 清理测试数据
    if (connection) {
      try {
        await connection.execute(
          'DELETE FROM saas_training_record WHERE name LIKE ?', 
          [`%性能测试_${testId}%`]
        );
        console.log('\n🧹 测试数据清理完成');
        await connection.end();
      } catch (err) {
        console.error('清理数据失败:', err.message);
      }
    }
  }
}

// 性能监控验证
async function testPerformanceMonitoring() {
  console.log('\n📊 性能监控验证');
  
  // 检查是否存在性能监控相关的表
  let connection = null;
  try {
    connection = await mysql.createConnection(dbConfig);
    
    // 检查慢查询日志表
    const [slowQueryTables] = await connection.execute(
      "SHOW TABLES LIKE '%_slow_query%' OR SHOW TABLES LIKE '%_performance%'"
    );
    
    console.log('\n📋 性能监控表检查:');
    if (slowQueryTables.length > 0) {
      console.log('  ✅ 检测到性能监控相关表:');
      slowQueryTables.forEach(table => {
        const tableName = Object.values(table)[0];
        console.log(`    - ${tableName}`);
      });
      
      // 验证是否能查询到性能数据
      const firstTable = Object.values(slowQueryTables[0])[0];
      const [monitoringData] = await connection.execute(`SELECT * FROM ${firstTable} LIMIT 5`);
      
      if (monitoringData.length > 0) {
        console.log('  ✅ 监控表中有数据记录');
        console.log('  📈 监控数据示例:');
        console.log(`    - 字段: ${Object.keys(monitoringData[0]).join(', ')}`);
        console.log(`    - 记录数: ${monitoringData.length}`);
      } else {
        console.log('  ⚠️  监控表中暂无数据记录');
      }
      
      return {
        passed: true,
        tables: slowQueryTables.map(table => Object.values(table)[0])
      };
    } else {
      console.log('  ❌ 未检测到性能监控相关表');
      return {
        passed: false,
        message: '未找到性能监控表'
      };
    }
    
  } catch (error) {
    console.error(`\n❌ 监控验证失败: ${error.message}`);
    return {
      passed: false,
      error: error.message
    };
  } finally {
    if (connection) {
      await connection.end();
    }
  }
}

// 主验证函数
async function runFullVerification() {
  console.log('🚀 开始租户性能综合验证');
  console.log(`📅 测试时间: ${new Date().toLocaleString()}`);
  
  // 1. 检查服务器状态
  console.log('\n🔍 检查服务器状态...');
  const serverStatus = await new Promise((resolve) => {
    const options = {
      ...API_CONFIG,
      path: '/saas/tenant/info',
      method: 'GET'
    };
    
    const req = http.request(options, (res) => {
      resolve({ running: true, statusCode: res.statusCode });
    });
    
    req.on('error', () => {
      resolve({ running: false });
    });
    
    req.setTimeout(3000, () => {
      resolve({ running: false });
    });
    
    req.end();
  });
  
  if (!serverStatus.running) {
    console.log('❌ 服务器未运行，请先启动服务');
    return;
  }
  
  console.log(`✅ 服务器正在运行 (状态码: ${serverStatus.statusCode})`);
  
  // 2. 运行各项测试
  const testResults = {
    responseTime: await testResponseTime(TENANTS.small, '标准响应时间测试'),
    tenantIsolation: await testTenantIsolation(),
    performanceMonitoring: await testPerformanceMonitoring()
  };
  
  // 3. 生成综合报告
  console.log('\n\n🏆 租户性能验证综合报告');
  console.log('==========================');
  
  // 响应时间验证结果
  console.log('\n📋 1. 查询响应时间验证:');
  if (testResults.responseTime.acceptable) {
    console.log(`  ✅ 通过 - 响应时间 ${testResults.responseTime.responseTime}ms < ${PERFORMANCE_THRESHOLDS.maxResponseTime}ms`);
  } else {
    console.log(`  ❌ 未通过 - 响应时间 ${testResults.responseTime.responseTime}ms >= ${PERFORMANCE_THRESHOLDS.maxResponseTime}ms`);
  }
  
  // 租户隔离性验证结果
  console.log('\n📋 2. 大租户查询不影响小租户验证:');
  if (testResults.tenantIsolation.passed) {
    console.log(`  ✅ 通过 - 性能影响比率 ${testResults.tenantIsolation.impactRatio.toFixed(2)}x < ${PERFORMANCE_THRESHOLDS.acceptableLoadImpact}x`);
  } else {
    console.log(`  ❌ 未通过 - ${testResults.tenantIsolation.error || '大租户查询影响了小租户性能'}`);
  }
  
  // 性能监控验证结果
  console.log('\n📋 3. 查询性能可监控验证:');
  if (testResults.performanceMonitoring.passed) {
    console.log('  ✅ 通过 - 系统具备性能监控能力');
  } else {
    console.log(`  ❌ 未通过 - ${testResults.performanceMonitoring.message || testResults.performanceMonitoring.error}`);
  }
  
  // 总结
  const allPassed = testResults.responseTime.acceptable && 
                   testResults.tenantIsolation.passed && 
                   testResults.performanceMonitoring.passed;
  
  console.log('\n\n📊 总体验证结果:');
  console.log('==========================');
  if (allPassed) {
    console.log('🎉 全部验证通过！系统满足性能要求。');
  } else {
    console.log('⚠️  部分验证未通过，请查看详细报告进行优化。');
  }
  
  console.log('\n🏁 验证完成');
}

// 运行验证
runFullVerification().catch(err => {
  console.error('❌ 验证过程发生错误:', err);
});
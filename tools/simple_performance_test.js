// 简化版性能测试脚本
// 目标：测试基础API连接和响应

import * as http from 'http';
import * as fs from 'fs';
import * as path from 'path';

// 配置
const config = {
  baseUrl: 'http://localhost:8080',
  testEndpoints: [
    '/saas/training/record/list?tenantId=tenant_1',
    '/saas/tenant/info',
    '/actuator/health'
  ],
  maxRetries: 3
};

console.log('🚀 开始简化版性能测试');
console.log(`🔍 测试基础URL: ${config.baseUrl}`);
console.log('=======================================');

// 发送HTTP请求函数
async function sendRequest(endpoint) {
  return new Promise((resolve) => {
    const url = new URL(config.baseUrl + endpoint);
    const options = {
      hostname: url.hostname,
      port: url.port || 8080,
      path: url.pathname + url.search,
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      }
    };

    console.log(`📡 测试端点: ${endpoint}`);
    const startTime = Date.now();
    
    const req = http.request(options, (res) => {
      let data = '';
      
      res.on('data', (chunk) => {
        data += chunk;
      });
      
      res.on('end', () => {
        const responseTime = Date.now() - startTime;
        console.log(`✅ 响应状态码: ${res.statusCode}, 响应时间: ${responseTime}ms`);
        
        try {
          const jsonData = JSON.parse(data);
          resolve({
            success: true,
            statusCode: res.statusCode,
            responseTime,
            data: jsonData
          });
        } catch (e) {
          resolve({
            success: true,
            statusCode: res.statusCode,
            responseTime,
            data: data.slice(0, 100) + '...' // 只显示部分非JSON响应
          });
        }
      });
    });
    
    req.on('error', (error) => {
      const responseTime = Date.now() - startTime;
      console.error(`❌ 请求失败: ${error.message}`);
      resolve({
        success: false,
        error: error.message,
        responseTime
      });
    });
    
    req.setTimeout(5000);
    req.end();
  });
}

// 执行测试
async function runTest() {
  const results = [];
  
  for (const endpoint of config.testEndpoints) {
    let success = false;
    let attempts = 0;
    let lastResult = null;
    
    while (!success && attempts < config.maxRetries) {
      attempts++;
      console.log(`  尝试 ${attempts}/${config.maxRetries}`);
      lastResult = await sendRequest(endpoint);
      success = lastResult.success;
      
      if (!success && attempts < config.maxRetries) {
        console.log('  ⏱️  等待1秒后重试...');
        await new Promise(resolve => setTimeout(resolve, 1000));
      }
    }
    
    results.push({
      endpoint,
      attempts,
      success,
      ...lastResult
    });
    console.log('-------------------------------');
  }
  
  // 生成简单报告
  console.log('\n📊 测试报告');
  console.log('=======================================');
  console.log(`总测试端点: ${results.length}`);
  console.log(`成功端点: ${results.filter(r => r.success).length}`);
  console.log(`失败端点: ${results.filter(r => !r.success).length}`);
  
  results.forEach(result => {
    console.log(`\n端点: ${result.endpoint}`);
    console.log(`  状态: ${result.success ? '✅ 成功' : '❌ 失败'}`);
    console.log(`  尝试次数: ${result.attempts}/${config.maxRetries}`);
    if (result.statusCode) {
      console.log(`  状态码: ${result.statusCode}`);
    }
    if (result.responseTime) {
      console.log(`  响应时间: ${result.responseTime}ms`);
    }
    if (!result.success && result.error) {
      console.log(`  错误: ${result.error}`);
    }
  });
  
  // 保存结果到文件
  const report = {
    timestamp: new Date().toISOString(),
    config,
    results
  };
  
  fs.writeFileSync(
    `simple_test_${Date.now()}.json`,
    JSON.stringify(report, null, 2)
  );
  
  console.log('\n✅ 测试完成！结果已保存到 simple_test_*.json');
}

// 运行测试
runTest().catch(console.error);
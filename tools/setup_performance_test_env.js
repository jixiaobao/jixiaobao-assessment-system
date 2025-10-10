// 性能测试环境配置脚本
// 功能：安装必要的依赖包，配置测试环境，并启动性能测试

import { execSync, exec } from 'child_process';
import * as fs from 'fs';
import * as path from 'path';
import * as http from 'http';

// ES模块中获取当前目录的方法
const __filename = new URL(import.meta.url).pathname;
// 修复Windows路径问题
const normalizedPath = __filename.startsWith('/') ? __filename.slice(1) : __filename;
const __dirname = path.dirname(normalizedPath);

console.log('🚀 开始配置多租户性能测试环境...');
console.log('==========================================');

// 检查Node.js版本
function checkNodeVersion() {
  console.log('🔍 检查Node.js版本...');
  try {
    const version = execSync('node -v').toString().trim();
    console.log(`✅ Node.js版本: ${version}`);
    return true;
  } catch (error) {
    console.error('❌ 未找到Node.js，请先安装Node.js 12.0+');
    return false;
  }
}

// 安装必要的依赖包
function installDependencies() {
  console.log('\n📦 安装必要的依赖包...');
  
  const packageJson = {
    "name": "multi-tenant-performance-test",
    "version": "1.0.0",
    "description": "多租户系统性能测试工具",
    "main": "comprehensive_multi_tenant_performance_test.js",
    "scripts": {
      "test": "node comprehensive_multi_tenant_performance_test.js",
      "setup": "node setup_performance_test_env.js"
    },
    "dependencies": {
      "http": "^0.0.1-security",
      "mysql2": "^2.3.3",
      "fs": "^0.0.1-security",
      "path": "^0.12.7"
    }
  };
  
  try {
    // 创建package.json文件
    fs.writeFileSync(path.join(__dirname, 'package.json'), JSON.stringify(packageJson, null, 2));
    console.log('✅ 创建了package.json文件');
    
    // 安装依赖
    console.log('⏳ 正在安装npm依赖包...');
    execSync('npm install', { cwd: __dirname, stdio: 'inherit' });
    console.log('✅ npm依赖包安装完成');
    return true;
  } catch (error) {
    console.error('❌ 安装依赖包失败:', error.message);
    return false;
  }
}

// 检查并创建配置文件
function setupConfigFile() {
  console.log('\n⚙️ 设置性能测试配置文件...');
  
  const configPath = path.join(__dirname, 'performance_test_config.json');
  
  if (fs.existsSync(configPath)) {
    console.log('✅ 配置文件已存在');
    const config = JSON.parse(fs.readFileSync(configPath, 'utf8'));
    return config;
  } else {
    console.log('📝 创建默认配置文件...');
    const defaultConfig = {
      "environment": {
        "baseUrl": "http://localhost:8080",
        "dbConfig": {
          "host": "localhost",
          "port": 3306,
          "user": "root",
          "password": "dianjisoft",
          "database": "ry-vue"
        }
      },
      "testParameters": {
        "concurrentUsers": 50,
        "testDuration": 300000,
        "rampUpTime": 60000,
        "testTenants": [
          {"id": "tenant_1", "recordCount": 1000},
          {"id": "tenant_2", "recordCount": 5000},
          {"id": "tenant_3", "recordCount": 10000}
        ]
      },
      "performanceThresholds": {
        "maxResponseTime": 1000,
        "avgResponseTime": 500,
        "errorRate": 0.01,
        "throughput": 10
      },
      "testScenarios": [
        "singleTenantQuery",
        "multiTenantConcurrency",
        "tenantIsolation",
        "batchOperations",
        "highLoadSustained"
      ],
      "reporting": {
        "enabled": true,
        "outputDir": "./performance_reports",
        "generateHtml": true,
        "generateCsv": true
      }
    };
    
    try {
      fs.writeFileSync(configPath, JSON.stringify(defaultConfig, null, 2));
      console.log('✅ 默认配置文件已创建');
      return defaultConfig;
    } catch (error) {
      console.error('❌ 创建配置文件失败:', error.message);
      return null;
    }
  }
}

// 检查数据库连接
function checkDatabaseConnection(config) {
  console.log('\n🗄️  检查数据库连接...');
  
  try {
    // 使用简单的mysql命令检查连接
    const { host, port, user, password, database } = config.environment.dbConfig;
    const testCmd = `mysql -h ${host} -P ${port} -u ${user} -p${password} -e "SELECT 1;" ${database} > NUL 2>&1`;
    execSync(testCmd, { stdio: 'ignore' });
    console.log(`✅ 成功连接到数据库: ${host}:${port}/${database}`);
    return true;
  } catch (error) {
    console.error('❌ 数据库连接失败，请检查配置');
    console.error('  请确保数据库服务正在运行，并且配置信息正确');
    return false;
  }
}

// 检查后端服务状态
function checkBackendService(config) {
  console.log('\n🌐 检查后端服务状态...');
  
  const http = require('http');
  const baseUrl = new URL(config.environment.baseUrl);
  
  return new Promise((resolve) => {
    const options = {
      hostname: baseUrl.hostname,
      port: baseUrl.port,
      path: '/saas/tenant/info',
      method: 'GET',
      timeout: 5000
    };
    
    const req = http.request(options, (res) => {
      console.log(`✅ 后端服务正在运行 (状态码: ${res.statusCode})`);
      resolve(true);
    });
    
    req.on('error', (error) => {
      console.error(`❌ 无法连接到后端服务: ${error.message}`);
      console.error(`  请确保后端服务正在 ${config.environment.baseUrl} 运行`);
      resolve(false);
    });
    
    req.on('timeout', () => {
      req.abort();
      console.error('❌ 后端服务连接超时');
      resolve(false);
    });
    
    req.end();
  });
}

// 创建报告目录
function createReportDirectory(config) {
  console.log('\n📁 创建性能报告目录...');
  
  try {
    const reportDir = path.join(__dirname, config.reporting.outputDir);
    if (!fs.existsSync(reportDir)) {
      fs.mkdirSync(reportDir, { recursive: true });
      console.log(`✅ 报告目录已创建: ${reportDir}`);
    } else {
      console.log(`✅ 报告目录已存在: ${reportDir}`);
    }
    return true;
  } catch (error) {
    console.error('❌ 创建报告目录失败:', error.message);
    return false;
  }
}

// 启动性能测试
function startPerformanceTest() {
  console.log('\n🚀 启动多租户综合性能测试...');
  console.log('==========================================');
  
  try {
    // 执行性能测试脚本
    console.log('\n执行性能测试命令: node comprehensive_multi_tenant_performance_test.js');
    console.log('📊 测试过程可能需要较长时间，请耐心等待...');
    console.log('\n按 Ctrl+C 可以随时停止测试');
    console.log('==========================================');
    
    // 在新进程中启动测试，保持输出可见
    const testProcess = exec('node comprehensive_multi_tenant_performance_test.js', { cwd: __dirname });
    
    testProcess.stdout.on('data', (data) => {
      console.log(data.toString());
    });
    
    testProcess.stderr.on('data', (data) => {
      console.error(data.toString());
    });
    
    testProcess.on('close', (code) => {
      console.log(`\n==========================================`);
      console.log(`性能测试进程已结束，退出码: ${code}`);
      console.log(`测试报告将保存在: ./performance_reports/`);
      console.log(`==========================================`);
    });
    
  } catch (error) {
    console.error('❌ 启动性能测试失败:', error.message);
  }
}

// 主函数
async function setupEnvironment() {
  // 1. 检查Node.js环境
  if (!checkNodeVersion()) {
    return;
  }
  
  // 2. 安装依赖
  if (!installDependencies()) {
    return;
  }
  
  // 3. 设置配置文件
  const config = setupConfigFile();
  if (!config) {
    return;
  }
  
  // 4. 检查数据库连接
  // 注意：这里暂时注释掉，因为在某些环境中可能没有mysql命令行工具
  // 实际的数据库连接测试会在性能测试脚本中进行
  // const dbConnected = checkDatabaseConnection(config);
  // if (!dbConnected) {
  //   console.log('⚠️  数据库连接检查失败，但将继续配置，实际连接测试将在性能测试中进行');
  // }
  
  // 5. 检查后端服务
  const backendRunning = await checkBackendService(config);
  if (!backendRunning) {
    console.log('⚠️  后端服务检查失败，请确保服务正在运行');
    console.log('  您可以先启动后端服务，然后再运行性能测试');
  }
  
  // 6. 创建报告目录
  createReportDirectory(config);
  
  // 7. 显示配置摘要
  console.log('\n📋 性能测试配置摘要:');
  console.log(`  测试环境: ${config.environment.baseUrl}`);
  console.log(`  并发用户数: ${config.testParameters.concurrentUsers}`);
  console.log(`  测试持续时间: ${config.testParameters.testDuration / 1000}秒`);
  console.log(`  测试租户数: ${config.testParameters.testTenants.length}`);
  console.log(`  测试场景: ${config.testScenarios.join(', ')}`);
  
  // 8. 启动性能测试
  console.log('\n✅ 环境配置完成！');
  console.log('==========================================');
  startPerformanceTest();
}

// 运行配置
setupEnvironment().catch(error => {
  console.error('\n❌ 环境配置过程中发生错误:', error.message);
});
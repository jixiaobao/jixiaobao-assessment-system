// 多租户系统性能基准测试启动器
// 用于运行和监控多租户性能基准测试

import http from 'http';
import fs from 'fs';
import path from 'path';

// 配置
const config = {
  baseUrl: 'http://localhost:8080',
  junitReportPath: './target/surefire-reports',
  outputDir: './performance_reports',
  testClasses: [
    'com.ruoyi.saas.performance.PerformanceBenchmarkTest'
  ]
};

// 测试状态
const testStatus = {
  started: false,
  completed: false,
  results: [],
  errors: []
};

/**
 * 发送HTTP请求
 */
async function sendRequest(endpoint, method = 'GET', data = null) {
  return new Promise((resolve, reject) => {
    const options = {
      hostname: 'localhost',
      port: 8080,
      path: endpoint,
      method: method,
      headers: {
        'Content-Type': 'application/json'
      }
    };

    const req = http.request(options, (res) => {
      let data = '';
      res.on('data', (chunk) => {
        data += chunk;
      });
      res.on('end', () => {
        try {
          resolve(JSON.parse(data));
        } catch (e) {
          resolve({ status: res.statusCode, rawData: data });
        }
      });
    });

    req.on('error', (e) => {
      reject(new Error(`请求失败: ${e.message}`));
    });

    if (data) {
      req.write(JSON.stringify(data));
    }
    req.end();
  });
}

/**
 * 检查服务器状态
 */
async function checkServerStatus() {
  console.log('🔍 检查服务器状态...');
  
  try {
    const response = await sendRequest('/saas/tenant/info');
    console.log(`✅ 服务器正在运行 (状态码: ${response.status || '200'})`);
    return true;
  } catch (error) {
    console.error('❌ 服务器未运行，请先启动服务');
    return false;
  }
}

/**
 * 运行Java性能测试
 */
async function runJavaPerformanceTests() {
  console.log('🚀 开始运行Java性能基准测试...');
  
  try {
    // 使用Java命令运行JUnit测试
    const { exec } = require('child_process');
    
    return new Promise((resolve) => {
      // 构建Maven命令来运行特定的测试类
      let mvnCommand = 'mvn test -Dtest=';
      
      if (config.testClasses.length === 1) {
        mvnCommand += config.testClasses[0];
      } else {
        mvnCommand += config.testClasses.join(',');
      }
      
      console.log(`执行命令: ${mvnCommand}`);
      
      // 执行Maven命令
      const process = exec(mvnCommand, { cwd: 'd:\\RuoYi-Vue-master\\saas-system' });
      
      // 输出日志
      process.stdout.on('data', (data) => {
        console.log(data.toString());
      });
      
      process.stderr.on('data', (data) => {
        console.error(data.toString());
        testStatus.errors.push(data.toString());
      });
      
      process.on('close', (code) => {
        console.log(`测试进程退出，退出码: ${code}`);
        resolve(code === 0);
      });
    });
    
  } catch (error) {
    console.error('❌ 运行Java性能测试时出错:', error);
    return false;
  }
}

/**
 * 解析JUnit测试报告
 */
function parseJUnitReports() {
  console.log('📊 解析JUnit测试报告...');
  
  try {
    // 检查报告目录是否存在
    if (!fs.existsSync(config.junitReportPath)) {
      console.error(`❌ JUnit报告目录不存在: ${config.junitReportPath}`);
      return null;
    }
    
    // 读取报告文件
    const files = fs.readdirSync(config.junitReportPath);
    const xmlFiles = files.filter(file => file.endsWith('.xml'));
    
    console.log(`找到 ${xmlFiles.length} 个JUnit报告文件`);
    
    // 简单的报告解析（实际项目中可以使用XML解析库）
    const results = [];
    xmlFiles.forEach(file => {
      const filePath = path.join(config.junitReportPath, file);
      const content = fs.readFileSync(filePath, 'utf8');
      
      // 这里可以添加更复杂的XML解析逻辑
      if (content.includes('testsuite')) {
        results.push({
          file: file,
          success: !content.includes('failures="1"'),
          content: content.substring(0, 200) + '...'
        });
      }
    });
    
    return results;
    
  } catch (error) {
    console.error('❌ 解析JUnit报告时出错:', error);
    return null;
  }
}

/**
 * 查找性能测试生成的日志文件
 */
function findPerformanceLogFiles() {
  console.log('🔍 查找性能测试日志文件...');
  
  try {
    const files = fs.readdirSync('.');
    const logFiles = files.filter(file => file.startsWith('performance_benchmark_report_') && file.endsWith('.log'));
    
    console.log(`找到 ${logFiles.length} 个性能测试报告文件`);
    
    // 按修改时间排序，获取最新的报告
    logFiles.sort((a, b) => {
      const mtimeA = fs.statSync(a).mtime.getTime();
      const mtimeB = fs.statSync(b).mtime.getTime();
      return mtimeB - mtimeA;
    });
    
    return logFiles;
    
  } catch (error) {
    console.error('❌ 查找性能日志文件时出错:', error);
    return [];
  }
}

/**
 * 生成HTML性能报告
 */
function generateHtmlReport(performanceLogs) {
  console.log('📈 生成HTML性能报告...');
  
  try {
    // 确保输出目录存在
    if (!fs.existsSync(config.outputDir)) {
      fs.mkdirSync(config.outputDir, { recursive: true });
    }
    
    // 读取最新的日志文件
    if (performanceLogs && performanceLogs.length > 0) {
      const latestLog = performanceLogs[0];
      const logContent = fs.readFileSync(latestLog, 'utf8');
      
      // 生成HTML报告
      const htmlContent = `
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>多租户系统性能基准测试报告</title>
    <style>
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
            line-height: 1.6;
            color: #333;
            max-width: 1200px;
            margin: 0 auto;
            padding: 20px;
            background-color: #f5f5f5;
        }
        .header {
            background-color: #2c3e50;
            color: white;
            padding: 20px;
            border-radius: 8px;
            margin-bottom: 20px;
        }
        .header h1 {
            margin: 0;
            font-size: 24px;
        }
        .header .timestamp {
            margin-top: 10px;
            font-size: 14px;
            opacity: 0.8;
        }
        .section {
            background-color: white;
            padding: 20px;
            margin-bottom: 20px;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }
        .section h2 {
            color: #2c3e50;
            border-bottom: 2px solid #3498db;
            padding-bottom: 10px;
        }
        pre {
            background-color: #f8f9fa;
            padding: 15px;
            border-radius: 4px;
            overflow-x: auto;
            font-family: 'Courier New', Courier, monospace;
            white-space: pre-wrap;
            word-wrap: break-word;
        }
        .success {
            color: #27ae60;
        }
        .failure {
            color: #e74c3c;
        }
        .metrics {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 15px;
            margin: 20px 0;
        }
        .metric-card {
            background-color: #ecf0f1;
            padding: 15px;
            border-radius: 6px;
            text-align: center;
        }
        .metric-value {
            font-size: 28px;
            font-weight: bold;
            color: #3498db;
            margin: 10px 0;
        }
        .metric-label {
            font-size: 14px;
            color: #7f8c8d;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin: 20px 0;
        }
        th, td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #ddd;
        }
        th {
            background-color: #f2f2f2;
        }
        tr:hover {
            background-color: #f5f5f5;
        }
    </style>
</head>
<body>
    <div class="header">
        <h1>多租户系统性能基准测试报告</h1>
        <div class="timestamp">生成时间: ${new Date().toLocaleString()}</div>
    </div>
    
    <div class="section">
        <h2>测试概述</h2>
        <p>本报告展示了多租户系统在不同场景下的性能基准测试结果，包括单租户查询性能、租户隔离性、并发性能和性能可复现性。</p>
    </div>
    
    <div class="section">
        <h2>测试详细日志</h2>
        <pre>${logContent}</pre>
    </div>
    
    <div class="section">
        <h2>测试总结</h2>
        <div class="metrics">
            <div class="metric-card">
                <div class="metric-label">测试日期</div>
                <div class="metric-value">${new Date().toLocaleDateString()}</div>
            </div>
            <div class="metric-card">
                <div class="metric-label">测试文件</div>
                <div class="metric-value">${latestLog}</div>
            </div>
        </div>
    </div>
</body>
</html>
      `;
      
      // 保存HTML报告
      const htmlFileName = `performance_report_${Date.now()}.html`;
      const htmlFilePath = path.join(config.outputDir, htmlFileName);
      fs.writeFileSync(htmlFilePath, htmlContent);
      
      console.log(`✅ HTML性能报告已生成: ${htmlFilePath}`);
      return htmlFilePath;
    }
    
    return null;
    
  } catch (error) {
    console.error('❌ 生成HTML报告时出错:', error);
    return null;
  }
}

/**
 * 运行性能基准测试
 */
async function runPerformanceBenchmark() {
  console.log('🎯 开始多租户系统性能基准测试');
  console.log('=======================================');
  
  try {
    // 1. 检查服务器状态
    const serverRunning = await checkServerStatus();
    if (!serverRunning) {
      console.error('❌ 服务器未运行，无法执行性能测试');
      return;
    }
    
    // 2. 运行Java性能测试
    const testsPassed = await runJavaPerformanceTests();
    
    if (!testsPassed) {
      console.error('❌ Java性能测试未通过');
      return;
    }
    
    // 3. 解析JUnit测试报告
    const junitResults = parseJUnitReports();
    if (junitResults) {
      console.log('✅ JUnit测试报告解析完成');
    }
    
    // 4. 查找性能测试日志文件
    const performanceLogs = findPerformanceLogFiles();
    
    // 5. 生成HTML报告
    const htmlReportPath = generateHtmlReport(performanceLogs);
    
    // 6. 输出测试完成信息
    console.log('\n🎉 性能基准测试完成！');
    if (htmlReportPath) {
      console.log(`📊 查看HTML报告: ${htmlReportPath}`);
    }
    
  } catch (error) {
    console.error('❌ 性能基准测试过程中发生错误:', error);
  }
}

// 运行性能基准测试
runPerformanceBenchmark().catch(err => {
  console.error('❌ 运行性能基准测试失败:', err);
});
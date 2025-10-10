import fetch from 'node-fetch';

// 检查后端API是否可访问
async function checkApiStatus() {
  try {
    console.log('开始检查后端API状态...');
    
    // 构建API URL - 注意：可能需要根据实际环境调整
    const apiUrl = 'http://localhost:8080/saas/training/list';
    
    console.log(`正在请求: ${apiUrl}`);
    
    // 发送请求 - 添加超时处理
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 5000); // 5秒超时
    
    const response = await fetch(apiUrl, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        // 注意：实际请求可能需要认证token
        // 'Authorization': 'Bearer YOUR_TOKEN_HERE'
      },
      signal: controller.signal
    });
    
    clearTimeout(timeoutId);
    
    console.log(`API响应状态码: ${response.status}`);
    
    if (response.ok) {
      const data = await response.json();
      console.log('API响应数据:', JSON.stringify(data, null, 2));
      console.log('✅ 后端API正常运行');
    } else {
      console.log(`❌ API返回错误状态码: ${response.status}`);
      const errorText = await response.text();
      console.log('错误信息:', errorText);
    }
    
  } catch (error) {
    if (error.name === 'AbortError') {
      console.log('❌ 请求超时，后端服务可能未启动或无响应');
    } else {
      console.log('❌ 检查API状态时发生错误:', error.message);
      console.log('后端服务可能未启动或存在网络问题');
    }
  }
}

// 检查应用服务器是否启动的简单方法
async function checkServerAvailability() {
  try {
    // 检查首页是否可访问
    const homeUrl = 'http://localhost:8080';
    console.log(`\n检查服务器基本可用性: ${homeUrl}`);
    
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 3000);
    
    const response = await fetch(homeUrl, {
      method: 'GET',
      signal: controller.signal
    });
    
    clearTimeout(timeoutId);
    console.log(`服务器响应状态码: ${response.status}`);
    console.log('服务器基本可用');
    
  } catch (error) {
    if (error.name === 'AbortError') {
      console.log('服务器无响应，可能未启动');
    } else {
      console.log('服务器检查错误:', error.message);
    }
  }
}

// 运行检查
async function runChecks() {
  await checkServerAvailability();
  await checkApiStatus();
}

runChecks();
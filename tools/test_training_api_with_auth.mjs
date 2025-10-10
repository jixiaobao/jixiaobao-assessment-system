import fetch from 'node-fetch';
import http from 'http';

// 创建一个http代理
const agent = new http.Agent({
  keepAlive: true
});

// 测试培训记录API，尝试不同的认证方式
async function testTrainingApi() {
  try {
    console.log('===== 开始测试培训记录API =====');
    const baseUrl = 'http://localhost:8080';
    
    // 1. 先尝试不带token的请求（预期401）
    console.log('\n1. 测试不带token的请求：');
    const noTokenResponse = await fetch(`${baseUrl}/saas/training/list`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      },
      agent
    });
    
    console.log(`   状态码: ${noTokenResponse.status}`);
    const noTokenData = await noTokenResponse.json();
    console.log(`   响应: ${JSON.stringify(noTokenData)}`);
    
    // 2. 尝试使用默认的token值（可能需要根据实际情况修改）
    // 注意：在实际环境中，您需要从登录成功的响应中获取真实的token
    const testToken = 'default-token-value'; // 这里应该替换为实际有效的token
    
    console.log('\n2. 测试带token的请求：');
    const withTokenResponse = await fetch(`${baseUrl}/saas/training/list`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${testToken}`
      },
      agent
    });
    
    console.log(`   状态码: ${withTokenResponse.status}`);
    
    if (withTokenResponse.ok) {
      const withTokenData = await withTokenResponse.json();
      console.log(`   响应: ${JSON.stringify(withTokenData, null, 2)}`);
    } else {
      const errorData = await withTokenResponse.json().catch(() => ({}));
      console.log(`   响应: ${errorData ? JSON.stringify(errorData) : '无法解析的错误响应'}`);
    }
    
    // 3. 测试登录API（如果可以）
    console.log('\n3. 测试登录API：');
    try {
      const loginResponse = await fetch(`${baseUrl}/login`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          username: 'admin', // 默认用户名
          password: '123456'  // 默认密码，可能需要修改
        }),
        agent
      });
      
      console.log(`   状态码: ${loginResponse.status}`);
      const loginData = await loginResponse.json();
      console.log(`   响应: ${JSON.stringify(loginData)}`);
      
      // 如果登录成功，尝试用获取的token再次调用培训记录API
      if (loginData.code === 200 && loginData.token) {
        console.log('\n4. 使用登录获取的token测试培训记录API：');
        const realTokenResponse = await fetch(`${baseUrl}/saas/training/list`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${loginData.token}`
          },
          agent
        });
        
        console.log(`   状态码: ${realTokenResponse.status}`);
        const realTokenData = await realTokenResponse.json();
        console.log(`   响应: ${JSON.stringify(realTokenData, null, 2)}`);
      }
    } catch (loginError) {
      console.log(`   登录API测试失败: ${loginError.message}`);
    }
    
    console.log('\n===== 测试完成 =====');
    console.log('\n可能的问题和解决方案：');
    console.log('1. API返回401错误：需要确保用户已登录且token有效');
    console.log('2. 多租户权限问题：确认当前租户ID与数据库中记录的tenant_id匹配');
    console.log('3. 前端token传递：检查前端是否正确从cookie获取并在请求头中设置token');
    console.log('4. 数据库查询条件：后端可能根据当前租户ID过滤数据');
    
  } catch (error) {
    console.error('测试过程中发生错误:', error.message);
  }
}

// 运行测试
testTrainingApi();
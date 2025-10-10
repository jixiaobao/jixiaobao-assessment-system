import http from 'http';
import https from 'https';

// 测试培训记录列表API
function testTrainingListApi() {
  console.log('开始测试培训记录列表API...');
  
  const options = {
    hostname: 'localhost',
    port: 8080,
    path: '/saas/training/list',
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
      // 假设需要认证，这里可以添加token
      // 'Authorization': 'Bearer your-token-here'
    }
  };

  const req = http.request(options, (res) => {
    let data = '';

    console.log(`状态码: ${res.statusCode}`);
    console.log('响应头:', res.headers);

    res.on('data', (chunk) => {
      data += chunk;
    });

    res.on('end', () => {
      try {
        const jsonData = JSON.parse(data);
        console.log('\nAPI响应数据:');
        console.log(JSON.stringify(jsonData, null, 2));
        
        // 分析响应数据
        if (jsonData.code === 200) {
          console.log('\nAPI调用成功!');
          if (jsonData.rows && Array.isArray(jsonData.rows)) {
            console.log(`返回记录数: ${jsonData.rows.length}`);
            if (jsonData.rows.length === 0) {
              console.log('警告: API返回空列表，可能是数据库中没有对应租户的数据');
            }
          } else {
            console.log('警告: 响应数据格式不符合预期，缺少rows数组');
          }
        } else {
          console.log(`\nAPI调用失败: ${jsonData.msg || '未知错误'}`);
        }
      } catch (error) {
        console.log('\n响应数据解析失败，可能是非JSON格式:');
        console.log(data);
      }
    });
  });

  req.on('error', (error) => {
    console.error('请求失败:', error.message);
    console.log('\n可能的原因:');
    console.log('1. 服务器未启动');
    console.log('2. 端口号错误');
    console.log('3. API路径错误');
    console.log('4. 需要认证但未提供token');
  });

  req.end();
}

// 测试租户信息API
function testTenantInfoApi() {
  console.log('\n\n开始测试租户信息API...');
  
  const options = {
    hostname: 'localhost',
    port: 8080,
    path: '/saas/tenant/info',
    method: 'GET',
    headers: {
      'Content-Type': 'application/json'
    }
  };

  const req = http.request(options, (res) => {
    let data = '';

    console.log(`状态码: ${res.statusCode}`);

    res.on('data', (chunk) => {
      data += chunk;
    });

    res.on('end', () => {
      try {
        const jsonData = JSON.parse(data);
        console.log('租户API响应数据:', jsonData);
      } catch (error) {
        console.log('租户API响应解析失败:', data);
      }
    });
  });

  req.on('error', (error) => {
    console.error('租户API请求失败:', error.message);
  });

  req.end();
}

// 运行测试
testTrainingListApi();
// 延迟测试租户API
setTimeout(testTenantInfoApi, 3000);
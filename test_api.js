const http = require('http');

// 测试后端培训记录接口
function testTrainingApi() {
    console.log('开始测试后端培训记录接口...');
    
    const options = {
        hostname: 'localhost',
        port: 8080,
        path: '/saas/training/all',
        method: 'GET',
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
                const response = JSON.parse(data);
                console.log('接口响应状态码:', res.statusCode);
                console.log('响应数据:', JSON.stringify(response, null, 2));
                
                if (response.data && response.data.rows) {
                    console.log(`成功获取到 ${response.data.rows.length} 条培训记录`);
                    console.log('前3条记录:', response.data.rows.slice(0, 3));
                } else {
                    console.log('未获取到培训记录数据');
                }
            } catch (error) {
                console.error('解析响应数据失败:', error);
                console.log('原始响应:', data);
            }
        });
    });

    req.on('error', (error) => {
        console.error('请求错误:', error.message);
    });

    req.end();
}

// 执行测试
testTrainingApi();
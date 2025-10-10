const axios = require('axios');
const fs = require('fs');
const path = require('path');

// 测试培训记录API连接
aasync function testTrainingApiConnection() {
    console.log('开始测试培训记录API连接...');
    console.log('=' * 50);
    
    try {
        // 读取本地存储的token（如果有）
        let token = null;
        try {
            const tokenPath = path.join(process.env.LOCALAPPDATA || process.env.HOMEPATH || '/tmp', 'ruoyi_token.txt');
            if (fs.existsSync(tokenPath)) {
                token = fs.readFileSync(tokenPath, 'utf8').trim();
                console.log('从本地文件读取到token');
            }
        } catch (e) {
            console.log('无法读取本地token文件:', e.message);
        }
        
        // 如果没有token，可以手动输入
        if (!token) {
            console.log('提示: 请确保您已登录系统');
            console.log('您可以从浏览器开发者工具的Application/Storage中找到token并保存到以下位置:');
            console.log(path.join(process.env.LOCALAPPDATA || process.env.HOMEPATH || '/tmp', 'ruoyi_token.txt'));
        }
        
        // 测试配置
        const baseUrl = 'http://localhost:8080';
        const apiPath = '/system/training/list';
        const fullUrl = baseUrl + apiPath;
        
        console.log('测试配置:');
        console.log(`- 基础URL: ${baseUrl}`);
        console.log(`- API路径: ${apiPath}`);
        console.log(`- 完整URL: ${fullUrl}`);
        console.log(`- Token存在: ${!!token}`);
        console.log('=' * 50);
        
        // 测试连接
        console.log('正在发送请求...');
        const startTime = Date.now();
        
        const response = await axios.get(fullUrl, {
            headers: token ? {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            } : {},
            timeout: 10000,
            params: {
                pageNum: 1,
                pageSize: 10
            }
        });
        
        const endTime = Date.now();
        
        console.log('✅ 请求成功!');
        console.log(`响应时间: ${endTime - startTime}ms`);
        console.log(`状态码: ${response.status}`);
        console.log('响应数据:');
        console.log(JSON.stringify(response.data, null, 2));
        
        // 分析响应数据
        if (response.data.code === 200) {
            console.log('\n✅ API调用成功，业务处理正常');
            if (response.data.rows && Array.isArray(response.data.rows)) {
                console.log(`返回了 ${response.data.rows.length} 条培训记录`);
            }
        } else {
            console.log(`\n⚠️ API返回业务错误: ${response.data.code} - ${response.data.msg}`);
        }
        
    } catch (error) {
        console.log('\n❌ 请求失败!');
        
        if (error.response) {
            // 服务器返回了错误响应
            console.log(`状态码: ${error.response.status}`);
            console.log(`状态信息: ${error.response.statusText}`);
            console.log('错误详情:');
            console.log(JSON.stringify(error.response.data, null, 2));
            
            // 分析常见错误
            if (error.response.status === 404) {
                console.log('\n🔍 错误分析: API路径不存在');
                console.log('可能的原因:');
                console.log('1. 后端服务未正确加载system模块');
                console.log('2. 培训记录Controller未被扫描到');
                console.log('3. 路径映射配置错误');
                console.log('\n建议操作:');
                console.log('1. 检查后端服务启动日志，确认模块加载情况');
                console.log('2. 确认Controller类上的@RequestMapping注解是否正确');
                console.log('3. 检查包扫描配置是否包含了Controller所在包');
            } else if (error.response.status === 401) {
                console.log('\n🔍 错误分析: 未授权访问');
                console.log('可能的原因:');
                console.log('1. Token无效或已过期');
                console.log('2. 用户缺少访问权限');
                console.log('\n建议操作:');
                console.log('1. 重新登录系统获取新token');
                console.log('2. 确保用户角色具有system:training:list权限');
            } else if (error.response.status === 403) {
                console.log('\n🔍 错误分析: 禁止访问');
                console.log('可能的原因: 用户缺少必要的权限');
                console.log('\n建议操作: 检查用户角色权限配置');
            }
        } else if (error.request) {
            // 请求已发送但未收到响应
            console.log('未收到服务器响应');
            console.log('可能的原因:');
            console.log('1. 后端服务未启动');
            console.log('2. 网络连接问题');
            console.log('3. 防火墙阻止');
        } else {
            // 请求配置出错
            console.log('请求配置错误:', error.message);
        }
    }
    
    console.log('\n' + '=' * 50);
    console.log('测试完成');
}

// 如果直接运行脚本
if (require.main === module) {
    testTrainingApiConnection().catch(err => {
        console.error('测试脚本执行失败:', err);
    });
}

module.exports = { testTrainingApiConnection };
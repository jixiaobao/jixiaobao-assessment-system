import axios from 'axios';
import fs from 'fs';

// 测试Mapper修复是否成功
async function testMapperFix() {
    console.log('开始测试Mapper修复...');
    
    try {
        // 使用正确的参数格式测试API
        const response = await axios.post('http://localhost:8080/system/training/list', {
            tenantId: 1,
            pageNum: 1,
            pageSize: 10,
            startTime: '2023-01-01'
        }, {
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer test-token'
            }
        });
        
        console.log('✅ API调用成功!');
        console.log('响应状态码:', response.status);
        console.log('响应数据:', JSON.stringify(response.data, null, 2));
        
        return true;
    } catch (error) {
        console.error('❌ API调用失败:');
        if (error.response) {
            // 服务器返回了错误响应
            console.error('状态码:', error.response.status);
            console.error('错误数据:', JSON.stringify(error.response.data, null, 2));
            
            // 检查是否还有Invalid bound statement错误或ReflectionException错误
            if (error.response.data.msg && (error.response.data.msg.includes('Invalid bound statement') || error.response.data.msg.includes('ReflectionException'))) {
                console.error('⚠️ Mapper修复失败，请检查XML文件中的属性名是否与实体类完全匹配');
            } else {
                console.log('ℹ️ 错误可能不是Mapper问题，可能是权限或其他配置问题');
            }
        } else if (error.request) {
            // 请求已发送但没有收到响应
            console.error('未收到服务器响应，请确认服务是否正常运行');
        } else {
            // 设置请求时出错
            console.error('请求设置错误:', error.message);
        }
        
        return false;
    }
}

// 主函数
async function main() {
    console.log('========================================');
    console.log('SaasTrainingRecordMapper修复测试');
    console.log('========================================');
    
    // 等待服务完全启动
    console.log('等待服务初始化完成...');
    await new Promise(resolve => setTimeout(resolve, 5000));
    
    const result = await testMapperFix();
    
    console.log('\n========================================');
    if (result) {
        console.log('测试结论: Mapper修复成功!');
        console.log('建议: 请重新登录系统，然后访问培训记录页面进行验证');
    } else {
        console.log('测试结论: 仍有问题需要解决');
        console.log('建议: 请检查实体类属性名与XML文件的对应关系');
    }
    console.log('========================================');
}

// 执行测试
main().catch(err => {
    console.error('测试过程中发生未预期的错误:', err);
});
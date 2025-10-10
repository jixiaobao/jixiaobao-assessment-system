// 测试脚本：向指定手机号发送验证码
const axios = require('axios');

// 用户提供的实际手机号
const phoneNumber = '13124725288';
console.log(`准备向手机号 ${phoneNumber} 发送验证码...`);

// 调用发送验证码API
async function testSendVerificationCode() {
    try {
        const response = await axios.post('http://localhost:3001/api/sms/send-code', {
            phone: phoneNumber
        });
        
        console.log('\n===== 发送结果 =====');
    console.log(`状态: ${response.data.success ? '成功' : '失败'}`);
    // 显示完整的错误信息
    const message = response.data.message || response.data.errorMessage || '无消息';
    const errorCode = response.data.errorCode ? ` (错误码: ${response.data.errorCode})` : '';
    console.log(`消息: ${message}${errorCode}`);
    console.log(`手机号: ${response.data.phone}`);
        
        // 移除了开发模式相关代码，系统现在始终尝试实际发送短信
        
    } catch (error) {
        console.error('\n❌ 发送失败:', error.message);
        if (error.response) {
            console.error('响应数据:', error.response.data);
        }
    }
}

// 验证验证码（可选）
async function testVerifyCode(phone, code) {
    try {
        console.log(`\n===== 验证验证码 =====`);
        console.log(`使用验证码: ${code} 验证手机号: ${phone}`);
        
        const response = await axios.post('http://localhost:3001/api/sms/verify-code', {
            phone: phone,
            code: code
        });
        
        console.log(`验证结果: ${response.data.success ? '成功' : '失败'}`);
        console.log(`验证消息: ${response.data.message}`);
        
    } catch (error) {
        console.error('验证失败:', error.message);
    }
}

// 运行测试
(async () => {
    // 检查服务是否正在运行
    try {
        const statusResponse = await axios.get('http://localhost:3001/api/sms/status');
        console.log(`\n✅ 服务状态: ${statusResponse.data.message}`);
        
        // 服务正常，发送验证码
        await testSendVerificationCode();
        
    } catch (error) {
        console.error('\n❌ 错误: 无法连接到短信服务，请确保服务正在运行');
        console.error('请先运行: node index.js');
    }
})();
const axios = require('axios');
const readline = require('readline');

// 创建命令行交互界面
const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout
});

// API基础URL
const API_BASE_URL = 'http://localhost:3000/api/email';

// 测试邮箱（默认）
let testEmail = '156396899@qq.com';

console.log('========================================');
console.log('      Trae CN 邮件验证码 API 测试工具      ');
console.log('========================================\n');

// 显示菜单
function showMenu() {
    console.log('请选择操作:');
    console.log('1. 发送验证码');
    console.log('2. 验证验证码');
    console.log('3. 检查发送冷却时间');
    console.log('4. 检查系统状态');
    console.log('5. 修改测试邮箱');
    console.log('0. 退出');
    console.log('----------------------------------------');
    
    rl.question('请输入选项编号: ', (choice) => {
        handleMenuChoice(choice);
    });
}

// 处理菜单选择
function handleMenuChoice(choice) {
    switch (choice) {
        case '1':
            sendVerificationCode();
            break;
        case '2':
            verifyCode();
            break;
        case '3':
            checkRemainingTime();
            break;
        case '4':
            checkStatus();
            break;
        case '5':
            changeTestEmail();
            break;
        case '0':
            console.log('\n感谢使用，再见！');
            rl.close();
            break;
        default:
            console.log('\n❌ 无效的选项，请重新输入\n');
            showMenu();
    }
}

// 发送验证码
async function sendVerificationCode() {
    console.log(`\n📧 发送验证码到: ${testEmail}`);
    console.log('----------------------------------------');
    
    try {
        const response = await axios.post(`${API_BASE_URL}/send-code`, {
            email: testEmail
        });
        
        console.log('\n✅ 发送成功:');
        console.log('   消息:', response.data.message);
        if (response.data.countdown) {
            console.log('   冷却时间:', response.data.countdown, '秒');
        }
        
    } catch (error) {
        console.log('\n❌ 发送失败:');
        const errorMessage = error.response?.data?.message || error.message;
        console.log('   错误:', errorMessage);
    }
    
    console.log('');
    showMenu();
}

// 验证验证码
async function verifyCode() {
    rl.question(`\n请输入收到的6位验证码: `, async (code) => {
        console.log('----------------------------------------');
        
        if (!code || code.length !== 6 || !/^\d+$/.test(code)) {
            console.log('\n❌ 无效的验证码格式，请输入6位数字\n');
            showMenu();
            return;
        }
        
        try {
            const response = await axios.post(`${API_BASE_URL}/verify-code`, {
                email: testEmail,
                code: code
            });
            
            console.log('\n✅ 验证成功:');
            console.log('   消息:', response.data.message);
            
        } catch (error) {
            console.log('\n❌ 验证失败:');
            const errorMessage = error.response?.data?.message || error.message;
            console.log('   错误:', errorMessage);
        }
        
        console.log('');
        showMenu();
    });
}

// 检查剩余冷却时间
async function checkRemainingTime() {
    console.log(`\n⏱️  检查邮箱冷却时间: ${testEmail}`);
    console.log('----------------------------------------');
    
    try {
        const response = await axios.get(`${API_BASE_URL}/remaining-time`, {
            params: { email: testEmail }
        });
        
        console.log('\n✅ 查询成功:');
        if (response.data.remainingTime > 0) {
            console.log(`   剩余冷却时间: ${response.data.remainingTime} 秒`);
        } else {
            console.log('   冷却时间已过，可以重新发送');
        }
        
    } catch (error) {
        console.log('\n❌ 查询失败:');
        const errorMessage = error.response?.data?.message || error.message;
        console.log('   错误:', errorMessage);
    }
    
    console.log('');
    showMenu();
}

// 检查系统状态
async function checkStatus() {
    console.log('\n🔍 检查系统状态');
    console.log('----------------------------------------');
    
    try {
        const response = await axios.get(`${API_BASE_URL}/status`);
        
        console.log('\n✅ 系统状态:');
        console.log('   消息:', response.data.message);
        console.log('   时间:', new Date(response.data.time).toLocaleString());
        
    } catch (error) {
        console.log('\n❌ 系统状态检查失败:');
        console.log('   错误:', error.message);
        console.log('   可能的原因: 服务器未启动或端口占用');
    }
    
    console.log('');
    showMenu();
}

// 修改测试邮箱
function changeTestEmail() {
    rl.question('\n请输入新的测试邮箱地址: ', (newEmail) => {
        if (!newEmail || !/^[\w-\.]+@([\w-]+\.)+[\w-]{2,4}$/.test(newEmail)) {
            console.log('\n❌ 无效的邮箱格式\n');
            showMenu();
            return;
        }
        
        testEmail = newEmail;
        console.log(`\n✅ 测试邮箱已更新为: ${testEmail}\n`);
        showMenu();
    });
}

// 启动测试工具
console.log(`当前测试邮箱: ${testEmail}`);
console.log('提示: 请确保服务器已在 http://localhost:3000 启动\n');

// 检查服务器是否运行
async function checkServerRunning() {
    try {
        await axios.get(`${API_BASE_URL}/status`, { timeout: 2000 });
        console.log('✅ 服务器运行正常\n');
    } catch {
        console.log('⚠️  警告: 无法连接到服务器');
        console.log('请先运行: node index.js\n');
    }
    
    // 显示菜单
    showMenu();
}

// 安装axios（如果需要）
try {
    require('axios');
    checkServerRunning();
} catch (error) {
    console.log('正在安装axios依赖...');
    const { execSync } = require('child_process');
    try {
        execSync('npm install axios', { stdio: 'inherit' });
        console.log('axios安装成功\n');
        // 重新加载axios
        delete require.cache[require.resolve('axios')];
        checkServerRunning();
    } catch (execError) {
        console.log('\n❌ axios安装失败，请手动运行: npm install axios\n');
        showMenu();
    }
}

// 监听退出事件
rl.on('close', () => {
    process.exit(0);
});
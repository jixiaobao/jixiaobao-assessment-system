const nodemailer = require('nodemailer');
require('dotenv').config();

console.log('========================================');
console.log('QQ邮箱连接测试脚本');
console.log('========================================');

// 检查环境变量配置
console.log('\n环境变量检查:');
console.log(`- EMAIL_HOST: ${process.env.EMAIL_HOST}`);
console.log(`- EMAIL_PORT: ${process.env.EMAIL_PORT}`);
console.log(`- EMAIL_USER: ${process.env.EMAIL_USER}`);
console.log(`- EMAIL_PASS: ${process.env.EMAIL_PASS ? '已配置 (不显示具体值)' : '未配置'}`);
console.log(`- EMAIL_FROM: ${process.env.EMAIL_FROM}`);

// 检查默认配置
if (process.env.EMAIL_USER === 'your_email@qq.com' || 
    process.env.EMAIL_PASS === 'your_qq_email_auth_code' || 
    process.env.EMAIL_FROM === 'your_email@qq.com') {
    console.log('\n❌ 错误：检测到默认配置，请按照以下步骤修改 .env 文件：');
    console.log('1. 将 EMAIL_USER 改为您的QQ邮箱地址');
    console.log('2. 将 EMAIL_PASS 改为QQ邮箱的授权码（非QQ密码）');
    console.log('3. 将 EMAIL_FROM 改为与 EMAIL_USER 相同的邮箱地址');
    console.log('\n请参考以下步骤获取QQ邮箱授权码:');
    console.log('1. 登录QQ邮箱网页版');
    console.log('2. 进入「设置」-「账号与安全」-「安全设置」');
    console.log('3. 找到并开启 POP3/IMAP/SMTP/Exchange/CardDAV 服务');
    console.log('4. 按照提示生成授权码');
    console.log('5. 将生成的16位授权码复制到 EMAIL_PASS 中');
    process.exit(1);
}

// 创建邮件传输器
async function testQQEmailConnection() {
    let transporter;
    
    try {
        console.log('\n开始测试QQ邮箱连接...');
        
        // 创建传输器
        transporter = nodemailer.createTransport({
            host: process.env.EMAIL_HOST,
            port: parseInt(process.env.EMAIL_PORT),
            secure: parseInt(process.env.EMAIL_PORT) === 465, // 465端口使用SSL
            auth: {
                user: process.env.EMAIL_USER,
                pass: process.env.EMAIL_PASS
            },
            tls: {
                rejectUnauthorized: true,
                minVersion: 'TLSv1.2' // 指定TLS版本
            },
            connectionTimeout: 10000,
            socketTimeout: 10000,
            pool: true,
            maxConnections: 1,
            debug: true // 启用调试信息
        });
        
        console.log('\n传输器创建成功，正在验证SMTP连接...');
        
        // 验证连接
        const result = await transporter.verify();
        console.log('\n✅ SMTP连接验证成功！');
        console.log('\n提示：');
        console.log('1. 您的QQ邮箱配置正确，可以正常发送邮件');
        console.log('2. 请确保已经开启了POP3/IMAP/SMTP服务');
        console.log('3. 请确保使用的是授权码而非QQ密码');
        console.log('4. 如果仍然遇到问题，请稍后再试（可能是频率限制）');
        
        return true;
        
    } catch (error) {
        console.log('\n❌ 连接失败！详细错误信息：');
        console.error(error);
        
        console.log('\n故障排查指南：');
        
        if (error.code === 'EAUTH' || error.message.includes('535 Login fail')) {
            console.log('1. 授权失败！请检查：');
            console.log('   - 确认邮箱地址是否正确');
            console.log('   - 确认授权码是否正确（必须使用授权码而非QQ密码）');
            console.log('   - 确认POP3/IMAP/SMTP服务是否已开启');
            console.log('   - 可能是账号临时受限，请稍后再试');
        }
        
        if (error.code === 'ETIMEDOUT' || error.message.includes('timeout')) {
            console.log('2. 连接超时！请检查：');
            console.log('   - 网络连接是否正常');
            console.log('   - 防火墙是否阻止了连接');
            console.log('   - SMTP服务器地址和端口是否正确');
        }
        
        console.log('\nQQ邮箱授权码获取步骤：');
        console.log('1. 登录QQ邮箱网页版 (mail.qq.com)');
        console.log('2. 点击顶部导航栏的「设置」');
        console.log('3. 选择「账号与安全」标签');
        console.log('4. 找到「POP3/IMAP/SMTP/Exchange/CardDAV服务」');
        console.log('5. 开启「POP3/SMTP服务」和「IMAP/SMTP服务」');
        console.log('6. 点击「生成授权码」，按照提示发送短信');
        console.log('7. 将获得的16位授权码复制到.env文件中的EMAIL_PASS字段');
        
        console.log('\n更多帮助：');
        console.log('请访问QQ邮箱帮助中心：https://help.mail.qq.com/detail/108/1023');
        
        return false;
    } finally {
        // 关闭连接池
        if (transporter) {
            transporter.close();
        }
    }
}

// 运行测试
testQQEmailConnection().catch(console.error);
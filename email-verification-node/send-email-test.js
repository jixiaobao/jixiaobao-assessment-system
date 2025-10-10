const nodemailer = require('nodemailer');
const dotenv = require('dotenv');

// 加载环境变量
dotenv.config();

/**
 * 简单的邮件发送测试脚本
 * 用于直接验证SMTP配置和邮件发送功能
 */
async function sendTestEmail() {
    console.log('开始邮件发送测试...');
    console.log('当前配置信息:');
    console.log('邮箱服务器:', process.env.EMAIL_HOST);
    console.log('端口:', process.env.EMAIL_PORT);
    console.log('发件人:', process.env.EMAIL_FROM);
    
    try {
        // 创建邮件传输器
        const transporter = nodemailer.createTransport({
            host: process.env.EMAIL_HOST,
            port: process.env.EMAIL_PORT,
            secure: true, // 使用SSL/TLS
            auth: {
                user: process.env.EMAIL_USER,
                pass: process.env.EMAIL_PASS
            },
            // 调试模式
            debug: true,
            logger: true
        });
        
        // 验证连接
        console.log('\n验证SMTP连接...');
        await transporter.verify();
        console.log('SMTP连接验证成功!');
        
        // 邮件内容
        const mailOptions = {
            from: { name: 'Trae CN', address: process.env.EMAIL_FROM },
            to: '156396899@qq.com', // 目标邮箱
            subject: '[测试] 邮件发送功能验证',
            text: '这是一封测试邮件，用于验证邮件发送功能是否正常工作。\n\n请勿回复此邮件。',
            html: `
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <h2 style="color: #333;">邮件发送测试</h2>
                <p>您好，</p>
                <p>这是一封测试邮件，用于验证邮件发送功能是否正常工作。</p>
                <div style="background: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0;">
                    <p style="font-size: 16px; color: #555;">测试时间: ${new Date().toLocaleString()}</p>
                    <p style="font-size: 16px; color: #555;">邮件服务器: ${process.env.EMAIL_HOST}</p>
                </div>
                <p>请勿回复此邮件。</p>
                <p>此致，<br>Trae CN 测试系统</p>
            </div>
            `
        };
        
        // 发送邮件
        console.log('\n正在发送邮件...');
        const info = await transporter.sendMail(mailOptions);
        
        console.log('\n✅ 邮件发送成功!');
        console.log('邮件ID:', info.messageId);
        console.log('已发送到:', mailOptions.to);
        console.log('主题:', mailOptions.subject);
        
    } catch (error) {
        console.error('\n❌ 邮件发送失败:', error.message);
        console.error('详细错误信息:', error);
        
        // 提供常见问题解决方案
        if (error.code === 'EAUTH') {
            console.log('\n⚠️  可能的原因: 邮箱账号或密码/授权码错误');
            console.log('解决方案: 请检查.env文件中的EMAIL_USER和EMAIL_PASS配置');
        } else if (error.code === 'ETIMEDOUT' || error.code === 'ECONNREFUSED') {
            console.log('\n⚠️  可能的原因: SMTP服务器连接失败');
            console.log('解决方案: 请检查网络连接和SMTP服务器地址、端口配置');
        } else if (error.responseCode === 535) {
            console.log('\n⚠️  可能的原因: 认证失败，请确认授权码是否正确');
            console.log('解决方案: 请检查QQ邮箱授权码是否正确生成和配置');
        }
    }
}

// 运行测试
sendTestEmail();
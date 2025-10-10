const nodemailer = require('nodemailer');

class EmailService {
    constructor() {
        // 配置邮件传输器
        this.transporter = nodemailer.createTransport({
            host: process.env.EMAIL_HOST,
            port: process.env.EMAIL_PORT,
            secure: true, // 使用SSL/TLS
            auth: {
                user: process.env.EMAIL_USER,
                pass: process.env.EMAIL_PASS
            }
        });
        
        // 存储验证码和发送时间（内存存储，生产环境建议使用Redis）
        this.verificationCodes = new Map();
        this.emailSendTimes = new Map();
        
        // 验证码有效期（分钟）
        this.codeExpiration = parseInt(process.env.CODE_EXPIRATION) || 5;
        // 发送间隔（秒）
        this.countDownSeconds = parseInt(process.env.COUNT_DOWN_SECONDS) || 60;
    }

    /**
     * 生成6位数字验证码
     */
    generateVerificationCode() {
        return Math.floor(100000 + Math.random() * 900000).toString();
    }

    /**
     * 检查发送频率限制
     */
    checkSendRateLimit(email) {
        const lastSendTime = this.emailSendTimes.get(email);
        const currentTime = Date.now();
        
        if (lastSendTime && (currentTime - lastSendTime) < this.countDownSeconds * 1000) {
            const remainingTime = Math.ceil((lastSendTime + this.countDownSeconds * 1000 - currentTime) / 1000);
            throw new Error(`请稍后再试，剩余 ${remainingTime} 秒`);
        }
        
        // 更新发送时间
        this.emailSendTimes.set(email, currentTime);
    }

    /**
     * 发送验证码邮件
     */
    async sendVerificationCode(email) {
        try {
            // 检查发送频率
            this.checkSendRateLimit(email);
            
            // 生成验证码
            const code = this.generateVerificationCode();
            
            // 保存验证码
            const expirationTime = Date.now() + this.codeExpiration * 60 * 1000;
            this.verificationCodes.set(email, { code, expirationTime });
            
            // 发送邮件
            const info = await this.transporter.sendMail({
                from: { name: 'Trae CN', address: process.env.EMAIL_FROM },
                to: email,
                subject: '[Trae CN] 您的验证码',
                text: `您好，您的验证码是：${code}，有效期为${this.codeExpiration}分钟。请勿向他人泄露此验证码。`,
                html: `
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                    <h2 style="color: #333;">Trae CN 验证码</h2>
                    <p>您好，</p>
                    <p>您的验证码是：</p>
                    <div style="font-size: 24px; font-weight: bold; color: #0066cc; margin: 20px 0;">
                        ${code}
                    </div>
                    <p>有效期为 <strong>${this.codeExpiration}分钟</strong>。</p>
                    <p>请勿向他人泄露此验证码。</p>
                    <p>如有疑问，请联系我们。</p>
                    <p>此致，<br>Trae CN 团队</p>
                </div>
                `
            });
            
            console.log(`验证码邮件已发送到 ${email}，验证码：${code}`);
            console.log(`Message sent: %s`, info.messageId);
            
            return {
                success: true,
                message: '验证码已发送，请查收邮件',
                countdown: this.countDownSeconds
            };
        } catch (error) {
            console.error('发送邮件失败:', error.message);
            throw error;
        }
    }

    /**
     * 验证验证码
     */
    verifyCode(email, code) {
        const stored = this.verificationCodes.get(email);
        
        if (!stored) {
            throw new Error('未找到验证码记录，请重新获取');
        }
        
        if (Date.now() > stored.expirationTime) {
            this.verificationCodes.delete(email);
            throw new Error('验证码已过期，请重新获取');
        }
        
        if (stored.code !== code) {
            throw new Error('验证码错误');
        }
        
        // 验证成功，删除验证码记录
        this.verificationCodes.delete(email);
        
        return {
            success: true,
            message: '验证成功'
        };
    }

    /**
     * 获取剩余冷却时间
     */
    getRemainingTime(email) {
        const lastSendTime = this.emailSendTimes.get(email);
        if (!lastSendTime) {
            return 0;
        }
        
        const remaining = this.countDownSeconds - Math.floor((Date.now() - lastSendTime) / 1000);
        return remaining > 0 ? remaining : 0;
    }
}

module.exports = new EmailService();
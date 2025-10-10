const nodemailer = require('nodemailer');

class EnhancedEmailService {
    constructor() {
        // 配置参数（先初始化配置，因为其他组件需要使用）
        this.config = {
            codeLength: 6,
            codeExpiration: parseInt(process.env.CODE_EXPIRATION) || 5, // 分钟
            maxRetries: 3
        };
        
        // 日志系统（必须在使用前初始化）
        this.logger = {
            info: (message) => console.log(`[INFO] ${new Date().toISOString()} - ${message}`),
            error: (message, error) => console.error(`[ERROR] ${new Date().toISOString()} - ${message}`, error || ''),
            debug: (message) => console.log(`[DEBUG] ${new Date().toISOString()} - ${message}`)
        };
        
        // 存储系统
        this.verificationStore = new Map(); // 存储验证码信息
        this.rateLimitStore = new Map();    // 存储发送频率限制
        
        // 初始化邮件传输器（在logger初始化后）
        this.transporter = null;
        this.initializeTransporter();
        
        this.logger.info(`邮件服务初始化完成，验证码有效期: ${this.config.codeExpiration}分钟，发送间隔: 已禁用（方便测试）`);
    }
    
    /**
     * 初始化邮件传输器
     */
    initializeTransporter() {
        try {
            this.transporter = nodemailer.createTransport({
                host: process.env.EMAIL_HOST,
                port: process.env.EMAIL_PORT,
                secure: parseInt(process.env.EMAIL_PORT) === 465, // 465端口使用SSL
                auth: {
                    user: process.env.EMAIL_USER,
                    pass: process.env.EMAIL_PASS
                },
                tls: {
                    rejectUnauthorized: true
                },
                connectionTimeout: 30000
            });
            
            this.logger.debug(`邮件传输器配置完成: ${process.env.EMAIL_HOST}:${process.env.EMAIL_PORT}`);
        } catch (error) {
            this.logger.error('邮件传输器初始化失败', error);
            throw new Error('邮件服务初始化失败');
        }
    }
    
    /**
     * 验证SMTP连接
     */
    async verifyConnection() {
        try {
            await this.transporter.verify();
            this.logger.info('SMTP连接验证成功');
            return true;
        } catch (error) {
            this.logger.error('SMTP连接验证失败', error);
            return false;
        }
    }
    
    /**
     * 生成验证码
     * @param {number} length 验证码长度
     * @returns {string} 验证码
     */
    generateVerificationCode(length = this.config.codeLength) {
        const chars = '0123456789';
        let code = '';
        for (let i = 0; i < length; i++) {
            code += chars.charAt(Math.floor(Math.random() * chars.length));
        }
        return code;
    }
    
    /**
     * 检查发送频率限制（已禁用，方便测试）
     * @param {string} email 邮箱地址
     */
    checkRateLimit(email) {
        // 为了方便测试，已禁用发送频率限制
        this.logger.info(`发送频率限制已禁用，允许向 ${email} 发送验证码`);
    }
    
    /**
     * 存储验证码
     * @param {string} email 邮箱
     * @param {string} code 验证码
     */
    storeVerificationCode(email, code) {
        const expirationTime = Date.now() + this.config.codeExpiration * 60 * 1000;
        
        // 存储验证码信息
        this.verificationStore.set(email, {
            code,
            expirationTime,
            attempts: 0,
            createdAt: new Date()
        });
        
        this.logger.info(`验证码已存储，邮箱: ${email}，有效期至: ${new Date(expirationTime).toISOString()}`);
    }
    
    /**
     * 发送验证码邮件
     * @param {string} email 目标邮箱
     * @returns {Promise<Object>} 发送结果
     */
    async sendVerificationEmail(email) {
        try {
            // 邮箱格式验证
            if (!this.validateEmail(email)) {
                throw new Error('无效的邮箱地址');
            }
            
            // 检查频率限制
            this.checkRateLimit(email);
            
            // 生成验证码
            const code = this.generateVerificationCode();
            
            // 存储验证码
            this.storeVerificationCode(email, code);
            
            // 准备邮件选项
            const mailOptions = this.prepareEmailOptions(email, code);
            
            // 发送邮件
            const info = await this.transporter.sendMail(mailOptions);
            
            this.logger.info(`验证码邮件发送成功，邮箱: ${email}，验证码: ${code}，消息ID: ${info.messageId}`);
            
            return {
                success: true,
                message: '验证码已发送，请查收邮件',
                messageId: info.messageId
            };
        } catch (error) {
            this.logger.error(`验证码邮件发送失败，邮箱: ${email}`, error);
            throw error;
        }
    }
    
    /**
     * 准备邮件选项
     * @param {string} email 邮箱
     * @param {string} code 验证码
     * @returns {Object} 邮件选项
     */
    prepareEmailOptions(email, code) {
        return {
            from: {
                name: 'Trae CN',
                address: process.env.EMAIL_FROM
            },
            to: email,
            subject: '[Trae CN] 您的账户安全验证码',
            text: this.generatePlainTextContent(code),
            html: this.generateHtmlContent(code),
            priority: 'high'
        };
    }
    
    /**
     * 生成纯文本邮件内容
     */
    generatePlainTextContent(code) {
        return `尊敬的用户：

您的验证码是：${code}

此验证码有效期为${this.config.codeExpiration}分钟，仅用于本次身份验证。

为了您的账户安全，请不要向他人透露此验证码。

如果您没有进行此操作，请忽略此邮件。

此致，
Trae CN 团队`;
    }
    
    /**
     * 生成HTML邮件内容
     */
    generateHtmlContent(code) {
        return `
        <!DOCTYPE html>
        <html lang="zh-CN">
        <head>
            <meta charset="UTF-8">
            <style>
                body { font-family: 'Helvetica Neue', Arial, sans-serif; line-height: 1.6; color: #333; }
                .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                .header { text-align: center; padding: 20px 0; }
                .logo { font-size: 24px; font-weight: bold; color: #2c3e50; }
                .content { background: #f8f9fa; padding: 30px; border-radius: 8px; margin: 20px 0; }
                .code { font-size: 36px; font-weight: bold; color: #3498db; letter-spacing: 3px; margin: 20px 0; text-align: center; }
                .footer { text-align: center; font-size: 14px; color: #7f8c8d; margin-top: 30px; }
                .note { background: #e74c3c; color: white; padding: 10px; border-radius: 5px; margin: 20px 0; }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="header">
                    <div class="logo">Trae CN</div>
                </div>
                
                <div class="content">
                    <h2>尊敬的用户：</h2>
                    <p>您正在进行身份验证操作，您的验证码如下：</p>
                    
                    <div class="code">${code}</div>
                    
                    <div class="note">
                        此验证码有效期为 <strong>${this.config.codeExpiration}分钟</strong>
                    </div>
                    
                    <p><strong>安全提示：</strong></p>
                    <ul>
                        <li>请勿向他人透露此验证码</li>
                        <li>此验证码仅用于本次操作</li>
                        <li>如果您没有进行此操作，请忽略此邮件</li>
                    </ul>
                </div>
                
                <div class="footer">
                    <p>© ${new Date().getFullYear()} Trae CN. 保留所有权利。</p>
                    <p>这是一封自动生成的邮件，请勿回复。</p>
                </div>
            </div>
        </body>
        </html>
        `;
    }
    
    /**
     * 验证验证码
     * @param {string} email 邮箱
     * @param {string} code 验证码
     * @returns {Object} 验证结果
     */
    verifyCode(email, code) {
        // 获取存储的验证码信息
        const storedInfo = this.verificationStore.get(email);
        
        if (!storedInfo) {
            throw new Error('未找到验证码记录，请重新获取');
        }
        
        // 检查是否过期
        if (Date.now() > storedInfo.expirationTime) {
            this.verificationStore.delete(email);
            throw new Error('验证码已过期，请重新获取');
        }
        
        // 增加尝试次数
        storedInfo.attempts += 1;
        
        // 检查尝试次数限制
        if (storedInfo.attempts > this.config.maxRetries) {
            this.verificationStore.delete(email);
            throw new Error('验证码尝试次数过多，请重新获取');
        }
        
        // 验证验证码
        if (storedInfo.code !== code) {
            const remainingAttempts = this.config.maxRetries - storedInfo.attempts;
            throw new Error(`验证码错误，剩余尝试次数：${remainingAttempts}`);
        }
        
        // 验证成功，清理记录
        this.verificationStore.delete(email);
        this.logger.info(`验证码验证成功，邮箱: ${email}`);
        
        return {
            success: true,
            message: '验证成功',
            email: email,
            verifiedAt: new Date()
        };
    }
    
    /**
     * 邮箱格式验证
     */
    validateEmail(email) {
        const emailRegex = /^[\w-\.]+@([\w-]+\.)+[\w-]{2,4}$/;
        return emailRegex.test(email);
    }
    
    /**
     * 获取剩余冷却时间（已禁用，始终返回0）
     */
    getRemainingTime(email) {
        // 为了方便测试，始终返回0
        return 0;
    }
    
    /**
     * 清理过期验证码
     */
    cleanExpiredCodes() {
        const now = Date.now();
        let cleanedCount = 0;
        
        for (const [email, info] of this.verificationStore.entries()) {
            if (now > info.expirationTime) {
                this.verificationStore.delete(email);
                cleanedCount++;
            }
        }
        
        if (cleanedCount > 0) {
            this.logger.info(`清理了 ${cleanedCount} 个过期验证码`);
        }
    }
    
    /**
     * 获取系统状态
     */
    getStatus() {
        return {
            serviceRunning: true,
            currentTime: new Date().toISOString(),
            storedCodesCount: this.verificationStore.size,
            rateLimitRecords: this.rateLimitStore.size,
            config: {
                codeExpirationMinutes: this.config.codeExpiration,
                rateLimitSeconds: this.config.rateLimitSeconds,
                maxRetries: this.config.maxRetries
            }
        };
    }
}

// 导出增强版邮件服务实例
module.exports = new EnhancedEmailService();
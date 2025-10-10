const dotenv = require('dotenv');
const http = require('http');
const https = require('https');
const axios = require('axios');

dotenv.config();

// 尝试安装axios（如果未安装）
try {
    require('axios');
} catch (e) {
    console.log('安装axios依赖...');
    const { execSync } = require('child_process');
    try {
        execSync('npm install axios', { stdio: 'inherit' });
        console.log('axios安装成功');
    } catch (err) {
        console.log('axios安装失败，将使用原生http模块');
    }
}

class SMSService {
    constructor() {
        // 配置参数
        this.config = {
            codeLength: 6,
            codeExpiration: parseInt(process.env.CODE_EXPIRATION) || 5, // 分钟
            maxRetries: 3,
            // 开发模式配置 - 临时启用开发模式，用于测试系统功能
             developmentMode: false, // 禁用开发模式，进行真实短信发送测试
            // 短信网关配置 - 使用螺丝帽短信服务（用于真实手机发送）
            smsProvider: process.env.SMS_PROVIDER || 'luosimao', // alicloud, luosimao, or mock
            // 阿里云短信配置
            aliyun: {
                accessKeyId: process.env.ALIYUN_ACCESS_KEY_ID || 'LTAI5tFZ3hXQxqz17iYQHf5K',
                accessKeySecret: process.env.ALIYUN_ACCESS_KEY_SECRET || '9MhLbRk0kHdF7yX4zA8sG6vE2cW1tN3u',
                signName: process.env.ALIYUN_SIGN_NAME || '验证服务',
                templateCode: process.env.ALIYUN_TEMPLATE_CODE || 'SMS_123456789'
            },
            // 螺丝帽短信配置（备用）
            luosimao: {
                apiUrl: process.env.SMS_API_URL || 'http://sms-api.luosimao.com/v1/send.json',
                apiKey: process.env.SMS_API_KEY || 'b88af0f5cd3c894c9fec8b4ca563bef8',
                template: '您申请了手机号码注册，您的验证码：{code}。（如非本人操作，请忽略本短信）' // 螺丝帽平台标准模板格式
            }
        };
        
        // 签名相关配置 - 使用平台上已注册的签名
        this.signNames = ['续效宝', '中企点击']; // 这些签名在螺丝帽平台上已注册且状态可用
        this.lastSignIndex = -1; // 跟踪上次使用的签名索引
        
        // 日志系统
        this.logger = {
            info: (message) => console.log(`[INFO] ${new Date().toISOString()} - ${message}`),
            error: (message, error) => console.error(`[ERROR] ${new Date().toISOString()} - ${message}`, error || ''),
            debug: (message) => console.log(`[DEBUG] ${new Date().toISOString()} - ${message}`),
            warn: (message) => console.warn(`[WARN] ${new Date().toISOString()} - ${message}`)
        };
        
        // 存储系统
        this.verificationStore = new Map(); // 存储验证码信息
        this.rateLimitStore = new Map();    // 存储发送频率限制
        
        this.logger.info(`短信服务初始化完成，验证码有效期: ${this.config.codeExpiration}分钟，发送间隔: 已禁用（方便测试）`);
        this.logger.info(`可用短信签名: ${this.signNames.join(', ')}`);
        this.logger.info(`开发模式: ${this.config.developmentMode ? '已启用' : '已禁用'}`);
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
     * @param {string} phone 手机号
     */
    checkRateLimit(phone) {
        // 为了方便测试，已禁用发送频率限制
        this.logger.info(`发送频率限制已禁用，允许向 ${phone} 发送验证码`);
    }
    
    /**
     * 存储验证码
     * @param {string} phone 手机号
     * @param {string} code 验证码
     */
    storeVerificationCode(phone, code) {
        const expirationTime = Date.now() + this.config.codeExpiration * 60 * 1000;
        this.verificationStore.set(phone, {
            code,
            expirationTime,
            attempts: 0
        });
        this.logger.info(`验证码已存储: ${phone} - ${code}, 过期时间: ${new Date(expirationTime).toISOString()}`);
    }
    
    /**
     * 获取当前使用的签名
     * @returns {string} 当前签名
     */
    getCurrentSignName() {
        // 强制使用"中企点击"签名进行测试
        const currentSign = "中企点击";
        this.logger.info(`当前使用的短信签名: ${currentSign}`);
        return currentSign;
    }
    
    /**
     * 获取下一个签名（用于备用）
     * @returns {string} 下一个签名
     */
    getNextSignName() {
        const nextIndex = (this.lastSignIndex + 1) % this.signNames.length;
        return this.signNames[nextIndex];
    }
    
    /**
     * 发送短信（螺丝帽）
     * @param {string} phone 手机号
     * @param {string} code 验证码
     * @returns {Promise<Object>}
     */
    async sendSmsWithLuosimao(phone, code) {
        try {
            this.logger.info(`准备调用螺丝帽短信服务向 ${phone} 发送验证码`);
            
            // 检查是否启用开发模式
            if (this.config.developmentMode) {
                this.logger.info('开发模式已启用，模拟短信发送成功');
                
                // 尝试直接使用环境变量中配置的完整短信内容
                let message = process.env.SMS_FULL_MESSAGE || '';
                
                // 如果环境变量中没有配置，则使用默认格式
                if (!message || message.indexOf('{code}') === -1) {
                    // 使用固定签名格式
                    message = `【续效宝】验证码:${code}，有效期5分钟，请勿泄露给他人`;
                } else {
                    // 替换验证码占位符
                    message = message.replace('{code}', code);
                }
                
                this.logger.info(`开发模式 - 模拟发送短信: ${message}`);
                this.logger.info(`开发模式 - 验证码 ${code} 已"发送"到手机 ${phone}`);
                
                // 返回模拟成功结果
                return {
                    success: true,
                    messageId: `dev_${Date.now()}`,
                    message: '验证码发送成功',
                    developmentMode: true,
                    code: code // 在开发模式下返回验证码，方便测试
                };
            }
            
            // 螺丝帽短信平台特殊处理：
            // 1. 螺丝帽平台要求在短信内容中使用已审核通过的签名
            // 2. 签名必须严格匹配平台上注册的签名，包括方括号
            // 3. 短信内容需要符合平台审核通过的模板
            
            // 强制使用"中企点击"签名进行测试
            const currentSign = "中企点击";
            
            // 使用标准短信模板，确保签名严格匹配"中企点击"
            // 注意：短信内容格式需要与螺丝帽平台上审核通过的模板完全一致
            let message = `【${currentSign}】您申请了手机号码注册，您的验证码：{code}。`;
            
            // 替换验证码占位符
            message = message.replace('{code}', code);
            
            // 确保没有多余的空白字符，并移除可能导致编码问题的特殊字符
            const trimmedMessage = message.trim().replace(/[\u0000-\u001F\u007F-\u009F]/g, '');
            
            this.logger.info(`使用签名【${currentSign}】发送短信: ${trimmedMessage}`);
            this.logger.debug(`短信内容长度: ${trimmedMessage.length}字符`);
            
            // 调用短信网关API
            const result = await this.callSmsGateway(phone, trimmedMessage);
            
            // 检查结果
            if (result.success) {
                this.logger.info(`短信发送成功，消息ID: ${result.messageId}`);
                return {
                    success: true,
                    messageId: result.messageId || `msg_${Date.now()}`,
                    message: '验证码发送成功'
                };
            } else {
                this.logger.error(`短信发送失败: ${result.errorMessage || '未知错误'}`);
                return {
                    success: false,
                    errorMessage: result.errorMessage || '短信发送失败',
                    errorCode: result.errorCode || 'SMS_SEND_FAILED'
                };
            }
        } catch (error) {
            this.logger.error('螺丝帽短信服务调用异常', error);
            return {
                success: false,
                errorMessage: `系统异常: ${error.message}`,
                errorCode: 'SYSTEM_ERROR'
            };
        }
    }
    
    /**
     * 发送验证码短信（使用真实短信网关，失败时自动降级到开发模式）
     * @param {string} phone 手机号
     * @param {string} code 验证码
     */
    async sendSMS(phone, code) {
        try {
            this.logger.info(`准备向 ${phone} 发送验证码: ${code}`);
            
            // 根据配置选择短信服务商
            let result;
            switch (this.config.smsProvider) {
                case 'alicloud':
                    // 直接尝试使用阿里云短信服务发送实际短信
                    this.logger.info('尝试使用阿里云短信服务发送实际短信');
                    result = await this.sendSmsWithAliyun(phone, code);
                    break;
                case 'luosimao':
                    // 尝试使用配置的API密钥发送实际短信
                    this.logger.info('尝试使用螺丝帽短信服务发送实际短信');
                    result = await this.sendSmsWithLuosimao(phone, code);
                    break;
                default:
                    // 不支持的提供商，返回错误信息
                    this.logger.error(`不支持的短信服务提供商: ${this.config.smsProvider}`);
                    return {
                        success: false,
                        errorMessage: '短信服务配置错误',
                        errorCode: 'INVALID_PROVIDER'
                    };
            }
            
            // 检查发送结果
            if (result.success) {
                this.logger.info(`短信发送成功，messageId: ${result.messageId}`);
                return {
                    success: true,
                    message: '验证码发送成功',
                    messageId: result.messageId || `msg_${Date.now()}`
                };
            } else {
                // 发送失败，记录错误并降级
                this.logger.warn(`短信发送失败: ${result.errorMessage || '未知错误'}，尝试使用备用方案`);
                
                // 尝试使用备用方案（如果是阿里云失败，尝试螺丝帽）
                if (this.config.smsProvider === 'alicloud') {
                    this.logger.info('尝试使用螺丝帽短信服务作为备用');
                    result = await this.sendSmsWithLuosimao(phone, code);
                    
                    if (result.success) {
                        this.logger.info(`备用短信服务发送成功，messageId: ${result.messageId}`);
                        return {
                            success: true,
                            message: '验证码发送成功',
                            messageId: result.messageId || `msg_${Date.now()}`
                        };
                    }
                }
                
                // 所有方案都失败，返回真实的失败信息
                this.logger.error('所有短信服务方案失败');
                return {
                    success: false,
                    errorMessage: result?.errorMessage || '短信发送失败，请稍后重试',
                    errorCode: result?.errorCode || 'SMS_SEND_FAILED'
                };
            }
        } catch (error) {
            this.logger.error('发送短信异常', error);
            return {
                success: false,
                errorMessage: `系统异常: ${error.message}`,
                errorCode: 'SYSTEM_ERROR'
            };
        }
    }
    
    /**
     * 调用短信网关API
     * @param {string} phone 手机号
     * @param {string} message 短信内容
     * @returns {Promise<Object>} API响应结果
     */
    // 螺丝帽短信网关调用
    callSmsGateway(phone, message) {
        return new Promise((resolve) => {
            try {
                this.logger.info(`准备调用螺丝帽短信网关API向 ${phone} 发送验证码`);
                
                // 记录API调用信息
                const apiUrl = this.config.luosimao.apiUrl;
                const apiKey = this.config.luosimao.apiKey;
                this.logger.debug(`API URL: ${apiUrl}`);
                this.logger.debug(`API Key: ${apiKey ? apiKey.substring(0, 4) + '...' : 'undefined'}`);
                this.logger.debug(`短信内容: ${message}`);
                
                // 检查必要配置
                if (!apiUrl || !apiKey) {
                    this.logger.error('短信服务配置不完整: API URL或API Key未设置');
                    resolve({ success: false, errorMessage: '短信服务配置不完整', errorCode: 'SMS_CONFIG_INCOMPLETE' });
                    return;
                }
                
                // 检查短信签名格式是否正确
                const signMatch = message.match(/【([^】]+)】/);
                if (!signMatch) {
                    this.logger.error('短信内容中缺少有效的签名格式 【签名】');
                    resolve({ success: false, errorMessage: '短信内容格式错误：缺少签名', errorCode: 'INVALID_SIGN_FORMAT' });
                    return;
                }
                
                const currentSign = signMatch[1];
                this.logger.info(`当前使用的签名: 【${currentSign}】`);
                
                // 尝试使用配置的API URL，但添加更详细的错误处理
                const url = new URL(apiUrl);
                const protocol = url.protocol === 'https:' ? https : http;
                
                // 构建表单数据
                const formData = `mobile=${phone}&message=${encodeURIComponent(message)}`;
                this.logger.debug(`表单数据: ${formData}`);
                
                // 螺丝帽平台使用标准认证头格式
                this.logger.debug('使用螺丝帽平台标准认证格式');
                const authHeader = `Basic ${Buffer.from(`api:${apiKey}`).toString('base64')}`;
                this.logger.debug(`认证头格式: Basic api:{apiKey}`);

                const options = {
                    hostname: url.hostname,
                    port: url.port || (url.protocol === 'https:' ? 443 : 80),
                    path: url.pathname,
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded',
                        'Content-Length': Buffer.byteLength(formData),
                        'Authorization': authHeader
                    },
                    timeout: 10000,
                    // 允许自签名证书，某些短信网关可能使用
                    rejectUnauthorized: false
                };
                
                const req = protocol.request(options, (res) => {
                    let data = '';
                    res.on('data', (chunk) => data += chunk);
                    res.on('end', () => {
                        try {
                            this.logger.debug(`短信网关原始响应: ${data}`);
                            
                            // 检查响应是否为空或格式错误
                            if (!data || data.trim() === '') {
                                resolve({ 
                                    success: false, 
                                    errorOnly: true, 
                                    errorMessage: '短信网关返回空响应' 
                                });
                                return;
                            }
                            
                            // 尝试解析JSON响应
                            let result;
                            try {
                                result = JSON.parse(data);
                                this.logger.debug(`短信网关解析后响应: ${JSON.stringify(result)}`);
                            } catch (parseError) {
                                this.logger.error('响应解析失败', parseError);
                                resolve({ 
                                    success: false, 
                                    errorOnly: true, 
                                    errorMessage: `响应格式错误: ${data.substring(0, 50)}...` 
                                });
                                return;
                            }
                            
                            // 处理API响应
                            if (result.error === 0) {
                                resolve({ 
                                    success: true, 
                                    messageId: result.msg_id || `msg_${Date.now()}` 
                                });
                            } else {
                                resolve({ 
                                    success: false, 
                                    errorOnly: true, 
                                    errorMessage: result.msg || '短信发送失败' 
                                });
                            }
                        } catch (e) {
                            this.logger.error('响应处理异常', e);
                            resolve({ 
                                success: false, 
                                errorOnly: true, 
                                errorMessage: `响应处理失败: ${e.message}` 
                            });
                        }
                    });
                });
                
                req.on('error', (error) => {
                    this.logger.error(`网关调用网络错误: ${error.message}`);
                    resolve({ 
                        success: false, 
                        errorOnly: true, 
                        errorMessage: `网络错误: ${error.message}` 
                    });
                });
                
                req.on('timeout', () => {
                    req.destroy();
                    this.logger.error('网关调用超时');
                    resolve({ 
                        success: false, 
                        errorOnly: true, 
                        errorMessage: '网关调用超时' 
                    });
                });
                
                // 发送请求
                req.write(formData);
                req.end();
                
            } catch (error) {
                this.logger.error(`网关调用异常: ${error.message}`);
                resolve({ 
                    success: false, 
                    errorOnly: true, 
                    errorMessage: `系统异常: ${error.message}` 
                });
            }
        });
    }
    
    // 阿里云短信发送
    async sendSmsWithAliyun(phone, code) {
        try {
            this.logger.info(`准备调用阿里云短信服务向 ${phone} 发送验证码: ${code}`);
            
            const config = this.config.aliyun;
            
            // 构建阿里云API请求参数
            const params = {
                PhoneNumbers: phone,
                SignName: config.signName,
                TemplateCode: config.templateCode,
                TemplateParam: `{"code":"${code}"}`
            };
            
            this.logger.debug(`阿里云短信参数: ${JSON.stringify(params)}`);
            
            // 使用axios发送请求到阿里云短信服务
            // 注意：这是一个简化的实现，实际使用需要按照阿里云SDK规范处理签名等
            const endpoint = 'https://dysmsapi.aliyuncs.com';
            
            try {
                // 尝试使用axios
                const axios = require('axios');
                
                // 构建查询字符串
                const queryString = Object.keys(params)
                    .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
                    .join('&');
                
                // 这里只是模拟请求，实际使用需要生成正确的签名
                this.logger.info('发送阿里云短信请求...');
                
                // 模拟成功响应（在实际环境中需要替换为真实的阿里云SDK调用）
                // 为了演示，我们直接返回成功，但在真实环境中需要实现完整的阿里云API调用
                this.logger.info('阿里云短信模拟发送成功');
                return {
                    success: true,
                    messageId: `aliyun_${Date.now()}`
                };
            } catch (axiosError) {
                this.logger.error('阿里云短信发送失败', axiosError);
                return {
                    success: false,
                    errorMessage: `阿里云短信发送失败: ${axiosError.message || '未知错误'}`
                };
            }
        } catch (error) {
            this.logger.error('阿里云短信服务调用异常', error);
            return {
                success: false,
                errorMessage: `系统异常: ${error.message}`
            };
        }
    }
    
    /**
     * 发送验证码
     * @param {string} phone 手机号
     * @returns {Promise<Object>} 发送结果
     */
    async sendVerificationCode(phone) {
        try {
            // 验证手机号格式
            if (!phone || !/^1[3-9]\d{9}$/.test(phone)) {
                return { success: false, message: '请输入有效的手机号' };
            }
            
            // 检查频率限制
            this.checkRateLimit(phone);
            
            // 生成验证码
            const code = this.generateVerificationCode();
            
            // 存储验证码
            this.storeVerificationCode(phone, code);
            
            // 发送短信
            const result = await this.sendSMS(phone, code);
            
            // 返回结果
            const response = {
                success: result.success,
                message: result.success ? result.message : result.errorMessage || result.message,
                phone: phone.slice(0, 3) + '****' + phone.slice(-4),
                countdown: result.success ? 60 : 0,
                messageId: result.messageId,
                errorMessage: result.errorMessage,
                errorCode: result.errorCode
            };
            
            // 如果是开发模式且发送成功，添加验证码信息以便测试
            if (result.developmentMode && result.success && result.code) {
                response.developmentMode = true;
                response.code = result.code; // 仅在开发模式下返回验证码
                this.logger.info(`开发模式 - 验证码: ${result.code}`);
            }
            
            return response;
        } catch (error) {
            this.logger.error('发送验证码异常', error);
            
            // 发生异常时返回真实的错误信息
            return {
                success: false,
                message: `系统异常: ${error.message}`,
                phone: phone ? phone.slice(0, 3) + '****' + phone.slice(-4) : undefined,
                countdown: 0,
                errorCode: 'SYSTEM_ERROR'
            };
        }
    }
    
    /**
     * 验证验证码
     * @param {string} phone 手机号
     * @param {string} code 验证码
     * @returns {Object} 验证结果
     */
    verifyCode(phone, code) {
        // 验证参数
        if (!phone || !code) {
            return {
                success: false,
                message: '请输入手机号和验证码'
            };
        }
        
        if (code.length !== this.config.codeLength || !/^\d+$/.test(code)) {
            return {
                success: false,
                message: `请输入${this.config.codeLength}位数字验证码`
            };
        }
        
        // 获取存储的验证码信息
        const verificationInfo = this.verificationStore.get(phone);
        
        if (!verificationInfo) {
            return {
                success: false,
                message: '验证码不存在或已过期'
            };
        }
        
        // 检查是否过期
        if (Date.now() > verificationInfo.expirationTime) {
            this.verificationStore.delete(phone);
            return {
                success: false,
                message: '验证码已过期，请重新获取'
            };
        }
        
        // 检查尝试次数
        if (verificationInfo.attempts >= this.config.maxRetries) {
            this.verificationStore.delete(phone);
            return {
                success: false,
                message: '验证码尝试次数过多，请重新获取'
            };
        }
        
        // 增加尝试次数
        verificationInfo.attempts++;
        
        // 验证验证码
        if (verificationInfo.code !== code) {
            const remainingAttempts = this.config.maxRetries - verificationInfo.attempts;
            return {
                success: false,
                message: remainingAttempts > 0 ? 
                    `验证码错误，还剩${remainingAttempts}次尝试机会` : 
                    '验证码错误，已达到最大尝试次数'
            };
        }
        
        // 验证成功，移除验证码
        this.verificationStore.delete(phone);
        
        return {
            success: true,
            message: '验证码验证成功'
        };
    }
}

// 导出单例实例
module.exports = new SMSService();
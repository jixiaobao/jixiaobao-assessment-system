const express = require('express');
const router = express.Router();
const emailService = require('../services/enhancedEmailService'); // 使用增强版邮件服务

/**
 * 发送验证码
 * POST /api/email/send-code
 */
router.post('/send-code', async (req, res) => {
    try {
        const { email } = req.body;
        
        // 发送验证码
        const result = await emailService.sendVerificationEmail(email);
        
        // 移除倒计时信息，方便测试
        const { countdown, ...responseData } = result;
        res.json(responseData);
    } catch (error) {
        res.status(400).json({
            success: false,
            message: error.message
        });
    }
});

/**
 * 验证验证码
 * POST /api/email/verify-code
 */
router.post('/verify-code', (req, res) => {
    try {
        const { email, code } = req.body;
        
        // 验证参数
        if (!email || !code || code.length !== 6 || !/^\d+$/.test(code)) {
            return res.status(400).json({
                success: false,
                message: '请输入有效的邮箱地址和6位数字验证码'
            });
        }
        
        // 验证验证码
        const result = emailService.verifyCode(email, code);
        
        res.json(result);
    } catch (error) {
        res.status(400).json({
            success: false,
            message: error.message
        });
    }
});

/**
 * 获取发送冷却时间
 * GET /api/email/remaining-time?email=xxx
 */
router.get('/remaining-time', (req, res) => {
    const { email } = req.query;
    
    if (!email) {
        return res.status(400).json({
            success: false,
            message: '缺少邮箱参数'
        });
    }
    
    const remainingTime = emailService.getRemainingTime(email);
    
    res.json({
        success: true,
        remainingTime
    });
});

/**
 * 获取系统状态
 * GET /api/email/status
 */
router.get('/status', async (req, res) => {
    try {
        // 检查SMTP连接状态
        const connectionStatus = await emailService.verifyConnection();
        
        // 获取系统状态信息
        const statusInfo = emailService.getStatus();
        
        res.json({
            success: true,
            message: connectionStatus ? '邮件验证码系统正常运行' : '系统运行中，但SMTP连接异常',
            time: new Date().toISOString(),
            smtpConnected: connectionStatus,
            systemInfo: statusInfo
        });
    } catch (error) {
        res.json({
            success: false,
            message: '系统状态检查失败',
            error: error.message
        });
    }
});

// 添加定期清理过期验证码的定时任务
setInterval(() => {
    emailService.cleanExpiredCodes();
}, 60000); // 每分钟清理一次

module.exports = router;
const express = require('express');
const router = express.Router();
const smsService = require('../services/smsService');

/**
 * 发送短信验证码
 * POST /api/sms/send-code
 */
router.post('/send-code', async (req, res) => {
    try {
        const { phone } = req.body;
        
        // 发送验证码
        const result = await smsService.sendVerificationCode(phone);
        
        // 返回响应
        res.json(result);
    } catch (error) {
        res.status(400).json({
            success: false,
            message: error.message
        });
    }
});

/**
 * 验证短信验证码
 * POST /api/sms/verify-code
 */
router.post('/verify-code', (req, res) => {
    try {
        const { phone, code } = req.body;
        
        // 验证验证码
        const result = smsService.verifyCode(phone, code);
        
        res.json(result);
    } catch (error) {
        res.status(400).json({
            success: false,
            message: error.message
        });
    }
});

/**
 * 获取服务状态
 * GET /api/sms/status
 */
router.get('/status', (req, res) => {
    res.json({
        success: true,
        message: '短信验证码服务运行正常',
        timestamp: new Date().toISOString()
    });
});

module.exports = router;
const express = require('express');
const dotenv = require('dotenv');
const path = require('path');
const cors = require('cors');

// 加载环境变量
dotenv.config();

// 创建Express应用
const app = express();
const PORT = process.env.PORT || 3000;

// 中间件配置
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));
app.use(express.static(path.join(__dirname, 'public')));

// 记录请求日志的中间件
app.use((req, res, next) => {
    console.log(`[${new Date().toISOString()}] ${req.method} ${req.url}`);
    next();
});

// 导入路由
const emailRoutes = require('./routes/emailRoutes');

// 使用路由
app.use('/api/email', emailRoutes);

// 错误处理中间件
app.use((err, req, res, next) => {
    console.error('服务器错误:', err.stack);
    res.status(500).json({
        success: false,
        message: '服务器内部错误'
    });
});

// 根路径 - 提供前端页面
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// 启动服务器
app.listen(PORT, async () => {
    console.log(`========================================`);
    console.log(`   Trae CN 邮件验证码系统已启动`);
    console.log(`========================================`);
    console.log(`服务器运行在 http://localhost:${PORT}`);
    console.log(`前端页面: http://localhost:${PORT}`);
    console.log(`API基础路径: http://localhost:${PORT}/api/email`);
    console.log(`========================================`);
    
    // 显示配置信息（注意：不要输出密码等敏感信息）
    console.log('\n环境配置信息:');
    console.log(`- 邮件服务器: ${process.env.EMAIL_HOST || '未配置'}`);
    console.log(`- 端口: ${process.env.EMAIL_PORT || '未配置'}`);
    console.log(`- 发件人: ${process.env.EMAIL_FROM || '未配置'}`);
    console.log(`- 验证码有效期: ${process.env.CODE_EXPIRATION || 5}分钟`);
    console.log(`- 发送间隔: 已禁用（方便测试）`);
    console.log('========================================');
    console.log('\n提示: 请确保.env文件中的邮箱配置正确');
    console.log('建议先运行: node send-email-test.js 测试邮件发送功能');
});

module.exports = app;
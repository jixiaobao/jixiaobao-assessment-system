const express = require('express');
const dotenv = require('dotenv');
const path = require('path');
const cors = require('cors');

// 加载环境变量
dotenv.config();

// 创建Express应用
const app = express();
const PORT = process.env.PORT || 3001;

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
const smsRoutes = require('./routes/smsRoutes');

// 使用路由
app.use('/api/sms', smsRoutes);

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
    console.log(`   Trae CN 手机验证码测试系统已启动`);
    console.log(`========================================`);
    console.log(`服务器运行在 http://localhost:${PORT}`);
    console.log(`API文档:`);
    console.log(`- 发送验证码: POST http://localhost:${PORT}/api/sms/send-code`);
    console.log(`- 验证验证码: POST http://localhost:${PORT}/api/sms/verify-code`);
    console.log(`- 服务状态: GET http://localhost:${PORT}/api/sms/status`);
    console.log(`========================================`);
});
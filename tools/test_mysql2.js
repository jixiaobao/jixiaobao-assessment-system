try {
    const mysql = require('mysql2/promise');
    console.log('✅ mysql2 模块已成功加载！');
    console.log('版本:', require('mysql2/package.json').version);
} catch (error) {
    console.error('❌ 无法加载 mysql2 模块:', error.message);
    console.log('请尝试全局安装: npm install -g mysql2');
}
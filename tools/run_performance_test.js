// 简化版性能测试执行脚本
// 直接运行多租户性能测试，无需复杂配置

import * as fs from 'fs';
import * as path from 'path';

console.log('🚀 直接运行多租户性能测试...');

// 获取当前目录路径
const __filename = new URL(import.meta.url).pathname;
const normalizedPath = __filename.startsWith('/') ? __filename.slice(1) : __filename;
const __dirname = path.dirname(normalizedPath);

// 确保报告目录存在
const reportDir = path.join(__dirname, './performance_reports');
if (!fs.existsSync(reportDir)) {
  fs.mkdirSync(reportDir, { recursive: true });
  console.log(`✅ 报告目录已创建: ${reportDir}`);
}

// 检查配置文件
const configPath = path.join(__dirname, 'performance_test_config.json');
if (!fs.existsSync(configPath)) {
  console.error('❌ 配置文件不存在，请先运行 setup_performance_test_env.js');
  process.exit(1);
}

// 直接执行综合性能测试
console.log('\n📊 开始执行多租户综合性能测试...');
console.log('==========================================');
console.log('请确保后端服务正在运行: http://localhost:8080');
console.log('测试过程可能需要较长时间，请耐心等待...');
console.log('==========================================');

// 使用动态导入执行测试
import('./comprehensive_multi_tenant_performance_test.js').then(() => {
  console.log('\n✅ 性能测试已启动！');
}).catch(error => {
  console.error('\n❌ 启动性能测试失败:', error.message);
});
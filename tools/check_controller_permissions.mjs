// 检查控制器权限和多租户配置的分析脚本

console.log('===== 控制器权限和多租户配置分析 =====');
console.log('\n基于系统401未授权错误和数据不显示问题，进行以下分析：');

console.log('\n1. 可能的原因分析：');
console.log('   a) 权限注解缺失：后端Controller可能需要添加权限注解才能被访问');
console.log('   b) 多租户权限过滤：租户权限控制可能阻止了数据访问');
console.log('   c) Token传递问题：前端可能未正确传递token到后端');
console.log('   d) 租户ID匹配问题：数据库中的tenant_id可能与当前租户不匹配');

console.log('\n2. 后端Controller检查要点：');
console.log('   - 检查SaasTrainingRecordController是否有@RequiresPermissions或@PreAuthorize注解');
console.log('   - 验证TenantContextHolder是否正确设置和获取当前租户ID');
console.log('   - 确认Service层是否正确应用了租户过滤条件');

console.log('\n3. 前端检查要点：');
console.log('   - 确认前端是否从cookie中正确获取Admin-Token');
console.log('   - 验证请求头中是否包含Authorization: Bearer token');
console.log('   - 检查前端控制台是否有token相关错误');

console.log('\n4. 多租户数据隔离检查：');
console.log('   - 确认数据库中的saas_training_record表包含tenant_id字段');
console.log('   - 验证表中存在tenant_id为1的数据（与前端默认租户ID匹配）');
console.log('   - 检查后端查询是否添加了租户过滤条件');

console.log('\n5. 建议解决方案：');
console.log('   a) 为Controller添加适当的权限注解，如@RequiresPermissions("saas:training:list")');
console.log('   b) 确保TenantContextHolder在请求处理过程中正确设置');
console.log('   c) 验证前端token存储和传递机制正常工作');
console.log('   d) 确认数据库中的记录与当前租户ID匹配');

console.log('\n===== 分析完成 =====');
console.log('请根据以上分析检查相关代码和配置。');
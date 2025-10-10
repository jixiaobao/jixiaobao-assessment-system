# 数据迁移工具安全性验证说明

## 验证目标

本验证工具用于测试数据迁移过程中的以下关键指标：
- ✅ **迁移过程安全可靠**
- ✅ **数据完整性得到保证** 
- ✅ **迁移失败可回滚**

## 验证工具介绍

`test_migration_safety.js` 是一个基于 Node.js 的验证脚本，它通过模拟真实的数据库迁移场景，全面测试迁移工具的安全性、完整性和可回滚性。

### 主要功能

1. **测试环境自动设置与清理**
   - 自动创建测试数据库表
   - 生成指定数量的测试数据
   - 测试完成后自动清理环境

2. **安全性验证**
   - 模拟事务性迁移过程
   - 测试异常捕获和错误处理机制
   - 验证迁移过程的稳定性

3. **数据完整性验证**
   - 对比源数据和目标数据的记录数量
   - 逐行验证数据内容是否完全一致
   - 检测潜在的数据丢失或损坏问题

4. **回滚功能验证**
   - 模拟迁移过程中的失败场景
   - 验证事务回滚是否正确执行
   - 确认错误情况下数据的一致性

5. **详细的测试报告**
   - 实时日志输出
   - JSON格式的详细报告文件
   - 错误记录和分析

## 使用方法

### 前置条件

- Node.js 环境
- MySQL 数据库（需要两个可访问的数据库实例）
- 安装依赖：`npm install mysql2`

### 配置说明

在运行脚本前，请修改以下配置信息：

```javascript
const testConfig = {
    sourceDb: {
        host: 'localhost',
        user: 'root',
        password: 'password', // 修改为实际密码
        database: 'test_source_db'
    },
    targetDb: {
        host: 'localhost',
        user: 'root',
        password: 'password', // 修改为实际密码
        database: 'test_target_db'
    },
    testTableName: 'test_migration_table',
    testRecordCount: 1000
};
```

### 运行验证

1. 安装依赖：
```bash
npm install mysql2
```

2. 运行验证脚本：
```bash
node test_migration_safety.js
```

## 验证结果解读

脚本运行完成后，将输出以下信息：

- **验证摘要**：显示三个主要验证项目的通过情况
- **错误列表**：记录所有遇到的错误
- **详细报告**：保存到 `../logs/migration_verification_report.json`

### 验证通过标准

所有三个关键指标都必须通过：
- ✅ 迁移过程安全可靠
- ✅ 数据完整性得到保证  
- ✅ 迁移失败可回滚

## 日志文件

- **运行日志**：`../logs/migration_verification.log`
- **结果报告**：`../logs/migration_verification_report.json`

## 注意事项

1. 请确保测试数据库存在且有足够权限
2. 验证过程会在数据库中创建和删除测试表，请在非生产环境运行
3. 对于大规模数据测试，可以调整 `testRecordCount` 参数
4. 如遇连接问题，请检查数据库配置和网络连接

## 集成到CI/CD

此验证脚本可以集成到CI/CD流程中，作为数据迁移工具发布前的自动化验证步骤。示例Jenkins配置：

```groovy
stage('验证数据迁移工具') {
    steps {
        sh 'cd tools && node test_migration_safety.js'
    }
    post {
        always {
            archiveArtifacts artifacts: 'logs/*', fingerprint: true
        }
    }
}
```

## 故障排除

常见问题：

1. **数据库连接失败**：检查数据库配置和服务状态
2. **权限不足**：确保用户有足够权限执行表创建和数据操作
3. **内存限制**：对于大量测试数据，可能需要调整Node.js内存限制

如有其他问题，请查看日志文件获取详细错误信息。
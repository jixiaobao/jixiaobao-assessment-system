// 租户数据导出功能测试脚本
const mysql = require('mysql2/promise');
const axios = require('axios');
const fs = require('fs');
const path = require('path');

// 配置信息
const config = {
    db: {
        host: 'localhost',
        port: 3306,
        user: 'root',
        password: 'password', // 请根据实际数据库密码修改
        database: 'ry-vue'
    },
    api: {
        baseUrl: 'http://localhost:8080',
        tenant1Token: 'Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...', // 租户1的token
        tenant2Token: 'Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...', // 租户2的token
        noPermissionToken: 'Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...' // 无权限用户的token
    }
};

// 测试数据
const testData = {
    smallDataSet: {
        limit: 10, // 小数据集，应该直接导出成功
        dataType: 'basic_data'
    },
    largeDataSet: {
        limit: 10000, // 大数据集，应该触发限制或异步处理
        dataType: 'large_data'
    }
};

// 日志函数
function log(message) {
    console.log(`[${new Date().toISOString()}] ${message}`);
}

// 错误处理函数
function handleError(error, context) {
    log(`错误 (${context}): ${error.message || error}`);
    console.error(error.stack || error);
}

// 创建测试表（如果不存在）
async function createTestTables(db) {
    try {
        log('创建测试表...');
        
        // 创建导出任务表
        await db.execute(`
            CREATE TABLE IF NOT EXISTS saas_data_export_task (
                id VARCHAR(64) NOT NULL,
                tenant_id VARCHAR(32) NOT NULL,
                request_id VARCHAR(64) NOT NULL,
                user_id VARCHAR(64) NOT NULL,
                data_type VARCHAR(64) NOT NULL,
                status VARCHAR(20) NOT NULL,
                download_url VARCHAR(512),
                file_path VARCHAR(512),
                file_size BIGINT,
                record_count INT,
                start_time DATETIME,
                end_time DATETIME,
                error_message TEXT,
                request_params TEXT,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (id),
                INDEX idx_tenant_id (tenant_id),
                INDEX idx_request_id (request_id),
                INDEX idx_status (status)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
        `);
        
        // 创建导出审计日志表
        await db.execute(`
            CREATE TABLE IF NOT EXISTS saas_export_audit_log (
                id BIGINT AUTO_INCREMENT,
                tenant_id VARCHAR(32) NOT NULL,
                user_id VARCHAR(64) NOT NULL,
                operation_type VARCHAR(32) NOT NULL,
                data_type VARCHAR(64) NOT NULL,
                record_count INT,
                ip_address VARCHAR(45),
                user_agent TEXT,
                success BOOLEAN NOT NULL,
                error_message TEXT,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (id),
                INDEX idx_tenant_id (tenant_id),
                INDEX idx_user_id (user_id),
                INDEX idx_created_at (created_at)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
        `);
        
        log('测试表创建成功');
    } catch (error) {
        handleError(error, '创建测试表');
        throw error;
    }
}

// 清理测试数据
async function cleanTestData(db) {
    try {
        log('清理测试数据...');
        await db.execute('DELETE FROM saas_data_export_task WHERE created_at > DATE_SUB(NOW(), INTERVAL 1 DAY)');
        await db.execute('DELETE FROM saas_export_audit_log WHERE created_at > DATE_SUB(NOW(), INTERVAL 1 DAY)');
        log('测试数据清理成功');
    } catch (error) {
        handleError(error, '清理测试数据');
        throw error;
    }
}

// 测试1: 有权限用户导出小数据集
async function testAuthorizedSmallExport() {
    log('\n=== 测试1: 有权限用户导出小数据集 ===');
    try {
        const response = await axios.post(
            `${config.api.baseUrl}/saas/export/data`,
            testData.smallDataSet,
            {
                headers: {
                    'Authorization': config.api.tenant1Token,
                    'Content-Type': 'application/json'
                }
            }
        );
        
        log('导出响应:', JSON.stringify(response.data, null, 2));
        
        if (response.data.code === 200 && response.data.task) {
            log('✓ 测试1通过: 有权限用户成功请求导出');
            return response.data.task.requestId || response.data.task.id;
        } else {
            log('✗ 测试1失败: 导出请求未成功');
            return null;
        }
    } catch (error) {
        handleError(error, '有权限用户导出测试');
        log('✗ 测试1失败: 导出请求异常');
        return null;
    }
}

// 测试2: 无权限用户导出数据
async function testUnauthorizedExport() {
    log('\n=== 测试2: 无权限用户导出数据 ===');
    try {
        const response = await axios.post(
            `${config.api.baseUrl}/saas/export/data`,
            testData.smallDataSet,
            {
                headers: {
                    'Authorization': config.api.noPermissionToken,
                    'Content-Type': 'application/json'
                }
            }
        );
        
        log('导出响应:', JSON.stringify(response.data, null, 2));
        log('✗ 测试2失败: 无权限用户成功导出数据');
        return false;
    } catch (error) {
        if (error.response && error.response.status === 403) {
            log('✓ 测试2通过: 无权限用户被正确拒绝');
            return true;
        } else {
            handleError(error, '无权限用户导出测试');
            log('✗ 测试2失败: 无权限用户导出结果不符合预期');
            return false;
        }
    }
}

// 测试3: 验证导出日志记录
async function testExportLogging(db, requestId) {
    log('\n=== 测试3: 验证导出日志记录 ===');
    try {
        const [logs] = await db.execute(
            'SELECT * FROM saas_export_audit_log WHERE created_at > DATE_SUB(NOW(), INTERVAL 30 MINUTE) ORDER BY created_at DESC LIMIT 1'
        );
        
        if (logs && logs.length > 0) {
            const logEntry = logs[0];
            log('日志记录:', logEntry);
            
            if (logEntry.tenant_id && logEntry.user_id && logEntry.operation_type && logEntry.data_type) {
                log('✓ 测试3通过: 导出日志记录完整');
                return true;
            } else {
                log('✗ 测试3失败: 导出日志记录不完整');
                return false;
            }
        } else {
            log('✗ 测试3失败: 未找到导出日志记录');
            return false;
        }
    } catch (error) {
        handleError(error, '导出日志记录测试');
        log('✗ 测试3失败: 查询导出日志异常');
        return false;
    }
}

// 测试4: 导出大数据集（测试数据量限制）
async function testLargeDataExportLimit() {
    log('\n=== 测试4: 导出大数据集（测试数据量限制） ===');
    try {
        const response = await axios.post(
            `${config.api.baseUrl}/saas/export/data`,
            testData.largeDataSet,
            {
                headers: {
                    'Authorization': config.api.tenant1Token,
                    'Content-Type': 'application/json'
                }
            }
        );
        
        if (response.data.code === 400 && response.data.msg.includes('数据量')) {
            log('✓ 测试4通过: 大数据量导出被正确拒绝');
            return true;
        } else if (response.data.code === 200 && response.data.task) {
            log('✓ 测试4通过: 大数据量导出被异步处理');
            return true;
        } else {
            log('✗ 测试4失败: 大数据量导出处理不符合预期');
            return false;
        }
    } catch (error) {
        if (error.response && error.response.data && error.response.data.msg && error.response.data.msg.includes('数据量')) {
            log('✓ 测试4通过: 大数据量导出被正确拒绝');
            return true;
        }
        handleError(error, '大数据量导出测试');
        log('✗ 测试4失败: 大数据量导出异常');
        return false;
    }
}

// 测试5: 验证导出任务状态查询
async function testExportStatusQuery(requestId) {
    log('\n=== 测试5: 验证导出任务状态查询 ===');
    try {
        const response = await axios.get(
            `${config.api.baseUrl}/saas/export/status/${requestId}`,
            {
                headers: {
                    'Authorization': config.api.tenant1Token
                }
            }
        );
        
        log('状态查询响应:', JSON.stringify(response.data, null, 2));
        
        if (response.data.code === 200 && response.data.task && response.data.task.tenantId) {
            log('✓ 测试5通过: 导出任务状态查询成功且包含租户标识');
            return true;
        } else {
            log('✗ 测试5失败: 导出任务状态查询不符合预期');
            return false;
        }
    } catch (error) {
        handleError(error, '导出任务状态查询测试');
        log('✗ 测试5失败: 导出任务状态查询异常');
        return false;
    }
}

// 测试6: 验证跨租户访问控制
async function testCrossTenantAccessControl(requestId) {
    log('\n=== 测试6: 验证跨租户访问控制 ===');
    try {
        const response = await axios.get(
            `${config.api.baseUrl}/saas/export/status/${requestId}`,
            {
                headers: {
                    'Authorization': config.api.tenant2Token
                }
            }
        );
        
        log('跨租户访问响应:', JSON.stringify(response.data, null, 2));
        log('✗ 测试6失败: 跨租户访问被允许');
        return false;
    } catch (error) {
        if (error.response && error.response.status === 403) {
            log('✓ 测试6通过: 跨租户访问被正确拒绝');
            return true;
        } else {
            handleError(error, '跨租户访问控制测试');
            log('✗ 测试6失败: 跨租户访问控制不符合预期');
            return false;
        }
    }
}

// 测试7: 验证批量导出功能
async function testBatchExport() {
    log('\n=== 测试7: 验证批量导出功能 ===');
    try {
        const response = await axios.post(
            `${config.api.baseUrl}/saas/export/batch`,
            testData.largeDataSet,
            {
                headers: {
                    'Authorization': config.api.tenant1Token,
                    'Content-Type': 'application/json'
                }
            }
        );
        
        log('批量导出响应:', JSON.stringify(response.data, null, 2));
        
        if (response.data.code === 200 && response.data.taskId) {
            log('✓ 测试7通过: 批量导出任务提交成功');
            return response.data.taskId;
        } else {
            log('✗ 测试7失败: 批量导出任务提交失败');
            return null;
        }
    } catch (error) {
        handleError(error, '批量导出测试');
        log('✗ 测试7失败: 批量导出任务提交异常');
        return null;
    }
}

// 主测试函数
async function runTests() {
    let db = null;
    let requestId = null;
    let batchTaskId = null;
    const testResults = [];
    
    try {
        log('开始租户数据导出功能测试...');
        
        // 连接数据库
        log('连接数据库...');
        db = await mysql.createConnection(config.db);
        log('数据库连接成功');
        
        // 创建测试表
        await createTestTables(db);
        
        // 测试1: 有权限用户导出小数据集
        requestId = await testAuthorizedSmallExport();
        testResults.push({ name: '测试1: 有权限用户导出小数据集', passed: !!requestId });
        
        // 测试2: 无权限用户导出数据
        const test2Passed = await testUnauthorizedExport();
        testResults.push({ name: '测试2: 无权限用户导出数据', passed: test2Passed });
        
        // 测试3: 验证导出日志记录
        if (requestId) {
            const test3Passed = await testExportLogging(db, requestId);
            testResults.push({ name: '测试3: 验证导出日志记录', passed: test3Passed });
        } else {
            testResults.push({ name: '测试3: 验证导出日志记录', passed: false, skipped: true });
        }
        
        // 测试4: 导出大数据集（测试数据量限制）
        const test4Passed = await testLargeDataExportLimit();
        testResults.push({ name: '测试4: 导出大数据集（测试数据量限制）', passed: test4Passed });
        
        // 测试5: 验证导出任务状态查询
        if (requestId) {
            const test5Passed = await testExportStatusQuery(requestId);
            testResults.push({ name: '测试5: 验证导出任务状态查询', passed: test5Passed });
        } else {
            testResults.push({ name: '测试5: 验证导出任务状态查询', passed: false, skipped: true });
        }
        
        // 测试6: 验证跨租户访问控制
        if (requestId) {
            const test6Passed = await testCrossTenantAccessControl(requestId);
            testResults.push({ name: '测试6: 验证跨租户访问控制', passed: test6Passed });
        } else {
            testResults.push({ name: '测试6: 验证跨租户访问控制', passed: false, skipped: true });
        }
        
        // 测试7: 验证批量导出功能
        batchTaskId = await testBatchExport();
        testResults.push({ name: '测试7: 验证批量导出功能', passed: !!batchTaskId });
        
        // 打印测试结果摘要
        log('\n=== 测试结果摘要 ===');
        let passedCount = 0;
        let skippedCount = 0;
        
        testResults.forEach(result => {
            if (result.skipped) {
                log(`[跳过] ${result.name}`);
                skippedCount++;
            } else if (result.passed) {
                log(`[通过] ${result.name}`);
                passedCount++;
            } else {
                log(`[失败] ${result.name}`);
            }
        });
        
        log(`\n测试统计: 通过 ${passedCount} / 总共 ${testResults.length} (跳过 ${skippedCount})`);
        
        if (passedCount === testResults.length - skippedCount) {
            log('✓ 所有测试通过!');
        } else {
            log('✗ 部分测试失败，请检查错误信息。');
        }
        
    } catch (error) {
        handleError(error, '测试执行');
        log('✗ 测试执行失败');
    } finally {
        // 清理测试数据
        try {
            if (db) {
                await cleanTestData(db);
                await db.end();
                log('数据库连接已关闭');
            }
        } catch (error) {
            handleError(error, '测试清理');
        }
        
        log('测试完成');
    }
}

// 启动测试
if (require.main === module) {
    runTests();
}

// 导出runTests函数供其他模块调用
module.exports = { runTests };
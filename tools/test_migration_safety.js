/**
 * 数据迁移工具安全性和可靠性验证脚本
 * 用于验证：
 * 1. 迁移过程安全可靠
 * 2. 数据完整性得到保证
 * 3. 迁移失败可回滚
 */

import mysql from 'mysql2/promise';
import fs from 'fs';
import path from 'path';

// 日志记录
import { fileURLToPath } from 'url';
import { dirname } from 'path';
const __filename = fileURLToPath(import.meta.url);
const __dirname = dirname(__filename);
const logFile = path.join(__dirname, '../logs/migration_verification.log');
function log(message) {
    const timestamp = new Date().toISOString();
    const logMessage = `[${timestamp}] ${message}\n`;
    console.log(logMessage.trim());
    fs.appendFileSync(logFile, logMessage);
}

// 测试配置
const testConfig = {
    sourceDb: {
        host: 'localhost',
        user: 'root',
        password: 'password', // 请修改为实际密码
        database: 'test_source_db'
    },
    targetDb: {
        host: 'localhost',
        user: 'root',
        password: 'password', // 请修改为实际密码
        database: 'test_target_db'
    },
    testTableName: 'test_migration_table',
    testRecordCount: 1000
};

// 测试结果对象
const testResults = {
    safetyVerified: false,
    integrityVerified: false,
    rollbackVerified: false,
    startTime: new Date(),
    endTime: null,
    errors: []
};

// 清理测试环境
async function cleanupTestEnvironment() {
    log('清理测试环境...');
    try {
        // 连接到源数据库
        const sourceConn = await mysql.createConnection(testConfig.sourceDb);
        await sourceConn.query(`DROP TABLE IF EXISTS ${testConfig.testTableName}`);
        await sourceConn.end();
        
        // 连接到目标数据库
        const targetConn = await mysql.createConnection(testConfig.targetDb);
        await targetConn.query(`DROP TABLE IF EXISTS ${testConfig.testTableName}`);
        await targetConn.end();
        
        log('测试环境清理完成');
    } catch (error) {
        log(`清理环境失败: ${error.message}`);
        testResults.errors.push(`清理失败: ${error.message}`);
    }
}

// 设置测试环境
async function setupTestEnvironment() {
    log('设置测试环境...');
    try {
        // 连接到源数据库
        const sourceConn = await mysql.createConnection(testConfig.sourceDb);
        
        // 创建测试表
        await sourceConn.query(`
            CREATE TABLE ${testConfig.testTableName} (
                id INT PRIMARY KEY AUTO_INCREMENT,
                name VARCHAR(100) NOT NULL,
                value INT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        `);
        
        // 插入测试数据
        log(`插入 ${testConfig.testRecordCount} 条测试数据...`);
        const values = [];
        for (let i = 1; i <= testConfig.testRecordCount; i++) {
            values.push(`('Test Name ${i}', ${i})`);
        }
        
        // 分批插入
        const batchSize = 100;
        for (let i = 0; i < values.length; i += batchSize) {
            const batch = values.slice(i, i + batchSize);
            await sourceConn.query(
                `INSERT INTO ${testConfig.testTableName} (name, value) VALUES ${batch.join(', ')}`
            );
        }
        
        await sourceConn.end();
        log('测试环境设置完成');
        return true;
    } catch (error) {
        log(`设置环境失败: ${error.message}`);
        testResults.errors.push(`设置失败: ${error.message}`);
        return false;
    }
}

// 验证数据完整性
async function verifyDataIntegrity() {
    log('验证数据完整性...');
    try {
        // 连接到源数据库
        const sourceConn = await mysql.createConnection(testConfig.sourceDb);
        const [sourceData] = await sourceConn.query(
            `SELECT * FROM ${testConfig.testTableName} ORDER BY id`
        );
        await sourceConn.end();
        
        // 连接到目标数据库
        const targetConn = await mysql.createConnection(testConfig.targetDb);
        const [targetData] = await mysql.promise().query(
            `SELECT * FROM ${testConfig.testTableName} ORDER BY id`
        );
        await targetConn.end();
        
        // 验证记录数
        if (sourceData.length !== targetData.length) {
            log(`记录数不匹配: 源表 ${sourceData.length} 条，目标表 ${targetData.length} 条`);
            return false;
        }
        
        // 验证每条记录
        let dataMatch = true;
        for (let i = 0; i < sourceData.length; i++) {
            const sourceRecord = sourceData[i];
            const targetRecord = targetData[i];
            
            if (sourceRecord.name !== targetRecord.name || sourceRecord.value !== targetRecord.value) {
                log(`记录 ${i + 1} 数据不匹配: 源${JSON.stringify(sourceRecord)}，目标${JSON.stringify(targetRecord)}`);
                dataMatch = false;
                break;
            }
        }
        
        if (dataMatch) {
            log('数据完整性验证通过');
            testResults.integrityVerified = true;
            return true;
        } else {
            log('数据完整性验证失败');
            return false;
        }
    } catch (error) {
        log(`数据完整性验证失败: ${error.message}`);
        testResults.errors.push(`完整性验证失败: ${error.message}`);
        return false;
    }
}

// 模拟安全的迁移过程
async function simulateSafeMigration() {
    log('模拟安全的迁移过程...');
    try {
        // 连接到目标数据库
        const targetConn = await mysql.createConnection(testConfig.targetDb);
        
        // 开始事务
        await targetConn.beginTransaction();
        
        try {
            // 创建目标表
            await targetConn.query(`
                CREATE TABLE ${testConfig.testTableName} (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    name VARCHAR(100) NOT NULL,
                    value INT NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            `);
            
            // 从源数据库读取并迁移数据
            const sourceConn = await mysql.createConnection(testConfig.sourceDb);
            const [sourceData] = await sourceConn.query(
                `SELECT * FROM ${testConfig.testTableName}`
            );
            await sourceConn.end();
            
            // 分批迁移数据
            log(`开始分批迁移 ${sourceData.length} 条记录...`);
            const batchSize = 100;
            for (let i = 0; i < sourceData.length; i += batchSize) {
                const batch = sourceData.slice(i, i + batchSize);
                
                const values = batch.map(row => 
                    `('${row.name.replace(/'/g, "''")}', ${row.value})`
                ).join(', ');
                
                await targetConn.query(
                    `INSERT INTO ${testConfig.testTableName} (name, value) VALUES ${values}`
                );
                
                log(`已迁移批次 ${Math.floor(i / batchSize) + 1}，共 ${i + batch.length} 条记录`);
            }
            
            // 提交事务
            await targetConn.commit();
            log('迁移事务成功提交');
            testResults.safetyVerified = true;
            return true;
        } catch (error) {
            // 发生错误时回滚事务
            await targetConn.rollback();
            log(`迁移过程中发生错误，事务已回滚: ${error.message}`);
            return false;
        } finally {
            await targetConn.end();
        }
    } catch (error) {
        log(`迁移过程失败: ${error.message}`);
        testResults.errors.push(`迁移失败: ${error.message}`);
        return false;
    }
}

// 模拟迁移失败并验证回滚
async function simulateRollback() {
    log('模拟迁移失败并验证回滚机制...');
    try {
        // 先清理目标表
        const targetConn = await mysql.createConnection(testConfig.targetDb);
        await targetConn.query(`DROP TABLE IF EXISTS ${testConfig.testTableName}`);
        await targetConn.end();
        
        // 重新开始迁移，但故意在中间失败
        const newTargetConn = await mysql.createConnection(testConfig.targetDb);
        await newTargetConn.beginTransaction();
        
        try {
            // 创建表
            await newTargetConn.query(`
                CREATE TABLE ${testConfig.testTableName} (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    name VARCHAR(100) NOT NULL,
                    value INT NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            `);
            
            // 迁移一部分数据
            const sourceConn = await mysql.createConnection(testConfig.sourceDb);
            const [sourceData] = await sourceConn.query(
                `SELECT * FROM ${testConfig.testTableName} LIMIT 500`
            );
            await sourceConn.end();
            
            // 插入部分数据
            const values = sourceData.map(row => 
                `('${row.name.replace(/'/g, "''")}', ${row.value})`
            ).join(', ');
            
            await newTargetConn.query(
                `INSERT INTO ${testConfig.testTableName} (name, value) VALUES ${values}`
            );
            
            log('已插入500条记录，现在故意制造错误...');
            
            // 故意制造错误，测试回滚
            await newTargetConn.query('SELECT * FROM non_existent_table');
            
            // 这里不会执行到，因为上面的语句会抛出错误
            await newTargetConn.commit();
            return false;
        } catch (error) {
            // 预期会走到这里，执行回滚
            await newTargetConn.rollback();
            log(`预期的错误已发生，事务已回滚: ${error.message}`);
            
            // 验证目标表是否被清理
            const checkConn = await mysql.createConnection(testConfig.targetDb);
            const [tables] = await checkConn.query(
                `SHOW TABLES LIKE '${testConfig.testTableName}'`
            );
            await checkConn.end();
            
            if (tables.length === 0) {
                log('回滚验证成功：目标表已被清理');
                testResults.rollbackVerified = true;
                return true;
            } else {
                log('回滚验证失败：目标表仍然存在');
                return false;
            }
        } finally {
            await newTargetConn.end();
        }
    } catch (error) {
        log(`回滚测试失败: ${error.message}`);
        testResults.errors.push(`回滚测试失败: ${error.message}`);
        return false;
    }
}

// 运行所有验证测试
async function runAllVerifications() {
    log('开始执行数据迁移工具验证测试...');
    
    try {
        // 1. 清理测试环境
        await cleanupTestEnvironment();
        
        // 2. 设置测试环境
        const setupSuccess = await setupTestEnvironment();
        if (!setupSuccess) {
            throw new Error('测试环境设置失败');
        }
        
        // 3. 测试安全迁移
        const migrationSuccess = await simulateSafeMigration();
        if (migrationSuccess) {
            // 4. 验证数据完整性
            await verifyDataIntegrity();
        }
        
        // 5. 测试回滚功能
        await simulateRollback();
        
        // 输出最终结果
        testResults.endTime = new Date();
        const duration = (testResults.endTime - testResults.startTime) / 1000;
        
        log('\n======== 验证结果摘要 ========');
        log(`迁移过程安全可靠: ${testResults.safetyVerified ? 'PASS' : 'FAIL'}`);
        log(`数据完整性得到保证: ${testResults.integrityVerified ? 'PASS' : 'FAIL'}`);
        log(`迁移失败可回滚: ${testResults.rollbackVerified ? 'PASS' : 'FAIL'}`);
        log(`测试持续时间: ${duration} 秒`);
        
        if (testResults.errors.length > 0) {
            log('\n错误列表:');
            testResults.errors.forEach((error, index) => {
                log(`${index + 1}. ${error}`);
            });
        }
        
        // 生成报告文件
        const reportFile = path.join(__dirname, '../logs/migration_verification_report.json');
        fs.writeFileSync(reportFile, JSON.stringify(testResults, null, 2));
        log(`\n详细报告已保存到: ${reportFile}`);
        
        // 判断是否全部验证通过
        const allPassed = testResults.safetyVerified && 
                          testResults.integrityVerified && 
                          testResults.rollbackVerified;
        
        log(`\n验证结论: ${allPassed ? '所有验证项目通过!' : '部分验证项目失败，请检查错误信息。'}`);
        
        return allPassed;
    } catch (error) {
        log(`验证过程发生严重错误: ${error.message}`);
        return false;
    } finally {
        // 最后清理测试环境
        await cleanupTestEnvironment();
    }
}

// 执行验证
runAllVerifications().then(success => {
    process.exit(success ? 0 : 1);
});
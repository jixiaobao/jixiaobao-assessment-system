// 检查saas_training_record表完整性脚本
const mysql = require('mysql2');

// 连接配置
const connection = mysql.createConnection({
    host: 'localhost',     // MySQL主机地址
    user: 'root',          // MySQL用户名
    password: 'dianjisoft',  // MySQL密码
    port: 3306,            // MySQL端口号
    database: 'ry-vue'     // 项目数据库名
});

console.log('🔍 检查saas_training_record表完整性');
console.log(`连接配置：主机=${connection.config.host}，数据库=${connection.config.database}`);
console.log('正在连接到数据库...\n');

try {
    connection.connect((err) => {
        if (err) {
            console.error('❌ 连接数据库失败: ', err);
            return;
        }
        
        console.log('✅ 成功连接到数据库！\n');
        
        // 1. 检查表是否存在
        console.log('📋 检查saas_training_record表是否存在...');
        connection.query(
            "SELECT table_name FROM information_schema.tables WHERE table_schema = ? AND table_name = ?",
            [connection.config.database, 'saas_training_record'],
            (err, results) => {
                if (err) {
                    console.error('❌ 查询表信息失败: ', err);
                    connection.end();
                    return;
                }
                
                if (results.length === 0) {
                    console.log('❌ 错误：saas_training_record表不存在！');
                    connection.end();
                    return;
                }
                
                console.log('✅ saas_training_record表存在\n');
                
                // 2. 检查表结构
                console.log('📊 检查表结构...');
                connection.query('DESCRIBE saas_training_record', (err, structureResults) => {
                    if (err) {
                        console.error('❌ 查询表结构失败: ', err);
                    } else {
                        console.log('✅ 表结构信息:');
                        console.log('+------------------+--------------+------+-----+---------+----------------+');
                        console.log('| 列名             | 数据类型     | 允许空 | 键  | 默认值  | 额外信息       |');
                        console.log('+------------------+--------------+------+-----+---------+----------------+');
                        
                        structureResults.forEach(row => {
                            console.log(
                                `| ${row.Field.padEnd(16)} | ${row.Type.padEnd(12)} | ${row.Null.padEnd(6)} | ${row.Key.padEnd(3)} | ${(row.Default || '').padEnd(7)} | ${row.Extra.padEnd(14)} |`
                            );
                        });
                        
                        console.log('+------------------+--------------+------+-----+---------+----------------+\n');
                    }
                    
                    // 3. 检查索引
                    console.log('🔍 检查索引信息...');
                    connection.query(
                        "SHOW INDEX FROM saas_training_record",
                        (err, indexResults) => {
                            if (err) {
                                console.error('❌ 查询索引信息失败: ', err);
                            } else {
                                if (indexResults.length === 0) {
                                    console.log('⚠️ 警告：saas_training_record表没有索引！');
                                } else {
                                    console.log('✅ 索引信息:');
                                    indexResults.forEach((index, i) => {
                                        console.log(`${i + 1}. 索引名: ${index.Key_name}, 列: ${index.Column_name}, 类型: ${index.Index_type}`);
                                    });
                                }
                            }
                            
                            // 4. 检查记录数量
                            console.log('\n🔢 检查记录数量...');
                            connection.query(
                                "SELECT COUNT(*) AS record_count FROM saas_training_record",
                                (err, countResults) => {
                                    if (err) {
                                        console.error('❌ 查询记录数量失败: ', err);
                                    } else {
                                        const recordCount = countResults[0].record_count;
                                        console.log(`✅ 表中共有 ${recordCount} 条记录`);
                                        
                                        // 如果有记录，显示前5条
                                        if (recordCount > 0) {
                                            console.log('\n📋 显示前5条记录（如果有）:');
                                            connection.query(
                                                "SELECT * FROM saas_training_record LIMIT 5",
                                                (err, dataResults) => {
                                                    if (err) {
                                                        console.error('❌ 查询记录失败: ', err);
                                                    } else {
                                                        console.log('记录详情:');
                                                        dataResults.forEach((record, i) => {
                                                            console.log(`\n记录 ${i + 1}:`);
                                                            // 简单显示几个关键字段
                                                            for (const key in record) {
                                                                if (record.hasOwnProperty(key)) {
                                                                    console.log(`  ${key}: ${record[key] || 'NULL'}`);
                                                                }
                                                            }
                                                        });
                                                    }
                                                    
                                                    // 5. 完整性评估
                                                    console.log('\n📝 表完整性评估:');
                                                    console.log('----------------------------------------');
                                                    console.log('✅ 表存在: ✓');
                                                    console.log(`✅ 表结构完整: ${structureResults.length > 0 ? '✓' : '✗'}`);
                                                    console.log(`✅ 包含索引: ${indexResults.length > 0 ? '✓' : '✗'}`);
                                                    console.log(`✅ 包含数据: ${recordCount > 0 ? '✓' : '✗'}`);
                                                    console.log('----------------------------------------');
                                                    
                                                    // 关闭连接
                                                    connection.end((err) => {
                                                        if (err) {
                                                            console.error('❌ 关闭连接失败: ', err);
                                                        } else {
                                                            console.log('\n✅ MySQL连接已关闭');
                                                            console.log('\n🎉 检查完成！');
                                                        }
                                                    });
                                                }
                                            );
                                        } else {
                                            // 完整性评估
                                            console.log('\n📝 表完整性评估:');
                                            console.log('----------------------------------------');
                                            console.log('✅ 表存在: ✓');
                                            console.log(`✅ 表结构完整: ${structureResults.length > 0 ? '✓' : '✗'}`);
                                            console.log(`✅ 包含索引: ${indexResults.length > 0 ? '✓' : '✗'}`);
                                            console.log(`✅ 包含数据: ✗ (表为空)`);
                                            console.log('----------------------------------------');
                                            
                                            // 关闭连接
                                            connection.end((err) => {
                                                if (err) {
                                                    console.error('❌ 关闭连接失败: ', err);
                                                } else {
                                                    console.log('\n✅ MySQL连接已关闭');
                                                    console.log('\n🎉 检查完成！');
                                                }
                                            });
                                        }
                                    }
                                }
                            );
                        }
                    );
                });
            }
        );
    });
} catch (error) {
    console.error('❌ 发生错误: ', error);
}
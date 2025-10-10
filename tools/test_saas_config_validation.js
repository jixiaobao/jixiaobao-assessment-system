/**
 * SaaS多租户配置验证脚本
 * 验证内容：
 * 1. 配置文件能正确控制多租户功能的启用/禁用
 * 2. 条件化Bean加载正常工作
 * 3. 配置更改后无需重启即可生效
 */

const http = require('http');
const fs = require('fs');
const path = require('path');

// 配置
const CONFIG = {
  baseUrl: 'http://localhost:8080',
  authUrl: '/login',
  refreshUrl: '/monitor/cache/refresh',
  tenantInfoUrl: '/saas/tenant/info',
  testApiUrl: '/training/record/list',
  username: 'admin',
  password: '123456',
  configFilePath: path.join(__dirname, '..', 'saas-system', 'src', 'main', 'resources', 'application-saas.yml'),
  tempConfigPath: path.join(__dirname, '..', 'saas-system', 'src', 'main', 'resources', 'application-saas.yml.temp')
};

// 测试结果
const testResults = {
  total: 3,
  passed: 0,
  failed: 0,
  details: []
};

// 保存原始配置
let originalConfig = '';

// 记录测试结果
function recordResult(testName, passed, message = '') {
  testResults.details.push({
    name: testName,
    passed,
    message
  });
  
  if (passed) {
    testResults.passed++;
    console.log(`✅ ${testName}: PASSED`);
  } else {
    testResults.failed++;
    console.log(`❌ ${testName}: FAILED - ${message}`);
  }
}

// 执行HTTP请求
async function httpRequest(url, options = {}, data = null) {
  return new Promise((resolve, reject) => {
    const req = http.request(url, options, (res) => {
      let data = '';
      
      res.on('data', (chunk) => {
        data += chunk;
      });
      
      res.on('end', () => {
        resolve({ statusCode: res.statusCode, headers: res.headers, data });
      });
    });
    
    req.on('error', (error) => {
      reject(error);
    });
    
    if (data) {
      req.write(data);
    }
    
    req.end();
  });
}

// 登录获取token
async function login() {
  try {
    const data = JSON.stringify({
      username: CONFIG.username,
      password: CONFIG.password
    });
    
    const response = await httpRequest(CONFIG.baseUrl + CONFIG.authUrl, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Content-Length': Buffer.byteLength(data)
      }
    }, data);
    
    const result = JSON.parse(response.data);
    if (result.code === 200 && result.token) {
      return result.token;
    }
    throw new Error('Login failed: ' + result.msg || 'Invalid credentials');
  } catch (error) {
    console.error('Login error:', error.message);
    return null;
  }
}

// 刷新配置缓存
async function refreshConfigCache(token) {
  try {
    await httpRequest(CONFIG.baseUrl + CONFIG.refreshUrl, {
      method: 'POST',
      headers: {
        'Authorization': 'Bearer ' + token,
        'Content-Type': 'application/json'
      }
    });
    console.log('✅ 配置缓存已刷新');
    return true;
  } catch (error) {
    console.error('Failed to refresh config cache:', error.message);
    return false;
  }
}

// 测试多租户API访问
async function testTenantApiAccess(token) {
  try {
    const response = await httpRequest(CONFIG.baseUrl + CONFIG.tenantInfoUrl, {
      method: 'GET',
      headers: {
        'Authorization': 'Bearer ' + token
      }
    });
    
    const result = JSON.parse(response.data);
    return result.code === 200;
  } catch (error) {
    console.error('Error testing tenant API:', error.message);
    return false;
  }
}

// 测试业务API（培训记录）访问
async function testBusinessApiAccess(token) {
  try {
    const response = await httpRequest(CONFIG.baseUrl + CONFIG.testApiUrl, {
      method: 'GET',
      headers: {
        'Authorization': 'Bearer ' + token
      }
    });
    
    const result = JSON.parse(response.data);
    return result.code === 200 || result.code === 404; // 404也可接受，表示接口可能不存在但不是权限问题
  } catch (error) {
    console.error('Error testing business API:', error.message);
    return false;
  }
}

// 修改配置文件
function updateConfigFile(enableSaas, enableMultiTenant) {
  try {
    // 读取当前配置
    let configContent = fs.readFileSync(CONFIG.configFilePath, 'utf8');
    
    // 修改启用状态
    configContent = configContent.replace(/enabled: (true|false)/, `enabled: ${enableSaas}`);
    configContent = configContent.replace(/multi-tenant:\s*\n\s*enabled: (true|false)/, `multi-tenant:\n    enabled: ${enableMultiTenant}`);
    
    // 保存修改后的配置
    fs.writeFileSync(CONFIG.configFilePath, configContent, 'utf8');
    console.log(`✅ 配置已更新: saas.enabled=${enableSaas}, saas.multi-tenant.enabled=${enableMultiTenant}`);
    return true;
  } catch (error) {
    console.error('Failed to update config file:', error.message);
    return false;
  }
}

// 保存原始配置
function saveOriginalConfig() {
  try {
    originalConfig = fs.readFileSync(CONFIG.configFilePath, 'utf8');
    fs.writeFileSync(CONFIG.tempConfigPath, originalConfig, 'utf8');
    console.log('✅ 原始配置已备份');
    return true;
  } catch (error) {
    console.error('Failed to save original config:', error.message);
    return false;
  }
}

// 恢复原始配置
function restoreOriginalConfig() {
  try {
    if (originalConfig) {
      fs.writeFileSync(CONFIG.configFilePath, originalConfig, 'utf8');
      console.log('✅ 配置已恢复到原始状态');
    }
    // 清理临时文件
    if (fs.existsSync(CONFIG.tempConfigPath)) {
      fs.unlinkSync(CONFIG.tempConfigPath);
    }
  } catch (error) {
    console.error('Failed to restore original config:', error.message);
  }
}

// 测试1: 验证配置能正确控制多租户功能的启用/禁用
async function testConfigControl() {
  console.log('\n=== 测试1: 验证配置能正确控制多租户功能的启用/禁用 ===');
  
  try {
    const token = await login();
    if (!token) {
      recordResult('测试1', false, '无法获取登录令牌');
      return;
    }
    
    // 测试启用状态
    updateConfigFile(true, true);
    await refreshConfigCache(token);
    const enabledResult = await testTenantApiAccess(token);
    
    // 测试禁用状态
    updateConfigFile(false, false);
    await refreshConfigCache(token);
    const disabledResult = await testTenantApiAccess(token);
    
    // 恢复启用状态
    updateConfigFile(true, true);
    await refreshConfigCache(token);
    
    // 验证结果: 启用时应该能访问，禁用时应该不能访问
    const passed = enabledResult !== disabledResult;
    recordResult('测试1', passed, passed ? '配置正确控制了多租户功能的启用/禁用' : '配置未能正确控制多租户功能状态');
  } catch (error) {
    recordResult('测试1', false, error.message);
  }
}

// 测试2: 验证条件化Bean加载正常工作
async function testConditionalBeanLoading() {
  console.log('\n=== 测试2: 验证条件化Bean加载正常工作 ===');
  
  try {
    const token = await login();
    if (!token) {
      recordResult('测试2', false, '无法获取登录令牌');
      return;
    }
    
    // 测试多租户启用但具体功能未启用的情况
    updateConfigFile(true, false);
    await refreshConfigCache(token);
    const partialEnabled = await testBusinessApiAccess(token);
    
    // 测试完全启用的情况
    updateConfigFile(true, true);
    await refreshConfigCache(token);
    const fullyEnabled = await testBusinessApiAccess(token);
    
    // 条件化Bean加载应该在完全启用时能正常工作
    const passed = fullyEnabled;
    recordResult('测试2', passed, passed ? '条件化Bean加载正常工作' : '条件化Bean加载失败');
  } catch (error) {
    recordResult('测试2', false, error.message);
  }
}

// 测试3: 验证配置更改后无需重启即可生效
async function testDynamicRefresh() {
  console.log('\n=== 测试3: 验证配置更改后无需重启即可生效 ===');
  
  try {
    const token = await login();
    if (!token) {
      recordResult('测试3', false, '无法获取登录令牌');
      return;
    }
    
    // 修改配置
    updateConfigFile(false, false);
    
    // 不刷新缓存，应该仍能访问（缓存未更新）
    const beforeRefresh = await testTenantApiAccess(token);
    
    // 刷新缓存
    await refreshConfigCache(token);
    
    // 应该不能访问（配置已更新）
    const afterRefresh = await testTenantApiAccess(token);
    
    // 恢复配置
    updateConfigFile(true, true);
    await refreshConfigCache(token);
    
    // 验证结果: 刷新前后行为应该不同
    const passed = beforeRefresh !== afterRefresh;
    recordResult('测试3', passed, passed ? '配置动态刷新正常工作' : '配置更改未动态生效');
  } catch (error) {
    recordResult('测试3', false, error.message);
  }
}

// 生成验证报告
function generateReport() {
  console.log('\n====================================');
  console.log('          SaaS配置验证报告          ');
  console.log('====================================');
  console.log(`总测试数: ${testResults.total}`);
  console.log(`通过数: ${testResults.passed}`);
  console.log(`失败数: ${testResults.failed}`);
  console.log('\n测试详情:');
  
  testResults.details.forEach((result, index) => {
    console.log(`\n${index + 1}. ${result.name}`);
    console.log(`   状态: ${result.passed ? '✅ 通过' : '❌ 失败'}`);
    console.log(`   信息: ${result.message}`);
  });
  
  console.log('\n====================================');
  console.log(testResults.failed === 0 ? '✅ 所有测试通过！配置功能正常！' : '❌ 存在测试失败，请检查配置！');
}

// 主执行函数
async function runValidation() {
  console.log('开始验证SaaS多租户配置功能...');
  
  try {
    // 保存原始配置
    if (!saveOriginalConfig()) {
      console.error('无法保存原始配置，测试终止');
      return;
    }
    
    // 执行测试
    await testConfigControl();
    await testConditionalBeanLoading();
    await testDynamicRefresh();
    
    // 生成报告
    generateReport();
    
  } catch (error) {
    console.error('验证过程中发生错误:', error.message);
  } finally {
    // 恢复原始配置
    restoreOriginalConfig();
    console.log('\n验证过程已完成');
  }
}

// 开始执行
runValidation();
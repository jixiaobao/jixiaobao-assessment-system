const axios = require('axios');

// 配置axios实例
const instance = axios.create({
  baseURL: 'http://localhost:8080', // 假设后端服务运行在本地8080端口
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  }
});

// 步骤1: 登录系统获取token
async function login() {
  try {
    console.log('\n===== 步骤1: 尝试登录系统 =====');
    
    // 先获取验证码
    const captchaResponse = await instance.get('/captchaImage');
    const captchaKey = captchaResponse.data.msg.captchaKey;
    const captchaCode = '1234'; // 假设验证码是1234，实际使用时需要手动输入
    
    console.log('验证码获取成功，captchaKey:', captchaKey);
    
    // 登录请求
    const loginResponse = await instance.post('/login', {
      username: 'admin',
      password: 'admin123',
      code: captchaCode,
      uuid: captchaKey
    });
    
    if (loginResponse.data.code === 200) {
      console.log('✓ 登录成功！');
      return loginResponse.data.token; // 返回token用于后续请求
    } else {
      console.error('✗ 登录失败:', loginResponse.data.msg);
      // 如果验证码错误，尝试使用跳过验证码的方式
      console.log('尝试使用备用登录方式...');
      return null;
    }
  } catch (error) {
    console.error('✗ 登录过程中发生错误:', error.message);
    return null;
  }
}

// 步骤2: 使用token调用培训记录API，并详细检查权限控制
async function testTrainingApi(token) {
  try {
    console.log('\n===== 步骤2: 调用培训记录API =====');
    
    // 设置Authorization头
    if (token) {
      instance.defaults.headers.common['Authorization'] = 'Bearer ' + token;
      console.log('已设置Authorization token');
    }
    
    // 尝试调用培训记录列表API
    console.log('发送请求到: /saas/training/list');
    const response = await instance.get('/saas/training/list', {
      params: {
        pageNum: 1,
        pageSize: 10
      }
    });
    
    console.log('\nAPI响应状态码:', response.status);
    console.log('API响应数据:', JSON.stringify(response.data, null, 2));
    
    // 分析响应数据
    if (response.data && response.data.code === 200) {
      const total = response.data.total || 0;
      const rows = response.data.rows || [];
      
      console.log(`\n✓ 培训记录总数: ${total}`);
      console.log(`✓ 返回记录数量: ${rows.length}`);
      
      if (rows.length > 0) {
        console.log('\n✓ 第一条记录详情:');
        console.log(JSON.stringify(rows[0], null, 2));
      }
      
      // 详细测试培训记录API的脚本
      console.log('\n===== 详细测试培训记录API =====');
      console.log('1. 测试直接访问API（预期401）');
      console.log('2. 检查API是否需要权限注解');
      console.log('- 问题1: 前端token可能未正确传递到后端');
      console.log('- 问题2: 后端控制器可能需要特定权限注解');
      console.log('- 问题3: 多租户权限控制可能阻止了数据访问');
      console.log('- 问题4: 数据库中tenant_id与当前租户不匹配');
      
      console.log('\n前端API调用检查:');
      console.log('请确保前端正确设置了token并通过Authorization头传递');
      console.log('检查前端控制台是否有401错误日志');
      console.log('检查前端store中的token状态管理是否正常');
      
      console.log('\n后端Controller检查建议:');
      console.log('检查SaasTrainingRecordController是否有@RequiresPermissions等权限注解');
      console.log('检查是否需要在Controller上添加@PreAuthorize注解');
      
      return { success: true, data: response.data };
    } else {
      console.error('✗ API调用失败，返回码不为200');
      return { success: false, error: 'API返回码错误' };
    }
  } catch (error) {
    console.error('\n✗ 调用API时发生错误:');
    console.error('错误信息:', error.message);
    if (error.response) {
      console.error('响应状态码:', error.response.status);
      console.error('响应数据:', error.response.data);
      
      // 基于错误信息进行权限分析
      if (error.response.status === 401) {
        console.error('\n权限分析: 未授权访问，请检查token是否正确');
        console.error('请确认前端store中是否正确保存和传递token');
      } else if (error.response.status === 403) {
        console.error('\n权限分析: 权限不足，请检查用户是否有saas:training:list权限');
      }
    }
    return { success: false, error: error.message };
  }
}

// 步骤3: 检查培训记录相关配置
async function checkTrainingConfig() {
  console.log('\n===== 步骤3: 检查培训记录相关配置 =====');
  
  try {
    // 检查用户权限
    console.log('尝试获取用户权限信息...');
    const permissionsResponse = await instance.get('/getInfo');
    
    if (permissionsResponse.data && permissionsResponse.data.permissions) {
      const permissions = permissionsResponse.data.permissions;
      console.log('用户拥有的权限列表:', permissions);
      
      const hasTrainingPermission = permissions.some(perm => 
        perm.includes('saas:training')
      );
      
      if (hasTrainingPermission) {
        console.log('✓ 用户拥有培训记录相关权限');
      } else {
        console.error('✗ 用户缺少培训记录相关权限');
      }
    }
  } catch (error) {
    console.error('✗ 获取权限信息失败:', error.message);
  }
}

// 步骤4: 分析问题并提供解决方案
function analyzeProblem(apiResult) {
  console.log('\n===== 步骤4: 问题分析与解决方案 =====');
  
  if (apiResult.success) {
    const data = apiResult.data;
    const total = data.total || 0;
    
    if (total === 0) {
      console.log('\n问题分析: 数据库中可能没有培训记录数据');
      console.log('解决方案: ');
      console.log('1. 确认saas_training_record表中是否有数据');
      console.log('2. 如果没有数据，可以使用系统的"新增"功能添加培训记录');
    } else {
      console.log('\n问题分析: API返回了数据，但前端页面未显示');
      console.log('解决方案: ');
      console.log('1. 检查前端页面的data()中是否正确初始化了trainingList');
      console.log('2. 确认getList方法是否正确处理了API返回的数据');
      console.log('3. 检查el-table组件是否正确绑定了trainingList数据');
    }
  } else {
    console.log('\n问题分析: API调用失败');
    console.log('解决方案: ');
    console.log('1. 确认后端服务是否正常运行');
    console.log('2. 检查URL路径是否正确 (/saas/training/list)');
    console.log('3. 确认用户是否有访问权限');
    console.log('4. 查看后端日志，检查是否有错误信息');
  }
  
  console.log('\n===== 诊断完成 =====');
}

// 主函数
async function main() {
  console.log('===== 培训记录API诊断工具 =====');
  
  // 步骤1: 登录
  const token = await login();
  
  // 步骤2: 调用培训记录API
  const apiResult = await testTrainingApi(token);
  
  // 步骤3: 检查配置（如果登录成功）
  if (token) {
    await checkTrainingConfig();
  }
  
  // 步骤4: 分析问题
  analyzeProblem(apiResult);
}

// 执行主函数
main().catch(err => {
  console.error('诊断过程中发生未捕获的错误:', err);
});
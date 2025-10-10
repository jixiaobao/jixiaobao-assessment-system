import axios from 'axios';

// 测试培训记录API
async function testTrainingApi() {
  console.log('====================================');
  console.log('培训记录API测试工具');
  console.log('====================================');
  
  try {
    // 测试获取培训记录列表
    console.log('\n测试 GET /saas/training/list');
    try {
      const response = await axios.get('http://localhost:8080/saas/training/list');
      console.log('✅ 请求成功');
      console.log('响应状态码:', response.status);
      console.log('响应数据:', JSON.stringify(response.data, null, 2));
    } catch (error) {
      console.log('❌ 请求失败');
      if (error.response) {
        console.log('响应状态码:', error.response.status);
        console.log('响应数据:', error.response.data);
      } else if (error.request) {
        console.log('请求已发送但未收到响应:', error.request);
      } else {
        console.log('请求错误:', error.message);
      }
    }
    
    // 测试添加培训记录
    console.log('\n测试 POST /saas/training');
    try {
      const testData = {
        name: '测试用户',
        department: '测试部门',
        position: '测试职位',
        trainingTime: new Date().toISOString(),
        trainingContent: '测试培训内容',
        trainer: '测试讲师',
        score: 90,
        remark: '测试备注'
      };
      
      const response = await axios.post('http://localhost:8080/saas/training', testData);
      console.log('✅ 请求成功');
      console.log('响应状态码:', response.status);
      console.log('响应数据:', JSON.stringify(response.data, null, 2));
    } catch (error) {
      console.log('❌ 请求失败');
      if (error.response) {
        console.log('响应状态码:', error.response.status);
        console.log('响应数据:', error.response.data);
      } else if (error.request) {
        console.log('请求已发送但未收到响应:', error.request);
      } else {
        console.log('请求错误:', error.message);
      }
    }
    
  } catch (error) {
    console.log('❌ 测试过程中发生错误:', error.message);
  }
}

// 执行测试
testTrainingApi().then(() => {
  console.log('\n====================================');
  console.log('API测试完成');
  console.log('====================================');
});
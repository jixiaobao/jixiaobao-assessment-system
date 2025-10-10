import request from '@/utils/request'

// 日期格式化工具函数
function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 查询培训记录列表
export function listTraining(query) {
  console.log('【调试信息】listTraining API调用', {
    query: query,
    timestamp: new Date().toISOString()
  })
  
  // 增强的错误处理
  return request({
    url: '/saas/training/list',
    method: 'get',
    params: query
  }).catch(error => {
    console.error('【调试信息】listTraining API调用失败', {
      error: error,
      status: error.response?.status,
      data: error.response?.data,
      config: error.config
    })
    throw error // 重新抛出错误以保持原有的错误处理逻辑
  })
}

// 查询培训记录详细
export function getTraining(trainingId) {
  console.log('【调试信息】getTraining API调用', {
    trainingId: trainingId,
    timestamp: new Date().toISOString()
  })
  
  return request({
    url: '/saas/training/' + trainingId,
    method: 'get'
  }).catch(error => {
    console.error('【调试信息】getTraining API调用失败', {
      error: error,
      trainingId: trainingId,
      status: error.response?.status
    })
    throw error
  })
}

// 新增培训记录
export function addTraining(data) {
  console.log('【调试信息】addTraining API调用', {
    originalData: data,
    timestamp: new Date().toISOString()
  })
  
  // 复制数据对象并格式化日期
  const submitData = { ...data }
  if (submitData.trainingTime) {
    submitData.trainingTime = formatDate(submitData.trainingTime)
  }
  
  console.log('【调试信息】addTraining 提交数据', {
    submitData: submitData
  })
  
  return request({
    url: '/saas/training',
    method: 'post',
    data: submitData
  }).catch(error => {
    console.error('【调试信息】addTraining API调用失败', {
      error: error,
      status: error.response?.status,
      data: error.response?.data
    })
    throw error
  })
}

// 修改培训记录
export function updateTraining(data) {
  // 复制数据对象并格式化日期
  const submitData = { ...data }
  if (submitData.trainingTime) {
    submitData.trainingTime = formatDate(submitData.trainingTime)
  }
  return request({
    url: '/saas/training',
    method: 'put',
    data: submitData
  })
}

// 删除培训记录
export function delTraining(trainingId) {
  console.log('【调试信息】delTraining API调用', {
    trainingId: trainingId,
    timestamp: new Date().toISOString()
  })
  
  return request({
    url: '/saas/training/' + trainingId,
    method: 'delete'
  }).catch(error => {
    console.error('【调试信息】delTraining API调用失败', {
      error: error,
      trainingId: trainingId,
      status: error.response?.status
    })
    throw error
  })
}

// 调试专用接口 - 获取详细请求信息
export function debugTrainingAPI() {
  console.log('【调试信息】debugTrainingAPI 调用')
  return request({
    url: '/saas/training/list',
    method: 'get'
  })
}
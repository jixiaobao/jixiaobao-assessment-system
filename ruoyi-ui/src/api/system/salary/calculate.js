import request from '@/utils/request'

// 查询薪酬计算记录列表
export function listCalculateRecord(query) {
  return request({
    url: '/salary/calculate/list',
    method: 'get',
    params: query
  })
}

// 查询薪酬计算记录详细
export function getCalculateRecord(recordId) {
  return request({
    url: `/salary/calculate/${recordId}`,
    method: 'get'
  })
}

// 查询薪酬计算明细列表
export function listCalculateDetail(query) {
  return request({
    url: '/salary/calculate/detail/list',
    method: 'get',
    params: query
  })
}

// 根据记录ID查询薪酬计算明细
export function getCalculateDetailByRecordId(recordId) {
  return request({
    url: `/salary/calculate/detail/${recordId}`,
    method: 'get'
  })
}

// 执行月度薪酬核算
export function calculateMonthlySalary(data) {
  return request({
    url: '/salary/calculate/calculate',
    method: 'post',
    data: data
  })
}

// 审核薪酬计算结果
export function auditCalculateRecord(recordId) {
  return request({
    url: `/salary/calculate/audit/${recordId}`,
    method: 'put'
  })
}

// 确认发放薪酬
export function confirmSalaryPayment(recordId) {
  return request({
    url: `/salary/calculate/pay/${recordId}`,
    method: 'put'
  })
}

// 删除薪酬计算记录
export function delCalculateRecord(recordId) {
  return request({
    url: `/salary/calculate/${recordId}`,
    method: 'delete'
  })
}

// 导出薪酬计算记录
export function exportCalculateRecord(query) {
  return request({
    url: '/salary/calculate/export',
    method: 'post',
    params: query,
    responseType: 'blob'
  })
}
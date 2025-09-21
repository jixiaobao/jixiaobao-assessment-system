import request from '@/utils/request'

// 查询薪酬标准列表
export function listStandard(query) {
  return request({
    url: '/salary/standard/list',
    method: 'get',
    params: query // GET请求使用params
  })
}

// 【关键修改点】查询薪酬标准详细
export function getStandard(standardId) {
  // 确保URL模板与后端 @GetMapping("/{standardId}") 匹配
  return request({
    url: `/salary/standard/${standardId}`, // 使用ES6模板字符串，避免拼接错误
    method: 'get'
  })
}

// 新增薪酬标准
export function addStandard(data) {
  return request({
    url: '/salary/standard', // POST请求，URL中无变量
    method: 'post',
    data: data // 使用data传递JSON请求体
  })
}

// 【关键修改点】修改薪酬标准
export function updateStandard(data) {
  // 使用PUT方法，标准ID包含在参数对象 data 中（data.standardId），通过请求体发送
  return request({
    url: '/salary/standard', // PUT请求，URL中无变量
    method: 'put',
    data: data // 整个标准对象作为请求体
  })
}

// 删除薪酬标准
export function delStandard(standardIds) {
  // 确保URL模板与后端 @DeleteMapping("/{standardIds}") 匹配
  return request({
    url: `/salary/standard/${standardIds}`, // 使用ES6模板字符串
    method: 'delete'
  })
}

// 导出薪酬标准
export function exportStandard(query) {
  return request({
    url: '/salary/standard/export',
    method: 'get',
    params: query,
    responseType: 'blob'
  })
}
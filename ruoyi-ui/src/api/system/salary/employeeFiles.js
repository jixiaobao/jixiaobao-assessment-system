import request from '@/utils/request'

// 查询员工薪酬档案列表
export function listEmployeeFiles(query) {
  return request({
    url: '/salary/employeeFiles/list',
    method: 'get',
    params: query
  })
}

// 查询员工薪酬档案详细
export function getEmployeeFiles(id) {
  return request({
    url: `/salary/employeeFiles/${id}`,
    method: 'get'
  })
}

// 新增员工薪酬档案
export function addEmployeeFiles(data) {
  return request({
    url: '/salary/employeeFiles',
    method: 'post',
    data: data
  })
}

// 修改员工薪酬档案
export function updateEmployeeFiles(data) {
  return request({
    url: '/salary/employeeFiles',
    method: 'put',
    data: data
  })
}

// 删除员工薪酬档案
export function delEmployeeFiles(id) {
  return request({
    url: `/salary/employeeFiles/${id}`,
    method: 'delete'
  })
}

// 导出员工薪酬档案
export function exportEmployeeFiles(query) {
  return request({
    url: '/salary/employeeFiles/export',
    method: 'post',
    params: query
  })
}

// 查询员工当前生效的薪酬方案
export function getCurrentActivePlan(empId) {
  return request({
    url: `/salary/employeeFiles/currentActivePlan/${empId}`,
    method: 'get'
  })
}

// 查询员工历史薪酬方案
export function getHistoryPlans(empId) {
  return request({
    url: `/salary/employeeFiles/historyPlans/${empId}`,
    method: 'get'
  })
}
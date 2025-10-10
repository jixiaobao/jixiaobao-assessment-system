import request from '@/utils/request';

// 查询360度绩效考评方案列表
export function listPlan(query) {
  return request({
    url: '/system/s360/plan/list',
    method: 'get',
    params: query
  })
}

// 查询360度绩效考评方案详细
export function getPlan(planId) {
  return request({
    url: '/system/s360/plan/' + planId,
    method: 'get'
  })
}

// 新增360度绩效考评方案
export function addPlan(data) {
  return request({
    url: '/system/s360/plan',
    method: 'post',
    data: data
  })
}

// 修改360度绩效考评方案
export function updatePlan(data) {
  return request({
    url: '/system/s360/plan',
    method: 'put',
    data: data
  })
}

// 删除360度绩效考评方案
export function delPlan(planIds) {
  return request({
    url: '/system/s360/plan/' + planIds,
    method: 'delete'
  })
}

// 导出360度绩效考评方案
export function exportPlan(query) {
  return request({
    url: '/system/s360/plan/export',
    method: 'get',
    params: query
  })
}
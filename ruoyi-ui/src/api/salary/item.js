import request from '@/utils/request'

// 薪酬项目相关API

// 查询薪酬项目列表
export function listItem(query) {
  return request({
    url: '/salary/item/list',
    method: 'get',
    params: query
  })
}

// 查询薪酬项目详细
export function getItem(itemId) {
  return request({
    url: '/salary/item/' + itemId,
    method: 'get'
  })
}

// 新增薪酬项目
export function addItem(data) {
  return request({
    url: '/salary/item',
    method: 'post',
    data: data
  })
}

// 修改薪酬项目
export function updateItem(data) {
  return request({
    url: '/salary/item',
    method: 'put',
    data: data
  })
}

// 删除薪酬项目
export function delItem(itemIds) {
  return request({
    url: '/salary/item/' + itemIds,
    method: 'delete'
  })
}

// 导出薪酬项目
export function exportItem(query) {
  return request({
    url: '/salary/item/export',
    method: 'post',
    params: query,
    responseType: 'blob'
  })
}

// 校验项目代码是否唯一
export function checkItemCodeUnique(itemCode) {
  return request({
    url: '/salary/item/checkItemCodeUnique/' + itemCode,
    method: 'get'
  })
}

// 校验项目名称是否唯一
export function checkItemNameUnique(itemName) {
  return request({
    url: '/salary/item/checkItemNameUnique/' + itemName,
    method: 'get'
  })
}
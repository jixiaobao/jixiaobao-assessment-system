import request from '@/utils/request'

// 查询公告列表
export function listNotice(query) {
  return request({
    url: '/system/notice/list',
    method: 'get',
    params: query
  })
}

// 查询公告详细
export function getNotice(noticeId) {
  return request({
    url: '/system/notice/' + noticeId,
    method: 'get'
  })
}

// 新增公告
export function addNotice(data) {
  return request({
    url: '/system/notice',
    method: 'post',
    data: data
  })
}

// 修改公告
export function updateNotice(data) {
  return request({
    url: '/system/notice',
    method: 'put',
    data: data
  })
}

// 删除公告
export function delNotice(noticeId) {
  return request({
    url: '/system/notice/' + noticeId,
    method: 'delete'
  })
}

// 发送租户专属通知
export function sendTenantNotice(tenantId, data) {
  return request({
    url: '/system/notice/tenant/' + tenantId,
    method: 'post',
    data: data
  })
}

// 发送全局通知
export function sendGlobalNotice(data) {
  return request({
    url: '/system/notice/global',
    method: 'post',
    data: data
  })
}

// 获取当前租户有效通知数量
export function countActiveNotices() {
  return request({
    url: '/system/notice/count',
    method: 'get'
  })
}

// 标记单个通知为已读
export function markNoticeAsRead(noticeId) {
  return request({
    url: `/system/notice/read/${noticeId}`,
    method: 'put'
  })
}

// 标记所有通知为已读
export function markAllNoticesAsRead() {
  return request({
    url: '/system/notice/read/all',
    method: 'put'
  })
}
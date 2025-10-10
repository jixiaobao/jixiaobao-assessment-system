import request from '@/utils/request'

/**
 * SaaS登录相关API
 * 遵循非侵入式开发原则，扩展而非修改原有功能
 */

// SaaS账号密码登录
export function saasLoginByAccount(data) {
  return request({
    url: '/saas/login',
    headers: {
      isToken: false
    },
    method: 'post',
    data: {
      ...data,
      loginType: 'account'
    }
  })
}

// SaaS手机号验证码登录
export function saasLoginByPhoneCode(data) {
  return request({
    url: '/saas/login',
    headers: {
      isToken: false
    },
    method: 'post',
    data: {
      ...data,
      loginType: 'phone'
    }
  })
}

// SaaS退出登录
export function saasLogout() {
  return request({
    url: '/saas/logout',
    method: 'post'
  })
}

// 获取SaaS用户信息
export function saasGetInfo() {
  return request({
    url: '/saas/getInfo',
    method: 'post'
  })
}
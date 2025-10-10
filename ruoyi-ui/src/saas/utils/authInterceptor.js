/**
 * SaaS认证拦截器
 * 遵循非侵入式开发原则，实现登录页面重定向
 */
import router from '@/router'

/**
 * 初始化认证拦截器
 */
export function initAuthInterceptor() {
  // 避免重复初始化
  if (window._saasAuthInterceptorInitialized) {
    return
  }
  
  window._saasAuthInterceptorInitialized = true
  
  // 添加全局前置守卫，只在需要时进行重定向
  router.beforeEach((to, from, next) => {
    // 只处理从非登录页面跳转到默认登录页的情况
    if (to.path === '/login' && from.path !== '/saas-login' && to.path !== '/saas-login') {
      // 记录原始重定向路径
      const redirect = to.query.redirect || from.fullPath
      next({ path: '/saas-login', query: { redirect } })
    } else {
      // 所有其他情况正常处理
      next()
    }
  })
}

/**
 * 清理认证拦截器
 */
export function cleanupAuthInterceptor() {
  if (window._saasAuthInterceptorInitialized) {
    // 重置初始化标记
    window._saasAuthInterceptorInitialized = false
  }
}
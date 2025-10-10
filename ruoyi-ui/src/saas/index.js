/**
 * SaaS模块入口文件
 * 遵循非侵入式开发原则，提供初始化和挂载函数
 */
import saasRoutes from './router'
import saasStore from './store'
import { initAuthInterceptor } from './utils/authInterceptor'

/**
 * 挂载SaaS模块到Vue应用
 * @param {Vue} Vue - Vue构造函数
 * @param {Object} options - 配置选项
 */
export function install(Vue, options = {}) {
  const { router, store } = options
  
  // 挂载路由
  if (router) {
    // 合并路由配置
    if (router.options && Array.isArray(router.options.routes)) {
      router.options.routes = [...router.options.routes, ...saasRoutes]
    }
    // 添加路由
    router.addRoutes(saasRoutes)
  }
  
  // 挂载状态管理
  if (store) {
    // 注册SaaS模块到store，使用'saasLogin'命名空间
    store.registerModule('saasLogin', saasStore)
  }
  
  // 添加全局属性或方法
  Vue.prototype.$saas = {
    // SaaS相关的全局方法可以在这里添加
    getLoginUrl() {
      return '/saas-login'
    }
  }
  
  // 初始化认证拦截器，实现登录页面重定向
  initAuthInterceptor()
}

// 导出模块
export default {
  install,
  routes: saasRoutes,
  store: saasStore
}
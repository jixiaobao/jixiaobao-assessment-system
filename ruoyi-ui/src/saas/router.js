import Vue from 'vue'
import Router from 'vue-router'
import SaaSLogin from './views/SaaSLogin.vue'

Vue.use(Router)

/**
 * SaaS模块路由配置
 * 遵循非侵入式开发原则，不修改原有路由配置
 */
const saasRoutes = [
  {
    path: '/saas-login',
    name: 'SaaSLogin',
    component: SaaSLogin,
    meta: {
      title: '绩效宝登录',
      hidden: true
    }
  }
]

export default saasRoutes
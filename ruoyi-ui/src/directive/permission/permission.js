/**
 * 权限控制工具 - 用于路由权限控制
 * 不注册指令，避免与directive/index.js中的指令冲突
 */
import auth from '@/plugins/auth'

// 导出权限检查工具函数
export const checkPermission = (value) => {
  if (!value) {
    return true
  }
  return typeof value === 'string' ? auth.hasPermi(value) : auth.hasPermiOr(value)
}

export const checkRole = (value) => {
  if (!value) {
    return true
  }
  return typeof value === 'string' ? auth.hasRole(value) : auth.hasRoleOr(value)
}

// 创建一个空的install函数，保持与main.js中的引用兼容
const install = function(Vue) {
  // 不再注册指令，避免冲突
}

if (window.Vue) {
  window['permission'] = install
  Vue.use(install); // eslint-disable-line
}

export default install
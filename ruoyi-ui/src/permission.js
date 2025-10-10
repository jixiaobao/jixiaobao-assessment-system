import router from './router'
import store from './store'
import { Message } from 'element-ui'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isPathMatch } from '@/utils/validate'
import { isRelogin } from '@/utils/request'
import auth from '@/plugins/auth'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login', '/register', '/saas-login']

const isWhiteList = (path) => {
  return whiteList.some(pattern => isPathMatch(pattern, path))
}

// 路由权限缓存，避免重复检查
const permissionCache = new Map()

// 清除权限缓存
function clearPermissionCache() {
  permissionCache.clear()
}

/**
 * 检查路由权限，包含租户权限验证
 */
const checkPermission = (to) => {
  // 生成缓存键
  const cacheKey = `${to.path}_${JSON.stringify(to.meta)}`
  
  // 检查缓存
  if (permissionCache.has(cacheKey)) {
    return permissionCache.get(cacheKey)
  }
  
  // 如果路由没有配置权限，则默认通过
  if (!to.meta || (!to.meta.permissions && !to.meta.roles)) {
    permissionCache.set(cacheKey, true)
    return true
  }
  
  let hasPermission = false
  
  // 检查权限
  const isSaaSLogin = store.state.saasLogin && store.state.saasLogin.token
  const permissions = isSaaSLogin ? 
    store.state.saasLogin.permissions : 
    store.getters.permissions
  const roles = isSaaSLogin ? 
    store.state.saasLogin.roles : 
    store.getters.roles
    
  if (to.meta.permissions) {
    // 使用正确的权限列表进行检查
    hasPermission = to.meta.permissions.some(permission => 
      permissions.includes(permission)
    )
  } else if (to.meta.roles) {
    // 使用正确的角色列表进行检查
    hasPermission = to.meta.roles.some(role => 
      roles.includes(role)
    )
  }
  
  // 缓存结果
  permissionCache.set(cacheKey, hasPermission)
  return hasPermission
}

// 监听路由权限变化，清除缓存
store.watch(
  (state) => state.user.permissions,
  () => {
    clearPermissionCache()
  },
  { deep: true }
)

store.watch(
  (state) => state.user.roles,
  () => {
    clearPermissionCache()
  },
  { deep: true }
)

// 监听SaaS登录权限变化
store.watch(
  (state) => state.saasLogin?.permissions,
  () => {
    clearPermissionCache()
  },
  { deep: true }
)

store.watch(
  (state) => state.saasLogin?.roles,
  () => {
    clearPermissionCache()
  },
  { deep: true }
)

router.beforeEach((to, from, next) => {
  NProgress.start()
  if (getToken()) {
    to.meta.title && store.dispatch('settings/setTitle', to.meta.title)
    /* has token*/
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else if (isWhiteList(to.path)) {
      next()
    } else {
      // 检查是否使用SaaS登录
      const isSaaSLogin = store.state.saasLogin && store.state.saasLogin.token
      
      if ((!isSaaSLogin && store.getters.roles.length === 0) || 
          (isSaaSLogin && (!store.state.saasLogin.roles || store.state.saasLogin.roles.length === 0))) {
        isRelogin.show = true
        // 判断当前用户是否已拉取完user_info信息
        const getInfoPromise = isSaaSLogin ? 
          store.dispatch('saasLogin/GetInfo') : 
          store.dispatch('GetInfo')
          
        getInfoPromise.then(() => {
          isRelogin.show = false
          // 获取角色信息（从正确的命名空间）
          const roles = isSaaSLogin ? 
            store.state.saasLogin.roles : 
            store.getters.roles
            
          // 生成路由
          store.dispatch('GenerateRoutes', { roles }).then(accessRoutes => {
            // 根据roles权限生成可访问的路由表
            router.addRoutes(accessRoutes) // 动态添加可访问路由表
            next({ ...to, replace: true }) // hack方法 确保addRoutes已完成
          }).catch(error => {
            console.error('生成路由失败:', error)
            const logoutAction = isSaaSLogin ? 'saasLogin/Logout' : 'LogOut'
            store.dispatch(logoutAction).then(() => {
              Message.error('路由加载失败，请重新登录')
              next({ path: '/' })
            })
          })
        }).catch(err => {
            console.error('获取用户信息失败:', err)
            const logoutAction = isSaaSLogin ? 'saasLogin/Logout' : 'LogOut'
            store.dispatch(logoutAction).then(() => {
              Message.error(err || '获取用户信息失败，请重新登录')
              next({ path: '/' })
            })
          })
      } else {
        // 权限检查：确保用户只能访问有权限的页面
        if (checkPermission(to)) {
          next()
        } else {
          // 权限验证失败，记录日志并跳转
          console.warn(`用户尝试访问无权限页面: ${to.path}`)
          // 可以在这里添加日志记录到后端的逻辑
          next({ path: '/401', replace: true })
          Message.error('无权限访问该页面，请联系管理员获取权限')
        }
      }
    }
  } else {
    // 没有token
    if (isWhiteList(to.path)) {
      // 在免登录白名单，直接进入
      next()
    } else {
      next(`/saas-login?redirect=${encodeURIComponent(to.fullPath)}`) // 重定向到SaaS登录页
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

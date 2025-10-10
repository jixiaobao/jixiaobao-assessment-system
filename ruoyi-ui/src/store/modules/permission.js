import auth from '@/plugins/auth'
import router, { constantRoutes, dynamicRoutes } from '@/router'
import { getRouters } from '@/api/menu'
import Layout from '@/layout/index'
import ParentView from '@/components/ParentView'
import InnerLink from '@/layout/components/InnerLink'

const permission = {
  state: {
    routes: [],
    addRoutes: [],
    defaultRoutes: [],
    topbarRouters: [],
    sidebarRouters: []
  },
  mutations: {
    SET_ROUTES: (state, routes) => {
      state.addRoutes = routes
      state.routes = constantRoutes.concat(routes)
    },
    SET_DEFAULT_ROUTES: (state, routes) => {
      state.defaultRoutes = constantRoutes.concat(routes)
    },
    SET_TOPBAR_ROUTES: (state, routes) => {
      state.topbarRouters = routes
    },
    SET_SIDEBAR_ROUTERS: (state, routes) => {
      state.sidebarRouters = routes
    },
  },
  actions: {
    // 生成路由
    GenerateRoutes({ commit }) {
      return new Promise(resolve => {
        // 向后端请求路由数据
        getRouters().then(res => {
          const sdata = JSON.parse(JSON.stringify(res.data))
          const rdata = JSON.parse(JSON.stringify(res.data))
          
          // 过滤出用户有权限的路由
          const sidebarRoutes = filterAsyncRouter(filterTenantRoutes(sdata))
          const rewriteRoutes = filterAsyncRouter(filterTenantRoutes(rdata), false, true)
          const asyncRoutes = filterDynamicRoutes(dynamicRoutes)
          
          // 确保路由的完整性
          rewriteRoutes.push({ path: '*', redirect: '/404', hidden: true })
          
          // 添加动态路由到路由表
          router.addRoutes(asyncRoutes)
          
          // 更新状态
          commit('SET_ROUTES', rewriteRoutes)
          commit('SET_SIDEBAR_ROUTERS', constantRoutes.concat(sidebarRoutes))
          commit('SET_DEFAULT_ROUTES', sidebarRoutes)
          commit('SET_TOPBAR_ROUTES', sidebarRoutes)
          
          // 记录路由生成日志，便于调试
          console.log('路由权限控制 - 已生成租户可用路由:', rewriteRoutes.length)
          
          resolve(rewriteRoutes)
        }).catch(error => {
          console.error('路由权限控制 - 路由生成失败:', error)
          resolve([])
        })
      })
    }
  }
}

// 遍历后台传来的路由字符串，转换为组件对象
function filterAsyncRouter(asyncRouterMap, lastRouter = false, type = false) {
  return asyncRouterMap.filter(route => {
    if (type && route.children) {
      route.children = filterChildren(route.children)
    }
    if (route.component) {
      // Layout ParentView 组件特殊处理
      if (route.component === 'Layout') {
        route.component = Layout
      } else if (route.component === 'ParentView') {
        route.component = ParentView
      } else if (route.component === 'InnerLink') {
        route.component = InnerLink
      } else {
        route.component = loadView(route.component)
      }
    }
    if (route.children != null && route.children && route.children.length) {
      route.children = filterAsyncRouter(route.children, route, type)
    } else {
      delete route['children']
      delete route['redirect']
    }
    return true
  })
}

function filterChildren(childrenMap, lastRouter = false) {
  var children = []
  childrenMap.forEach(el => {
    el.path = lastRouter ? lastRouter.path + '/' + el.path : el.path
    if (el.children && el.children.length && el.component === 'ParentView') {
      children = children.concat(filterChildren(el.children, el))
    } else {
      children.push(el)
    }
  })
  return children
}

/**
 * 过滤租户有权限的路由
 * 根据用户权限过滤出当前租户用户可访问的路由
 */
function filterTenantRoutes(routes) {
  const res = []
  
  function filterRoutes(routes) {
    return routes.filter(route => {
      // 检查当前路由是否有权限访问
      const hasPermission = (!route.permissions || auth.hasPermiOr(route.permissions)) &&
                           (!route.roles || auth.hasRoleOr(route.roles))
      
      if (hasPermission && route.children && route.children.length > 0) {
        // 递归过滤子路由
        route.children = filterRoutes(route.children)
        // 保留有子路由的父路由
        return route.children.length > 0
      }
      
      return hasPermission
    })
  }
  
  res.push(...filterRoutes(routes))
  return res
}

// 动态路由遍历，验证是否具备权限
export function filterDynamicRoutes(routes) {
  const res = []
  routes.forEach(route => {
    if (route.permissions) {
      if (auth.hasPermiOr(route.permissions)) {
        // 深拷贝路由对象，避免修改原路由
        const newRoute = JSON.parse(JSON.stringify(route))
        // 递归过滤子路由权限
        if (newRoute.children && newRoute.children.length > 0) {
          newRoute.children = filterDynamicRoutes(newRoute.children)
        }
        res.push(newRoute)
      }
    } else if (route.roles) {
      if (auth.hasRoleOr(route.roles)) {
        // 深拷贝路由对象，避免修改原路由
        const newRoute = JSON.parse(JSON.stringify(route))
        // 递归过滤子路由权限
        if (newRoute.children && newRoute.children.length > 0) {
          newRoute.children = filterDynamicRoutes(newRoute.children)
        }
        res.push(newRoute)
      }
    }
  })
  return res
}

export const loadView = (view) => {
  if (process.env.NODE_ENV === 'development') {
    return (resolve) => require([`@/views/${view}`], resolve)
  } else {
    // 使用 import 实现生产环境的路由懒加载
    return () => import(`@/views/${view}`)
  }
}

export default permission

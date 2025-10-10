/**
 * v-hasRole 角色权限处理
 * Copyright (c) 2019 ruoyi
 * 增强版：支持权限动态更新
 */

import store from '@/store'
import auth from '@/plugins/auth'

export default {
  inserted(el, binding, vnode) {
    const { value } = binding
    if (value && value instanceof Array && value.length > 0) {
      const hasRole = auth.hasRoleOr(value)

      if (!hasRole) {
        // 保存原始父节点引用，便于后续恢复
        el._parentNode = el.parentNode
        // 保存原始位置，便于后续恢复
        el._nextSibling = el.nextSibling
        // 移除元素
        el.parentNode && el.parentNode.removeChild(el)
      }
    } else {
      throw new Error(`请设置角色权限标签值`)
    }
  },
  update(el, binding) {
    // 添加update钩子，支持权限动态变化
    const { value } = binding
    if (!value || !Array.isArray(value) || value.length === 0) {
      return
    }
    
    const hasRole = auth.hasRoleOr(value)
    
    // 如果有权限且之前被移除了，则尝试恢复
    if (hasRole && el._parentNode && !el.parentNode) {
      if (el._nextSibling) {
        el._parentNode.insertBefore(el, el._nextSibling)
      } else {
        el._parentNode.appendChild(el)
      }
    } 
    // 如果没有权限且还在DOM中，则移除
    else if (!hasRole && el.parentNode) {
      el._parentNode = el.parentNode
      el._nextSibling = el.nextSibling
      el.parentNode.removeChild(el)
    }
  }
}
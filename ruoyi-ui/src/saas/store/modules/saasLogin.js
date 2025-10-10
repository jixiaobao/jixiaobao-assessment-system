import { saasLoginByAccount, saasLoginByPhoneCode, saasLogout, saasGetInfo } from '@/saas/api/login'
import { getToken, setToken, removeToken } from '@/utils/auth'

const state = {
  token: getToken(),
  userInfo: {},
  name: '',
  avatar: '',
  roles: [],
  permissions: []
}

const mutations = {
  SET_TOKEN: (state, token) => {
    state.token = token
  },
  SET_USER_INFO: (state, userInfo) => {
    state.userInfo = userInfo
  },
  SET_NAME: (state, name) => {
    state.name = name
  },
  SET_AVATAR: (state, avatar) => {
    state.avatar = avatar
  },
  SET_ROLES: (state, roles) => {
    state.roles = roles
  },
  SET_PERMISSIONS: (state, permissions) => {
    state.permissions = permissions
  },
  RESET_STATE: (state) => {
    Object.assign(state, {
      token: '',
      userInfo: {},
      name: '',
      avatar: '',
      roles: [],
      permissions: []
    })
  }
}

const actions = {
  // SaaS账号密码登录
  LoginByAccount({ commit }, userInfo) {
    const { username, password, rememberMe = false } = userInfo
    return new Promise((resolve, reject) => {
      saasLoginByAccount({
        username: username.trim(),
        password,
        rememberMe
      }).then(response => {
        const { token } = response
        commit('SET_TOKEN', token)
        setToken(token, rememberMe)
        resolve()
      }).catch(error => {
        reject(error)
      })
    })
  },

  // SaaS手机号验证码登录
  LoginByPhoneCode({ commit }, userInfo) {
    const { username, code, rememberMe = false } = userInfo
    return new Promise((resolve, reject) => {
      saasLoginByPhoneCode({
        username: username.trim(),
        code,
        rememberMe
      }).then(response => {
        const { token } = response
        commit('SET_TOKEN', token)
        setToken(token, rememberMe)
        resolve()
      }).catch(error => {
        reject(error)
      })
    })
  },

  // 获取用户信息
  GetInfo({ commit }) {
    return new Promise((resolve, reject) => {
      saasGetInfo().then(response => {
        const { userInfo, roles, permissions } = response.data
        if (!roles || roles.length <= 0) {
          reject(new Error('roles must be a non-null array!'))
        }
        commit('SET_USER_INFO', userInfo)
        commit('SET_NAME', userInfo.nickName || userInfo.userName)
        commit('SET_AVATAR', userInfo.avatar)
        commit('SET_ROLES', roles)
        commit('SET_PERMISSIONS', permissions)
        resolve(response.data)
      }).catch(error => {
        reject(error)
      })
    })
  },

  // 退出登录
  Logout({ commit }) {
    return new Promise((resolve, reject) => {
      saasLogout().then(() => {
        commit('RESET_STATE')
        removeToken()
        resolve()
      }).catch(error => {
        reject(error)
      })
    })
  },

  // 重置Token
  ResetToken({ commit }) {
    return new Promise(resolve => {
      commit('RESET_STATE')
      removeToken()
      resolve()
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
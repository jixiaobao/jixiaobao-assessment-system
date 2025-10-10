<template>
  <div class="saas-login-container">
    <div class="saas-login-form-wrapper">
      <!-- 标题 -->
      <div class="saas-login-title">绩效宝</div>
      <div class="saas-login-subtitle">持续推进企业目标达成</div>
      
      <!-- 登录类型切换 -->
      <div class="saas-login-tabs">
        <span 
          :class="['saas-login-tab', { active: loginType === 'account' }]"
          @click="switchLoginType('account')"
        >账号登录</span>
        <span 
          :class="['saas-login-tab', { active: loginType === 'phone' }]"
          @click="switchLoginType('phone')"
        >手机号登录</span>
      </div>
      
      <!-- 账号登录表单 -->
      <el-form 
        v-if="loginType === 'account'"
        ref="accountForm" 
        :model="accountForm" 
        :rules="accountRules" 
        class="saas-login-form"
      >
        <el-form-item prop="username">
        <el-input 
            v-model="accountForm.username" 
            placeholder="用户名/手机/邮箱" 
            @keyup.enter.native="handleAccountLogin"
            @input="handleUsernameInput('account')"
          >
            <i slot="prefix" :class="getPrefixIconClass('account')"></i>
          </el-input>
      </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="accountForm.password" 
            type="password" 
            placeholder="请输入密码" 
            @keyup.enter.native="handleAccountLogin"
          >
            <i slot="prefix" class="el-icon-lock"></i>
          </el-input>
        </el-form-item>
        
        <el-form-item class="saas-login-button-group">
          <el-button 
            type="primary" 
            class="saas-login-button" 
            @click="handleAccountLogin"
            :loading="loading"
          >
            登录
          </el-button>
        </el-form-item>
        
        <div class="saas-login-options">
          <el-checkbox v-model="accountForm.rememberMe" class="saas-remember-me">记住密码</el-checkbox>
          <div class="saas-login-links">
            <a href="#" class="saas-link" @click.prevent="gotoRegister">注册新用户</a>
            <span class="saas-link-separator">|</span>
            <a href="#" class="saas-link" @click.prevent="gotoForgotPassword">忘记密码？</a>
          </div>
        </div>
      </el-form>
      
      <!-- 手机/邮箱验证码登录表单 -->
      <el-form 
        v-else
        ref="phoneForm" 
        :model="phoneForm" 
        :rules="phoneRules" 
        class="saas-login-form"
      >
        <el-form-item prop="username">
        <el-input 
            v-model="phoneForm.username" 
            placeholder="请输入手机号或邮箱" 
            @keyup.enter.native="handlePhoneEmailLogin"
            @input="handleUsernameInput('phone')"
          >
            <i slot="prefix" :class="getPrefixIconClass('phone')"></i>
          </el-input>
      </el-form-item>
        
        <el-form-item prop="code">
          <div class="saas-code-input-wrapper">
            <el-input 
              v-model="phoneForm.code" 
              placeholder="请输入验证码" 
              @keyup.enter.native="handlePhoneEmailLogin"
            >
              <i slot="prefix" class="el-icon-key"></i>
            </el-input>
            <el-button 
              :class="['saas-get-code-btn', { disabled: countdown > 0 }]" 
              @click="handleSendCode"
              :loading="sendingCode"
            >
              {{ countdown > 0 ? `${countdown}秒后重发` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item class="saas-login-button-group">
          <el-button 
            type="primary" 
            class="saas-login-button" 
            @click="handlePhoneEmailLogin"
            :loading="loading"
          >
            登录
          </el-button>
        </el-form-item>
        
        <div class="saas-login-options">
          <el-checkbox v-model="phoneForm.rememberMe" class="saas-remember-me">记住登录状态</el-checkbox>
        </div>
      </el-form>
      
      <!-- 页脚 -->
      <div class="saas-login-footer">
        <p>Copyright © 北京中企点击软件技术有限公司, All Rights Reserved.</p>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions } from 'vuex'
import { sendCode } from '@/api/login'

export default {
  name: 'SaaSLogin',
  data() {
    const validateUsername = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入用户名/手机号/邮箱'))
      } else {
        callback()
      }
    }
    
    const validatePhoneEmail = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入手机号/邮箱'))
      } else {
        // 简单验证手机号或邮箱格式
        const phoneRegex = /^1[3-9]\d{9}$/
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
        if (!phoneRegex.test(value) && !emailRegex.test(value)) {
          callback(new Error('请输入正确的手机号或邮箱'))
        } else {
          callback()
        }
      }
    }
    
    const validatePassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入密码'))
      } else {
        callback()
      }
    }
    
    const validateCode = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入验证码'))
      } else if (value.length !== 6) {
        callback(new Error('验证码为6位数字'))
      } else {
        callback()
      }
    }
    
    return {
      loginType: 'account', // account:账号登录, phone:手机/邮箱登录
      loading: false,
      countdown: 0,
      timer: null,
      sendingCode: false,
      accountForm: {
        username: '',
        password: '',
        rememberMe: false
      },
      phoneForm: {
        username: '',
        code: '',
        rememberMe: false
      },
      accountUsernameFormat: '',
      phoneUsernameFormat: '',
      accountRules: {
        username: [{ required: true, trigger: 'blur', validator: validateUsername }],
        password: [{ required: true, trigger: 'blur', validator: validatePassword }]
      },
      phoneRules: {
        username: [{ required: true, trigger: 'blur', validator: validatePhoneEmail }],
        code: [{ required: true, trigger: 'blur', validator: validateCode }]
      }
    }
  },
    methods: {
      ...mapActions('saasLogin', ['LoginByAccount', 'LoginByPhoneCode', 'GetInfo']),
      
      // 切换登录类型
      switchLoginType(type) {
        this.loginType = type
        this.$nextTick(() => {
          // 重置表单
          if (type === 'account') {
            this.$refs.accountForm && this.$refs.accountForm.resetFields()
          } else {
            this.$refs.phoneForm && this.$refs.phoneForm.resetFields()
          }
        })
      },
      
      // 跳转到注册页面
      gotoRegister() {
        // 这里可以根据实际路由配置进行跳转
        this.$router.push('/register')
      },
      
      // 跳转到忘记密码页面
      gotoForgotPassword() {
        // 这里可以根据实际路由配置进行跳转
        this.$router.push('/forgot-password')
      },
    
    // 处理用户名输入，自动识别格式
      handleUsernameInput(formType) {
        const value = formType === 'account' ? this.accountForm.username : this.phoneForm.username
        const phoneRegex = /^1[3-9]\d{9}$/
        const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
        
        if (phoneRegex.test(value)) {
          if (formType === 'account') {
            this.accountUsernameFormat = 'phone'
          } else {
            this.phoneUsernameFormat = 'phone'
          }
        } else if (emailRegex.test(value)) {
          if (formType === 'account') {
            this.accountUsernameFormat = 'email'
          } else {
            this.phoneUsernameFormat = 'email'
          }
        } else {
          if (formType === 'account') {
            this.accountUsernameFormat = ''
          } else {
            this.phoneUsernameFormat = ''
          }
        }
      },
      
      // 获取前缀图标样式
      getPrefixIconClass(formType) {
        const format = formType === 'account' ? this.accountUsernameFormat : this.phoneUsernameFormat
        if (format === 'email') {
          return 'el-icon-message'
        } else if (format === 'phone') {
          return 'el-icon-mobile-phone'
        } else {
          return 'el-icon-user'
        }
      },
    
    // 账号密码登录
    handleAccountLogin() {
      this.$refs.accountForm.validate(valid => {
        if (valid) {
          this.loading = true
          // 添加输入类型标识
          const loginData = {
            ...this.accountForm,
            usernameType: this.accountUsernameFormat || 'username'
          }
          this.LoginByAccount(loginData)
            .then(() => {
              this.GetInfo()
                .then(() => {
                  this.$router.push({ path: this.redirect || '/', query: this.otherQuery })
                })
                .catch(() => {
                  this.loading = false
                })
            })
            .catch((error) => {
              this.loading = false
              this.$message.error(error.msg || '登录失败，请重试')
            })
        }
      })
    },
    
    // 手机/邮箱验证码登录
    handlePhoneEmailLogin() {
      this.$refs.phoneForm.validate(valid => {
        if (valid) {
          this.loading = true
          // 添加输入类型标识
          const loginData = {
            ...this.phoneForm,
            usernameType: this.phoneUsernameFormat || 'phone'
          }
          this.LoginByPhoneCode(loginData)
            .then(() => {
              this.GetInfo()
                .then(() => {
                  this.$router.push({ path: this.redirect || '/', query: this.otherQuery })
                })
                .catch(() => {
                  this.loading = false
                })
            })
            .catch((error) => {
              this.loading = false
              this.$message.error(error.msg || '登录失败，请重试')
            })
        }
      })
    },
    
    // 发送验证码
    handleSendCode() {
      this.$refs.phoneForm.validateField('username', valid => {
        if (!valid) {
          this.sendingCode = true
          sendCode({ username: this.phoneForm.username })
            .then(() => {
              this.$message.success('验证码发送成功')
              this.startCountdown()
            })
            .catch((error) => {
              this.$message.error(error.msg || '验证码发送失败')
            })
            .finally(() => {
              this.sendingCode = false
            })
        }
      })
    },
    
    // 开始倒计时
    startCountdown() {
      this.countdown = 60
      this.timer = setInterval(() => {
        if (this.countdown > 0) {
          this.countdown--
        } else {
          clearInterval(this.timer)
        }
      }, 1000)
    }
  },
  computed: {
    redirect: function() {
      let query = this.$route.query
      if (query) {
        this.otherQuery = { ...query }
        if (query.redirect) {
          return query.redirect
        }
      }
      return '/'
    },
    otherQuery: {
      get: function() {
        return {}
      },
      set: function(newQuery) {}
    }
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  }
}
</script>

<style scoped>
.saas-login-container {
  background: linear-gradient(135deg, #4b6cb7 0%, #182848 100%);
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.saas-login-form-wrapper {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.saas-login-title {
  font-size: 24px;
  font-weight: 600;
  color: #ff6b35;
  text-align: center;
  margin-bottom: 8px;
}

.saas-login-subtitle {
  font-size: 14px;
  color: #666;
  text-align: center;
  margin-bottom: 30px;
}

.saas-login-tabs {
  display: flex;
  margin-bottom: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.saas-login-tab {
  flex: 1;
  text-align: center;
  padding: 10px 0;
  cursor: pointer;
  color: #666;
  transition: all 0.3s ease;
  border-bottom: 2px solid transparent;
  font-size: 14px;
}

.saas-login-tab:hover {
  color: #2196F3;
}

.saas-login-tab.active {
  color: #2196F3;
  border-bottom: 2px solid #2196F3;
  font-weight: 500;
}

.saas-login-form {
  width: 100%;
}

/* 自定义输入框样式 */
.saas-login-form .el-input {
  height: 44px;
  margin-bottom: 15px;
}

.saas-login-form .el-input__inner {
  height: 44px;
  line-height: 44px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  padding-left: 35px;
}

.saas-login-form .el-input__inner:focus {
  border-color: #2196F3;
  box-shadow: 0 0 0 2px rgba(33, 150, 243, 0.2);
}

.saas-login-form .el-input__icon {
  color: #c0c4cc;
}

.saas-code-input-wrapper {
  display: flex;
  gap: 10px;
}

.saas-code-input-wrapper .el-input {
  flex: 1;
  margin-bottom: 0;
}

.saas-get-code-btn {
  width: 120px;
  height: 44px;
  white-space: nowrap;
  border-radius: 4px;
  background-color: #f0f0f0;
  color: #666;
  border: none;
}

.saas-get-code-btn:hover:not(.disabled) {
  background-color: #e0e0e0;
  color: #666;
}

.saas-get-code-btn.disabled {
  background-color: #f5f5f5;
  color: #ccc;
  cursor: not-allowed;
}

.saas-login-button-group {
  margin-bottom: 15px !important;
}

.saas-login-button {
  width: 100%;
  height: 44px;
  border-radius: 4px;
  background-color: #2196F3;
  border-color: #2196F3;
  font-size: 16px;
  font-weight: 500;
}

.saas-login-button:hover {
  background-color: #1976D2;
  border-color: #1976D2;
}

.saas-login-options {
  margin-bottom: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.saas-remember-me {
  font-size: 14px;
  color: #606266;
}

.saas-login-links {
  display: flex;
  align-items: center;
}

.saas-link {
  color: #2196F3;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.saas-link:hover {
  color: #1976D2;
}

.saas-link-separator {
  margin: 0 10px;
  color: #ddd;
}

.saas-login-footer {
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 12px;
  line-height: 1.5;
  margin-top: 20px;
}

/* 调整checkbox样式 */
.saas-login-form .el-checkbox__input.is-checked .el-checkbox__inner {
  background-color: #2196F3;
  border-color: #2196F3;
}

.saas-login-form .el-checkbox__label {
  color: #606266;
}

/* 按钮加载状态 */
.saas-login-button.is-loading {
  background-color: #1976D2;
  border-color: #1976D2;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .saas-login-form-wrapper {
    width: 90%;
    padding: 20px;
  }
  
  .saas-login-title {
    font-size: 20px;
  }
}

/* 加载动画优化 */
.saas-login-button.is-loading .el-icon-loading {
  vertical-align: middle;
  margin-right: 5px;
}
</style>
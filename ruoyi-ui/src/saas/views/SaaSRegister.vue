<template>
  <div class="saas-register-container">
    <div class="saas-register-form-wrapper">
      <!-- 标题 -->
      <h1 class="saas-register-title">注册账号</h1>
      <div class="saas-register-subtitle">绩效宝 - 持续推进企业目标达成</div>
      
      <!-- 注册表单 -->
      <el-form 
        ref="registerForm" 
        :model="registerForm" 
        :rules="registerRules" 
        class="saas-register-form"
      >
        <!-- 邮箱输入 -->
        <el-form-item prop="email">
          <el-input 
            v-model="registerForm.email" 
            type="text" 
            placeholder="请输入邮箱" 
            prefix-icon="el-icon-message" 
            @keyup.enter.native="handleRegister"
          ></el-input>
        </el-form-item>
        
        <!-- 邮箱验证码 -->
        <el-form-item prop="code">
          <div class="saas-code-input-wrapper">
            <el-input 
              v-model="registerForm.code" 
              type="text" 
              placeholder="请输入验证码" 
              prefix-icon="el-icon-shield" 
              @keyup.enter.native="handleRegister"
              style="width: 60%"
            ></el-input>
            <el-button 
              class="saas-get-code-btn" 
              :disabled="countdown > 0" 
              @click="handleSendEmailCode"
              :loading="sendingEmailCode"
              style="width: 35%"
            >
              {{ countdown > 0 ? `${countdown}秒后重新发送` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
        
        <!-- 图形验证码 -->
        <el-form-item prop="captcha" v-if="captchaEnabled">
          <el-input
            v-model="registerForm.captcha"
            placeholder="请输入图形验证码"
            style="width: 63%"
            @keyup.enter.native="handleRegister"
          >
            <i slot="prefix" class="el-icon-verify"></i>
          </el-input>
          <div class="saas-captcha">
            <img :src="captchaUrl" @click="getCaptcha" class="saas-captcha-img"/>
          </div>
        </el-form-item>
        
        <!-- 密码输入 -->
        <el-form-item prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            placeholder="请设置密码（8-20位字母、数字或符号组合）" 
            prefix-icon="el-icon-lock" 
            @keyup.enter.native="handleRegister"
          ></el-input>
        </el-form-item>
        
        <!-- 确认密码 -->
        <el-form-item prop="confirmPassword">
          <el-input 
            v-model="registerForm.confirmPassword" 
            type="password" 
            placeholder="请再次输入密码" 
            prefix-icon="el-icon-lock" 
            @keyup.enter.native="handleRegister"
          ></el-input>
        </el-form-item>
        
        <!-- 注册按钮 -->
        <el-form-item class="saas-register-button-group">
          <el-button 
            type="primary" 
            class="saas-register-button" 
            @click="handleRegister"
            :loading="loading"
          >
            注册
          </el-button>
        </el-form-item>
        
        <!-- 其他选项 -->
        <el-form-item>
          <el-checkbox v-model="registerForm.agreeTerms">
            我已阅读并同意
            <a href="#" class="agreement-link">《服务协议》</a>
            和
            <a href="#" class="agreement-link">《隐私政策》</a>
          </el-checkbox>
        </el-form-item>
        
        <!-- 登录链接 -->
        <div class="saas-register-links">
          <router-link to="/saas/login" class="login-link">已有账号？立即登录</router-link>
        </div>
      </el-form>
      
      <!-- 页脚 -->
      <div class="saas-register-footer">
        <p>Copyright © 北京中企点击软件技术有限公司, All Rights Reserved.</p>
      </div>
    </div>
  </div>
</template>

<script>
import { getCodeImg, register, sendEmailCode } from '@/saas/api/login'

export default {
  name: 'SaaSRegister',
  data() {
    // 邮箱格式验证
    const validateEmail = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入邮箱地址'))
      } else {
        const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
        if (!emailRegex.test(value)) {
          callback(new Error('请输入正确的邮箱格式'))
        } else {
          callback()
        }
      }
    }
    
    // 密码格式验证
    const validatePassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请设置密码'))
      } else if (value.length < 6 || value.length > 20) {
        callback(new Error('密码长度必须介于6-20位'))
      } else if (!/^[^<>"'|\\]+$/.test(value)) {
        callback(new Error('密码不能包含非法字符：< > " \' \\ |'))
      } else {
        callback()
      }
    }
    
    // 确认密码验证
    const validateConfirmPassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请再次输入密码'))
      } else if (this.registerForm.password !== value) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    // 验证码验证
        const validateCode = (rule, value, callback) => {
          if (!value) {
            callback(new Error('请输入邮箱验证码'))
          } else if (!/^\d{6}$/.test(value)) {
            callback(new Error('验证码为6位数字'))
          } else {
            callback()
          }
        }
    
    // 图形验证码验证
    const validateCaptcha = (rule, value, callback) => {
      if (this.captchaEnabled && !value) {
        callback(new Error('请输入图形验证码'))
      } else {
        callback()
      }
    }
    
    return {
      loading: false,
      sendingEmailCode: false,
      countdown: 0,
      timer: null,
      captchaEnabled: true,
      captchaUrl: '',
      registerForm: {
        email: '',
        code: '',
        captcha: '',
        uuid: '',
        password: '',
        confirmPassword: '',
        agreeTerms: false
      },
      registerRules: {
        email: [{ required: true, trigger: 'blur', validator: validateEmail }],
        code: [{ required: true, trigger: 'blur', validator: validateCode }],
        captcha: [{ trigger: 'blur', validator: validateCaptcha }],
        password: [{ required: true, trigger: 'blur', validator: validatePassword }],
        confirmPassword: [{ required: true, trigger: 'blur', validator: validateConfirmPassword }],
        agreeTerms: [{ required: true, trigger: 'change', message: '请阅读并同意用户协议和隐私政策' }]
      }
    }
  },
  created() {
    // 获取图形验证码
    this.getCaptcha()
  },
  methods: {
    // 获取图形验证码
    getCaptcha() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled
        if (this.captchaEnabled) {
          this.captchaUrl = "data:image/gif;base64," + res.img
          this.registerForm.uuid = res.uuid
        }
      })
    },
    
    // 发送邮箱验证码
    handleSendEmailCode() {
      this.$refs.registerForm.validateField('email', valid => {
        if (!valid) {
          // 如果需要图形验证码，先验证图形验证码
          if (this.captchaEnabled) {
            this.$refs.registerForm.validateField('captcha', captchaValid => {
              if (!captchaValid) {
                this.sendVerificationCode()
              }
            })
          } else {
            this.sendVerificationCode()
          }
        }
      })
    },
    
    // 发送验证码实现
    sendVerificationCode() {
      this.sendingEmailCode = true
      sendEmailCode({ 
        email: this.registerForm.email,
        captcha: this.registerForm.captcha,
        uuid: this.registerForm.uuid
      })
        .then(() => {
          this.$message.success('验证码发送成功，请查收邮件')
          this.startCountdown()
          // 重置图形验证码
          if (this.captchaEnabled) {
            this.getCaptcha()
            this.registerForm.captcha = ''
          }
        })
        .catch((error) => {
          this.$message.error(error.msg || '验证码发送失败，请重试')
        })
        .finally(() => {
          this.sendingEmailCode = false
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
    },
    
    // 处理注册
    handleRegister() {
      this.$refs.registerForm.validate(valid => {
        if (valid) {
          this.loading = true
          
          // 准备注册数据
          const registerData = {
            email: this.registerForm.email,
            code: this.registerForm.code,
            password: this.registerForm.password,
            username: this.registerForm.email.split('@')[0] // 使用邮箱前缀作为默认用户名
          }
          
          register(registerData).then(res => {
            this.$alert(
              `<font color='red'>恭喜您，账号注册成功！</font>`,
              '注册成功',
              {
                dangerouslyUseHTMLString: true,
                type: 'success'
              }
            ).then(() => {
              this.$router.push('/saas-login')
            })
          }).catch((error) => {
            this.loading = false
            this.$message.error(error.msg || '注册失败，请重试')
            // 重置图形验证码
            if (this.captchaEnabled) {
              this.getCaptcha()
              this.registerForm.captcha = ''
            }
          })
        }
      })
    }
  },
  beforeDestroy() {
    // 清理定时器
    if (this.timer) {
      clearInterval(this.timer)
    }
  }
}
</script>

<style scoped>
.saas-register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #ffffff;
  background-image: url('data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxNTAiIGhlaWdodD0iMTUwIj48ZmlsdGVyIGlkPSJub2lzZSI+PGZlVHVyYnVsZW5jZSB0eXBlPSJmcmFjdGFsTm9pc2UiIGJhc2VGcmVxdWVuY3k9IjAuNjUiIHN0aXRjaFRpbGVzPSJzdGl0Y2giIG51bU9jdGF2ZXM9IjMiIHN0aXRjaFRpbGVzPSJzdGl0Y2giIHJlc3VsdD0ibm9pc2UiLz48ZmVDb2xvck1hdHJpeCB0eXBlPSJzYXR1cmF0ZSIgdmFsdWVzPSIwIi8+PC9maWx0ZXI+PHJlY3Qgd2lkdGg9IjEwMCUiIGhlaWdodD0iMTAwJSIgZmlsdGVyPSJ1cmwoI25vaXNlKSIgb3BhY2l0eT0iMC4wNSIvPjwvc3ZnPg==');
}

.saas-register-form-wrapper {
  background: #fff;
  border-radius: 0px;
  padding: 30px;
  width: 400px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  border: 1px solid #e0e0e0;
}

.saas-register-title {
  text-align: center;
  font-size: 28px;
  font-weight: bold;
  color: #ff6a00;
  margin-bottom: 5px;
}

.saas-register-subtitle {
  text-align: center;
  font-size: 14px;
  color: #666;
  margin-bottom: 30px;
}

.saas-register-form {
  width: 100%;
}

.saas-register-form .el-input {
  height: 40px;
  margin-bottom: 20px;
}

.saas-register-form .el-input__inner {
  height: 40px;
  line-height: 40px;
  border-radius: 0px;
  border-color: #dcdfe6;
}

.saas-register-form .el-input__inner:focus {
  border-color: #ff6a00;
  box-shadow: 0 0 0 2px rgba(255, 106, 0, 0.2);
}

.saas-code-input-wrapper {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.saas-code-input-wrapper .el-input {
  margin-bottom: 0;
}

.saas-get-code-btn {
  height: 40px;
  border-radius: 0px;
  background-color: #f5f7fa;
  color: #606266;
  border: 1px solid #dcdfe6;
}

.saas-get-code-btn:hover:not(.disabled) {
  background-color: #ecf5ff;
  color: #409eff;
  border-color: #c6e2ff;
}

.saas-register-form .el-checkbox__input.is-checked .el-checkbox__inner {
  background-color: #ff6a00;
  border-color: #ff6a00;
}

.saas-register-form .el-checkbox__input.is-checked + .el-checkbox__label {
  color: #ff6a00;
}

.saas-register-button {
  width: 100%;
  height: 40px;
  border-radius: 0px;
  background-color: #ff6a00;
  border-color: #ff6a00;
  font-size: 16px;
}

.saas-register-button:hover {
  background-color: #ff7c22;
  border-color: #ff7c22;
}

.saas-register-links {
  text-align: center;
  margin-top: 20px;
}

.login-link {
  color: #409eff;
  text-decoration: none;
}

.login-link:hover {
  color: #66b1ff;
}

.agreement-link {
  color: #409eff;
  text-decoration: none;
}

.agreement-link:hover {
  color: #66b1ff;
}

/* 图形验证码 */
.saas-captcha {
  width: 33%;
  height: 40px;
  float: right;
}

.saas-captcha-img {
  height: 40px;
  width: 100%;
  cursor: pointer;
  vertical-align: middle;
}

/* 按钮加载状态 */
.saas-register-button.is-loading {
  background-color: #ff7c22;
  border-color: #ff7c22;
}

/* 页脚 */
.saas-register-footer {
  text-align: center;
  color: #999;
  font-size: 12px;
  margin-top: 20px;
}
</style>
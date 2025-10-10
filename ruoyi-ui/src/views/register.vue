<template>
  <div class="register">
    <div class="register-form-wrapper">
      <div class="register-title">注册新用户</div>
      
      <!-- 步骤指示器 -->
      <div class="step-indicator">
        <div class="step-item active">
          <div class="step-circle"><i class="el-icon-circle-check"></i></div>
          <div class="step-text">基础信息</div>
        </div>
        <div class="step-line"></div>
        <div class="step-item">
          <div class="step-circle"><i class="el-icon-circle-check"></i></div>
          <div class="step-text">完成注册</div>
        </div>
      </div>
      
      <el-form ref="registerForm" :model="registerForm" :rules="registerRules" class="register-form">
        <!-- 产品类型 -->
        <el-form-item prop="productType" label="产品类型" label-width="80px">
          <el-select v-model="registerForm.productType" placeholder="请选择产品类型" style="width: 100%;">
            <el-option v-for="item in productTypes" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        
        <!-- 企业名称 -->
        <el-form-item prop="companyName" label="企业名称" label-width="80px">
          <el-input v-model="registerForm.companyName" placeholder="请输入企业名称"></el-input>
        </el-form-item>
        
        <!-- 姓名 -->
        <el-form-item prop="name" label="姓名" label-width="80px">
          <el-input v-model="registerForm.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        
        <!-- 邮箱 -->
        <el-form-item prop="email" label="邮箱" label-width="80px">
          <el-input v-model="registerForm.email" placeholder="请输入邮箱地址">
            <i slot="prefix" class="el-icon-message"></i>
          </el-input>
          <div class="hint-text">邮箱将作为登录时的唯一凭证</div>
        </el-form-item>
        
        <!-- 邮箱验证码 -->
        <el-form-item prop="emailCode" label="邮箱验证码" label-width="80px">
          <div class="email-code-wrapper">
            <el-input v-model="registerForm.emailCode" style="width: 60%;" placeholder="邮箱验证码">
              <i slot="prefix" class="el-icon-message-solid"></i>
            </el-input>
            <el-button type="text" @click="getEmailCode" :disabled="countdown > 0" class="get-code-btn">{{ countdown > 0 ? `${countdown}秒后重新获取` : '获取验证码' }}</el-button>
          </div>
        </el-form-item>
        
        <!-- 登录密码 -->
        <el-form-item prop="password" label="登录密码" label-width="80px">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入登录密码"></el-input>
          <div class="hint-text">请输入包含英文、数字的8位以上密码</div>
          
          <!-- 密码强度指示器 -->
          <div class="password-strength">
            <div class="strength-item" :class="{ active: passwordStrength >= 1 }"></div>
            <div class="strength-item" :class="{ active: passwordStrength >= 2 }"></div>
            <div class="strength-item" :class="{ active: passwordStrength >= 3 }"></div>
            <div class="strength-item" :class="{ active: passwordStrength >= 4 }"></div>
            <div class="strength-item" :class="{ active: passwordStrength >= 5 }"></div>
            <div class="strength-item" :class="{ active: passwordStrength >= 6 }"></div>
          </div>
        </el-form-item>
        
        <!-- 协议勾选 -->
        <el-form-item>
          <el-checkbox v-model="registerForm.agreeTerms">已阅读并同意<router-link to="/terms" class="link-type">《平台服务协议》</router-link></el-checkbox>
        </el-form-item>
        
        <!-- 提交按钮 -->
        <el-form-item>
          <el-button 
            :loading="loading" 
            type="primary" 
            style="width: 100%; background-color: #2c84ff; border-color: #2c84ff;"
            @click="handleSubmit"
          >提交</el-button>
        </el-form-item>
        
        <!-- 返回登录按钮 -->
        <el-form-item>
          <el-button 
            type="text" 
            style="width: 100%; color: #666;"
            @click="goToLogin"
          >已有账号？返回登录</el-button>
        </el-form-item>
        
        <!-- 移除多余的底部空间 -->
      </el-form>
      
      <!-- 底部版权信息，固定在内容框底部 -->
      <div class="el-register-footer">
        <p>Copyright © 北京中企点击软件技术有限公司, All Rights Reserved.</p>
        <p>持续推进组织和个人目标达成</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "Register",
  data() {
    // 密码强度检查
    const validatePassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入密码'))
      } else if (value.length < 8) {
        callback(new Error('密码长度不能少于8位'))
      } else if (!/[a-zA-Z]/.test(value) || !/\d/.test(value)) {
        callback(new Error('密码必须包含英文和数字'))
      } else {
        callback()
      }
    }
    
    // 邮箱验证
    const validateEmail = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入邮箱'))
      } else if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(value)) {
        callback(new Error('请输入正确的邮箱地址'))
      } else {
        callback()
      }
    }
    
    return {
      title: process.env.VUE_APP_TITLE,
      loading: false,
      countdown: 0,
      passwordStrength: 0,
      productTypes: [
        { label: '请选择产品类型', value: '' },
        { label: '绩效宝标准版', value: 'standard' },
        { label: '绩效宝企业版', value: 'enterprise' },
        { label: '绩效宝专业版', value: 'professional' }
      ],
      registerForm: {
        productType: '',
        companyName: '',
        name: '',
        email: '',
        emailCode: '',
        password: '',
        agreeTerms: false
      },
      registerRules: {
        productType: [
          { required: true, trigger: 'change', message: '请选择产品类型' }
        ],
        companyName: [
          { required: true, trigger: 'blur', message: '请输入企业名称' }
        ],
        name: [
          { required: false, trigger: 'blur', message: '请输入姓名' }
        ],
        email: [
          { required: true, trigger: 'blur', validator: validateEmail }
        ],
        emailCode: [
          { required: true, trigger: 'blur', message: '请输入邮箱验证码' },
          { pattern: /^\d{6}$/, message: '请输入6位数字验证码', trigger: 'blur' }
        ],
        password: [
          { required: true, trigger: 'blur', validator: validatePassword }
        ],
        agreeTerms: [
          { required: true, trigger: 'change', message: '请阅读并同意服务协议' }
        ]
      }
    }
  },
  watch: {
    'registerForm.password': function(newVal) {
      this.checkPasswordStrength(newVal)
    }
  },
  methods: {
    // 检查密码强度
    checkPasswordStrength(password) {
      let strength = 0
      if (!password) {
        this.passwordStrength = 0
        return
      }
      
      // 长度检查
      if (password.length >= 8) strength++
      if (password.length >= 10) strength++
      
      // 字符类型检查
      if (/[a-z]/.test(password)) strength++
      if (/[A-Z]/.test(password)) strength++
      if (/\d/.test(password)) strength++
      if (/[^a-zA-Z0-9]/.test(password)) strength++
      
      this.passwordStrength = Math.min(strength, 6)
    },
    
    // 获取邮箱验证码
    getEmailCode() {
      this.$refs.registerForm.validateField('email', (error) => {
        if (!error) {
          // 这里调用发送邮箱验证码的API
          this.$message.success('邮箱验证码已发送，请查收')
          
          // 开始倒计时
          this.countdown = 60
          const timer = setInterval(() => {
            this.countdown--
            if (this.countdown <= 0) {
              clearInterval(timer)
            }
          }, 1000)
        }
      })
    },
    
    // 提交注册表单
    handleSubmit() {
      this.$refs.registerForm.validate((valid) => {
        if (valid) {
          // 准备提交的数据
          const formData = {
            productType: this.registerForm.productType,
            companyName: this.registerForm.companyName,
            name: this.registerForm.name,
            email: this.registerForm.email,
            emailCode: this.registerForm.emailCode,
            password: this.registerForm.password
          }
          
          // 这里调用注册API
          console.log('注册数据:', formData)
          
          // 模拟注册成功
          this.$message.success('注册成功，请登录')
          setTimeout(() => {
            this.$router.push('/login')
          }, 1500)
        } else {
          this.$message.error('请检查表单填写')
        }
      })
    },
     
     // 返回登录页面
     goToLogin() {
       this.$router.push('/login')
     }
  }
}
</script>

<style rel="stylesheet/scss" lang="scss">
.register {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}

.register-form-wrapper {
  background: #ffffff;
  border-radius: 8px;
  padding: 30px;
  width: 500px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.register-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
}

/* 步骤指示器样式 */
.step-indicator {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eaeaea;
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}

.step-circle {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background-color: #eaeaea;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
  color: #999;
}

.step-item.active .step-circle {
  background-color: #2c84ff;
  color: #fff;
}

.step-text {
  font-size: 14px;
  color: #999;
}

.step-item.active .step-text {
  color: #2c84ff;
}

.step-line {
  flex: 1;
  height: 1px;
  background-color: #eaeaea;
  margin: 0 10px;
}

/* 表单样式 */
.register-form {
  width: 100%;
  .el-form-item {
    margin-bottom: 20px;
  }
  .el-input {
    height: 40px;
  }
  .el-input__inner {
    height: 40px;
  }
}

/* 提示文本样式 */
.hint-text {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

/* 邮箱验证码样式 */
.email-code-wrapper {
  display: flex;
  align-items: center;
}

.get-code-btn {
  color: #2c84ff;
  min-width: 120px;
}

.get-code-btn.is-disabled {
  color: #c0c4cc;
}

/* 密码强度指示器样式 */
.password-strength {
  display: flex;
  margin-top: 10px;
}

.strength-item {
  flex: 1;
  height: 4px;
  background-color: #eaeaea;
  margin-right: 5px;
  border-radius: 2px;
}

.strength-item:last-child {
  margin-right: 0;
}

.strength-item.active {
  background-color: #2c84ff;
}

/* 按钮样式 */
.el-button--primary {
  background-color: #2c84ff;
  border-color: #2c84ff;
  height: 40px;
}

.el-button--primary:hover {
  background-color: #1a73e8;
  border-color: #1a73e8;
}

/* 链接样式 */
.link-type {
  color: #2c84ff;
  text-decoration: none;
}

.link-type:hover {
  color: #1a73e8;
}

/* 底部版权信息样式 */
.el-register-footer {
  position: relative;
  width: 100%;
  text-align: center;
  font-size: 12px;
  color: #999;
  font-family: Arial;
  letter-spacing: 1px;
  padding: 10px 0;
  margin-top: 20px;
}

.el-register-footer p {
  margin: 5px 0;
}

/* 复选框样式 */
.el-checkbox__input.is-checked .el-checkbox__inner,
.el-checkbox__input.is-indeterminate .el-checkbox__inner {
  background-color: #2c84ff;
  border-color: #2c84ff;
}
</style>

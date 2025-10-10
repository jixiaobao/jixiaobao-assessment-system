new Vue({
    el: '#app',
    data() {
        return {
            loginForm: {
                username: '',
                password: '',
                phone: '',
                smsCode: '',
                code: '',
                uuid: '',
                rememberMe: false
            },
            loginRules: {
                username: [
                    { required: true, trigger: 'blur', message: '请输入用户名/手机/邮箱' }
                ],
                password: [
                    { required: true, trigger: 'blur', message: '请输入密码' }
                ],
                phone: [
                    { required: true, trigger: 'blur', message: '请输入手机号' },
                    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
                ],
                smsCode: [
                    { required: true, trigger: 'blur', message: '请输入验证码' },
                    { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
                ],
                code: [
                    { required: true, trigger: 'change', message: '请输入图形验证码' }
                ]
            },
            loading: false,
            captchaEnabled: true,
            codeUrl: '',
            loginType: 'account', // account: 账号登录, phone: 手机号登录
            sendCodeDisabled: false,
            sendCodeText: '获取验证码',
            countdown: 60
        }
    },
    created() {
        this.getCode()
    },
    methods: {
        // 切换登录方式
        switchLoginType(type) {
            this.loginType = type
            // 清空表单
            if (type === 'account') {
                this.loginForm.phone = ''
                this.loginForm.smsCode = ''
            } else {
                this.loginForm.username = ''
                this.loginForm.password = ''
            }
        },

        // 获取图形验证码
        getCode() {
            axios.get('/captchaImage', {
                headers: {
                    isToken: false
                }
            }).then(res => {
                if (res.data) {
                    this.captchaEnabled = res.data.captchaEnabled === undefined ? true : res.data.captchaEnabled
                    if (this.captchaEnabled) {
                        this.codeUrl = 'data:image/gif;base64,' + res.data.img
                        this.loginForm.uuid = res.data.uuid
                    }
                }
            })
        },

        // 发送短信验证码
        sendSmsCode() {
            // 验证手机号
            this.$refs.loginForm.validateField('phone', (errorMessage) => {
                if (!errorMessage) {
                    // 如果启用了图形验证码，需要验证
                    if (this.captchaEnabled) {
                        this.$refs.loginForm.validateField('code', (codeError) => {
                            if (!codeError) {
                                this.doSendSmsCode()
                            } else {
                                this.$message.error('请输入图形验证码')
                            }
                        })
                    } else {
                        this.doSendSmsCode()
                    }
                }
            })
        },

        // 执行发送短信验证码
        doSendSmsCode() {
            axios.post('/sendSmsCode', {
                phone: this.loginForm.phone,
                code: this.loginForm.code,
                uuid: this.loginForm.uuid
            }, {
                headers: {
                    isToken: false
                }
            }).then(res => {
                if (res.data.code === 200) {
                    this.$message.success('验证码发送成功')
                    this.startCountdown()
                    // 刷新图形验证码
                    this.getCode()
                } else {
                    this.$message.error(res.data.msg || '验证码发送失败')
                }
            }).catch(() => {
                this.$message.error('验证码发送失败')
            })
        },

        // 倒计时
        startCountdown() {
            this.sendCodeDisabled = true
            this.countdown = 60
            const timer = setInterval(() => {
                this.countdown--
                this.sendCodeText = `${this.countdown}秒后重发`
                if (this.countdown <= 0) {
                    clearInterval(timer)
                    this.sendCodeDisabled = false
                    this.sendCodeText = '获取验证码'
                }
            }, 1000)
        },

        // 处理登录
        handleLogin() {
            this.$refs.loginForm.validate(valid => {
                if (valid) {
                    this.loading = true
                    let loginData = {}
                    
                    if (this.loginType === 'account') {
                        loginData = {
                            username: this.loginForm.username,
                            password: this.loginForm.password,
                            code: this.loginForm.code,
                            uuid: this.loginForm.uuid,
                            rememberMe: this.loginForm.rememberMe,
                            loginType: 'account'
                        }
                    } else {
                        loginData = {
                            phone: this.loginForm.phone,
                            smsCode: this.loginForm.smsCode,
                            code: this.loginForm.code,
                            uuid: this.loginForm.uuid,
                            loginType: 'phone'
                        }
                    }

                    axios.post('/saas/login', loginData, {
                        headers: {
                            isToken: false
                        }
                    }).then(res => {
                        if (res.data.code === 200) {
                            // 存储token
                            if (res.data.token) {
                                localStorage.setItem('token', res.data.token)
                            }
                            // 跳转到首页
                            window.location.href = '/index'
                        } else {
                            this.$message.error(res.data.msg || '登录失败')
                            this.loading = false
                            if (this.captchaEnabled) {
                                this.getCode()
                            }
                        }
                    }).catch(() => {
                        this.$message.error('登录失败')
                        this.loading = false
                        if (this.captchaEnabled) {
                            this.getCode()
                        }
                    })
                }
            })
        },

        // 跳转到注册页面
        gotoRegister() {
            window.location.href = './saas-register.html'
        }
    }
})
new Vue({
    el: '#app',
    data() {
        const equalToPassword = (rule, value, callback) => {
            if (this.registerForm.password !== value) {
                callback(new Error('两次输入的密码不一致'))
            } else {
                callback()
            }
        }
        return {
            registerForm: {
                username: '',
                password: '',
                confirmPassword: '',
                phone: '',
                smsCode: '',
                email: '',
                emailCode: '',
                code: '',
                uuid: ''
            },
            registerRules: {
                username: [
                    { required: true, trigger: 'blur', message: '请输入用户名' },
                    { min: 2, max: 20, message: '用户账号长度必须介于 2 和 20 之间', trigger: 'blur' }
                ],
                password: [
                    { required: true, trigger: 'blur', message: '请输入密码' },
                    { min: 5, max: 20, message: '用户密码长度必须介于 5 和 20 之间', trigger: 'blur' },
                    { pattern: /^[^<>'"|\\]+$/, message: '不能包含非法字符：< > \" \' \\ |', trigger: 'blur' }
                ],
                confirmPassword: [
                    { required: true, trigger: 'blur', message: '请再次输入密码' },
                    { required: true, validator: equalToPassword, trigger: 'blur' }
                ],
                phone: [
                    { required: false, trigger: 'blur', message: '请输入手机号' },
                    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
                ],
                smsCode: [
                    { required: false, trigger: 'blur', message: '请输入短信验证码' },
                    { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
                ],
                email: [
                    { required: false, trigger: 'blur', message: '请输入邮箱地址' },
                    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
                ],
                emailCode: [
                    { required: false, trigger: 'blur', message: '请输入邮箱验证码' },
                    { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
                ],
                code: [
                    { required: true, trigger: 'change', message: '请输入图形验证码' }
                ]
            },
            loading: false,
            captchaEnabled: true,
            codeUrl: '',
            registerType: 'phone', // phone: 手机号注册, email: 邮箱注册
            sendSmsCodeDisabled: false,
            sendSmsCodeText: '获取短信验证码',
            smsCountdown: 60,
            sendEmailCodeDisabled: false,
            sendEmailCodeText: '获取邮箱验证码',
            emailCountdown: 60
        }
    },
    created() {
        this.getCode()
        this.updateValidationRules()
    },
    methods: {
        // 切换注册方式
        switchRegisterType(type) {
            this.registerType = type
            // 清空表单
            if (type === 'phone') {
                this.registerForm.email = ''
                this.registerForm.emailCode = ''
            } else {
                this.registerForm.phone = ''
                this.registerForm.smsCode = ''
            }
            // 更新验证规则
            this.updateValidationRules()
        },

        // 更新验证规则
        updateValidationRules() {
            if (this.registerType === 'phone') {
                this.registerRules.phone[0].required = true
                this.registerRules.smsCode[0].required = true
                this.registerRules.email[0].required = false
                this.registerRules.emailCode[0].required = false
            } else {
                this.registerRules.phone[0].required = false
                this.registerRules.smsCode[0].required = false
                this.registerRules.email[0].required = true
                this.registerRules.emailCode[0].required = true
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
                        this.registerForm.uuid = res.data.uuid
                    }
                }
            })
        },

        // 发送短信验证码
        sendSmsCode() {
            // 验证手机号
            this.$refs.registerForm.validateField('phone', (errorMessage) => {
                if (!errorMessage) {
                    // 如果启用了图形验证码，需要验证
                    if (this.captchaEnabled) {
                        this.$refs.registerForm.validateField('code', (codeError) => {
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
                phone: this.registerForm.phone,
                code: this.registerForm.code,
                uuid: this.registerForm.uuid,
                type: 'register'
            }, {
                headers: {
                    isToken: false
                }
            }).then(res => {
                if (res.data.code === 200) {
                    this.$message.success('短信验证码发送成功')
                    this.startSmsCountdown()
                    // 刷新图形验证码
                    this.getCode()
                } else {
                    this.$message.error(res.data.msg || '短信验证码发送失败')
                }
            }).catch(() => {
                this.$message.error('短信验证码发送失败')
            })
        },

        // 发送邮箱验证码
        sendEmailCode() {
            // 验证邮箱
            this.$refs.registerForm.validateField('email', (errorMessage) => {
                if (!errorMessage) {
                    // 如果启用了图形验证码，需要验证
                    if (this.captchaEnabled) {
                        this.$refs.registerForm.validateField('code', (codeError) => {
                            if (!codeError) {
                                this.doSendEmailCode()
                            } else {
                                this.$message.error('请输入图形验证码')
                            }
                        })
                    } else {
                        this.doSendEmailCode()
                    }
                }
            })
        },

        // 执行发送邮箱验证码
        doSendEmailCode() {
            axios.post('/sendEmailCode', {
                email: this.registerForm.email,
                code: this.registerForm.code,
                uuid: this.registerForm.uuid,
                type: 'register'
            }, {
                headers: {
                    isToken: false
                }
            }).then(res => {
                if (res.data.code === 200) {
                    this.$message.success('邮箱验证码发送成功，请查收')
                    this.startEmailCountdown()
                    // 刷新图形验证码
                    this.getCode()
                } else {
                    this.$message.error(res.data.msg || '邮箱验证码发送失败')
                }
            }).catch(() => {
                this.$message.error('邮箱验证码发送失败')
            })
        },

        // 短信验证码倒计时
        startSmsCountdown() {
            this.sendSmsCodeDisabled = true
            this.smsCountdown = 60
            const timer = setInterval(() => {
                this.smsCountdown--
                this.sendSmsCodeText = `${this.smsCountdown}秒后重发`
                if (this.smsCountdown <= 0) {
                    clearInterval(timer)
                    this.sendSmsCodeDisabled = false
                    this.sendSmsCodeText = '获取短信验证码'
                }
            }, 1000)
        },

        // 邮箱验证码倒计时
        startEmailCountdown() {
            this.sendEmailCodeDisabled = true
            this.emailCountdown = 60
            const timer = setInterval(() => {
                this.emailCountdown--
                this.sendEmailCodeText = `${this.emailCountdown}秒后重发`
                if (this.emailCountdown <= 0) {
                    clearInterval(timer)
                    this.sendEmailCodeDisabled = false
                    this.sendEmailCodeText = '获取邮箱验证码'
                }
            }, 1000)
        },

        // 处理注册
        handleRegister() {
            this.$refs.registerForm.validate(valid => {
                if (valid) {
                    this.loading = true
                    let registerData = {
                        username: this.registerForm.username,
                        password: this.registerForm.password,
                        code: this.registerForm.code,
                        uuid: this.registerForm.uuid,
                        registerType: this.registerType
                    }
                    
                    if (this.registerType === 'phone') {
                        registerData.phone = this.registerForm.phone
                        registerData.smsCode = this.registerForm.smsCode
                    } else {
                        registerData.email = this.registerForm.email
                        registerData.emailCode = this.registerForm.emailCode
                    }

                    axios.post('/saas/register', registerData, {
                        headers: {
                            isToken: false
                        }
                    }).then(res => {
                        if (res.data.code === 200) {
                            this.$alert(
                                `<font color='red'>恭喜你，账号注册成功！</font>`, 
                                '系统提示', 
                                {
                                    dangerouslyUseHTMLString: true,
                                    type: 'success'
                                }
                            ).then(() => {
                                this.gotoLogin()
                            }).catch(() => {})
                        } else {
                            this.$message.error(res.data.msg || '注册失败')
                            this.loading = false
                            if (this.captchaEnabled) {
                                this.getCode()
                            }
                        }
                    }).catch(() => {
                        this.$message.error('注册失败')
                        this.loading = false
                        if (this.captchaEnabled) {
                            this.getCode()
                        }
                    })
                }
            })
        },

        // 跳转到登录页面
        gotoLogin() {
            window.location.href = './saas-login.html'
        }
    }
})
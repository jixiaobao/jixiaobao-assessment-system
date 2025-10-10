<template>
  <div class="app-container">
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>培训记录API调试页面</span>
      </div>
      
      <!-- 步骤指示器 -->
      <el-steps :active="currentStep" finish-status="success" style="margin-bottom: 30px;">
        <el-step title="Token检查" />
        <el-step title="API路径验证" />
        <el-step title="权限检查" />
        <el-step title="数据获取" />
        <el-step title="数据显示" />
      </el-steps>

      <!-- 调试信息面板 -->
      <el-collapse v-model="activeNames">
        <!-- Token检查 -->
        <el-collapse-item title="1. Token检查" name="1">
          <div class="debug-section">
            <el-button type="primary" @click="checkToken" size="small">检查Token</el-button>
            <el-divider />
            <el-table :data="tokenInfo" border style="width: 100%">
              <el-table-column prop="key" label="项目" width="120" />
              <el-table-column prop="value" label="值" show-overflow-tooltip />
            </el-table>
          </div>
        </el-collapse-item>

        <!-- API路径验证 -->
        <el-collapse-item title="2. API路径验证" name="2">
          <div class="debug-section">
            <el-input v-model="apiUrl" placeholder="API URL" style="margin-bottom: 10px;"></el-input>
            <el-button type="primary" @click="testApiPath" size="small">验证路径</el-button>
            <el-divider />
            <el-table :data="apiPathInfo" border style="width: 100%">
              <el-table-column prop="key" label="项目" width="120" />
              <el-table-column prop="value" label="值" show-overflow-tooltip />
            </el-table>
          </div>
        </el-collapse-item>

        <!-- 权限检查 -->
        <el-collapse-item title="3. 权限检查" name="3">
          <div class="debug-section">
            <el-button type="primary" @click="checkPermissions" size="small">检查权限</el-button>
            <el-divider />
            <el-table :data="permissionsInfo" border style="width: 100%">
              <el-table-column prop="key" label="权限项" width="200" />
              <el-table-column prop="value" label="状态" width="100">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.value ? 'success' : 'danger'">{{ scope.row.value ? '已拥有' : '缺失' }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-collapse-item>

        <!-- 数据获取测试 -->
        <el-collapse-item title="4. 数据获取测试" name="4">
          <div class="debug-section">
            <el-input v-model="tenantId" placeholder="租户ID" type="number" style="margin-bottom: 10px; width: 200px;"></el-input>
            <el-button type="primary" @click="fetchTrainingData" size="small">获取数据</el-button>
            <el-divider />
            <div v-if="dataFetchInfo.length > 0">
              <el-table :data="dataFetchInfo" border style="width: 100%">
                <el-table-column prop="key" label="项目" width="120" />
                <el-table-column prop="value" label="值" show-overflow-tooltip />
              </el-table>
            </div>
          </div>
        </el-collapse-item>

        <!-- 数据显示 -->
        <el-collapse-item title="5. 数据显示" name="5">
          <div class="debug-section">
            <el-table v-loading="loading" :data="trainingList" border style="width: 100%">
              <el-table-column prop="id" label="ID" width="80" align="center" />
              <el-table-column prop="tenantId" label="租户ID" width="100" align="center" />
              <el-table-column prop="name" label="姓名" show-overflow-tooltip />
              <el-table-column prop="trainingTime" label="培训时间" width="180" align="center" />
              <el-table-column prop="trainingContent" label="培训内容" show-overflow-tooltip />
            </el-table>
          </div>
        </el-collapse-item>
      </el-collapse>

      <!-- 一键诊断 -->
      <div style="margin-top: 30px; text-align: center;">
        <el-button type="primary" size="large" @click="runFullDiagnostic">一键诊断</el-button>
      </div>

      <!-- 诊断报告 -->
      <el-card v-if="diagnosticReport.length > 0" style="margin-top: 20px;">
        <div slot="header" class="clearfix">
          <span>诊断报告</span>
        </div>
        <div v-for="item in diagnosticReport" :key="item.id" style="margin-bottom: 10px;">
          <div :class="['diagnostic-item', item.status]">
            <strong>{{ item.title }}:</strong> {{ item.message }}
          </div>
        </div>
      </el-card>
    </el-card>
  </div>
</template>

<script>
import { listTraining } from '@/api/saas/training'
import { getToken } from '@/utils/auth'
import store from '@/store'

export default {
  name: 'TrainingDebug',
  data() {
    return {
      currentStep: 0,
      activeNames: ['1'],
      apiUrl: '/saas/training/list',
      tenantId: 1,
      loading: false,
      tokenInfo: [],
      apiPathInfo: [],
      permissionsInfo: [],
      dataFetchInfo: [],
      trainingList: [],
      diagnosticReport: []
    }
  },
  created() {
    console.log('培训记录调试页面初始化')
    // 默认展开第一个面板
    this.activeNames = ['1']
  },
  methods: {
    // 步骤1: 检查Token
    checkToken() {
      this.tokenInfo = []
      this.diagnosticReport = []
      
      try {
        const token = getToken()
        const tokenExists = !!token
        
        this.tokenInfo.push(
          { key: 'Token存在', value: tokenExists ? '是' : '否' },
          { key: 'Token值', value: token || '无' },
          { key: 'Token长度', value: token ? token.length : 0 },
          { key: 'Token类型', value: token ? typeof token : '无' }
        )
        
        if (tokenExists) {
          this.addDiagnosticReport('Token检查', 'Token存在且有效', 'success')
          this.currentStep = 1
          this.activeNames = ['2']
        } else {
          this.addDiagnosticReport('Token检查', '未找到有效的Token，请确认已登录', 'error')
        }
        
        console.log('Token检查结果:', { tokenExists, token })
      } catch (error) {
        this.addDiagnosticReport('Token检查', `获取Token时出错: ${error.message}`, 'error')
        console.error('Token检查错误:', error)
      }
    },
    
    // 步骤2: 验证API路径
    testApiPath() {
      this.apiPathInfo = []
      
      try {
        const baseUrl = process.env.VUE_APP_BASE_API
        const fullUrl = baseUrl + this.apiUrl
        
        this.apiPathInfo.push(
          { key: 'API路径', value: this.apiUrl },
          { key: '完整URL', value: fullUrl },
          { key: '环境变量', value: process.env.VUE_APP_BASE_API },
          { key: '验证状态', value: '进行中...' }
        )
        
        // 发送请求测试API路径
        this.loading = true
        
        // 使用fetch API直接测试路径
        fetch(fullUrl, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + getToken()
          }
        })
        .then(response => {
          this.loading = false
          
          const statusInfo = this.apiPathInfo.find(item => item.key === '验证状态')
          if (statusInfo) {
            statusInfo.value = `状态码: ${response.status}`
          }
          
          this.apiPathInfo.push(
            { key: '响应状态', value: response.status === 200 ? '正常' : '异常' },
            { key: '状态描述', value: response.statusText }
          )
          
          if (response.status === 200 || response.status === 401 || response.status === 403) {
            this.addDiagnosticReport('API路径验证', 'API路径可达，状态码: ' + response.status, 'success')
            this.currentStep = 2
            this.activeNames = ['3']
          } else {
            this.addDiagnosticReport('API路径验证', `API路径返回错误状态码: ${response.status}`, 'error')
          }
        })
        .catch(error => {
          this.loading = false
          const statusInfo = this.apiPathInfo.find(item => item.key === '验证状态')
          if (statusInfo) {
            statusInfo.value = `错误: ${error.message}`
          }
          this.addDiagnosticReport('API路径验证', `无法连接到API: ${error.message}`, 'error')
          console.error('API路径验证错误:', error)
        })
        
      } catch (error) {
        this.loading = false
        this.addDiagnosticReport('API路径验证', `路径验证时出错: ${error.message}`, 'error')
        console.error('路径验证错误:', error)
      }
    },
    
    // 步骤3: 检查权限
    checkPermissions() {
      console.log('【调试】检查用户权限');
      this.permissionsInfo = []
      
      try {
        // 从store获取用户权限信息
        const permissions = store.getters && store.getters.permissions ? store.getters.permissions : []
        
        console.log('用户权限列表:', permissions)
        
        // 核心权限列表
        const requiredPermissions = [
          'system:training:list',
          'system:training:query',
          'system:training:add'
        ]
        
        let hasCorePermission = true;
        
        requiredPermissions.forEach(perm => {
          const hasPerm = permissions.includes(perm)
          const statusText = hasPerm ? '已拥有' : '缺失';
          const solution = hasPerm ? '' : '执行 tools/simple_training_permissions.sql 脚本';
          
          this.permissionsInfo.push({
            key: perm,
            value: statusText,
            solution: solution
          })
          
          if (!hasPerm) {
            hasCorePermission = false;
          }
        })
        
        // 添加额外信息
        this.permissionsInfo.push(
          { key: '总权限数', value: permissions.length },
          { key: '权限列表', value: permissions.join(', ') }
        )
        
        // 检查是否有核心权限
        if (hasCorePermission) {
          this.addDiagnosticReport('权限检查', '用户拥有必要的核心权限', 'success')
          this.currentStep = 3
          this.activeNames = ['4']
        } else {
          this.addDiagnosticReport('权限检查', '⚠️ 缺少核心权限，无法显示培训记录菜单', 'error')
          this.addDiagnosticReport('权限检查', '请执行 tools/simple_training_permissions.sql 后重启服务并重新登录', 'warning')
        }
        
      } catch (error) {
        this.addDiagnosticReport('权限检查', `获取权限时出错: ${error.message}`, 'error')
        console.error('权限检查错误:', error)
      }
    },
    
    // 步骤4: 获取培训数据
    fetchTrainingData() {
      this.dataFetchInfo = []
      this.trainingList = []
      
      try {
        this.loading = true
        this.dataFetchInfo.push(
          { key: '请求参数', value: JSON.stringify({ tenantId: this.tenantId }) },
          { key: '请求状态', value: '进行中...' }
        )
        
        console.log('开始获取培训数据，租户ID:', this.tenantId)
        
        // 调用API获取数据
        listTraining({ tenantId: this.tenantId }).then(response => {
          this.loading = false
          console.log('数据获取成功，响应:', response)
          
          this.dataFetchInfo.push(
            { key: '响应状态', value: '成功' },
            { key: '响应数据', value: JSON.stringify(response) },
            { key: '数据条数', value: response.rows ? response.rows.length : 0 },
            { key: '总条数', value: response.total || 0 }
          )
          
          // 更新训练列表
          this.trainingList = response.rows || []
          
          this.addDiagnosticReport('数据获取', `成功获取 ${this.trainingList.length} 条培训记录`, 'success')
          this.currentStep = 4
          this.activeNames = ['5']
          
        }).catch(error => {
          this.loading = false
          console.error('数据获取失败:', error)
          
          this.dataFetchInfo.push(
            { key: '响应状态', value: '失败' },
            { key: '错误信息', value: error.message || JSON.stringify(error) }
          )
          
          // 分析错误类型
          if (error.response && error.response.status === 401) {
            this.addDiagnosticReport('数据获取', 'API返回401未授权，请检查Token和登录状态', 'error')
          } else if (error.response && error.response.status === 403) {
            this.addDiagnosticReport('数据获取', 'API返回403禁止访问，用户权限不足', 'error')
          } else if (error.response && error.response.status === 404) {
            this.addDiagnosticReport('数据获取', 'API返回404未找到，路径可能错误', 'error')
          } else {
            this.addDiagnosticReport('数据获取', `获取数据失败: ${error.message}`, 'error')
          }
        })
        
      } catch (error) {
        this.loading = false
        this.addDiagnosticReport('数据获取', `请求处理出错: ${error.message}`, 'error')
        console.error('数据获取处理错误:', error)
      }
    },
    
    // 一键诊断
    async runFullDiagnostic() {
      this.diagnosticReport = []
      this.currentStep = 0
      
      try {
        // 步骤1: Token检查
        await this.checkTokenAsync()
        if (this.diagnosticReport.find(r => r.title === 'Token检查' && r.status === 'error')) {
          return
        }
        
        // 步骤2: API路径验证
        await this.testApiPathAsync()
        if (this.diagnosticReport.find(r => r.title === 'API路径验证' && r.status === 'error')) {
          return
        }
        
        // 步骤3: 权限检查
        await this.checkPermissionsAsync()
        if (this.diagnosticReport.find(r => r.title === '权限检查' && r.status === 'error')) {
          return
        }
        
        // 步骤4: 获取数据
        await this.fetchTrainingDataAsync()
        
      } catch (error) {
        console.error('一键诊断错误:', error)
        this.addDiagnosticReport('诊断过程', `诊断执行出错: ${error.message}`, 'error')
      }
    },
    
    // 异步版本的检查方法
    checkTokenAsync() {
      return new Promise((resolve) => {
        this.checkToken()
        setTimeout(resolve, 500)
      })
    },
    
    testApiPathAsync() {
      return new Promise((resolve) => {
        // 修改原方法以支持Promise
        const originalPush = this.apiPathInfo.push
        this.apiPathInfo.push = (...args) => {
          const result = originalPush.apply(this.apiPathInfo, args)
          // 检测是否完成
          const statusInfo = this.apiPathInfo.find(item => item.key === '响应状态')
          if (statusInfo) {
            setTimeout(() => {
              this.apiPathInfo.push = originalPush
              resolve()
            }, 500)
          }
          return result
        }
        this.testApiPath()
      })
    },
    
    checkPermissionsAsync() {
      return new Promise((resolve) => {
        this.checkPermissions()
        setTimeout(resolve, 500)
      })
    },
    
    fetchTrainingDataAsync() {
      return new Promise((resolve) => {
        // 修改原方法以支持Promise
        const originalThen = Promise.prototype.then
        Promise.prototype.then = function(...args) {
          const promise = originalThen.apply(this, args)
          // 拦截listTraining的Promise
          if (this._isTrainingListPromise) {
            promise.finally(() => {
              Promise.prototype.then = originalThen
              setTimeout(resolve, 500)
            })
          }
          return promise
        }
        
        // 标记listTraining的Promise
        const originalListTraining = listTraining
        const markedListTraining = (...args) => {
          const promise = originalListTraining(...args)
          promise._isTrainingListPromise = true
          return promise
        }
        
        // 临时替换listTraining
        const module = require('@/api/saas/training')
        module.listTraining = markedListTraining
        
        this.fetchTrainingData()
        
        // 恢复原始函数
        setTimeout(() => {
          module.listTraining = originalListTraining
        }, 100)
      })
    },
    
    // 添加诊断报告
    addDiagnosticReport(title, message, status) {
      this.diagnosticReport.push({
        id: Date.now(),
        title,
        message,
        status // success, warning, error
      })
    }
  }
}
</script>

<style scoped>
.debug-section {
  padding: 10px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.diagnostic-item {
  padding: 8px;
  border-radius: 4px;
}

.diagnostic-item.success {
  background-color: #f0f9eb;
  border-left: 4px solid #67c23a;
}

.diagnostic-item.warning {
  background-color: #fdf6ec;
  border-left: 4px solid #e6a23c;
}

.diagnostic-item.error {
  background-color: #fef0f0;
  border-left: 4px solid #f56c6c;
}
</style>
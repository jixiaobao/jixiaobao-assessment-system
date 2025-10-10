<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-button type="primary" @click="openAddForm">添加培训记录</el-button>
      </el-col>
    </el-row>
    
    <!-- 确保表格列与数据字段完全匹配 -->
    <div style="margin-bottom: 20px; padding: 10px; background: #f0f9eb; border: 1px solid #b7eb8f;">
      <p>调试信息：模拟数据条数 - {{ trainingList.length }}</p>
    </div>
    
    <el-table v-loading="loading" :data="trainingList" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" align="center">
        <template slot-scope="scope">{{ scope.row.id }}</template>
      </el-table-column>
      <el-table-column prop="name" label="姓名" :show-overflow-tooltip="true">
        <template slot-scope="scope">{{ scope.row.name }}</template>
      </el-table-column>
      <el-table-column prop="trainingTime" label="培训时间" width="180" align="center">
        <template slot-scope="scope">{{ scope.row.trainingTime }}</template>
      </el-table-column>
      <el-table-column prop="trainingContent" label="培训内容" :show-overflow-tooltip="true">
        <template slot-scope="scope">{{ scope.row.trainingContent }}</template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加表单弹窗 -->
    <el-dialog :title="'添加培训记录'" :visible.sync="dialogVisible" width="500px">
      <el-form ref="form" :model="form" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="培训时间" prop="trainingTime">
          <el-date-picker
            v-model="form.trainingTime"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="培训内容" prop="trainingContent">
          <el-input v-model="form.trainingContent" type="textarea" placeholder="请输入培训内容" />
        </el-form-item>
        <el-form-item label="租户ID" prop="tenantId">
          <el-input v-model="form.tenantId" placeholder="请输入租户ID" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listTraining, addTraining } from '@/api/saas/training'

export default {
  name: 'Training',
  data() {
    return {
      // 遮罩层
      loading: true,
      // 总条数
      total: 0,
      // 培训记录表格数据
      trainingList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10
      },
      // 表单弹窗
      dialogVisible: false,
      // 表单数据
      form: {
        tenantId: 1, // 默认租户ID
        name: '',
        trainingTime: '',
        trainingContent: ''
      }
    }
  },
  created() {
    console.log('培训记录管理组件创建', this.$route)
    console.log('组件实例ID:', this._uid)
    this.getList()
  },
  mounted() {
    console.log('培训记录管理组件挂载', document.querySelectorAll('.app-main .app-container').length)
  },
  methods: {
    getList() {
      this.loading = true
      console.log('正在获取所有培训记录数据')
      
      // 使用导入的listTraining函数获取培训记录列表
      // 传入空对象作为查询参数，获取所有记录
      listTraining({}).then(response => {
        console.log('培训记录数据获取成功，响应:', response)
        
        // 处理响应数据 - 支持TableDataInfo格式或直接的列表格式
        // 优先从response.data.rows获取数据，如果没有则尝试response.rows
        const rows = response.data?.rows || response.rows || []
        const total = response.data?.total || response.total || rows.length
        
        // 规范化数据格式，确保字段一致性
        this.trainingList = rows.map(item => ({
          ...item,
          // 确保name字段存在，如果只有trainingName则转换
          name: item.name || item.trainingName || '',
          // 确保trainingTime字段存在，如果只有startTime则使用
          trainingTime: item.trainingTime || item.startTime || ''
        }))
        
        this.total = total
        console.log('获取到的培训记录数量:', this.trainingList.length)
        this.loading = false
      }).catch(error => {
        console.error('培训记录数据获取失败:', error)
        this.trainingList = []
        this.total = 0
        this.loading = false
        
        // 提供更详细的错误信息
        const errorMsg = error.response?.data?.msg || error.message || '获取培训记录失败，请稍后重试'
        this.$message.error(errorMsg)
        
        // 调试模式下显示更多错误详情
        if (process.env.NODE_ENV === 'development') {
          console.dir(error, { depth: 3 })
        }
      })
    },
    
    // 打开添加表单
    openAddForm() {
      this.dialogVisible = true
      // 重置表单
      this.$refs.form && this.$refs.form.resetFields()
    },
    
    // 提交表单
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          addTraining(this.form).then(() => {
            this.$notify({
              title: '成功',
              message: '添加成功',
              type: 'success',
              duration: 2000
            })
            this.dialogVisible = false
            this.getList() // 重新加载数据
          }).catch(error => {
            this.$message.error(error.msg || '添加失败')
          })
        }
      })
    }
  }
}
</script>
<template>
  <div class="app-container">
    <h2>薪酬标准测试界面</h2>
    <p class="description">这是一个简化的测试界面，用于验证新增功能的错误情况</p>
    
    <el-button type="primary" @click="handleAdd">新增测试数据</el-button>
    
    <!-- 简单的测试对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <!-- 父表字段 - 标准名称 -->
        <el-form-item label="标准名称" prop="standardName">
          <el-input v-model="form.standardName" placeholder="请输入标准名称" />
        </el-form-item>
        
        <!-- 父表字段 - 关联岗位 -->
        <el-form-item label="关联岗位" prop="postId">
          <el-select v-model="form.postId" placeholder="请选择关联岗位" @change="handlePostChange">
            <el-option
              v-for="post in postList"
              :key="post.postId"
              :label="post.postName"
              :value="post.postId"
            />
          </el-select>
        </el-form-item>
        
        <!-- 子表字段 - 简单的薪酬明细 -->
        <el-form-item label="测试金额">
          <el-input-number v-model.number="detail.amount" :min="0" style="width: 100%" placeholder="请输入金额" />
        </el-form-item>
        
        <!-- 错误信息显示区域 -->
        <el-form-item v-if="errorMessage" style="color: #f56c6c">
          <i class="el-icon-error"></i> {{ errorMessage }}
        </el-form-item>
        
        <!-- 加载状态 -->
        <el-form-item v-if="loading">
          <el-progress type="circle" :percentage="60" width="80" status="warning" />
          <span style="margin-left: 10px;">正在处理...</span>
        </el-form-item>
      </el-form>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="loading">确 定</el-button>
      </div>
    </el-dialog>
    
    <!-- 结果显示区域 -->
    <div v-if="resultMessage" class="result-message" :class="resultType">
      <i :class="resultIcon"></i> {{ resultMessage }}
    </div>
    
    <!-- 调试信息区域 -->
    <div class="debug-info" v-if="debugInfo">
      <h3>调试信息：</h3>
      <pre>{{ debugInfo }}</pre>
    </div>
  </div>
</template>

<script>
import { addStandard } from "@/api/system/salary/standard";
import { listPost } from "@/api/system/post";

export default {
  name: "SalaryStandardTest",
  data() {
    return {
      // 弹出层控制
      title: "新增测试数据",
      open: false,
      loading: false,
      
      // 表单数据
      form: {
        standardName: '',
        postId: null,
        postName: ''
      },
      
      // 明细数据
      detail: {
        amount: 0
      },
      
      // 岗位列表
      postList: [],
      
      // 表单校验规则
      rules: {
        standardName: [
          { required: true, message: "标准名称不能为空", trigger: "blur" }
        ],
        postId: [
          { required: true, message: "请选择关联岗位", trigger: "change" }
        ]
      },
      
      // 结果信息
      resultMessage: '',
      resultType: '', // success, error
      resultIcon: '',
      
      // 错误信息
      errorMessage: '',
      
      // 调试信息
      debugInfo: ''
    };
  },
  
  created() {
    // 加载岗位列表
    this.loadPostList();
  },
  
  methods: {
    /** 加载岗位列表 */
    loadPostList() {
      listPost().then(response => {
        this.postList = response.rows || [];
      }).catch(error => {
        console.error("获取岗位列表失败:", error);
        this.$message.error("获取岗位列表失败");
      });
    },
    
    /** 处理岗位选择变化 */
    handlePostChange(postId) {
      if (postId) {
        const selectedPost = this.postList.find(post => post.postId === postId);
        if (selectedPost) {
          this.form.postName = selectedPost.postName;
        }
      } else {
        this.form.postName = '';
      }
    },
    
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
    },
    
    /** 重置表单 */
    reset() {
      this.form = {
        standardName: '',
        postId: null,
        postName: ''
      };
      this.detail = {
        amount: 0
      };
      this.errorMessage = '';
      this.resultMessage = '';
      this.debugInfo = '';
      this.$refs.form && this.$refs.form.resetFields();
    },
    
    /** 取消操作 */
    cancel() {
      this.open = false;
      this.reset();
    },
    
    /** 提交表单 */
    submitForm() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          // 准备提交数据 - 模拟主表和子表数据结构
          const submitData = {
            ...this.form,
            version: '1.0', // 设置默认版本号
            effectiveDate: new Date(), // 设置当前日期为生效日期
            status: 0, // 设置状态为正常
            remark: '测试数据',
            detailList: [{
              itemName: '测试项目',
              amount: this.detail.amount,
              calculationMethod: '测试计算方式'
            }]
          };
          
          // 保存调试信息
          this.debugInfo = JSON.stringify(submitData, null, 2);
          
          this.loading = true;
          this.errorMessage = '';
          
          // 调用后端API
          addStandard(submitData).then(response => {
            this.loading = false;
            if (response.code === 200) {
              // 成功处理
              this.resultMessage = '新增成功！标准ID: ' + (response.data || '未知');
              this.resultType = 'success';
              this.resultIcon = 'el-icon-success';
              this.open = false;
            } else {
              // 失败处理
              this.resultMessage = '新增失败：' + (response.msg || '未知错误');
              this.resultType = 'error';
              this.resultIcon = 'el-icon-error';
              this.errorMessage = response.msg || '未知错误';
            }
          }).catch(error => {
            // 捕获网络或系统错误
            this.loading = false;
            this.resultMessage = '系统错误：' + error.message;
            this.resultType = 'error';
            this.resultIcon = 'el-icon-error';
            this.errorMessage = '系统错误：' + error.message;
            
            // 记录详细错误信息用于调试
            console.error('提交失败:', error);
            this.debugInfo += '\n\n错误详情：' + JSON.stringify(error, null, 2);
          });
        }
      });
    }
  }
};
</script>

<style scoped>
.description {
  color: #606266;
  margin-bottom: 20px;
}

.result-message {
  margin-top: 20px;
  padding: 10px;
  border-radius: 4px;
  display: flex;
  align-items: center;
}

.result-message.success {
  background-color: #f0f9eb;
  color: #67c23a;
  border: 1px solid #e1f3d8;
}

.result-message.error {
  background-color: #fef0f0;
  color: #f56c6c;
  border: 1px solid #fbc4c4;
}

.debug-info {
  margin-top: 20px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
  border: 1px solid #ebeef5;
}

.debug-info pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  margin: 0;
  color: #303133;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 15px;
}
</style>
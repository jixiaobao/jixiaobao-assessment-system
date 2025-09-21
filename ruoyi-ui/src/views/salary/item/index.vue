<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="项目名称" prop="itemName">
        <el-input
          v-model="queryParams.itemName"
          placeholder="请输入项目名称"
          clearable
          style="width: 200px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="项目代码" prop="itemCode">
        <el-input
          v-model="queryParams.itemCode"
          placeholder="请输入项目代码"
          clearable
          style="width: 200px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="是否计税" prop="isTaxable">
        <el-select v-model="queryParams.isTaxable" placeholder="请选择是否计税" clearable style="width: 200px">
          <el-option label="否" value="0" />
          <el-option label="是" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="是否扣除项" prop="isDeduction">
        <el-select v-model="queryParams.isDeduction" placeholder="请选择是否扣除项" clearable style="width: 200px">
          <el-option label="否" value="0" />
          <el-option label="是" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 200px">
          <el-option label="启用" value="0" />
          <el-option label="禁用" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['salary:item:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          @click="handleUpdate"
          :disabled="single" 
          v-hasPermi="['salary:item:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          @click="handleDelete"
          :disabled="multiple" 
          v-hasPermi="['salary:item:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['salary:item:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table
      v-loading="loading"
      :data="itemList"
      @selection-change="handleSelectionChange"
      style="width: 100%"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="项目ID" prop="itemId" width="80" align="center" />
      <el-table-column label="项目名称" prop="itemName" align="center" />
      <el-table-column label="项目代码" prop="itemCode" align="center" />
      <el-table-column label="计算方式" prop="calculationFormula" align="center" />
      <el-table-column label="是否计税" prop="isTaxable" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.isTaxable == 1" class="el-tag el-tag--primary">是</span>
          <span v-else class="el-tag el-tag--info">否</span>
        </template>
      </el-table-column>
      <el-table-column label="是否扣除项" prop="isDeduction" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.isDeduction == 1" class="el-tag el-tag--danger">是</span>
          <span v-else class="el-tag el-tag--info">否</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.status == 0" class="el-tag el-tag--success">启用</span>
          <span v-else class="el-tag el-tag--danger">禁用</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" align="center" />
      <el-table-column label="创建时间" prop="createTime" align="center" width="180" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['salary:item:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row.itemId)"
            v-hasPermi="['salary:item:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改薪酬项目对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="项目名称" prop="itemName">
          <el-input v-model="form.itemName" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="项目代码" prop="itemCode">
          <el-input v-model="form.itemCode" placeholder="请输入项目代码" />
        </el-form-item>
        <el-form-item label="计算方式" prop="calculationFormula">
          <el-input v-model="form.calculationFormula" placeholder="请输入计算方式" />
        </el-form-item>
        <el-form-item label="是否计税" prop="isTaxable">
          <el-radio-group v-model="form.isTaxable">
            <el-radio label="0">否</el-radio>
            <el-radio label="1">是</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否扣除项" prop="isDeduction">
          <el-radio-group v-model="form.isDeduction">
            <el-radio label="0">否</el-radio>
            <el-radio label="1">是</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="0">启用</el-radio>
            <el-radio label="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listItem, getItem, addItem, updateItem, delItem, exportItem, checkItemCodeUnique, checkItemNameUnique } from '@/api/salary/item'
import { getToken } from '@/utils/auth'

export default {
  name: 'SalaryItem',
  components: {},
  data() {
    const validateItemCode = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('项目代码不能为空'))
      } else {
        if (this.form.itemId) {
          checkItemCodeUnique(value).then(res => {
            if (res.code === 200 && res.data === '1') {
              callback(new Error('项目代码已存在'))
            } else {
              callback()
            }
          })
        } else {
          checkItemCodeUnique(value).then(res => {
            if (res.code === 200 && res.data === '1') {
              callback(new Error('项目代码已存在'))
            } else {
              callback()
            }
          })
        }
      }
    }
    
    const validateItemName = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('项目名称不能为空'))
      } else {
        if (this.form.itemId) {
          checkItemNameUnique(value).then(res => {
            if (res.code === 200 && res.data === '1') {
              callback(new Error('项目名称已存在'))
            } else {
              callback()
            }
          })
        } else {
          checkItemNameUnique(value).then(res => {
            if (res.code === 200 && res.data === '1') {
              callback(new Error('项目名称已存在'))
            } else {
              callback()
            }
          })
        }
      }
    }
    
    return {
      // 遮罩层
      loading: true,
      // 显示搜索条件
      showSearch: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 总条数
      total: 0,
      // 薪酬项目列表
      itemList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        itemName: '',
        itemCode: '',
        isTaxable: null,
        isDeduction: null,
        status: null
      },
      // 表单参数
      form: {
        itemId: null,
        itemName: '',
        itemCode: '',
        calculationFormula: '',
        isTaxable: 0,
        isDeduction: 0,
        status: 0,
        remark: ''
      },
      // 表单校验
      rules: {
        itemName: [
          { required: true, message: '项目名称不能为空', trigger: 'blur' },
          { validator: validateItemName, trigger: 'blur' }
        ],
        itemCode: [
          { required: true, message: '项目代码不能为空', trigger: 'blur' },
          { validator: validateItemCode, trigger: 'blur' }
        ],
        calculationFormula: [
          { required: true, message: '计算方式不能为空', trigger: 'blur' }
        ],
        isTaxable: [
          { required: true, message: '请选择是否计税', trigger: 'change' }
        ],
        isDeduction: [
          { required: true, message: '请选择是否扣除项', trigger: 'change' }
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询薪酬项目列表 */
    getList() {
      this.loading = true
      listItem(this.queryParams).then(res => {
        this.itemList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.$refs.queryForm.resetFields()
      this.handleQuery()
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增薪酬项目'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const itemId = row.itemId || this.ids
      getItem(itemId).then(res => {
        this.form = res.data
        this.open = true
        this.title = '修改薪酬项目'
      })
    },
    /** 选中行操作 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.itemId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 表单重置 */
    reset() {
      this.form = {
        itemId: null,
        itemName: '',
        itemCode: '',
        calculationFormula: '',
        isTaxable: 0,
        isDeduction: 0,
        status: 0,
        remark: ''
      }
      this.resetForm('form')
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          if (this.form.itemId != null) {
            updateItem(this.form).then(res => {
              if (res.code === 200) {
                this.msgSuccess('修改成功')
                this.open = false
                this.getList()
              }
            })
          } else {
            addItem(this.form).then(res => {
              if (res.code === 200) {
                this.msgSuccess('新增成功')
                this.open = false
                this.getList()
              }
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const itemIds = row.itemId || this.ids
      this.$confirm('是否确认删除薪酬项目编号为"' + itemIds + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delItem(itemIds)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.download('salary/item/export', { ...queryParams }, `薪酬项目_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>
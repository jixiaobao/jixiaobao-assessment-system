<template>
  <div class="app-container">
    <div class="head-container">
      <div v-if="hasPerm('system:s360:plan:add')" class="left-container">
        <el-button
          type="primary"
          icon="el-icon-plus"
          @click="handleAdd"
          v-hasPermi="['system:s360:plan:add']"
        >
          新增方案
        </el-button>
        <el-button
          type="danger"
          icon="el-icon-delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:s360:plan:remove']"
        >
          批量删除
        </el-button>
        <el-button
          type="warning"
          icon="el-icon-download"
          @click="handleExport"
          v-hasPermi="['system:s360:plan:export']"
        >
          导出
        </el-button>
      </div>
      <el-form
        :inline="true"
        ref="queryForm"
        :model="queryParams"
        class="el-form--inline"
      >
        <el-form-item label="方案名称" prop="planName">
          <el-input
            v-model="queryParams.planName"
            placeholder="请输入方案名称"
            clearable
            size="small"
            style="width: 200px"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择状态"
            clearable
            size="small"
            style="width: 120px"
          >
            <el-option label="启用" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            icon="el-icon-search"
            size="small"
            @click="handleQuery"
          >
            搜索
          </el-button>
          <el-button
            icon="el-icon-refresh"
            size="small"
            @click="resetQuery"
          >
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table
      v-loading="loading"
      :data="planList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="方案ID" prop="planId" width="80" align="center" />
      <el-table-column label="方案名称" prop="planName" :show-overflow-tooltip="true" />
      <el-table-column label="方案描述" prop="planDesc" :show-overflow-tooltip="true" />
      <el-table-column label="开始时间" prop="startTime" width="180" align="center" />
      <el-table-column label="结束时间" prop="endTime" width="180" align="center" />
      <el-table-column label="状态" prop="status" width="100" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.status === '0'" class="el-tag el-tag--success">启用</span>
          <span v-else class="el-tag el-tag--danger">停用</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" width="180" align="center" />
      <el-table-column label="操作" prop="action" width="180" align="center" fixed="right">
        <template slot-scope="scope">
          <el-button
            type="primary"
            icon="el-icon-edit"
            size="mini"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:s360:plan:edit']"
          >
            修改
          </el-button>
          <el-button
            type="danger"
            icon="el-icon-delete"
            size="mini"
            @click="handleDelete(scope.row.planId)"
            v-hasPermi="['system:s360:plan:remove']"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改360度绩效考评方案对话框 -->
    <el-dialog
      :title="title"
      :visible.sync="open"
      width="600px"
      append-to-body
    >
      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="方案名称" prop="planName">
          <el-input
            v-model="form.planName"
            placeholder="请输入方案名称"
            maxlength="50"
          />
        </el-form-item>
        <el-form-item label="方案描述" prop="planDesc">
          <el-input
            v-model="form.planDesc"
            type="textarea"
            placeholder="请输入方案描述"
            :rows="4"
            maxlength="200"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="date"
            placeholder="请选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="date"
            placeholder="请选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="0">启用</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            placeholder="请输入备注信息"
            :rows="3"
            maxlength="200"
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listPlan, getPlan, addPlan, updatePlan, delPlan, exportPlan } from '@/api/system/s360/assessmentPlan';

export default {
  name: 'AssessmentPlan',
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      multiple: true,
      // 总条数
      total: 0,
      // 360度绩效考评方案表格数据
      planList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        planName: '',
        status: ''
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        planName: [
          { required: true, message: '方案名称不能为空', trigger: 'blur' },
          { min: 1, max: 50, message: '方案名称长度不能超过50个字符', trigger: 'blur' }
        ],
        startTime: [
          { required: true, message: '开始时间不能为空', trigger: 'blur' }
        ],
        endTime: [
          { required: true, message: '结束时间不能为空', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '状态不能为空', trigger: 'blur' }
        ]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询360度绩效考评方案列表 */
    getList() {
      this.loading = true;
      listPlan(this.queryParams).then(res => {
        this.planList = res.rows;
        this.total = res.total;
        this.loading = false;
      });
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.$refs.queryForm.resetFields();
      this.handleQuery();
    },
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.planId);
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = '新增360度绩效考评方案';
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const planId = row.planId || this.ids;
      getPlan(planId).then(res => {
        this.form = res.data;
        this.open = true;
        this.title = '修改360度绩效考评方案';
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          if (this.form.planId != null) {
            updatePlan(this.form).then(res => {
              if (res.code === 200) {
                this.msgSuccess('修改成功');
                this.open = false;
                this.getList();
              }
            });
          } else {
            addPlan(this.form).then(res => {
              if (res.code === 200) {
                this.msgSuccess('新增成功');
                this.open = false;
                this.getList();
              }
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const planIds = row.planId || this.ids;
      this.$confirm(
        `是否确认删除360度绩效考评方案编号为"${planIds}"的数据项?`,
        "警告",
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }
      ).then(function() {
        return delPlan(planIds);
      }).then(() => {
        this.getList();
        this.msgSuccess('删除成功');
      });
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.download(
        '/system/s360/plan/export',
        {
          ...queryParams
        },
        `360度绩效考评方案数据_${new Date().getTime()}.xlsx`
      );
    },
    /** 重置表单 */
    reset() {
      this.form = {
        planId: null,
        planName: '',
        planDesc: '',
        startTime: null,
        endTime: null,
        status: '0',
        remark: ''
      };
      this.$refs.form && this.$refs.form.resetFields();
    },
    /** 取消按钮 */
    cancel() {
      this.open = false;
      this.reset();
    }
  }
};
</script>
<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item label="项目名称" prop="itemName">
        <el-input
          v-model="queryParams.itemName"
          placeholder="请输入项目名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="项目编码" prop="itemCode">
        <el-input
          v-model="queryParams.itemCode"
          placeholder="请输入项目编码"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="项目类型" prop="itemType">
        <el-select v-model="queryParams.itemType" placeholder="请选择项目类型" clearable size="small">
          <el-option
            v-for="dict in itemTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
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
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:item:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:item:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="itemList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="项目ID" align="center" prop="itemId" width="80" />
      <el-table-column label="项目名称" align="center" prop="itemName" :show-overflow-tooltip="true" />
      <el-table-column label="项目编码" align="center" prop="itemCode" width="120" />
      <el-table-column label="项目类型" align="center" prop="itemType" :formatter="itemTypeFormat" width="100" />
      <el-table-column label="是否计税" align="center" prop="isTaxable" :formatter="isTaxableFormat" width="100" />
      <el-table-column label="项目性质" align="center" prop="isDeduction" :formatter="isDeductionFormat" width="100" />
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" width="100">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.status"
            active-value="0"
            inactive-value="1"
            @change="handleStatusChange(scope.row)"
            v-hasPermi="['system:item:edit']"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" :show-overflow-tooltip="true" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:item:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:item:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :page-size.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改薪酬项目对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="项目名称" prop="itemName">
          <el-input v-model="form.itemName" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="项目编码" prop="itemCode">
          <el-input v-model="form.itemCode" placeholder="请输入项目编码" />
        </el-form-item>
        <el-form-item label="项目类型" prop="itemType">
          <el-radio-group v-model="form.itemType">
            <el-radio
              v-for="dict in itemTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.itemType == '2'" label="计算公式" prop="calculationFormula">
          <el-input v-model="form.calculationFormula" type="textarea" placeholder="请输入计算公式，例如：BASE * 0.15" rows="3" />
        </el-form-item>
        <el-form-item label="是否计入税前" prop="isTaxable">
          <el-radio-group v-model="form.isTaxable">
            <el-radio
              v-for="dict in isTaxableOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="项目性质" prop="isDeduction">
          <el-radio-group v-model="form.isDeduction">
            <el-radio
              v-for="dict in isDeductionOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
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
import { listItem, getItem, delItem, addItem, updateItem, exportItem } from "@/api/system/salary/item";

export default {
  name: "SalaryItem",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 薪酬项目表格数据
      itemList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        itemName: undefined,
        itemCode: undefined,
        itemType: undefined,
        status: undefined
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        itemName: [
          { required: true, message: "项目名称不能为空", trigger: "blur" }
        ],
        itemCode: [
          { required: true, message: "项目编码不能为空", trigger: "blur" }
        ],
        itemType: [
          { required: true, message: "项目类型不能为空", trigger: "blur" }
        ],
        isTaxable: [
          { required: true, message: "是否计入税前不能为空", trigger: "blur" }
        ],
        isDeduction: [
          { required: true, message: "项目性质不能为空", trigger: "blur" }
        ],
        status: [
          { required: true, message: "状态不能为空", trigger: "blur" }
        ]
      },
      // 数据字典：项目类型、是否计税、项目性质、状态
      itemTypeOptions: [],
      isTaxableOptions: [],
      isDeductionOptions: [],
      statusOptions: []
    };
  },
  created() {
    this.getList();
    this.getDicts("salary_item_type").then(response => {
      this.itemTypeOptions = response.data;
    });
    this.getDicts("sys_yes_no").then(response => {
      this.isTaxableOptions = response.data;
    });
    this.getDicts("salary_item_deduction").then(response => {
      this.isDeductionOptions = response.data;
    });
    this.getDicts("sys_normal_disable").then(response => {
      this.statusOptions = response.data;
    });
  },
  methods: {
    /** 查询薪酬项目列表 */
    getList() {
      this.loading = true;
      listItem(this.queryParams).then(response => {
        this.itemList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 项目类型字典翻译
    itemTypeFormat(row, column) {
      return this.selectDictLabel(this.itemTypeOptions, row.itemType);
    },
    // 是否计税字典翻译
    isTaxableFormat(row, column) {
      return this.selectDictLabel(this.isTaxableOptions, row.isTaxable);
    },
    // 项目性质字典翻译
    isDeductionFormat(row, column) {
      return this.selectDictLabel(this.isDeductionOptions, row.isDeduction);
    },
    // 状态字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        itemId: undefined,
        itemName: undefined,
        itemCode: undefined,
        itemType: "1",
        calculationFormula: undefined,
        isTaxable: "1",
        isDeduction: "0",
        status: "0",
        remark: undefined
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加薪酬项目";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const itemId = row.itemId || this.ids;
      getItem(itemId).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改薪酬项目";
      });
    },
    /** 状态修改 */
    handleStatusChange(row) {
      let text = row.status === "0" ? "启用" : "停用";
      this.$modal.confirm('确认要"' + text + '""' + row.itemName + '"项目吗？').then(function() {
        return updateItem(row);
      }).then(() => {
        this.$modal.msgSuccess(text + "成功");
      }).catch(function() {
        row.status = row.status === "0" ? "1" : "0";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          // 深拷贝表单数据，避免直接修改原数据
          const formData = JSON.parse(JSON.stringify(this.form));
          
          // 转换isTaxable字段值：将Y/N转换为1/0
          if (formData.isTaxable === 'Y' || formData.isTaxable === 'y') {
            formData.isTaxable = '1';
          } else if (formData.isTaxable === 'N' || formData.isTaxable === 'n') {
            formData.isTaxable = '0';
          }
          
          if (this.form.itemId != null) {
            updateItem(formData).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addItem(formData).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const itemIds = row.itemId || this.ids;
      this.$modal.confirm('是否确认删除薪酬项目ID为"' + itemIds + '"的数据项？').then(function() {
        return delItem(itemIds);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$modal.confirm('是否确认导出所有薪酬项目数据项？').then(() => {
        this.exportLoading = true;
        return exportItem(queryParams);
      }).then(response => {
        this.download(response, "薪酬项目数据");
        this.exportLoading = false;
      }).catch(() => {});
    },
    
    /** 表格选择项变更 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.itemId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    }
  }
};
</script>
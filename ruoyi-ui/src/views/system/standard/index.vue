<template>
  <div class="app-container">
    <!-- 搜索表单和按钮区域 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="small"
          @click="handleAdd"
          v-hasPermi="['system:standard:add']"
        >
          新增
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="small"
          @click="handleUpdate"
          :disabled="single"
          v-hasPermi="['system:standard:edit']"
        >
          修改
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="small"
          @click="handleDelete"
          :disabled="multiple"
          v-hasPermi="['system:standard:remove']"
        >
          删除
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="small"
          @click="handleExport"
          v-hasPermi="['system:standard:export']"
        >
          导出
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <!-- 搜索条件 -->
    <el-form
      v-if="showSearch"
      :inline="true"
      :model="queryParams"
      ref="queryForm"
      label-width="68px"
    >
      <el-form-item label="标准名称" prop="standardName">
        <el-input
          v-model="queryParams.standardName"
          placeholder="请输入标准名称"
          clearable
          size="small"
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select
          v-model="queryParams.status"
          placeholder="请选择状态"
          clearable
          size="small"
          style="width: 240px"
        >
          <el-option label="正常" value="0" />
          <el-option label="停用" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="small" @click="handleQuery">查询</el-button>
        <el-button size="small" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 薪酬标准列表 -->
    <el-table v-loading="loading" :data="standardList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="标准ID" prop="standardId" width="80" align="center" />
      <el-table-column label="标准名称" prop="standardName" align="center" />
      <el-table-column label="版本号" prop="version" align="center" width="100" />
      <el-table-column label="生效日期" prop="effectiveDate" align="center" width="150" />
      <el-table-column label="失效日期" prop="expireDate" align="center" width="150" />
      <el-table-column label="状态" prop="status" align="center" width="100">
        <template slot-scope="scope">
          <span v-if="scope.row.status == 0" class="el-tag el-tag--success">正常</span>
          <span v-else class="el-tag el-tag--danger">停用</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" align="center" width="180" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:standard:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:standard:remove']"
          >删除</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleViewDetail(scope.row)"
            v-hasPermi="['system:standard:query']"
          >明细</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :page-size.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改薪酬标准对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="800px" append-to-body :close-on-click-modal="false">
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="标准名称" prop="standardName">
          <el-input v-model="form.standardName" placeholder="请输入标准名称" />
        </el-form-item>
        <el-form-item label="版本号" prop="version">
          <el-input v-model="form.version" placeholder="请输入版本号" />
        </el-form-item>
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
        <el-form-item label="生效日期" prop="effectiveDate">
          <el-date-picker
            v-model="form.effectiveDate"
            type="date"
            placeholder="选择生效日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="失效日期" prop="expireDate">
          <el-date-picker
            v-model="form.expireDate"
            type="date"
            placeholder="选择失效日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">正常</el-radio>
            <el-radio :label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注信息" />
        </el-form-item>
        
        <!-- 薪酬标准明细 -->
        <el-form-item label="薪酬明细">
          <el-table :data="detailList" style="width: 100%" class="salary-detail-table">
            <el-table-column type="expand">
              <template slot-scope="props">
                <el-form label-position="left" inline class="demo-table-expand">
                  <el-form-item label="计算方式">
                    <span>{{ props.row.calculationMethod }}</span>
                  </el-form-item>
                </el-form>
              </template>
            </el-table-column>
            <el-table-column label="薪酬项目" prop="itemName" width="180">
              <template slot-scope="scope">
                <el-select v-model="scope.row.itemId" placeholder="请选择薪酬项目" @change="handleItemChange(scope.$index, scope.row.itemId)" style="width: 100%">
                  <el-option v-for="item in itemList" :key="item.itemId" :label="item.itemName" :value="item.itemId" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="金额" prop="amount" width="200">
              <template slot-scope="scope">
                <el-input-number v-model.number="scope.row.amount" :min="0" :precision="2" style="width: 180px" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" fixed="right">
              <template slot-scope="scope">
                <el-button @click="handleRemoveDetail(scope.$index)" type="text" size="small">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" size="small" @click="handleAddDetail">
            添加明细
          </el-button>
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
import { listStandard, getStandard, delStandard, addStandard, updateStandard, exportStandard } from "@/api/system/salary/standard";
import { listPost } from "@/api/system/post"; // 导入岗位API
import { listItem } from "@/api/system/salary/item"; // 导入薪酬项目API

const defaultDetail = {
  detailId: null,
  standardId: null,
  itemId: null,
  itemName: '',
  amount: 0,
  calculationMethod: ''
};

export default {
  name: "SalaryStandard",
  components: {},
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
      // 薪酬标准表格数据
      standardList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        standardName: undefined,
        status: undefined
      },
      // 表单参数
      form: {},
      // 明细列表
      detailList: [],
      // 表单校验
      rules: {
        standardName: [
          { required: true, message: "标准名称不能为空", trigger: "blur" }
        ],
        version: [
          { required: true, message: "版本号不能为空", trigger: "blur" }
        ],
        postId: [
          { required: true, message: "请选择关联岗位", trigger: "change" }
        ],
        effectiveDate: [
          { required: true, message: "生效日期不能为空", trigger: "blur" }
        ],
        status: [
          { required: true, message: "状态不能为空", trigger: "change" }
        ]
      },
      // 状态选项
      statusOptions: [],
      // 岗位列表
      postList: [],
      // 薪酬项目列表
      itemList: [],
      // 加载详情状态
      loadingDetail: false
    };
  },
  created() {
    this.getList();
    this.getDicts("salary_standard_status").then(response => {
      this.statusOptions = response.data;
    });
    // 加载岗位列表
    this.loadPostList();
    // 加载薪酬项目列表
    this.loadItemList();
  },
  
  methods: {
    /** 加载岗位列表 */
    loadPostList() {
      listPost().then(response => {
        this.postList = response.rows || [];
      }).catch(error => {
        console.error("获取岗位列表失败:", error);
        this.$modal.msgError("获取岗位列表失败");
      });
    },

    /** 加载薪酬项目列表 */
    loadItemList() {
      listItem().then(response => {
        this.itemList = response.rows || [];
      }).catch(error => {
        console.error("获取薪酬项目列表失败:", error);
        this.$modal.msgError("获取薪酬项目列表失败");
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

    /** 处理薪酬项目选择变化 */
    handleItemChange(index, itemId) {
      if (itemId) {
        const selectedItem = this.itemList.find(item => item.itemId === itemId);
        if (selectedItem && this.detailList[index]) {
          this.detailList[index].itemName = selectedItem.itemName;
          this.detailList[index].calculationMethod = selectedItem.calculationFormula || '';
        }
      } else if (this.detailList[index]) {
        this.detailList[index].itemName = '';
        this.detailList[index].calculationMethod = '';
      }
    },
    /** 查询薪酬标准列表 */
    getList() {
      this.loading = true;
      listStandard(this.queryParams).then(response => {
        this.standardList = response.rows;
        this.total = response.total;
        this.loading = false;
      }).catch(error => {
        // 【重要】捕获请求异常，避免页面卡死在loading状态
        console.error("获取标准列表失败:", error);
        this.loading = false;
        this.$modal.msgError("获取列表失败");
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

    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "新增薪酬标准";
      // 添加默认明细
      this.handleAddDetail();
    },

    /** 【关键修改点】修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const standardId = row.standardId;
      // 【重要】调用API获取详细信息，用于回显表单
      this.loadingDetail = true; // 可以添加一个单独的loading状态
      getStandard(standardId).then(response => {
        // 请求成功，将返回的数据赋值给form
        this.form = { ...response.data }; // 使用对象展开运算符创建新对象，确保响应式
        
        // 【关键修复】确保detailList中的amount字段是正确的数字类型
        this.detailList = [];
        if (response.data.detailList && response.data.detailList.length > 0) {
          // 逐个添加明细项，确保每个对象都是新的，并且amount是有效数字
          response.data.detailList.forEach(detail => {
            // 确保amount是有效的数字
            let validAmount = 0;
            try {
              // 尝试将amount转换为数字
              if (detail.amount !== null && detail.amount !== undefined) {
                // 检查是否是字符串
                if (typeof detail.amount === 'string') {
                  // 移除所有非数字和小数点的字符
                  const cleanAmount = detail.amount.replace(/[^0-9.]/g, '');
                  // 确保结果是有效的数字
                  if (cleanAmount && !isNaN(cleanAmount)) {
                    validAmount = parseFloat(cleanAmount);
                  }
                } else {
                  // 如果不是字符串，直接转换
                  validAmount = Number(detail.amount);
                }
                // 确保是有效数字
                if (isNaN(validAmount) || !isFinite(validAmount)) {
                  validAmount = 0;
                }
              }
            } catch (e) {
              console.error('处理金额时出错:', e);
              validAmount = 0;
            }
            this.detailList.push({
              ...detail,
              amount: validAmount
            });
            // 输出日志以便调试
            console.log('处理后的金额:', validAmount, '原始值:', detail.amount);
          });
        }
        
        this.open = true;
        this.title = "修改薪酬标准";
      }).catch(error => {
        // 【重要】捕获错误，特别是404错误，并给出友好提示
        console.error("获取标准详情失败:", error);
        if (error.response && error.response.status === 404) {
          this.$modal.msgError("该薪酬标准不存在或已被删除");
          // 可选：重新加载列表，移除已不存在的项
          this.getList();
        } else {
          this.$modal.msgError("获取详情失败: " + (error.msg || '未知错误，请查看控制台'));
        }
      }).finally(() => {
        this.loadingDetail = false;
      });
    },

    /** 删除按钮操作 */
    handleDelete(row) {
      const standardIds = row.standardId || this.ids;
      this.$confirm('是否确认删除薪酬标准编号为"' + standardIds + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        return delStandard(standardIds);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess('删除成功');
      }).catch(() => {
        this.$modal.msgError('删除失败');
      });
    },

    /** 明细查看按钮操作 */
    handleViewDetail(row) {
      this.reset();
      const standardId = row.standardId;
      this.loadingDetail = true;
      getStandard(standardId).then(response => {
        this.form = response.data;
        this.detailList = response.data.detailList || [];
        // 这里可以打开一个只读模式的对话框显示详情
        this.open = true;
        this.title = "查看薪酬标准明细";
        // 设置表单只读
        this.$nextTick(() => {
          const form = this.$refs.form;
          if (form) {
            Object.keys(form.fields).forEach(key => {
              form.fields[key].disabled = true;
            });
          }
        });
      }).catch(error => {
        console.error("获取标准详情失败:", error);
        this.$modal.msgError("获取详情失败");
      }).finally(() => {
        this.loadingDetail = false;
      });
    },

    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有薪酬标准数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        return exportStandard(queryParams);
      }).then(response => {
        this.download(response, "薪酬标准数据");
      }).catch(() => {
        this.$modal.msgError('导出失败');
      });
    },

    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          // 确保表单数据包含postId和postName
          if (!this.form.postId) {
            this.$modal.msgError("请选择关联岗位");
            return;
          }
          
          // 确保postName有值
          if (!this.form.postName) {
            // 如果postId存在但postName为空，尝试从postList中获取岗位名称
            const selectedPost = this.postList.find(post => post.postId === this.form.postId);
            if (selectedPost) {
              this.form.postName = selectedPost.postName;
            } else {
              this.form.postName = ''; // 设置为空字符串，避免数据库错误
            }
          }
          
          this.form.detailList = this.detailList;
          if (this.form.standardId != null) {
            // 【重要】修改操作，调用update API
            updateStandard(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).catch(error => {
              // 捕获修改操作可能出现的错误
              console.error("修改标准失败:", error);
              let errorMsg = "修改失败";
              if (error.response && error.response.data && error.response.data.msg) {
                errorMsg = error.response.data.msg;
              } else if (error.message) {
                errorMsg = error.message;
              }
              this.$modal.msgError(errorMsg);
            });
          } else {
            // 新增操作
            addStandard(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            }).catch(error => {
              console.error("新增标准失败:", error);
              let errorMsg = "新增失败";
              if (error.response && error.response.data && error.response.data.msg) {
                errorMsg = error.response.data.msg;
              } else if (error.message) {
                errorMsg = error.message;
              }
              this.$modal.msgError(errorMsg);
            });
          }
        }
      });
    },

    /** 取消按钮 */
    cancel() {
      this.open = false;
      this.reset();
    },

    /** 重置表单 */
    reset() {
      this.form = {
        standardId: null,
        standardName: '',
        postId: null,
        postName: '',
        version: '',
        effectiveDate: null,
        expireDate: null,
        status: 0,
        remark: ''
      };
      this.detailList = [];
      this.resetForm("form");
    },

    /** 选中行操作 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.standardId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },

    /** 添加明细 */
    handleAddDetail() {
      this.detailList.push({ ...defaultDetail });
    },

    /** 删除明细 */
    handleRemoveDetail(index) {
      this.detailList.splice(index, 1);
    }
  }
};
</script>

<style scoped>
/* 优化薪酬明细表格的表头样式 */
.salary-detail-table .el-table__header th {
  background-color: #f5f7fa;
  font-weight: bold;
  color: #303133;
  height: 40px;
  line-height: 40px;
  border-bottom: 1px solid #ebeef5;
  text-align: center;
}

/* 优化表格行高和对齐 */
.salary-detail-table .el-table__row {
  height: 40px;
}

.salary-detail-table .el-table__cell {
  line-height: 40px;
  padding: 4px 10px;
  text-align: center;
}

/* 优化金额输入框的样式 */
.salary-detail-table .el-input-number {
  width: 100% !important;
}

.salary-detail-table .el-input-number__decrease,
.salary-detail-table .el-input-number__increase {
  background-color: #fff !important;
}

/* 确保表格在对话框中正确显示 */
.salary-detail-table {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
}

/* 优化展开行的样式 */
.salary-detail-table .demo-table-expand {
  font-size: 0;
}

.salary-detail-table .demo-table-expand label {
  width: 90px;
  color: #99a9bf;
}

.salary-detail-table .demo-table-expand .el-form-item {
  margin-right: 0;
  margin-bottom: 0;
  width: 50%;
}
</style>
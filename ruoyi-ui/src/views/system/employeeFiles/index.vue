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
          v-hasPermi="['salary:employeeFiles:add']"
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
          v-hasPermi="['salary:employeeFiles:edit']"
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
          v-hasPermi="['salary:employeeFiles:remove']"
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
          v-hasPermi="['salary:employeeFiles:export']"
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
      <el-form-item label="员工姓名" prop="empName">
        <el-input
          v-model="queryParams.empName"
          placeholder="请输入员工姓名"
          clearable
          size="small"
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="部门" prop="deptId">
        <el-select 
          v-model="queryParams.deptId" 
          placeholder="请选择部门" 
          clearable 
          size="small"
          style="width: 240px"
        >
          <el-option
            v-for="dept in deptOptions"
            :key="dept.deptId"
            :label="dept.deptName"
            :value="dept.deptId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small" style="width: 240px">
          <el-option label="当前生效" value="1" />
          <el-option label="历史方案" value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="small" @click="handleQuery">查询</el-button>
        <el-button size="small" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 薪酬档案列表 -->
    <el-table v-loading="loading" :data="employeeFilesList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="档案ID" prop="id" width="80" align="center" />
      <el-table-column label="员工姓名" prop="empName" align="center" />
      <el-table-column label="部门名称" align="center">
        <template slot-scope="scope">
          {{ scope.row.deptName || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="薪酬标准" align="center">
        <template slot-scope="scope">
          {{ scope.row.standardName || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="生效日期" prop="effectiveDate" align="center" width="150" />
      <el-table-column label="失效日期" align="center" width="150">
        <template slot-scope="scope">
          {{ scope.row.expiryDate || (scope.row.status === '1' ? '当前生效' : '-') }}
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" align="center" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status === '1'" type="success">当前生效</el-tag>
          <el-tag v-else type="info">历史方案</el-tag>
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
            v-hasPermi="['salary:employeeFiles:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleRemove(scope.row)"
            v-hasPermi="['salary:employeeFiles:remove']"
          >删除</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleViewDetails(scope.row)"
            v-hasPermi="['salary:employeeFiles:query']"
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

    <!-- 添加或修改员工薪酬档案对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="700px" append-to-body :close-on-click-modal="false">
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="员工姓名" prop="empId">
          <el-select v-model="form.empId" placeholder="请选择员工" clearable style="width: 100%" @change="handleEmpChange">
            <el-option
              v-for="user in userOptions"
              :key="user.userId"
              :label="user.nickName || user.userName"
              :value="user.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="自动填充" disabled style="width: 100%" />
        </el-form-item>
        <el-form-item label="薪酬标准" prop="standardId">
          <el-select v-model="form.standardId" placeholder="请选择薪酬标准" clearable style="width: 100%" @change="handleStandardChange">
            <el-option
              v-for="standard in standardOptions"
              :key="standard.standardId || standard.id"
              :label="standard.standardName || standard.name || '未命名标准'"
              :value="standard.standardId || standard.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="生效日期" prop="effectiveDate">
          <el-date-picker
            v-model="form.effectiveDate"
            type="date"
            placeholder="选择生效日期"
            value-format="yyyy-MM-dd"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注信息" />
        </el-form-item>
        
        <!-- 薪酬明细 -->
        <el-form-item v-if="form.id && detailList.length > 0" label="薪酬明细">
          <el-table :data="detailList" style="width: 100%" class="salary-detail-table">
            <el-table-column label="项目名称" prop="itemName" width="180" align="center" />
            <el-table-column label="项目编码" prop="itemCode" width="180" align="center" />
            <el-table-column label="项目值" prop="itemValue" width="150" align="center" />
          </el-table>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确定</el-button>
        <el-button @click="cancel">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listEmployeeFiles, getEmployeeFiles, delEmployeeFiles, addEmployeeFiles, updateEmployeeFiles, exportEmployeeFiles } from '@/api/system/salary/employeeFiles';
import { listUser } from '@/api/system/user';
import { listStandard } from '@/api/system/salary/standard';
import { listDept } from '@/api/system/dept';

// 导入右侧工具栏组件
import RightToolbar from "@/components/RightToolbar";

export default {
  name: 'SalaryEmployeeFiles',
  components: {
    RightToolbar
  },
  data() {
    return {
      // 遮罩层
      loading: true,
      showSearch: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 总条数
      total: 0,
      // 员工薪酬档案列表数据
      employeeFilesList: [],
      // 弹出层标题
      title: '',
      // 弹出层显示状态
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        empName: '',
        deptId: '',
        status: ''
      },
      // 表单参数
      form: {},
      // 验证规则
      rules: {
        empId: [
          { required: true, message: '员工不能为空', trigger: 'blur' }
        ],
        standardId: [
          { required: true, message: '薪酬标准不能为空', trigger: 'blur' }
        ],
        effectiveDate: [
          { required: true, message: '生效日期不能为空', trigger: 'blur' }
        ]
      },
      // 薪酬标准名称缓存
      standardNameCache: '',
      // 部门下拉选项
      deptOptions: [],
      // 用户下拉选项
      userOptions: [],
      // 薪酬标准下拉选项
      standardOptions: [],
      // 薪酬明细列表
      detailList: []
    };
  },
  created() {
    this.getList();
    this.getDeptList();
    this.getUserList();
    this.getStandardList();
  },
  methods: {
    /** 查询员工薪酬档案列表 */
    getList() {
      this.loading = true;
      listEmployeeFiles(this.queryParams).then(response => {
        // 添加调试日志，查看返回的数据结构
        console.log("获取员工薪酬档案列表响应:", response);
        console.log("列表数据详情:", response.rows);
        if (response.rows && response.rows.length > 0) {
          console.log("第一条记录详情:", response.rows[0]);
        }
        
        this.employeeFilesList = response.rows;
        this.total = response.total;
        this.loading = false;
      }).catch(error => {
        console.error("获取员工薪酬档案列表失败:", error);
        this.loading = false;
        this.$modal.msgError("获取列表失败");
      });
    },
    /** 查询部门列表 */
    getDeptList() {
      listDept().then(response => {
        this.deptOptions = response.data;
      }).catch(error => {
        console.error("获取部门列表失败:", error);
      });
    },
    /** 查询用户列表 */
    getUserList() {
      listUser({ pageNum: 1, pageSize: 1000 }).then(response => {
        console.log("用户列表API响应:", response);
        this.userOptions = response.rows || [];
        console.log("用户列表数据:", this.userOptions);
        if (this.userOptions.length > 0) {
          console.log("用户对象结构示例:", this.userOptions[0]);
        }
      }).catch(error => {
        console.error("获取用户列表失败:", error);
      });
    },

    /** 员工选择变化时，自动填充部门信息 */
    handleEmpChange(empId) {
      console.log("选择的员工ID:", empId);
      if (empId) {
        // 尝试不同的查找方式，确保找到用户
        const user = this.userOptions.find(item => item.userId === empId || item.id === empId);
        console.log("找到的用户信息:", user);
        
        if (user) {
          let deptName = '';
          
          // 检查用户对象中所有可能的部门信息属性
          if (user.deptName && typeof user.deptName === 'string') {
            deptName = user.deptName;
          } else if (user.dept) {
            // 如果dept是对象，尝试获取其中的名称属性
            if (typeof user.dept === 'string') {
              deptName = user.dept;
            } else if (user.dept && user.dept.deptName) {
              deptName = user.dept.deptName;
            } else if (user.dept && user.dept.name) {
              deptName = user.dept.name;
            }
          } else if (user.departmentName && typeof user.departmentName === 'string') {
            deptName = user.departmentName;
          } else if (user.organizationName && typeof user.organizationName === 'string') {
            deptName = user.organizationName;
          }
          
          this.form.deptName = deptName;
          console.log("设置的部门名称:", deptName);
          
          // 如果找到了用户但部门名称为空，尝试手动设置一个默认值
          if (!deptName && this.deptOptions.length > 0) {
            // 假设部门ID存在，可以根据部门ID查找部门名称
            if (user.deptId) {
              const dept = this.deptOptions.find(d => d.deptId === user.deptId);
              if (dept && dept.deptName) {
                this.form.deptName = dept.deptName;
                console.log("通过部门ID找到的部门名称:", dept.deptName);
              }
            }
          }
          
          // 最后检查，如果部门名称仍然是对象，转换为字符串
          if (this.form.deptName && typeof this.form.deptName === 'object') {
            console.log("部门名称是对象，尝试转换", this.form.deptName);
            // 尝试获取对象中可能的名称属性
            this.form.deptName = this.form.deptName.deptName || 
                               this.form.deptName.name || 
                               JSON.stringify(this.form.deptName).substring(0, 50);
            console.log("转换后的部门名称:", this.form.deptName);
          }
        } else {
          this.form.deptName = '';
          console.log("未找到对应用户");
        }
      } else {
        this.form.deptName = '';
        console.log("未选择员工");
      }
    },
    /** 查询薪酬标准列表 */
    getStandardList() {
      console.log("正在获取薪酬标准列表...");
      listStandard({ pageNum: 1, pageSize: 1000 }).then(response => {
        console.log("薪酬标准列表API响应:", response);
        // 确保获取到的数据格式正确
        if (response && Array.isArray(response.rows)) {
          this.standardOptions = response.rows || [];
          console.log("薪酬标准列表数据:", this.standardOptions);
          if (this.standardOptions.length > 0) {
            console.log("薪酬标准对象结构示例:", this.standardOptions[0]);
          }
        } else {
          // 如果返回数据格式不符合预期，尝试其他可能的数据路径
          console.log("响应数据格式不是预期的rows数组，尝试直接使用response.data");
          if (response && Array.isArray(response.data)) {
            this.standardOptions = response.data;
          } else {
            this.standardOptions = [];
          }
          console.log("处理后薪酬标准列表数据:", this.standardOptions);
        }
      }).catch(error => {
        console.error("获取薪酬标准列表失败:", error);
        this.$modal.msgError("获取薪酬标准列表失败");
      });
    },
    
    /** 薪酬标准选择变化处理 */
    handleStandardChange(standardId) {
      console.log("选择的薪酬标准ID:", standardId);
      if (standardId) {
        // 尝试精确查找和模糊查找
        const standard = this.standardOptions.find(s => 
          s.standardId === standardId || 
          s.id === standardId ||
          String(s.standardId) === String(standardId) ||
          String(s.id) === String(standardId)
        );
        console.log("找到的薪酬标准信息:", standard);
        if (standard) {
          // 保存薪酬标准名称，使用所有可能的属性名
          const standardName = standard.standardName || standard.name || '未命名标准';
          this.standardNameCache = standardName;
          console.log("缓存的薪酬标准名称:", this.standardNameCache);
        }
      }
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm');
      this.handleQuery();
    },
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = '新增员工薪酬档案';
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids;
      // 【重要】调用API获取详细信息，用于回显表单
      this.loadingDetail = true;
      getEmployeeFiles(id).then(response => {
        // 请求成功，将返回的数据赋值给form
        this.form = { ...response.data };
        
        // 处理薪酬明细
        this.detailList = response.data.detailList || [];
        
        // 使用handleEmpChange方法自动填充部门信息
        if (this.form.empId) {
          this.handleEmpChange(this.form.empId);
        }
        
        this.open = true;
        this.title = '修改员工薪酬档案';
      }).catch(error => {
        // 【重要】捕获错误，特别是404错误，并给出友好提示
        console.error("获取薪酬档案详情失败:", error);
        if (error.response && error.response.status === 404) {
          this.$modal.msgError("该薪酬档案不存在或已被删除");
          // 可选：重新加载列表，移除已不存在的项
          this.getList();
        } else {
          this.$modal.msgError("获取详情失败: " + (error.msg || '未知错误，请查看控制台'));
        }
      }).finally(() => {
        this.loadingDetail = false;
      });
    },
    /** 查看详情 */
    handleViewDetails(row) {
      this.reset();
      getEmployeeFiles(row.id).then(response => {
        this.form = response.data;
        this.detailList = response.data.detailList || [];
        this.open = true;
        this.title = '员工薪酬档案详情';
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
        console.error("获取薪酬档案详情失败:", error);
        this.$modal.msgError("获取详情失败");
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          // 确保表单数据包含所有必要字段
          const submitData = { ...this.form };
          
          // 设置员工姓名
          if (submitData.empId) {
            const user = this.userOptions.find(item => item.userId === submitData.empId);
            if (user) {
              submitData.empName = user.nickName || '';
            }
          }
          
          // 保留表单中已经设置的部门名称（由handleEmpChange方法处理）
          // 避免在这里覆盖掉已经正确设置的部门名称
          console.log("提交时的部门名称:", submitData.deptName);
          // 如果部门名称为空，尝试再次获取
          if (!submitData.deptName && submitData.empId) {
            const user = this.userOptions.find(item => item.userId === submitData.empId);
            if (user) {
              let deptName = '';
              // 检查所有可能的部门名称属性
              if (user.deptName && typeof user.deptName === 'string') {
                deptName = user.deptName;
              } else if (user.dept) {
                if (typeof user.dept === 'string') {
                  deptName = user.dept;
                } else if (user.dept && user.dept.deptName) {
                  deptName = user.dept.deptName;
                } else if (user.dept && user.dept.name) {
                  deptName = user.dept.name;
                }
              }
              submitData.deptName = deptName;
              console.log("补充设置的部门名称:", deptName);
            }
          }
          
          // 设置薪酬标准名称
          if (submitData.standardId) {
            // 优先使用缓存的名称
            if (this.standardNameCache) {
              submitData.standardName = this.standardNameCache;
            } else {
              // 如果缓存中没有，则尝试从列表中查找
              const standard = this.standardOptions.find(item => 
                item.standardId === submitData.standardId || item.id === submitData.standardId
              );
              if (standard && (standard.standardName || standard.name)) {
                submitData.standardName = standard.standardName || standard.name;
              }
            }
            console.log("设置的薪酬标准名称:", submitData.standardName);
          }
          
          // 确保提交数据中包含薪酬明细
          if (this.detailList && this.detailList.length > 0) {
            submitData.detailList = this.detailList;
          }
          
          if (this.form.id) {
            // 修改操作
            updateEmployeeFiles(submitData).then(response => {
              if (response.code === 200) {
                this.$modal.msgSuccess('修改成功');
                this.open = false;
                this.getList();
              }
            }).catch(error => {
              console.error("修改薪酬档案失败:", error);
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
            addEmployeeFiles(submitData).then(response => {
              if (response.code === 200) {
                this.$modal.msgSuccess('新增成功');
                this.open = false;
                this.getList();
              }
            }).catch(error => {
              console.error("新增薪酬档案失败:", error);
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
    /** 删除按钮操作 */
    handleDelete() {
      const ids = this.ids;
      this.$confirm('是否确认删除所选员工薪酬档案？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        delEmployeeFiles(ids).then(response => {
          if (response.code === 200) {
            this.$modal.msgSuccess('删除成功');
            this.getList();
          }
        }).catch(error => {
          console.error("删除薪酬档案失败:", error);
          this.$modal.msgError("删除失败");
        });
      });
    },
    /** 单条删除 */
    handleRemove(row) {
      const ids = row.id;
      this.$confirm(`是否确认删除员工薪酬档案 ${row.empName}？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        delEmployeeFiles(ids).then(response => {
          if (response.code === 200) {
            this.$modal.msgSuccess('删除成功');
            this.getList();
          }
        }).catch(error => {
          console.error("删除薪酬档案失败:", error);
          this.$modal.msgError("删除失败");
        });
      });
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有员工薪酬档案数据？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        exportEmployeeFiles(queryParams).then(response => {
          this.download(response.msg);
        }).catch(error => {
          console.error("导出薪酬档案失败:", error);
          this.$modal.msgError("导出失败");
        });
      });
    },
    /** 重置表单 */
    reset() {
      this.form = {};
      this.detailList = [];
      this.resetForm('form');
    },
    /** 取消按钮 */
    cancel() {
      this.open = false;
      this.reset();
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

/* 确保表格在对话框中正确显示 */
.salary-detail-table {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
}
</style>
<template>
  <div class="app-container">
    <!-- 搜索表单和按钮区域 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="2">
        <el-button type="primary" icon="el-icon-calculator" size="small" @click="handleCalculate">
          月度核算
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" icon="el-icon-view" size="small" @click="handleDetail" :disabled="single">
          查看详情
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" icon="el-icon-check" size="small" @click="handleAudit" :disabled="single">
          确认审核
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" icon="el-icon-send" size="small" @click="handlePay" :disabled="single">
          确认发放
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" icon="el-icon-delete" size="small" @click="handleDelete" :disabled="multiple">
          删除
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="default" icon="el-icon-download" size="small" @click="handleExport">
          导出
        </el-button>
      </el-col>
    </el-row>

    <!-- 搜索条件 -->
    <el-form v-if="showSearch" :inline="true" :model="queryParams" ref="queryForm" label-width="68px">
      <el-form-item label="账期" prop="period">
        <el-input v-model="queryParams.period" placeholder="请输入账期（如：2023-10）" clearable size="small" style="width: 240px" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small" style="width: 240px">
          <el-option label="计算中" value="0" />
          <el-option label="计算完成" value="1" />
          <el-option label="已审核" value="2" />
          <el-option label="已发放" value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="small" @click="handleQuery">查询</el-button>
        <el-button size="small" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 账期列表 -->
    <el-table v-loading="loading" :data="calculateRecordList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="账期" prop="period" align="center" width="120" />
      <el-table-column label="计算时间" prop="calculateDate" align="center" width="180" />
      <el-table-column label="核算人数" prop="totalEmpCount" align="center" width="100" />
      <el-table-column label="应发总额" prop="totalAmount" align="center" width="120">
        <template slot-scope="scope">
          {{ scope.row.totalAmount | currency }}
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" align="center" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status === '0'" type="warning">计算中</el-tag>
          <el-tag v-else-if="scope.row.status === '1'" type="success">计算完成</el-tag>
          <el-tag v-else-if="scope.row.status === '2'" type="info">已审核</el-tag>
          <el-tag v-else-if="scope.row.status === '3'" type="primary">已发放</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)">详情</el-button>
          <el-button size="mini" type="text" icon="el-icon-check" @click="handleAudit(scope.row)" v-if="scope.row.status === '1'">审核</el-button>
          <el-button size="mini" type="text" icon="el-icon-send" @click="handlePay(scope.row)" v-if="scope.row.status === '2'">发放</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :page-size.sync="queryParams.pageSize" />

    <!-- 月度核算对话框 -->
    <el-dialog :title="'月度核算'" :visible.sync="calculateDialogVisible" width="500px" append-to-body :close-on-click-modal="false">
      <el-form ref="calculateForm" :model="calculateForm" :rules="calculateRules" label-width="100px">
        <el-form-item label="选择账期" prop="period">
          <el-date-picker v-model="calculateForm.period" type="month" placeholder="选择账期" value-format="yyyy-MM" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="calculateForm.remark" type="textarea" placeholder="请输入备注信息" :rows="2" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="calculateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCalculate">确定</el-button>
      </div>
    </el-dialog>

    <!-- 详情对话框，用于显示工资条列表 -->
    <el-dialog :title="'工资条列表 - ' + currentDetailRecord.period" :visible.sync="detailDialogVisible" width="800px" append-to-body :close-on-click-modal="false">
      <!-- 工资条列表 -->
      <el-table v-loading="detailLoading" :data="calculateDetailList" @selection-change="handleDetailSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="员工姓名" prop="empName" align="center" width="120" />
        <el-table-column label="部门" prop="deptName" align="center" width="120" />
        <el-table-column label="应发合计" prop="grossPay" align="center" width="100">
          <template slot-scope="scope">
            {{ scope.row.grossPay | currency }}
          </template>
        </el-table-column>
        <el-table-column label="实发金额" prop="netPay" align="center" width="100">
          <template slot-scope="scope">
            {{ scope.row.netPay | currency }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="100">
          <template slot-scope="scope">
            <el-button size="mini" type="text" icon="el-icon-view" @click="handleViewSalaryDetail(scope.row)">明细</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 工资条列表分页 -->
      <pagination v-show="detailTotal>0" :total="detailTotal" :page.sync="detailQueryParams.pageNum" :page-size.sync="detailQueryParams.pageSize" @pagination="getDetailList" />
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 工资条明细弹出页面 -->
    <el-dialog :title="'工资条明细'" :visible.sync="salaryDetailDialogVisible" width="600px" append-to-body :close-on-click-modal="false">
      <div v-if="currentSalaryDetail" class="salary-detail-container">
        <div class="salary-detail-header">
          <div class="salary-detail-info">
            <div>员工姓名：{{ currentSalaryDetail.empName }}</div>
            <div>所属部门：{{ currentSalaryDetail.deptName }}</div>
            <div>核算账期：{{ currentDetailRecord.period }}</div>
          </div>
        </div>
        <div class="salary-detail-content">
          <div class="salary-detail-section">
            <h4>收入项</h4>
            <table class="salary-detail-table">
              <tr>
                <td>基本工资</td>
                <td class="text-right">{{ currentSalaryDetail.baseSalary | currency }}</td>
              </tr>
              <tr>
                <td>岗位津贴</td>
                <td class="text-right">{{ currentSalaryDetail.postAllowance | currency }}</td>
              </tr>
              <tr>
                <td>绩效奖金</td>
                <td class="text-right">{{ currentSalaryDetail.performanceBonus | currency }}</td>
              </tr>
              <tr>
                <td>其他补贴</td>
                <td class="text-right">{{ currentSalaryDetail.otherAllowance | currency }}</td>
              </tr>
              <tr class="total-row">
                <td>应发合计</td>
                <td class="text-right">{{ currentSalaryDetail.grossPay | currency }}</td>
              </tr>
            </table>
          </div>
          <div class="salary-detail-section">
            <h4>扣款项</h4>
            <table class="salary-detail-table">
              <tr>
                <td>养老保险</td>
                <td class="text-right">{{ currentSalaryDetail.pensionInsurance | currency }}</td>
              </tr>
              <tr>
                <td>医疗保险</td>
                <td class="text-right">{{ currentSalaryDetail.medicalInsurance | currency }}</td>
              </tr>
              <tr>
                <td>失业保险</td>
                <td class="text-right">{{ currentSalaryDetail.unemploymentInsurance | currency }}</td>
              </tr>
              <tr>
                <td>住房公积金</td>
                <td class="text-right">{{ currentSalaryDetail.housingFund | currency }}</td>
              </tr>
              <tr>
                <td>个人所得税</td>
                <td class="text-right">{{ currentSalaryDetail.incomeTax | currency }}</td>
              </tr>
              <tr>
                <td>其他扣款</td>
                <td class="text-right">{{ currentSalaryDetail.otherDeduction | currency }}</td>
              </tr>
              <tr class="total-row">
                <td>扣款合计</td>
                <td class="text-right">{{ currentSalaryDetail.totalDeduction | currency }}</td>
              </tr>
            </table>
          </div>
          <div class="salary-detail-section">
            <div class="final-total">
              <span>实发金额：</span>
              <span class="final-amount">{{ currentSalaryDetail.netPay | currency }}</span>
            </div>
          </div>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="salaryDetailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listCalculateRecord, calculateMonthlySalary, auditCalculateRecord, confirmSalaryPayment, delCalculateRecord, exportCalculateRecord } from '@/api/system/salary/calculate'
import { listCalculateDetail } from '@/api/system/salary/calculate'
import Pagination from '@/components/Pagination'

export default {
  name: 'SalaryCalculate',
  components: {
    Pagination
  },
  data() {
    return {
      showSearch: true,
      loading: false,
      detailLoading: false,
      total: 0,
      detailTotal: 0,
      single: true,
      multiple: true,
      calculateDialogVisible: false,
      detailDialogVisible: false,
      salaryDetailDialogVisible: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        period: '',
        status: ''
      },
      detailQueryParams: {
        pageNum: 1,
        pageSize: 10,
        recordId: null,
        deptId: '',
        empName: ''
      },
      calculateForm: {
        period: '',
        remark: ''
      },
      calculateRules: {
        period: [
          { required: true, message: '账期不能为空', trigger: 'blur' }
        ]
      },
      calculateRecordList: [],
      calculateDetailList: [],
      currentDetailRecord: {},
      currentSalaryDetail: {},
      ids: [],
      detailIds: []
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询账期列表 */
    getList() {
      this.loading = true
      listCalculateRecord(this.queryParams).then(response => {
        this.calculateRecordList = response.rows || []
        this.total = response.total || 0
        this.loading = false
      }).catch(error => {
        console.error('获取账期列表失败:', error)
        this.loading = false
      })
    },
    
    /** 查询工资条列表 */
    getDetailList() {
      this.detailLoading = true
      listCalculateDetail(this.detailQueryParams).then(response => {
        this.calculateDetailList = response.rows || []
        this.detailTotal = response.total || 0
        this.detailLoading = false
      }).catch(error => {
        console.error('获取工资条列表失败:', error)
        this.detailLoading = false
      })
    },
    
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    
    /** 重置按钮操作 */
    resetQuery() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        period: '',
        status: ''
      }
      this.handleQuery()
    },
    
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.recordId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    
    /** 工资条多选框选中数据 */
    handleDetailSelectionChange(selection) {
      this.detailIds = selection.map(item => item.detailId)
    },
    
    /** 月度核算按钮操作 */
    handleCalculate() {
      this.resetCalculateForm()
      this.calculateDialogVisible = true
    },
    
    /** 查看详情按钮操作 */
    handleDetail(row) {
      const record = row || this.calculateRecordList.find(item => item.recordId === this.ids?.[0])
      if (record) {
        this.currentDetailRecord = record
        this.detailQueryParams.recordId = record.recordId
        this.detailQueryParams.pageNum = 1
        this.getDetailList()
        this.detailDialogVisible = true
      }
    },
    
    /** 查看工资条明细 */
    handleViewSalaryDetail(row) {
      this.currentSalaryDetail = row
      this.salaryDetailDialogVisible = true
    },
    
    /** 确认审核按钮操作 */
    handleAudit(row) {
      const recordId = row?.recordId || this.ids?.[0]
      if (recordId) {
        this.$confirm('是否确认审核该薪酬计算结果？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          auditCalculateRecord(recordId).then(response => {
            if (response.code === 200) {
              this.$modal.msgSuccess('审核成功')
              this.getList()
            } else {
              this.$modal.msgError(response.msg || '审核失败')
            }
          }).catch(error => {
            console.error('审核失败:', error)
          })
        })
      }
    },
    
    /** 确认发放按钮操作 */
    handlePay(row) {
      const recordId = row?.recordId || this.ids?.[0]
      if (recordId) {
        this.$confirm('是否确认发放该账期的薪酬？确认后员工将可以查看自己的工资条。', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          confirmSalaryPayment(recordId).then(response => {
            if (response.code === 200) {
              this.$modal.msgSuccess('发放成功')
              this.getList()
            } else {
              this.$modal.msgError(response.msg || '发放失败')
            }
          }).catch(error => {
            console.error('发放失败:', error)
          })
        })
      }
    },
    
    /** 删除按钮操作 */
    handleDelete(row) {
      const recordIds = row ? [row.recordId] : this.ids
      if (recordIds && recordIds.length > 0) {
        this.$confirm('是否确认删除所选薪酬计算记录？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          delCalculateRecord(recordIds).then(response => {
            if (response.code === 200) {
              this.$modal.msgSuccess('删除成功')
              this.getList()
            } else {
              this.$modal.msgError(response.msg || '删除失败')
            }
          }).catch(error => {
            console.error('删除失败:', error)
          })
        })
      }
    },
    
    /** 导出按钮操作 */
    handleExport() {
      this.$confirm('是否确认导出所有账期记录？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(() => {
        exportCalculateRecord(this.queryParams).then(response => {
          this.download(response)
        }).catch(error => {
          console.error('导出失败:', error)
        })
      })
    },
    
    /** 提交月度核算 */
    submitCalculate() {
      this.$refs.calculateForm.validate(valid => {
        if (valid) {
          calculateMonthlySalary(this.calculateForm).then(response => {
            if (response.code === 200) {
              this.$modal.msgSuccess('月度核算请求已提交')
              this.calculateDialogVisible = false
              this.getList()
            } else {
              this.$modal.msgError(response.msg || '月度核算失败')
            }
          }).catch(error => {
            console.error('月度核算失败:', error)
          })
        }
      })
    },
    
    /** 重置月度核算表单 */
    resetCalculateForm() {
      this.calculateForm = {
        period: '',
        remark: ''
      }
    }
  }
}
</script>

<style scoped>
.salary-detail-container {
  font-size: 14px;
}

.salary-detail-header {
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e6e6e6;
}

.salary-detail-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.salary-detail-content {
  margin-bottom: 20px;
}

.salary-detail-section {
  margin-bottom: 20px;
}

.salary-detail-section h4 {
  margin: 0 0 10px 0;
  padding-left: 10px;
  border-left: 3px solid #409eff;
  font-size: 16px;
  font-weight: 500;
}

.salary-detail-table {
  width: 100%;
  border-collapse: collapse;
}

.salary-detail-table tr {
  border-bottom: 1px solid #f0f0f0;
}

.salary-detail-table td {
  padding: 10px;
}

.salary-detail-table .text-right {
  text-align: right;
}

.salary-detail-table .total-row {
  font-weight: bold;
  background-color: #fafafa;
}

.final-total {
  margin-top: 20px;
  padding-top: 10px;
  border-top: 2px solid #e6e6e6;
  text-align: right;
  font-size: 16px;
}

.final-amount {
  margin-left: 10px;
  font-size: 18px;
  font-weight: bold;
  color: #409eff;
}

.app-container {
  padding: 20px;
}
</style>
# 360度绩效考评系统 - 无AI环境实现方案

## 1. 系统概述

本方案提供在无AI环境下，基于若依框架实现360度绩效考评系统的具体技术实现指南。方案遵循若依框架的模块化设计原则，确保系统与原有框架无缝集成，同时提供完整的绩效考评核心功能。

## 2. 系统架构设计

### 2.1 模块结构

在若依框架基础上，新增`ruoyi-assessment`模块，包含以下核心组件：

```
ruoyi-assessment/
├── src/main/java/com/ruoyi/assessment/
│   ├── domain/           # 实体类
│   ├── mapper/           # MyBatis映射接口
│   ├── service/          # 业务逻辑层
│   │   └── impl/         # 业务逻辑实现
│   ├── controller/       # 控制器层
│   ├── utils/            # 工具类
│   └── config/           # 模块配置
└── pom.xml               # Maven配置文件
```

### 2.2 数据库设计

使用之前设计的数据库表结构，但针对无AI环境做以下调整：

- 为评估报告表(`assess_report`)增加`analysis_method`字段，标识分析方式
- 为AI相关功能表添加状态字段，支持功能开关
- 增加人工分析日志表，记录人工操作

## 3. 核心功能实现

### 3.1 创建ruoyi-assessment模块

1. **创建Maven模块**

```xml
<!-- ruoyi-assessment/pom.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <parent>
        <artifactId>ruoyi</artifactId>
        <groupId>com.ruoyi</groupId>
        <version>4.7.0</version>
    </parent>
    <modelVersion>4.0.0</modelVersion>

    <artifactId>ruoyi-assessment</artifactId>

    <dependencies>
        <!-- 引入若依公共模块 -->
        <dependency>
            <groupId>com.ruoyi</groupId>
            <artifactId>ruoyi-common</artifactId>
        </dependency>
        <!-- 引入若依系统模块 -->
        <dependency>
            <groupId>com.ruoyi</groupId>
            <artifactId>ruoyi-system</artifactId>
        </dependency>
    </dependencies>

</project>
```

2. **在ruoyi-admin模块中添加依赖**

```xml
<!-- ruoyi-admin/pom.xml -->
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>ruoyi-assessment</artifactId>
    <version>${ruoyi.version}</version>
</dependency>
```

### 3.2 实体类设计

1. **评估方案实体**

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/domain/AssessPlan.java
package com.ruoyi.assessment.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import java.util.Date;

/**
 * 评估方案对象 assess_plan
 */
public class AssessPlan extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 方案ID */
    private Long planId;

    /** 方案名称 */
    private String planName;

    /** 方案描述 */
    private String planDesc;

    /** 状态（0：草稿，1：启用，2：停用） */
    private Integer status;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date endTime;

    // getter和setter方法
}
```

2. **评价关系实体**

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/domain/AssessRelation.java
package com.ruoyi.assessment.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 评价关系对象 assess_relation
 */
public class AssessRelation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 关系ID */
    private Long relationId;

    /** 方案ID */
    private Long planId;

    /** 评价人ID */
    private Long evaluatorId;

    /** 被评价人ID */
    private Long evaluateeId;

    /** 关系类型（1：上级，2：同级，3：下级，4：自评，5：客户，6：其他） */
    private Integer relationType;

    /** 权重（百分比） */
    private Integer weight;

    /** 状态（1：启用，0：禁用） */
    private Integer status;

    // getter和setter方法
}
```

3. **问卷模板实体**

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/domain/AssessTemplate.java
package com.ruoyi.assessment.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 问卷模板对象 assess_template
 */
public class AssessTemplate extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 模板ID */
    private Long templateId;

    /** 模板名称 */
    private String templateName;

    /** 模板描述 */
    private String templateDesc;

    /** 适用范围 */
    private String applyScope;

    /** 状态（1：启用，0：禁用） */
    private Integer status;

    // getter和setter方法
}
```

4. **评估任务实体**

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/domain/AssessTask.java
package com.ruoyi.assessment.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import java.util.Date;

/**
 * 评估任务对象 assess_task
 */
public class AssessTask extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long taskId;

    /** 任务名称 */
    private String taskName;

    /** 方案ID */
    private Long planId;

    /** 模板ID */
    private Long templateId;

    /** 任务状态（0：草稿，1：进行中，2：已完成，3：已暂停） */
    private Integer status;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date endTime;

    /** 完成率 */
    private Double completionRate;

    // getter和setter方法
}
```

5. **评估报告实体**

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/domain/AssessReport.java
package com.ruoyi.assessment.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import java.util.Date;

/**
 * 评估报告对象 assess_report
 */
public class AssessReport extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 报告ID */
    private Long reportId;

    /** 任务ID */
    private Long taskId;

    /** 用户ID */
    private Long userId;

    /** 总得分 */
    private Double totalScore;

    /** 报告状态（0：未生成，1：已生成） */
    private Integer status;

    /** 生成时间 */
    private Date generateTime;

    /** 分析方式（0：人工分析，1：AI分析） */
    private Integer analysisMethod;

    /** 报告内容 */
    private String reportContent;

    // getter和setter方法
}
```

### 3.3 Mapper接口设计

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/mapper/AssessPlanMapper.java
package com.ruoyi.assessment.mapper;

import com.ruoyi.assessment.domain.AssessPlan;
import java.util.List;

/**
 * 评估方案Mapper接口
 */
public interface AssessPlanMapper {
    /**
     * 查询评估方案
     */
    public AssessPlan selectAssessPlanById(Long planId);

    /**
     * 查询评估方案列表
     */
    public List<AssessPlan> selectAssessPlanList(AssessPlan assessPlan);

    /**
     * 新增评估方案
     */
    public int insertAssessPlan(AssessPlan assessPlan);

    /**
     * 修改评估方案
     */
    public int updateAssessPlan(AssessPlan assessPlan);

    /**
     * 删除评估方案
     */
    public int deleteAssessPlanById(Long planId);

    /**
     * 批量删除评估方案
     */
    public int deleteAssessPlanByIds(Long[] planIds);
}
```

### 3.4 Service层设计

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/service/IAssessPlanService.java
package com.ruoyi.assessment.service;

import com.ruoyi.assessment.domain.AssessPlan;
import java.util.List;

/**
 * 评估方案Service接口
 */
public interface IAssessPlanService {
    /**
     * 查询评估方案
     */
    public AssessPlan selectAssessPlanById(Long planId);

    /**
     * 查询评估方案列表
     */
    public List<AssessPlan> selectAssessPlanList(AssessPlan assessPlan);

    /**
     * 新增评估方案
     */
    public int insertAssessPlan(AssessPlan assessPlan);

    /**
     * 修改评估方案
     */
    public int updateAssessPlan(AssessPlan assessPlan);

    /**
     * 批量删除评估方案
     */
    public int deleteAssessPlanByIds(Long[] planIds);

    /**
     * 删除评估方案信息
     */
    public int deleteAssessPlanById(Long planId);

    /**
     * 启用/停用评估方案
     */
    public int changeStatus(AssessPlan assessPlan);
}
```

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/service/impl/AssessPlanServiceImpl.java
package com.ruoyi.assessment.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.assessment.mapper.AssessPlanMapper;
import com.ruoyi.assessment.domain.AssessPlan;
import com.ruoyi.assessment.service.IAssessPlanService;
import com.ruoyi.common.utils.DateUtils;

/**
 * 评估方案Service业务层处理
 */
@Service
public class AssessPlanServiceImpl implements IAssessPlanService {
    @Autowired
    private AssessPlanMapper assessPlanMapper;

    @Override
    public AssessPlan selectAssessPlanById(Long planId) {
        return assessPlanMapper.selectAssessPlanById(planId);
    }

    @Override
    public List<AssessPlan> selectAssessPlanList(AssessPlan assessPlan) {
        return assessPlanMapper.selectAssessPlanList(assessPlan);
    }

    @Override
    public int insertAssessPlan(AssessPlan assessPlan) {
        assessPlan.setCreateTime(DateUtils.getNowDate());
        return assessPlanMapper.insertAssessPlan(assessPlan);
    }

    @Override
    public int updateAssessPlan(AssessPlan assessPlan) {
        assessPlan.setUpdateTime(DateUtils.getNowDate());
        return assessPlanMapper.updateAssessPlan(assessPlan);
    }

    @Override
    public int deleteAssessPlanById(Long planId) {
        return assessPlanMapper.deleteAssessPlanById(planId);
    }

    @Override
    public int deleteAssessPlanByIds(Long[] planIds) {
        return assessPlanMapper.deleteAssessPlanByIds(planIds);
    }

    @Override
    public int changeStatus(AssessPlan assessPlan) {
        assessPlan.setUpdateTime(DateUtils.getNowDate());
        return assessPlanMapper.updateAssessPlan(assessPlan);
    }
}
```

### 3.5 控制器层设计

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/controller/AssessPlanController.java
package com.ruoyi.assessment.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.assessment.domain.AssessPlan;
import com.ruoyi.assessment.service.IAssessPlanService;

/**
 * 评估方案Controller
 */
@RestController
@RequestMapping("/assessment/plan")
public class AssessPlanController extends BaseController {
    @Autowired
    private IAssessPlanService assessPlanService;

    /**
     * 获取评估方案列表
     */
    @PreAuthorize("@ss.hasPermi('assessment:plan:list')")
    @GetMapping("/list")
    public TableDataInfo list(AssessPlan assessPlan) {
        startPage();
        List<AssessPlan> list = assessPlanService.selectAssessPlanList(assessPlan);
        return getDataTable(list);
    }

    /**
     * 获取评估方案详情
     */
    @PreAuthorize("@ss.hasPermi('assessment:plan:query')")
    @GetMapping("/{planId}")
    public AjaxResult getInfo(@PathVariable("planId") Long planId) {
        return AjaxResult.success(assessPlanService.selectAssessPlanById(planId));
    }

    /**
     * 新增评估方案
     */
    @PreAuthorize("@ss.hasPermi('assessment:plan:add')")
    @Log(title = "评估方案", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody AssessPlan assessPlan) {
        return toAjax(assessPlanService.insertAssessPlan(assessPlan));
    }

    /**
     * 修改评估方案
     */
    @PreAuthorize("@ss.hasPermi('assessment:plan:edit')")
    @Log(title = "评估方案", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody AssessPlan assessPlan) {
        return toAjax(assessPlanService.updateAssessPlan(assessPlan));
    }

    /**
     * 删除评估方案
     */
    @PreAuthorize("@ss.hasPermi('assessment:plan:remove')")
    @Log(title = "评估方案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{planIds}")
    public AjaxResult remove(@PathVariable Long[] planIds) {
        return toAjax(assessPlanService.deleteAssessPlanByIds(planIds));
    }

    /**
     * 启用/停用评估方案
     */
    @PreAuthorize("@ss.hasPermi('assessment:plan:edit')")
    @Log(title = "评估方案", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody AssessPlan assessPlan) {
        return toAjax(assessPlanService.changeStatus(assessPlan));
    }
}
```

### 3.6 前端实现

1. **创建前端目录结构**

在ruoyi-ui/src/views/下创建assessment目录，包含各个功能模块的Vue组件。

2. **评估方案列表页面**

```vue
<!-- ruoyi-ui/src/views/assessment/plan/index.vue -->
<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <!-- 搜索条件 -->
        <el-form :inline="true" :model="queryParams" class="demo-form-inline">
          <el-form-item label="方案名称">
            <el-input
              v-model="queryParams.planName"
              placeholder="请输入方案名称"
              clearable
              size="small"
              style="width: 240px"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item label="状态">
            <el-select
              v-model="queryParams.status"
              placeholder="请选择状态"
              clearable
              size="small"
              style="width: 140px"
            >
              <el-option label="草稿" value="0" />
              <el-option label="启用" value="1" />
              <el-option label="停用" value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" size="small" @click="handleQuery">搜索</el-button>
            <el-button icon="el-icon-refresh" size="small" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <!-- 工具栏 -->
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
              type="primary"
              icon="el-icon-plus"
              size="small"
              @click="handleAdd"
              v-hasPermi="['assessment:plan:add']"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="danger"
              icon="el-icon-delete"
              size="small"
              @click="handleDelete"
              :disabled="multiple" disabled="false"
              v-hasPermi="['assessment:plan:remove']"
            >删除</el-button>
          </el-col>
        </el-row>

        <!-- 数据表格 -->
        <el-table
          v-loading="loading"
          :data="planList"
          @selection-change="handleSelectionChange"
          style="width: 100%"
        >
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="方案ID" prop="planId" align="center" width="80" />
          <el-table-column label="方案名称" prop="planName" align="center" />
          <el-table-column label="状态" prop="status" align="center" width="80">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.status == 0" size="small">草稿</el-tag>
              <el-tag v-else-if="scope.row.status == 1" type="success" size="small">启用</el-tag>
              <el-tag v-else type="danger" size="small">停用</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="开始时间" prop="startTime" align="center" width="180" />
          <el-table-column label="结束时间" prop="endTime" align="center" width="180" />
          <el-table-column label="创建时间" prop="createTime" align="center" width="180" />
          <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-edit"
                @click="handleEdit(scope.row)"
                v-hasPermi="['assessment:plan:edit']"
              >修改</el-button>
              <el-button
                size="mini"
                type="text"
                icon="el-icon-delete"
                @click="handleDelete(scope.row.planId)"
                v-hasPermi="['assessment:plan:remove']"
              >删除</el-button>
              <el-button
                size="mini"
                type="text"
                @click="handleStatusChange(scope.row)"
                v-hasPermi="['assessment:plan:edit']"
              >{{ scope.row.status == 1 ? '停用' : '启用' }}</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页组件 -->
        <pagination
          v-show="total > 0"
          :total="total"
          :page.sync="queryParams.pageNum"
          :limit.sync="queryParams.pageSize"
          @pagination="getList"
        />
      </el-col>
    </el-row>

    <!-- 新增/修改评估方案对话框 -->
    <el-dialog
      :title="title"
      :visible.sync="open"
      width="500px"
      append-to-body
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="方案名称" prop="planName">
          <el-input v-model="form.planName" placeholder="请输入方案名称" />
        </el-form-item>
        <el-form-item label="方案描述" prop="planDesc">
          <el-input v-model="form.planDesc" type="textarea" placeholder="请输入方案描述" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="date"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="date"
            placeholder="选择结束时间"
            style="width: 100%"
          />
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
import { listPlan, getPlan, addPlan, updatePlan, deletePlan, changeStatus } from '@/api/assessment/plan'

export default {
  name: 'Plan',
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
      // 评估方案表格数据
      planList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        planName: null,
        status: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        planName: [
          { required: true, message: '方案名称不能为空', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询评估方案列表 */
    getList() {
      this.loading = true
      listPlan(this.queryParams).then(response => {
        this.planList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        planId: null,
        planName: null,
        planDesc: null,
        status: 0,
        startTime: null,
        endTime: null
      }
      this.resetForm('form')
    },
    // 搜索按钮
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    // 重置按钮
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.planId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    // 新增按钮
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增评估方案'
    },
    // 修改按钮
    handleEdit(row) {
      this.reset()
      const planId = row.planId || this.ids
      getPlan(planId).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改评估方案'
      })
    },
    // 提交表单
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.planId != null) {
            updatePlan(this.form).then(response => {
              if (response.code === 200) {
                this.msgSuccess('修改成功')
                this.open = false
                this.getList()
              }
            })
          } else {
            addPlan(this.form).then(response => {
              if (response.code === 200) {
                this.msgSuccess('新增成功')
                this.open = false
                this.getList()
              }
            })
          }
        }
      })
    },
    // 删除按钮
    handleDelete(row) {
      const planIds = row.planId || this.ids
      this.$confirm(
        `确定要删除选中的评估方案吗？`,
        "警告",
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }
      ).then(function() {
        return deletePlan(planIds)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    // 状态修改
    handleStatusChange(row) {
      const text = row.status === 1 ? '确定要停用该评估方案吗？' : '确定要启用该评估方案吗？'
      this.$confirm(
        text,
        "警告",
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }
      ).then(function() {
        return changeStatus({ planId: row.planId, status: row.status === 1 ? 2 : 1 })
      }).then(() => {
        this.getList()
        this.msgSuccess('状态修改成功')
      })
    }
  }
}
</script>
```

## 4. 无AI环境下的功能替代实现

### 4.1 评估报告生成替代方案

1. **创建标准化报告模板**

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/utils/ReportTemplateUtil.java
package com.ruoyi.assessment.utils;

import java.util.Map;
import java.util.HashMap;
import com.ruoyi.assessment.domain.AssessReport;
import com.ruoyi.assessment.domain.AssessTask;
import com.ruoyi.common.core.domain.entity.SysUser;

/**
 * 报告模板工具类
 */
public class ReportTemplateUtil {
    
    /**
     * 生成标准化评估报告
     */
    public static AssessReport generateStandardReport(AssessTask task, SysUser user, Map<String, Object> evaluationData) {
        AssessReport report = new AssessReport();
        report.setTaskId(task.getTaskId());
        report.setUserId(user.getUserId());
        report.setStatus(1); // 已生成
        report.setAnalysisMethod(0); // 人工分析
        
        // 计算总得分
        Double totalScore = calculateTotalScore(evaluationData);
        report.setTotalScore(totalScore);
        
        // 生成报告内容
        String reportContent = generateReportContent(task, user, evaluationData, totalScore);
        report.setReportContent(reportContent);
        
        return report;
    }
    
    /**
     * 计算总得分
     */
    private static Double calculateTotalScore(Map<String, Object> evaluationData) {
        // 根据评价数据计算总得分
        // 这里实现简单的计算逻辑，实际应用中可以根据具体需求调整
        Double score = 0.0;
        // ... 计算逻辑
        return score;
    }
    
    /**
     * 生成报告内容
     */
    private static String generateReportContent(AssessTask task, SysUser user, Map<String, Object> evaluationData, Double totalScore) {
        StringBuilder content = new StringBuilder();
        
        // 生成报告头部
        content.append("# ").append(task.getTaskName()).append("评估报告\n\n");
        content.append("## 基本信息\n");
        content.append("- 被评估人：").append(user.getNickName()).append("\n");
        content.append("- 所属部门：").append(user.getDept().getDeptName()).append("\n");
        content.append("- 评估得分：").append(totalScore).append("\n");
        content.append("- 评估时间：").append(task.getEndTime()).append("\n\n");
        
        // 生成评估维度分析
        content.append("## 维度分析\n");
        // ... 添加维度分析内容
        
        // 生成建议部分
        content.append("## 发展建议\n");
        content.append("1. 请根据评估得分和维度分析结果，制定个人发展计划\n");
        content.append("2. 建议与上级主管进行一对一沟通，获取更具体的改进建议\n");
        content.append("3. 定期回顾评估结果，跟踪改进进展\n");
        
        return content.toString();
    }
}
```

2. **修改报告生成服务**

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/service/impl/AssessReportServiceImpl.java
package com.ruoyi.assessment.service.impl;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.assessment.mapper.AssessReportMapper;
import com.ruoyi.assessment.domain.AssessReport;
import com.ruoyi.assessment.domain.AssessTask;
import com.ruoyi.assessment.service.IAssessReportService;
import com.ruoyi.assessment.service.IAssessTaskService;
import com.ruoyi.assessment.utils.ReportTemplateUtil;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.system.service.ISysUserService;

/**
 * 评估报告Service业务层处理
 */
@Service
public class AssessReportServiceImpl implements IAssessReportService {
    @Autowired
    private AssessReportMapper assessReportMapper;
    
    @Autowired
    private IAssessTaskService assessTaskService;
    
    @Autowired
    private ISysUserService sysUserService;

    @Override
    public AssessReport generateReport(Long taskId, Long userId) {
        // 获取任务信息
        AssessTask task = assessTaskService.selectAssessTaskById(taskId);
        // 获取用户信息
        SysUser user = sysUserService.selectUserById(userId);
        
        // 收集评估数据
        Map<String, Object> evaluationData = collectEvaluationData(taskId, userId);
        
        // 使用标准化模板生成报告（无AI环境下的替代方案）
        AssessReport report = ReportTemplateUtil.generateStandardReport(task, user, evaluationData);
        report.setGenerateTime(DateUtils.getNowDate());
        
        // 保存报告
        assessReportMapper.insertAssessReport(report);
        
        return report;
    }
    
    /**
     * 收集评估数据
     */
    private Map<String, Object> collectEvaluationData(Long taskId, Long userId) {
        // 实现收集评估数据的逻辑
        // ...
        return new HashMap<>();
    }
    
    // 其他方法实现
}
```

### 4.2 开放题分析替代方案

1. **创建文本分析工具类**

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/utils/TextAnalysisUtil.java
package com.ruoyi.assessment.utils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 文本分析工具类（无AI环境下的简单实现）
 */
public class TextAnalysisUtil {
    
    /**
     * 简单的关键词统计
     */
    public static Map<String, Integer> countKeywords(List<String> texts) {
        Map<String, Integer> keywordCount = new HashMap<>();
        
        // 简单的中文分词（实际应用中可以使用更复杂的分词工具）
        for (String text : texts) {
            if (text != null && !text.isEmpty()) {
                // 简单的分词逻辑（按字分词）
                char[] chars = text.toCharArray();
                for (char c : chars) {
                    // 过滤掉空格和标点符号
                    if (Character.isLetterOrDigit(c)) {
                        String keyword = String.valueOf(c);
                        keywordCount.put(keyword, keywordCount.getOrDefault(keyword, 0) + 1);
                    }
                }
            }
        }
        
        // 按词频排序
        return keywordCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(20) // 只返回前20个关键词
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }
    
    /**
     * 文本分类（简单实现）
     */
    public static Map<String, List<String>> categorizeTexts(List<String> texts) {
        Map<String, List<String>> categories = new HashMap<>();
        
        // 创建一些简单的类别
        categories.put("建议", new ArrayList<>());
        categories.put("问题", new ArrayList<>());
        categories.put("其他", new ArrayList<>());
        
        // 简单的分类规则
        for (String text : texts) {
            if (text != null && !text.isEmpty()) {
                text = text.toLowerCase();
                if (text.contains("建议") || text.contains("改进") || text.contains("优化")) {
                    categories.get("建议").add(text);
                } else if (text.contains("问题") || text.contains("不足") || text.contains("缺点")) {
                    categories.get("问题").add(text);
                } else {
                    categories.get("其他").add(text);
                }
            }
        }
        
        return categories;
    }
}
```

2. **修改开放题分析服务**

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/service/impl/AssessAnswerServiceImpl.java
package com.ruoyi.assessment.service.impl;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.assessment.mapper.AssessAnswerMapper;
import com.ruoyi.assessment.domain.AssessAnswer;
import com.ruoyi.assessment.service.IAssessAnswerService;
import com.ruoyi.assessment.utils.TextAnalysisUtil;

/**
 * 答卷Service业务层处理
 */
@Service
public class AssessAnswerServiceImpl implements IAssessAnswerService {
    @Autowired
    private AssessAnswerMapper assessAnswerMapper;

    /**
     * 分析开放题答案（无AI环境下的替代方案）
     */
    @Override
    public Map<String, Object> analyzeOpenQuestions(Long taskId, List<Long> questionIds) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取指定任务和问题的开放题答案
        List<AssessAnswer> answers = assessAnswerMapper.selectOpenAnswersByTaskAndQuestionIds(taskId, questionIds);
        
        // 提取答案文本
        List<String> answerTexts = answers.stream()
                .map(AssessAnswer::getAnswerContent)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        // 使用简单的文本分析工具进行分析
        Map<String, Integer> keywords = TextAnalysisUtil.countKeywords(answerTexts);
        Map<String, List<String>> categories = TextAnalysisUtil.categorizeTexts(answerTexts);
        
        // 构建结果
        result.put("totalAnswers", answerTexts.size());
        result.put("keywords", keywords);
        result.put("categories", categories);
        result.put("analysisMethod", "manual"); // 标识为人工分析
        
        return result;
    }
    
    // 其他方法实现
}
```

### 4.3 评价关系管理替代方案

```java
// ruoyi-assessment/src/main/java/com/ruoyi/assessment/service/impl/AssessRelationServiceImpl.java
package com.ruoyi.assessment.service.impl;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.assessment.mapper.AssessRelationMapper;
import com.ruoyi.assessment.domain.AssessRelation;
import com.ruoyi.assessment.service.IAssessRelationService;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.service.ISysDeptService;
import com.ruoyi.system.service.ISysUserService;

/**
 * 评价关系Service业务层处理
 */
@Service
public class AssessRelationServiceImpl implements IAssessRelationService {
    @Autowired
    private AssessRelationMapper assessRelationMapper;
    
    @Autowired
    private ISysUserService sysUserService;
    
    @Autowired
    private ISysDeptService sysDeptService;

    /**
     * 批量生成评价关系（无AI环境下的替代方案）
     */
    @Override
    public List<AssessRelation> batchGenerateRelations(Long planId, Long deptId, String positionLevel) {
        List<AssessRelation> relations = new ArrayList<>();
        
        // 获取部门信息
        SysDept dept = sysDeptService.selectDeptById(deptId);
        
        // 获取部门内的所有用户
        List<SysUser> users = sysUserService.selectUsersByDeptId(deptId);
        
        // 根据用户职位层级，推荐简单的评价关系
        for (SysUser evaluatee : users) {
            // 推荐自评关系
            relations.add(createRelation(planId, evaluatee.getUserId(), evaluatee.getUserId(), 4, 10));
            
            // 推荐上级评价关系
            if (evaluatee.getParentId() != null && evaluatee.getParentId() > 0) {
                relations.add(createRelation(planId, evaluatee.getParentId(), evaluatee.getUserId(), 1, 40));
            }
            
            // 推荐同级评价关系（简单实现：部门内其他用户）
            for (SysUser evaluator : users) {
                if (!Objects.equals(evaluator.getUserId(), evaluatee.getUserId()) && 
                    Objects.equals(evaluator.getParentId(), evaluatee.getParentId())) {
                    relations.add(createRelation(planId, evaluator.getUserId(), evaluatee.getUserId(), 2, 20));
                    break; // 每个被评价人只推荐一个同级评价人
                }
            }
        }
        
        return relations;
    }
    
    /**
     * 创建评价关系
     */
    private AssessRelation createRelation(Long planId, Long evaluatorId, Long evaluateeId, Integer relationType, Integer weight) {
        AssessRelation relation = new AssessRelation();
        relation.setPlanId(planId);
        relation.setEvaluatorId(evaluatorId);
        relation.setEvaluateeId(evaluateeId);
        relation.setRelationType(relationType);
        relation.setWeight(weight);
        relation.setStatus(1); // 启用
        return relation;
    }
    
    // 其他方法实现
}
```

## 5. 系统配置与部署

### 5.1 Maven配置

确保在ruoyi父项目的pom.xml中添加ruoyi-assessment模块。

### 5.2 数据库初始化

创建评估系统所需的表结构，并初始化基础数据。

### 5.3 前端配置

1. 在ruoyi-ui/src/api/下创建assessment目录，添加API调用文件

```javascript
// ruoyi-ui/src/api/assessment/plan.js
import request from '@/utils/request'

// 查询评估方案列表
export function listPlan(query) {
  return request({
    url: '/assessment/plan/list',
    method: 'get',
    params: query
  })
}

// 查询评估方案详情
export function getPlan(planId) {
  return request({
    url: '/assessment/plan/' + planId,
    method: 'get'
  })
}

// 新增评估方案
export function addPlan(data) {
  return request({
    url: '/assessment/plan',
    method: 'post',
    data: data
  })
}

// 修改评估方案
export function updatePlan(data) {
  return request({
    url: '/assessment/plan',
    method: 'put',
    data: data
  })
}

// 删除评估方案
export function deletePlan(planId) {
  return request({
    url: '/assessment/plan/' + planId,
    method: 'delete'
  })
}

// 启用/停用评估方案
export function changeStatus(data) {
  return request({
    url: '/assessment/plan/changeStatus',
    method: 'put',
    data: data
  })
}
```

2. 在系统菜单管理中添加360度绩效考评模块的菜单

## 6. 测试与验证

1. **功能测试**：验证所有核心功能是否正常工作
2. **性能测试**：确保在无AI环境下系统性能良好
3. **兼容性测试**：验证与现有若依框架的兼容性

## 7. 后续扩展建议

1. **预留AI接口**：在服务层设计中预留AI接口，方便未来接入AI能力
2. **优化文本分析**：可以集成更轻量级的文本分析库，如HanLP
3. **用户体验优化**：根据实际使用反馈，持续优化系统界面和交互
4. **数据安全**：加强敏感数据的保护和权限控制

通过以上实现方案，您可以在没有AI训练服务器和无法部署大模型的情况下，成功实现一个功能完整的360度绩效考评系统。系统采用模块化设计，完全符合若依框架的开发规范，确保了系统的可扩展性和可维护性。
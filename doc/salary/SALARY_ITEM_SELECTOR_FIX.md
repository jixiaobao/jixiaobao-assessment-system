# 薪酬项目选择器修复说明

## 问题描述

在薪酬标准管理的新增/编辑界面中，薪酬明细部分的"薪酬项目"列显示为空，无法选择和显示薪酬项目名称，导致用户无法正确配置薪酬标准的明细项。

## 解决方法

已完成对薪酬标准管理页面的修改，主要解决了薪酬项目选择器的问题。以下是具体的修改内容：

### 1. 添加薪酬项目API导入

在薪酬标准管理页面中导入了薪酬项目相关的API，用于获取薪酬项目列表：

```javascript
import { listItem } from "@/api/system/salary/item"; // 导入薪酬项目API
```

### 2. 添加薪酬项目列表数据模型

在页面的数据模型中添加了薪酬项目列表字段：

```javascript
// 薪酬项目列表
itemList: [],
```

### 3. 添加薪酬项目列表加载方法

实现了加载薪酬项目列表的方法：

```javascript
/** 加载薪酬项目列表 */
loadItemList() {
  listItem().then(response => {
    this.itemList = response.rows || [];
  }).catch(error => {
    console.error("获取薪酬项目列表失败:", error);
    this.$modal.msgError("获取薪酬项目列表失败");
  });
},
```

### 4. 在页面创建时加载薪酬项目列表

在页面的created钩子函数中调用加载薪酬项目列表的方法：

```javascript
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
```

### 5. 添加薪酬项目选择变化处理方法

实现了处理薪酬项目选择变化的方法，用于在选择薪酬项目后自动填充项目名称和计算方式：

```javascript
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
```

### 6. 修改薪酬项目表格列，添加下拉选择器

将原有的只读文本显示改为下拉选择器：

```html
<el-table-column label="薪酬项目" prop="itemName" width="180">
  <template slot-scope="scope">
    <el-select v-model="scope.row.itemId" placeholder="请选择薪酬项目" @change="handleItemChange(scope.$index, scope.row.itemId)" style="width: 100%">
      <el-option v-for="item in itemList" :key="item.itemId" :label="item.itemName" :value="item.itemId" />
    </el-select>
  </template>
</el-table-column>
```

## 使用说明

修复完成后，用户可以按照以下步骤配置薪酬标准的明细项：

1. 在薪酬标准新增/编辑界面中，点击"添加明细"按钮
2. 在新添加的明细行中，点击"薪酬项目"列的下拉选择器
3. 从下拉列表中选择一个薪酬项目
4. 系统会自动填充项目名称和计算方式
5. 手动输入金额
6. 重复步骤1-5添加更多明细项
7. 点击"确定"按钮保存薪酬标准

## 注意事项

1. 确保系统中已经正确配置了薪酬项目数据，否则下拉列表可能为空
2. 如果下拉列表显示为空，请检查薪酬项目管理模块是否正常工作
3. 选择薪酬项目后，系统会自动填充项目名称和计算方式，无需手动输入
4. 金额字段需要手动输入，支持数字类型

## 故障排除

如果遇到以下问题，请尝试相应的解决方法：

1. **下拉列表为空**：
   - 检查薪酬项目管理模块是否有数据
   - 检查网络请求是否正常，查看浏览器控制台是否有错误信息
   - 检查后端API是否正常工作

2. **选择项目后名称不显示**：
   - 刷新页面后重试
   - 查看浏览器控制台是否有错误信息

3. **提交表单失败**：
   - 确保所有必填字段都已填写
   - 查看浏览器控制台的错误信息，了解具体失败原因

如果问题仍然存在，请联系系统管理员或技术支持人员。
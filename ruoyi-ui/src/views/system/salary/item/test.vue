<template>
  <div class="app-container">
    <h1>薪酬项目测试页面</h1>
    <p>此页面用于测试路由和API连接</p>
    <el-button @click="testApi">测试API连接</el-button>
    <div v-if="apiResult" style="margin-top: 20px;">
      <h3>API返回结果：</h3>
      <pre>{{ apiResult }}</pre>
    </div>
  </div>
</template>

<script>
import { listItem } from "@/api/system/salary/item";

export default {
  name: "SalaryItemTest",
  data() {
    return {
      apiResult: null
    };
  },
  methods: {
    testApi() {
      this.$alert('正在测试API连接...', '提示');
      listItem({ pageNum: 1, pageSize: 10 }).then(response => {
        this.apiResult = JSON.stringify(response, null, 2);
        this.$message.success('API调用成功！');
      }).catch(error => {
        this.apiResult = JSON.stringify(error, null, 2);
        this.$message.error('API调用失败：' + error);
      });
    }
  }
};
</script>
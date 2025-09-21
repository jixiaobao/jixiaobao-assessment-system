<template>
  <div class="app-container">
    <h1>系统测试页面</h1>
    <p>此页面用于测试系统API连接是否正常</p>
    <el-button @click="testApi">测试基础API连接</el-button>
    <div v-if="apiResult" style="margin-top: 20px;">
      <h3>API返回结果：</h3>
      <pre>{{ apiResult }}</pre>
    </div>
  </div>
</template>

<script>
import { testHello } from "@/api/test";

export default {
  name: "TestPage",
  data() {
    return {
      apiResult: null
    };
  },
  methods: {
    testApi() {
      this.$alert('正在测试API连接...', '提示');
      testHello().then(response => {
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
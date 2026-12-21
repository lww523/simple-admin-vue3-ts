<template>
  <div style="padding: 80px; text-align: center; color: #909399;">
    <div style="font-size: 60px; margin-bottom: 12px;">404</div>
    <div style="font-size: 16px; margin-bottom: 20px;">页面不存在或没有访问权限</div>
    <!-- Vue3：vue-router 4 仍在模板全局提供 $router，@click="$router.push('/')" 用法不变 -->
    <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
  </div>
</template>

<script setup lang="ts">
// Vue3：原无 script 逻辑，保留空 script setup；组件名与源文件一致
defineOptions({ name: 'NotFound' })
</script>

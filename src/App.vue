<template>
  <div id="app">
      <router-view />
  </div>
</template>

<script setup lang="ts">
// Vue3 写法：根组件不需要 name、不需要 this，就一个渲染出口
</script>

<style>
html, body, #app {
  height: 100%;
  margin: 0;
  padding: 0;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
}
</style>

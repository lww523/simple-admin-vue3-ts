<template>
  <div class="home-page">
    <div class="home-title">首页</div>
  </div>
</template>

<script setup lang="ts">
defineOptions({ name: 'Home' })
</script>

<style scoped>
.home-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
}
.home-title {
  font-size: 96px;
  font-weight: 700;
  color: #409eff;
  letter-spacing: 12px;
  user-select: none;
}
</style>

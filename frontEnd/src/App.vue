<template>
  <div id="app">
    <div class="page-content"><router-view /></div>
    <TabBar />
  </div>
</template>
<script setup>
import TabBar from '@/components/common/TabBar.vue'
</script>
<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  width: 100%;
  overflow-x: hidden;          /* 禁止水平滚动 */
  background: #f5f5f5;
}

#app {
  max-width: 480px;
  width: 100%;                 /* 确保宽度适应屏幕 */
  margin: 0 auto;
  background: #fff;
  min-height: 100vh;           /* 用 min-height 替代 height */
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;          /* 禁止内部溢出 */
}

.page-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  padding-bottom: 0;           /* 去掉 padding，让 flex 处理 */
  overflow-x: hidden;
}
</style>
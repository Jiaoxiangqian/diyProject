<template>
  <div class="tab-bar">
    <div v-for="tab in tabs" :key="tab.path" class="tab-item" :class="{ active: currentPath === tab.path }"
      @click="switchTab(tab.path)">
      <span class="tab-icon">{{ tab.icon }}</span>
      <span class="tab-label">{{ tab.label }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
const route = useRoute()
const router = useRouter()
const currentPath = computed(() => route.path)
const tabs = [
  { label: '首页', icon: '🏠', path: '/home' },
  { label: '商城', icon: '🛍️', path: '/shop' },
  { label: 'DIY', icon: '✨', path: '/diy' },
  { label: '论坛', icon: '💬', path: '/forum' },
  { label: '我的', icon: '👤', path: '/my' },
]
const switchTab = (path) => { if (currentPath.value !== path) router.push(path) }
</script>

<style scoped>
.tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 50px;
  background: #fff;
  display: flex;
  justify-content: space-around;
  align-items: center;
  border-top: 1px solid #eee;
  z-index: 999;
  /* 确保不被拉伸或挤压 */
  flex-shrink: 0;
  /* 确保宽度不超过视口 */
  max-width: 100vw;
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  opacity: 0.5;
  cursor: pointer;
}

.tab-item.active {
  opacity: 1;
}

.tab-icon {
  font-size: 18px;
}

.tab-label {
  font-size: 11px;
  color: #333;
}
</style>
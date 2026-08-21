<template>
  <div class="settings-page">
    <div class="header">
      <span class="back" @click="$router.back()">‹</span>
      <span class="title">设置</span>
    </div>

    <div class="menu-list">
      <div class="menu-item" @click="goChangePassword">
        <span class="icon">🔑</span>
        <span class="label">修改密码</span>
        <span class="arrow">›</span>
      </div>
      <div class="menu-item" @click="handleLogout">
        <span class="icon">🚪</span>
        <span class="label">退出登录</span>
        <span class="arrow">›</span>
      </div>
    </div>

    <div class="version">版本 1.0.0</div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goChangePassword = () => {
  // 跳转修改密码页面（后续实现）
  alert('修改密码功能开发中')
}

const handleLogout = () => {
  if (confirm('确定要退出登录吗？')) {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/my')
    // 刷新页面重置状态
    window.location.reload()
  }
}
</script>

<style scoped>
.settings-page { background: #f5f5f5; min-height: 100vh; }
.header {
  display: flex; align-items: center; padding: 16px; background: #fff;
  border-bottom: 1px solid #eee;
}
.back { font-size: 28px; cursor: pointer; padding: 0 8px; color: #333; }
.title { font-size: 18px; font-weight: 600; flex: 1; text-align: center; margin-right: 36px; }

.menu-list { background: #fff; margin: 20px 16px; border-radius: 16px; overflow: hidden; }
.menu-item {
  display: flex; align-items: center; padding: 16px 18px;
  border-bottom: 1px solid #f5f5f5; cursor: pointer;
}
.menu-item:last-child { border-bottom: none; }
.menu-item:active { background: #f8f8f8; }
.icon { font-size: 20px; margin-right: 14px; }
.label { flex: 1; font-size: 16px; color: #333; }
.arrow { color: #ccc; font-size: 20px; }

.version { text-align: center; color: #bbb; font-size: 13px; margin-top: 40px; }
</style>
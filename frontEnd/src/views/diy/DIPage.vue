<template>
  <div class="diy-page">
    <!-- ===== 顶部标题 ===== -->
    <div class="diy-header">
      <h1 class="title">✨ 开始您的手串设计之旅</h1>
      <p class="subtitle">选择您喜欢的设计方式</p>
    </div>

    <!-- ===== 三个入口卡片 ===== -->
    <div class="entry-grid">
      <!-- 1. 自由定制 -->
      <div class="entry-card" @click="goCustom">
        <div class="card-icon">🎨</div>
        <div class="card-title">自由定制</div>
        <div class="card-desc">
          从零开始，发挥您的创意，<br />自由选择材料形状和尺寸，<br />打造您最满意的手串
        </div>
      </div>

      <!-- 2. 设计广场 -->
      <div class="entry-card" @click="goSquare">
        <div class="card-icon">🏛️</div>
        <div class="card-title">设计广场</div>
        <div class="card-desc">
          汲取灵感，查看来自世界各地的珠宝设计，<br />选择一款作为您的蓝图
        </div>
      </div>

      <!-- 3. 我的设计 -->
      <div class="entry-card" @click="goMyDesigns">
        <div class="card-icon">💾</div>
        <div class="card-title">我的设计</div>
        <div class="card-desc">
          查看已保存的设计记录
        </div>
      </div>
    </div>

    <!-- ===== 服务协议提示 ===== -->
    <div class="agreement">
      <span>在开启手串设计前，建议您了解</span>
      <span class="link" @click="goAgreement">《DIY定制服务协议》</span>
      <span>的相关内容</span>
    </div>

    <!-- ===== 底部安全区 ===== -->
    <div class="bottom-safe"></div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

// ---------- 跳转 ----------
const goCustom = () => {
  // 跳转到设计编辑器
  router.push('/diy/editor')
}

const goSquare = () => {
  router.push('/diy/square')
}

const goMyDesigns = () => {
  router.push('/diy/my-designs')
}

const goAgreement = () => {
  // 弹出协议或跳转协议页面
  alert('《DIY定制服务协议》\n\n1. 用户设计作品归用户所有\n2. 平台有权展示公开的设计\n3. 请遵守相关法律法规')
}
</script>

<style scoped>
/* 样式保持不变，与之前一致 */
.diy-page {
  background: #f8f9fa;
  min-height: 100vh;
  padding: 20px 16px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.diy-header {
  text-align: center;
  margin: 10px 0 24px;
}
.title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 6px;
}
.subtitle {
  font-size: 16px;
  color: #888;
}
.entry-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
  width: 100%;
  max-width: 400px;
}
.entry-card {
  background: #ffffff;
  border-radius: 20px;
  padding: 20px 18px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border: 1px solid #f0f0f0;
}
.entry-card:active {
  transform: scale(0.97);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}
.card-icon {
  font-size: 32px;
  margin-bottom: 8px;
}
.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 6px;
}
.card-desc {
  font-size: 14px;
  color: #777;
  line-height: 1.5;
}
.agreement {
  margin-top: 30px;
  font-size: 13px;
  color: #999;
  text-align: center;
  line-height: 1.6;
}
.link {
  color: #7c3aed;
  font-weight: 500;
  cursor: pointer;
  text-decoration: underline;
  text-underline-offset: 2px;
}
.bottom-safe {
  height: 20px;
}
</style>
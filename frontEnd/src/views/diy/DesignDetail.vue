<template>
  <div class="design-detail">
    <!-- ===== 顶部导航 ===== -->
    <div class="detail-header">
      <span class="back" @click="goBack">‹</span>
      <span class="title">设计详情</span>
    </div>

    <!-- ===== 加载中 ===== -->
    <div v-if="loading" class="loading-state">加载中...</div>

    <!-- ===== 详情内容 ===== -->
    <div v-else-if="design.id" class="detail-content">
      <!-- 作者信息 -->
      <div class="author-section">
        <img :src="design.userAvatar || 'https://picsum.photos/seed/default/40/40'" class="author-avatar" />
        <span class="author-name">{{ design.userName || '未知用户' }}</span>
      </div>

      <!-- 封面图 -->
      <img :src="design.coverImage || 'https://picsum.photos/seed/default/600/400'" class="detail-cover" />

      <!-- 设计信息 -->
      <div class="design-info">
        <h2 class="design-name">{{ design.name }}</h2>
        <div class="design-meta">
          <span>❤️ {{ design.likeCount || 0 }}</span>
          <span>👁️ {{ design.viewCount || 0 }}</span>
          <span class="design-status" :class="design.isPublic === 1 ? 'public' : 'private'">
            {{ design.isPublic === 1 ? '公开' : '私有' }}
          </span>
        </div>
        <div class="design-time">创建于 {{ formatTime(design.createTime) }}</div>
      </div>

      <!-- 设计配置（JSON 展示） -->
      <div class="config-section" v-if="design.config">
        <div class="section-title">设计配置</div>
        <pre class="config-json">{{ formatJSON(design.config) }}</pre>
      </div>

      <!-- 操作按钮（仅作者可见） -->
      <div class="action-section" v-if="isOwner">
        <button class="btn-edit" @click="editDesign">编辑</button>
        <button class="btn-delete" @click="deleteDesign">删除</button>
      </div>
    </div>

    <!-- ===== 不存在 ===== -->
    <div v-else class="empty-state">
      <span class="empty-icon">📋</span>
      <span>设计不存在</span>
      <button class="back-btn" @click="goBack">返回</button>
    </div>

    <div class="bottom-safe"></div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getDiyDetail, deleteDiy } from '@/api'

const router = useRouter()
const route = useRoute()

// ---------- 数据 ----------
const loading = ref(true)
const design = ref({})

// ---------- 判断是否为作者 ----------
const isOwner = computed(() => {
  // 从 localStorage 获取当前用户ID
  const userInfo = localStorage.getItem('userInfo')
  if (!userInfo) return false
  try {
    const user = JSON.parse(userInfo)
    return user.id === design.value.userId
  } catch {
    return false
  }
})

// ---------- 加载详情 ----------
const loadDetail = async () => {
  const id = route.params.id
  if (!id) {
    router.back()
    return
  }

  loading.value = true
  try {
    const data = await getDiyDetail(id)
    design.value = data || {}
  } catch (error) {
    console.error('加载详情失败:', error)
    design.value = {}
  } finally {
    loading.value = false
  }
}

// ---------- 操作 ----------
const goBack = () => router.back()
const editDesign = () => {
  router.push(`/diy/editor?id=${design.value.id}`)
}
const deleteDesign = async () => {
  if (!confirm('确定要删除该设计吗？')) return
  try {
    await deleteDiy(design.value.id)
    alert('删除成功')
    router.back()
  } catch (error) {
    alert('删除失败：' + error.message)
  }
}

// ---------- 辅助 ----------
const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
}
const formatJSON = (json) => {
  try {
    return JSON.stringify(JSON.parse(json), null, 2)
  } catch {
    return json
  }
}

// ---------- 生命周期 ----------
onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.design-detail {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 80px;
}

.detail-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #eee;
  position: sticky;
  top: 0;
  z-index: 10;
}
.detail-header .back {
  font-size: 28px;
  cursor: pointer;
  color: #333;
  padding: 0 4px;
}
.detail-header .title {
  flex: 1;
  text-align: center;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-right: 32px;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #999;
  gap: 12px;
}
.empty-icon {
  font-size: 48px;
}
.back-btn {
  padding: 8px 32px;
  border: none;
  border-radius: 20px;
  background: #7c3aed;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
}

.detail-content {
  padding: 12px;
}

.author-section {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  background: #fff;
  border-radius: 12px 12px 0 0;
  padding: 12px 16px;
}
.author-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}
.author-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.detail-cover {
  width: 100%;
  max-height: 400px;
  object-fit: cover;
  background: #fff;
}

.design-info {
  background: #fff;
  padding: 16px;
  border-radius: 0 0 12px 12px;
  margin-bottom: 12px;
}
.design-name {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 8px;
}
.design-meta {
  display: flex;
  gap: 16px;
  font-size: 14px;
  color: #999;
}
.design-status.public {
  color: #22c55e;
}
.design-status.private {
  color: #999;
}
.design-time {
  font-size: 13px;
  color: #ccc;
  margin-top: 8px;
}

.config-section {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
}
.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 8px;
}
.config-json {
  background: #f8f9fa;
  padding: 12px;
  border-radius: 8px;
  font-size: 12px;
  color: #333;
  overflow-x: auto;
  white-space: pre-wrap;
  word-break: break-all;
}

.action-section {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding: 12px 0;
}
.btn-edit,
.btn-delete {
  padding: 8px 24px;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
}
.btn-edit {
  background: #7c3aed;
  color: #fff;
}
.btn-delete {
  background: #fee2e2;
  color: #ef4444;
}
.btn-edit:active,
.btn-delete:active {
  opacity: 0.7;
}
.bottom-safe {
  height: 20px;
}
</style>
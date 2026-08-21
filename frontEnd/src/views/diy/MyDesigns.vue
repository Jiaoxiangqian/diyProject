<template>
  <div class="my-designs">
    <!-- ===== 顶部导航 ===== -->
    <div class="designs-header">
      <span class="back" @click="goBack">‹</span>
      <span class="title">我的设计</span>
    </div>

    <!-- ===== 列表 ===== -->
    <div class="design-list">
      <!-- 加载中 -->
      <div v-if="loading" class="loading-state">加载中...</div>

      <!-- 空状态 -->
      <div v-else-if="list.length === 0" class="empty-state">
        <span class="empty-icon">💎</span>
        <span>还没有设计作品</span>
        <button class="go-create-btn" @click="goCreate">去创作</button>
      </div>

      <!-- 卡片网格 -->
      <div v-else class="design-grid">
        <div v-for="item in list" :key="item.id" class="design-card" @click="goDetail(item.id)">
          <img :src="item.coverImage || 'https://picsum.photos/seed/default/300/300'" :alt="item.name" class="design-cover" />
          <div class="design-info">
            <div class="design-name">{{ item.name }}</div>
            <div class="design-meta">
              <span class="design-status" :class="item.isPublic === 1 ? 'public' : 'private'">
                {{ item.isPublic === 1 ? '公开' : '私有' }}
              </span>
              <span class="design-stats">❤️ {{ item.likeCount || 0 }}</span>
            </div>
            <div class="design-time">{{ formatTime(item.createTime) }}</div>
          </div>
          <div class="design-actions">
            <span class="action-btn" @click.stop="togglePublic(item.id, item.isPublic)">
              {{ item.isPublic === 1 ? '设为私有' : '公开' }}
            </span>
            <span class="action-btn delete" @click.stop="deleteDesign(item.id)">删除</span>
          </div>
        </div>
      </div>

      <!-- 加载更多 -->
      <div v-if="hasMore" class="load-more" @click="loadMore">加载更多</div>
      <div v-else-if="list.length > 0" class="load-end">— 已加载全部 —</div>
    </div>

    <!-- 底部安全区 -->
    <div class="bottom-safe"></div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyDiyList, deleteDiy, togglePublic as apiTogglePublic } from '@/api'   // 重命名导入

const router = useRouter()

// ---------- 数据 ----------
const loading = ref(false)
const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ---------- 计算属性 ----------
const hasMore = computed(() => {
  return list.value.length < total.value
})

// ---------- 加载数据 ----------
const loadData = async (reset = true) => {
  if (reset) {
    page.value = 1
    list.value = []
  }
  if (loading.value) return
  loading.value = true

  try {
    const data = await getMyDiyList({
      page: page.value,
      size: size.value,
    })
    if (reset) {
      list.value = data.list || []
    } else {
      list.value = [...list.value, ...(data.list || [])]
    }
    total.value = data.total || 0
  } catch (error) {
    console.error('加载失败:', error)
    if (reset) list.value = []
  } finally {
    loading.value = false
  }
}

// ---------- 加载更多 ----------
const loadMore = () => {
  page.value += 1
  loadData(false)
}

// ---------- 切换公开状态 ----------
const togglePublic = async (id, current) => {
  try {
    await apiTogglePublic(id)   // 使用重命名后的函数
    // 更新本地数据
    const item = list.value.find(i => i.id === id)
    if (item) {
      item.isPublic = current === 1 ? 0 : 1
    }
  } catch (error) {
    console.error('切换失败:', error)
    alert('切换失败：' + error.message)
  }
}

// ---------- 删除设计 ----------
const deleteDesign = async (id) => {
  if (!confirm('确定要删除该设计吗？')) return
  try {
    await deleteDiy(id)
    list.value = list.value.filter(i => i.id !== id)
    total.value -= 1
  } catch (error) {
    console.error('删除失败:', error)
    alert('删除失败：' + error.message)
  }
}

// ---------- 跳转 ----------
const goBack = () => router.back()
const goCreate = () => router.push('/diy/editor')
const goDetail = (id) => router.push(`/diy/detail/${id}`)

// ---------- 时间格式化 ----------
const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
}

// ---------- 生命周期 ----------
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 样式保持不变，与之前一致 */
.my-designs {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 80px;
}
.designs-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #eee;
  position: sticky;
  top: 0;
  z-index: 10;
}
.designs-header .back {
  font-size: 28px;
  cursor: pointer;
  color: #333;
  padding: 0 4px;
}
.designs-header .title {
  flex: 1;
  text-align: center;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-right: 32px;
}
.design-list {
  padding: 12px;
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
.go-create-btn {
  padding: 8px 32px;
  border: none;
  border-radius: 20px;
  background: #7c3aed;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
}
.design-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.design-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
}
.design-cover {
  width: 100%;
  aspect-ratio: 1/1;
  object-fit: cover;
  background: #f0f0f0;
}
.design-info {
  padding: 10px 12px;
}
.design-name {
  font-size: 14px;
  font-weight: 500;
  color: #1a1a2e;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.design-meta {
  display: flex;
  gap: 8px;
  font-size: 12px;
  color: #999;
}
.design-status.public {
  color: #22c55e;
}
.design-status.private {
  color: #999;
}
.design-time {
  font-size: 11px;
  color: #ccc;
  margin-top: 4px;
}
.design-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 6px 12px 12px;
  border-top: 1px solid #f5f5f5;
}
.action-btn {
  font-size: 12px;
  color: #7c3aed;
  cursor: pointer;
}
.action-btn.delete {
  color: #ef4444;
}
.action-btn:active {
  opacity: 0.6;
}
.load-more,
.load-end {
  text-align: center;
  padding: 16px 0;
  font-size: 14px;
  color: #999;
}
.load-more {
  color: #7c3aed;
  cursor: pointer;
}
.bottom-safe {
  height: 20px;
}
</style>
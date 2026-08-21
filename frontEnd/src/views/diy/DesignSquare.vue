<template>
  <div class="design-square">
    <!-- ===== 顶部导航 ===== -->
    <div class="square-header">
      <span class="back" @click="goBack">‹</span>
      <span class="title">设计广场</span>
    </div>

    <!-- ===== 列表 ===== -->
    <div class="square-list">
      <!-- 加载中 -->
      <div v-if="loading" class="loading-state">加载中...</div>

      <!-- 空状态 -->
      <div v-else-if="list.length === 0" class="empty-state">
        <span class="empty-icon">🏛️</span>
        <span>暂无公开设计</span>
      </div>

      <!-- 瀑布流 -->
      <div v-else class="square-grid">
        <div v-for="item in list" :key="item.id" class="square-card" @click="goDetail(item.id)">
          <img :src="item.coverImage || 'https://picsum.photos/seed/default/300/300'" :alt="item.name" class="square-cover" />
          <div class="square-info">
            <div class="square-name">{{ item.name }}</div>
            <div class="square-meta">
              <span>❤️ {{ item.likeCount || 0 }}</span>
              <span>👁️ {{ item.viewCount || 0 }}</span>
            </div>
            <div class="square-time">{{ formatTime(item.createTime) }}</div>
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
import { getDiySquare } from '@/api'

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
    const data = await getDiySquare({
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

// ---------- 跳转 ----------
const goBack = () => router.back()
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
.design-square {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 80px;
}

.square-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #eee;
  position: sticky;
  top: 0;
  z-index: 10;
}
.square-header .back {
  font-size: 28px;
  cursor: pointer;
  color: #333;
  padding: 0 4px;
}
.square-header .title {
  flex: 1;
  text-align: center;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-right: 32px;
}

.square-list {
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

.square-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.square-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
}
.square-cover {
  width: 100%;
  aspect-ratio: 1/1;
  object-fit: cover;
  background: #f0f0f0;
}
.square-info {
  padding: 10px 12px;
}
.square-name {
  font-size: 14px;
  font-weight: 500;
  color: #1a1a2e;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.square-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #999;
}
.square-time {
  font-size: 11px;
  color: #ccc;
  margin-top: 4px;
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
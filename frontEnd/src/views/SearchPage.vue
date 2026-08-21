<template>
  <div class="search-page">
    <!-- ===== 顶部搜索栏 ===== -->
    <div class="search-header">
      <span class="back" @click="goBack">‹</span>
      <div class="search-input-wrapper">
        <span class="search-icon">🔍</span>
        <input
          ref="inputRef"
          v-model="keyword"
          type="text"
          placeholder="搜索水晶、手串..."
          class="search-input"
          @input="onInput"
          @keyup.enter="doSearch"
        />
      </div>
      <span class="search-btn" @click="doSearch">搜索</span>
    </div>

    <!-- ===== 搜索历史 ===== -->
    <div v-if="!keyword && historyList.length > 0" class="history-section">
      <div class="history-header">
        <span class="history-title">搜索历史</span>
        <span class="history-clear" @click="clearHistory">清空</span>
      </div>
      <div class="history-tags">
        <span v-for="(item, idx) in historyList" :key="idx" class="history-tag" @click="clickHistory(item)">
          {{ item }}
        </span>
      </div>
    </div>

    <!-- ===== 搜索结果 ===== -->
    <div v-else-if="keyword" class="result-section">
      <!-- 加载中 -->
      <div v-if="loading" class="result-status">搜索中...</div>
      <!-- 无结果 -->
      <div v-else-if="resultList.length === 0" class="result-status">
        <span class="empty-icon">🔍</span>
        <span>未找到 "{{ keyword }}" 相关商品</span>
      </div>
      <!-- 结果列表 -->
      <div v-else class="result-grid">
        <div
          v-for="item in resultList"
          :key="item.id"
          class="result-card"
          @click="goDetail(item.id)"
        >
          <img :src="item.mainImage || 'https://picsum.photos/seed/default/200/200'" :alt="item.name" class="result-img" />
          <div class="result-info">
            <div class="result-name">{{ item.name }}</div>
            <div class="result-price">¥{{ item.price }}</div>
            <div class="result-sales">已售 {{ item.sales || 0 }} 件</div>
          </div>
        </div>
      </div>
    </div>

    <!-- ===== 热门搜索（无关键词时显示） ===== -->
    <div v-if="!keyword" class="hot-section">
      <div class="hot-title">🔥 热门搜索</div>
      <div class="hot-tags">
        <span v-for="item in hotList" :key="item" class="hot-tag" @click="clickHot(item)">
          {{ item }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { searchGoods } from '@/api'

const router = useRouter()

// ---------- 数据 ----------
const keyword = ref('')
const loading = ref(false)
const resultList = ref([])
const inputRef = ref(null)

// ---------- 搜索历史（存储到 localStorage） ----------
const historyList = ref([])
const HISTORY_KEY = 'search_history'
const MAX_HISTORY = 10

// ---------- 热门搜索（静态数据） ----------
const hotList = ref(['紫水晶', '粉水晶', '黄水晶', '黑曜石', '手串', 'DIY'])

// ---------- 加载搜索历史 ----------
const loadHistory = () => {
  try {
    const data = localStorage.getItem(HISTORY_KEY)
    historyList.value = data ? JSON.parse(data) : []
  } catch {
    historyList.value = []
  }
}

// ---------- 保存搜索历史 ----------
const saveHistory = (word) => {
  if (!word || !word.trim()) return
  const trimmed = word.trim()
  // 去重
  let list = historyList.value.filter(item => item !== trimmed)
  // 插入到最前面
  list.unshift(trimmed)
  // 限制数量
  if (list.length > MAX_HISTORY) {
    list = list.slice(0, MAX_HISTORY)
  }
  historyList.value = list
  localStorage.setItem(HISTORY_KEY, JSON.stringify(list))
}

// ---------- 清空搜索历史 ----------
const clearHistory = () => {
  if (confirm('确定清空搜索历史吗？')) {
    historyList.value = []
    localStorage.removeItem(HISTORY_KEY)
  }
}

// ---------- 执行搜索 ----------
const doSearch = async () => {
  const word = keyword.value.trim()
  if (!word) return

  // 保存到历史
  saveHistory(word)

  loading.value = true
  try {
    const data = await searchGoods(word)
    resultList.value = data || []
  } catch (error) {
    console.error('搜索失败:', error)
    resultList.value = []
  } finally {
    loading.value = false
  }
}

// ---------- 输入防抖（输入时自动搜索） ----------
let debounceTimer = null
const onInput = () => {
  if (debounceTimer) clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    if (keyword.value.trim()) {
      doSearch()
    } else {
      resultList.value = []
    }
  }, 300)
}

// ---------- 点击历史记录 ----------
const clickHistory = (word) => {
  keyword.value = word
  doSearch()
}

// ---------- 点击热门搜索 ----------
const clickHot = (word) => {
  keyword.value = word
  doSearch()
}

// ---------- 跳转商品详情 ----------
const goDetail = (id) => {
  console.log('跳转商品详情:', id)
  router.push(`/goods/${id}`)
}

// ---------- 返回 ----------
const goBack = () => {
  router.back()
}

// ---------- 生命周期 ----------
onMounted(() => {
  loadHistory()
  // 自动聚焦输入框
  nextTick(() => {
    inputRef.value?.focus()
  })
})
</script>

<style scoped>
.search-page {
  background: #f8f9fa;
  min-height: 100vh;
  padding: 0 16px 20px;
}

/* ===== 顶部搜索栏 ===== */
.search-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  background: #f8f9fa;
  position: sticky;
  top: 0;
  z-index: 10;
}
.back {
  font-size: 28px;
  cursor: pointer;
  padding: 0 4px;
  color: #333;
}
.search-input-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  border-radius: 20px;
  padding: 8px 14px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}
.search-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 15px;
  background: transparent;
}
.search-input::placeholder {
  color: #bbb;
}
.search-btn {
  color: #7c3aed;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  padding: 4px 8px;
}
.search-btn:active {
  opacity: 0.6;
}

/* ===== 历史 / 热门 ===== */
.history-section,
.hot-section {
  margin-top: 20px;
}
.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.history-title,
.hot-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}
.history-clear {
  font-size: 13px;
  color: #999;
  cursor: pointer;
}
.history-tags,
.hot-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.history-tag,
.hot-tag {
  padding: 6px 16px;
  border-radius: 20px;
  background: #f1f3f5;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}
.history-tag:active,
.hot-tag:active {
  background: #e5e7eb;
}

/* ===== 搜索结果 ===== */
.result-section {
  margin-top: 16px;
}
.result-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #999;
  font-size: 14px;
}
.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
}
.result-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.result-card {
  display: flex;
  gap: 14px;
  background: #fff;
  border-radius: 12px;
  padding: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: transform 0.15s;
}
.result-card:active {
  transform: scale(0.98);
}
.result-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
  background: #f0f0f0;
}
.result-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.result-name {
  font-size: 15px;
  font-weight: 500;
  color: #1a1a2e;
  line-height: 1.4;
}
.result-price {
  font-size: 18px;
  font-weight: 700;
  color: #e11d48;
}
.result-price::before {
  content: '¥';
  font-size: 13px;
  font-weight: 400;
}
.result-sales {
  font-size: 12px;
  color: #999;
}
</style>
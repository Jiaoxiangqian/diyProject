<template>
  <div class="shop-page">
    <!-- ===== 顶部搜索/标题栏 ===== -->
    <div class="shop-header">
      <span class="title">✨ 水晶商城</span>
      <div class="header-actions">
        <span class="search-icon" @click="handleSearch">🔍</span>
        <CartBadge class="cart-icon" />
      </div>
    </div>

    <!-- ===== 横向滚动分类 ===== -->
    <div class="category-scroll">
      <div
        v-for="cat in categories"
        :key="cat.id"
        class="category-item"
        :class="{ active: currentCategoryId === cat.id }"
        @click="switchCategory(cat.id)"
      >
        {{ cat.name }}
      </div>
    </div>

    <!-- ===== 商品双列列表 ===== -->
    <div class="goods-grid">
      <!-- 加载中 -->
      <div v-if="loading" class="loading">加载中...</div>
      <!-- 空状态 -->
      <div v-else-if="goodsList.length === 0" class="empty">暂无商品</div>
      <!-- 商品列表 -->
      <div
        v-else
        v-for="item in goodsList"
        :key="item.id"
        class="goods-card"
        @click="goDetail(item.id)"
      >
        <div class="goods-img-wrapper">
          <img :src="item.mainImage || 'https://picsum.photos/seed/default/400/400'" :alt="item.name" class="goods-img" />
          <span v-if="item.tag" class="goods-tag">{{ item.tag }}</span>
        </div>
        <div class="goods-info">
          <div class="goods-name">{{ item.name }}</div>
          <div class="goods-price-row">
            <span class="goods-price">￥{{ item.price }}</span>
            <span class="goods-sales">{{ item.sales || 0 }}件</span>
          </div>
        </div>
      </div>
    </div>

    <!-- ===== 底部占位（防Tab遮挡） ===== -->
    <div class="bottom-safe"></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/api/request'   // 引入 axios 实例
import { useRouter } from 'vue-router'
import CartBadge from '@/components/common/CartBadge.vue'

const router = useRouter()

// ---------- 数据 ----------
const categories = ref([])            // 分类列表
const goodsList = ref([])             // 商品列表
const currentCategoryId = ref(0)      // 当前选中的分类ID，0表示"全部"
const loading = ref(false)            // 加载状态


// ---------- 加载分类 ----------
const loadCategories = async () => {
  try {
    const data = await request({
      url: '/api/goods/categories',
      method: 'GET',
    })
    // 后端返回 data 是分类数组
    categories.value = data || []
    // 如果接口返回的分类包含"全部"，我们手动在第一个加一个"全部"
    // 但数据库里已经有"全部"分类，直接使用即可
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

// ---------- 加载商品 ----------
const loadGoods = async (categoryId) => {
  loading.value = true
  try {
    const params = categoryId && categoryId > 0 ? { categoryId } : {}
    const data = await request({
      url: '/api/goods/list',
      method: 'GET',
      params,
    })
    goodsList.value = data || []
  } catch (error) {
    console.error('加载商品失败:', error)
    goodsList.value = []
  } finally {
    loading.value = false
  }
}

// ---------- 切换分类 ----------
const switchCategory = (categoryId) => {
  currentCategoryId.value = categoryId
  loadGoods(categoryId)
}

// ---------- 跳转详情 ----------
const goDetail = (id) => {
  console.log('跳转商品详情:', id)
  router.push(`/goods/${id}`)
}

const handleSearch = () => {
  router.push('/search')
}
const goCart = () => {
  router.push('/cart')
}

// ---------- 生命周期 ----------
onMounted(() => {
  // 并行加载分类和商品
  Promise.all([
    loadCategories(),
    loadGoods(0),  // 0 表示加载全部
  ])
})
</script>

<style scoped>
.shop-page {
  background: #f8f9fa;
  min-height: 100vh;
  padding: 0 12px 20px;
}

/* ===== 顶部栏 ===== */
.shop-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0 12px;
  background: #f8f9fa;
  position: sticky;
  top: 0;
  z-index: 10;
}
.title {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a2e;
}
.header-actions {
  display: flex;
  gap: 16px;
  align-items: center;
}
.header-actions .search-icon {
  font-size: 22px;
  cursor: pointer;
}
.header-actions .cart-icon {
  font-size: 22px;
  cursor: pointer;
}

/* ===== 分类滚动条 ===== */
.category-scroll {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding: 8px 0 16px;
  scrollbar-width: none;
  white-space: nowrap;
  -webkit-overflow-scrolling: touch;
}
.category-scroll::-webkit-scrollbar {
  display: none;
}

.category-item {
  flex-shrink: 0;
  padding: 6px 16px;
  border-radius: 20px;
  background: #f1f3f5;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.25s ease;
  border: 1px solid transparent;
}
.category-item.active {
  background: #7c3aed;
  color: #fff;
  font-weight: 600;
  border-color: #7c3aed;
  box-shadow: 0 4px 12px rgba(124, 58, 237, 0.25);
}
.category-item:active {
  transform: scale(0.94);
}

/* ===== 商品网格 ===== */
.goods-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.goods-card {
  background: #ffffff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.2s ease;
}
.goods-card:active {
  transform: scale(0.97);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.goods-img-wrapper {
  position: relative;
  width: 100%;
  padding-top: 100%;
  background: #f0f0f0;
  overflow: hidden;
}
.goods-img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.goods-tag {
  position: absolute;
  top: 8px;
  left: 8px;
  background: #ef4444;
  color: #fff;
  font-size: 10px;
  padding: 2px 10px;
  border-radius: 12px;
  font-weight: 600;
}

.goods-info {
  padding: 10px 12px 14px;
}
.goods-name {
  font-size: 14px;
  font-weight: 500;
  color: #1a1a2e;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  margin-bottom: 6px;
}
.goods-price-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}
.goods-price {
  font-size: 18px;
  font-weight: 700;
  color: #e11d48;
}
.goods-price::before {
  content: '¥';
  font-size: 12px;
  font-weight: 400;
}
.goods-sales {
  font-size: 11px;
  color: #999;
}

.loading,
.empty {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 0;
  color: #999;
  font-size: 14px;
}

.bottom-safe {
  height: 80px;
}
</style>
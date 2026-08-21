<template>
  <div class="home-page">
    <!-- ===== 顶部搜索栏 ===== -->
    <div class="home-header">
      <span class="logo">💎 水晶物语</span>
      <div class="search-box" @click="handleSearch">
        <span class="search-icon">🔍</span>
        <span class="search-placeholder">搜索水晶、手串...</span>
      </div>
    </div>

    <!-- ===== 轮播图 ===== -->
    <div class="banner-wrapper" v-if="bannerList.length > 0">
      <swiper :modules="[Autoplay, Pagination]" :slides-per-view="1"
        :autoplay="{ delay: 3000, disableOnInteraction: false }" :pagination="{ clickable: true }" :loop="true"
        class="banner-swiper">
        <swiper-slide v-for="(banner, idx) in bannerList" :key="idx">
          <img :src="banner.image" :alt="banner.title || '轮播图'" class="banner-img"
            @click="goBannerLink(banner.linkUrl)" />
        </swiper-slide>
      </swiper>
    </div>

    <!-- ===== 热门视频（横向滚动） ===== -->
    <div class="section-header">
      <span class="section-title">🔥 热门视频</span>
      <span class="section-more" @click="goMore('video')">查看更多 ›</span>
    </div>
    <div class="video-scroll">
      <div v-for="item in hotVideos" :key="item.id" class="video-card" @click="goVideo(item.id)">
        <img :src="item.cover" :alt="item.title" class="video-cover" />
        <div class="video-title">{{ item.title }}</div>
      </div>
    </div>

    <!-- ===== 排行榜 ===== -->
    <div class="section-header">
      <span class="section-title">🏆 排行榜</span>
      <span class="section-more" @click="goMore('rank')">查看更多 ›</span>
    </div>
    <div class="rank-wrapper">
      <!-- Tab切换 -->
      <div class="rank-tabs">
        <span v-for="tab in rankTabs" :key="tab.key" class="rank-tab" :class="{ active: currentRankTab === tab.key }"
          @click="switchRankTab(tab.key)">
          {{ tab.label }}
        </span>
      </div>
      <!-- 排行榜列表 -->
      <div class="rank-list">
        <div v-for="(item, idx) in currentRankList" :key="item.id" class="rank-item" @click="goRankDetail(item.id)">
          <span class="rank-num" :class="getRankClass(idx)">{{ idx + 1 }}</span>
          <img :src="item.mainImage || 'https://picsum.photos/seed/default/60/60'" :alt="item.name" class="rank-img" />
          <span class="rank-name">{{ item.name }}</span>
          <span class="rank-value">
            {{ currentRankTab === 'heat' ? '热度 ' + (item.heat || 0) : '销量 ' + (item.sales || 0) }}
          </span>
        </div>
        <div v-if="currentRankList.length === 0" class="rank-empty">暂无排行数据</div>
      </div>
    </div>

    <!-- ===== 百科入口 ===== -->
    <div class="section-header">
      <span class="section-title">📖 百科</span>
      <span class="section-more" @click="goMore('wiki')">查看更多 ›</span>
    </div>
    <div class="wiki-grid">
      <div v-for="item in wikiList" :key="item.id" class="wiki-item" @click="goWiki(item.type)">
        <span class="wiki-icon">{{ item.icon || '📄' }}</span>
        <span class="wiki-label">{{ item.name }}</span>
      </div>
    </div>

    <!-- ===== 灵感发现 ===== -->
    <div class="section-header">
      <span class="section-title">💡 灵感发现</span>
      <span class="section-more" @click="goMore('inspire')">查看更多 ›</span>
    </div>
    <div class="inspire-scroll">
      <div v-for="item in inspires" :key="item.id" class="inspire-card" @click="goInspire(item.id)">
        <img :src="item.image" :alt="item.title" class="inspire-img" />
        <div class="inspire-title">{{ item.title }}</div>
      </div>
    </div>

    <!-- ===== 底部安全区 ===== -->
    <div class="bottom-safe"></div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Swiper, SwiperSlide } from 'swiper/vue'
import { Autoplay, Pagination } from 'swiper/modules'
import request from '@/api/request'   // 引入 axios 实例
import 'swiper/css'
import 'swiper/css/autoplay'
import 'swiper/css/pagination'
import { useRouter } from 'vue-router'
const router = useRouter()

// ---------- 数据 ----------
const bannerList = ref([])          // 轮播图列表
const wikiList = ref([])            // 百科列表
const loading = ref(false)          // 加载状态

// ---------- 排行榜数据 ----------
const rankTabs = ref([
  { key: 'heat', label: '热度排行' },
  { key: 'sales', label: '销量排行' },
])
const currentRankTab = ref('heat')
const rankHeatData = ref([])        // 热度排行数据
const rankSalesData = ref([])       // 销量排行数据

// 当前显示的排行榜列表（根据 tab 切换）
const currentRankList = computed(() => {
  return currentRankTab.value === 'heat' ? rankHeatData.value : rankSalesData.value
})

// ---------- 热门视频（暂时保留静态数据，后续可扩展） ----------
const hotVideos = ref([
  { id: 1, cover: 'https://picsum.photos/seed/vid1/200/280', title: '是谁开启了夏日的乐曲...' },
  { id: 2, cover: 'https://picsum.photos/seed/vid2/200/280', title: '五彩缤纷的水晶世界' },
  { id: 3, cover: 'https://picsum.photos/seed/vid3/200/280', title: '阿巴!阿巴阿巴!' },
  { id: 4, cover: 'https://picsum.photos/seed/vid4/200/280', title: '水晶手串搭配技巧' },
])

// ---------- 灵感发现（暂时保留静态数据，后续可扩展） ----------
const inspires = ref([
  { id: 1, image: 'https://picsum.photos/seed/inspire1/200/200', title: '紫水晶的8种搭配' },
  { id: 2, image: 'https://picsum.photos/seed/inspire2/200/200', title: '黄水晶能量解读' },
  { id: 3, image: 'https://picsum.photos/seed/inspire3/200/200', title: '粉水晶与爱情' },
  { id: 4, image: 'https://picsum.photos/seed/inspire4/200/200', title: '黑曜石守护之力' },
])

// ---------- API 调用 ----------
// 加载轮播图
const loadBanners = async () => {
  try {
    const data = await request({
      url: '/api/banner/list',
      method: 'GET',
    })
    bannerList.value = data || []
  } catch (error) {
    console.error('加载轮播图失败:', error)
    bannerList.value = []
  }
}

// 加载百科列表
const loadWiki = async () => {
  try {
    const data = await request({
      url: '/api/wiki/list',
      method: 'GET',
    })
    wikiList.value = data || []
  } catch (error) {
    console.error('加载百科失败:', error)
    wikiList.value = []
  }
}

// 加载排行榜（热度 & 销量）
const loadRank = async () => {
  try {
    // 并行请求热度排行和销量排行
    const [heatRes, salesRes] = await Promise.all([
      request({ url: '/api/goods/rank?type=heat', method: 'GET' }),
      request({ url: '/api/goods/rank?type=sales', method: 'GET' }),
    ])
    rankHeatData.value = heatRes || []
    rankSalesData.value = salesRes || []
  } catch (error) {
    console.error('加载排行榜失败:', error)
    rankHeatData.value = []
    rankSalesData.value = []
  }
}

// ---------- 排行榜辅助方法 ----------
const getRankClass = (idx) => {
  if (idx === 0) return 'gold'
  if (idx === 1) return 'silver'
  if (idx === 2) return 'bronze'
  return ''
}

const switchRankTab = (key) => {
  currentRankTab.value = key
}

// ---------- 事件 ----------
const handleSearch = () => { router.push('/search') }
const goMore = (type) => console.log('查看更多:', type)
const goVideo = (id) => console.log('播放视频:', id)
const goRankDetail = (id) => { router.push(`/goods/${id}`) }
const goWiki = (type) => console.log('百科入口:', type)
const goInspire = (id) => console.log('灵感详情:', id)
const goBannerLink = (linkUrl) => {
  if (linkUrl) {
    // 如果是内部路径，使用 router.push；如果是外部链接，用 window.open
    console.log('跳转轮播图链接:', linkUrl)
  }
}

// ---------- 生命周期 ----------
onMounted(() => {
  // 并行加载所有数据
  Promise.all([
    loadBanners(),
    loadWiki(),
    loadRank(),
  ])
})
</script>

<style scoped>
.home-page {
  background: #f8f9fa;
  min-height: 100vh;
  padding: 0 12px 20px;
}

/* ===== 顶部搜索栏 ===== */
.home-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 0 12px;
  background: #f8f9fa;
  position: sticky;
  top: 0;
  z-index: 10;
}

.logo {
  font-size: 18px;
  font-weight: 700;
  color: #7c3aed;
  white-space: nowrap;
}

.search-box {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  border-radius: 20px;
  padding: 8px 14px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
}

.search-icon {
  font-size: 16px;
}

.search-placeholder {
  font-size: 14px;
  color: #aaa;
}

/* ===== 轮播图 ===== */
.banner-wrapper {
  margin: 0 -12px 16px;
  border-radius: 0 0 16px 16px;
  overflow: hidden;
}

.banner-swiper {
  width: 100%;
  height: 150px;
}

.banner-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  cursor: pointer;
}

:deep(.swiper-pagination-bullet) {
  background: rgba(255, 255, 255, 0.6);
}

:deep(.swiper-pagination-bullet-active) {
  background: #7c3aed;
}

/* ===== 区块标题 ===== */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 18px 0 10px;
}

.section-title {
  font-size: 17px;
  font-weight: 700;
  color: #1a1a2e;
}

.section-more {
  font-size: 13px;
  color: #999;
  cursor: pointer;
}

/* ===== 热门视频横向滚动 ===== */
.video-scroll {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 4px;
  scrollbar-width: none;
}

.video-scroll::-webkit-scrollbar {
  display: none;
}

.video-card {
  flex-shrink: 0;
  width: 120px;
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.video-cover {
  width: 100%;
  height: 160px;
  object-fit: cover;
}

.video-title {
  font-size: 12px;
  color: #333;
  padding: 6px 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* ===== 排行榜 ===== */
.rank-wrapper {
  background: #fff;
  border-radius: 16px;
  padding: 12px 14px 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.rank-tabs {
  display: flex;
  gap: 16px;
  margin-bottom: 10px;
}

.rank-tab {
  font-size: 14px;
  color: #888;
  cursor: pointer;
  padding: 4px 0;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}

.rank-tab.active {
  color: #7c3aed;
  font-weight: 600;
  border-bottom-color: #7c3aed;
}

.rank-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 6px 8px;
  border-radius: 10px;
  transition: background 0.15s;
}

.rank-item:active {
  background: #f5f3ff;
}

.rank-num {
  width: 24px;
  font-size: 14px;
  font-weight: 700;
  color: #bbb;
  text-align: center;
}

.rank-num.gold {
  color: #f59e0b;
}

.rank-num.silver {
  color: #94a3b8;
}

.rank-num.bronze {
  color: #d97706;
}

.rank-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.rank-name {
  flex: 1;
  font-size: 14px;
  color: #333;
}

.rank-value {
  font-size: 12px;
  color: #999;
}

.rank-empty {
  text-align: center;
  padding: 20px 0;
  color: #999;
  font-size: 14px;
}

/* ===== 百科入口网格 ===== */
.wiki-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
  background: #fff;
  border-radius: 16px;
  padding: 14px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.wiki-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  padding: 4px 0;
}

.wiki-icon {
  font-size: 24px;
}

.wiki-label {
  font-size: 12px;
  color: #666;
}

/* ===== 灵感发现横向滚动 ===== */
.inspire-scroll {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 4px;
  scrollbar-width: none;
}

.inspire-scroll::-webkit-scrollbar {
  display: none;
}

.inspire-card {
  flex-shrink: 0;
  width: 140px;
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.inspire-img {
  width: 100%;
  height: 140px;
  object-fit: cover;
}

.inspire-title {
  font-size: 12px;
  color: #333;
  padding: 8px 10px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.bottom-safe {
  height: 80px;
}
</style>
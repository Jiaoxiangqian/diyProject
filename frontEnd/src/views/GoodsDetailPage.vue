<template>
    <div class="detail-page">
        <!-- 加载中 -->
        <div v-if="loading" class="loading-state">
            <span>加载中...</span>
        </div>

        <!-- 商品详情 -->
        <div v-else-if="goods.id">
            <!-- ===== 顶部导航 ===== -->
            <div class="detail-header">
                <span class="back" @click="goBack">‹</span>
                <span class="title">商品详情</span>
                <div class="header-actions">
                     <CartBadge />
                    <span class="share" @click="handleShare">⋯</span>
                </div>
            </div>

            <!-- ===== 轮播大图 ===== -->
            <div class="image-gallery">
                <swiper :modules="[Autoplay, Pagination]" :slides-per-view="1"
                    :autoplay="{ delay: 3000, disableOnInteraction: false }" :pagination="{ clickable: true }"
                    :loop="imageList.length >= 3" class="gallery-swiper">
                    <swiper-slide v-for="(img, idx) in imageList" :key="idx">
                        <img :src="img" :alt="goods.name" class="gallery-img" />
                    </swiper-slide>
                </swiper>
            </div>

            <!-- ===== 商品信息 ===== -->
            <div class="goods-info-section">
                <div class="price-row">
                    <span class="price">¥{{ goods.price }}</span>
                    <span v-if="goods.pointsPrice" class="points-price">
                        或 {{ goods.pointsPrice }} 积分换购
                    </span>
                </div>
                <div class="name-row">{{ goods.name }}</div>
                <div class="sales-row">
                    已售 {{ goods.sales || 0 }} 件
                    <span v-if="goods.tag" class="tag">{{ goods.tag }}</span>
                </div>
                <div v-if="goods.description" class="desc-row">
                    {{ goods.description }}
                </div>
            </div>

            <!-- ===== 详情图 ===== -->
            <div v-if="goods.detailImages && goods.detailImages.length > 0" class="detail-images">
                <div v-for="(img, idx) in goods.detailImages" :key="idx" class="detail-img-wrapper">
                    <img :src="img" :alt="'详情图' + (idx + 1)" class="detail-img" />
                </div>
            </div>

            <!-- ===== 底部安全区 ===== -->
            <div class="bottom-safe"></div>
        </div>

        <!-- ===== 商品不存在 ===== -->
        <div v-else class="empty-state">
            <span class="empty-icon">📦</span>
            <span>商品不存在或已下架</span>
            <button class="back-btn" @click="goBack">返回</button>
        </div>

        <!-- ===== 底部操作栏 ===== -->
        <div v-if="goods.id" class="bottom-bar">
            <button class="btn-home" @click="goHome">🏠</button>
            <button class="btn-cart" @click="goCart">🛒</button>
            <button class="btn-add-cart" @click="addToCart">加入购物车</button>
            <button class="btn-buy" @click="buyNow">立即购买</button>
        </div>

    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Swiper, SwiperSlide } from 'swiper/vue'
import { Autoplay, Pagination } from 'swiper/modules'
import request from '@/api/request'
import { addToCart as apiAddToCart } from '@/api'
import 'swiper/css'
import 'swiper/css/autoplay'
import 'swiper/css/pagination'
import CartBadge from '@/components/common/CartBadge.vue'

const router = useRouter()
const route = useRoute()

// ---------- 数据 ----------
const loading = ref(true)
const goods = ref({})

// ---------- 图片列表（主图 + 详情图合并） ----------
const imageList = computed(() => {
    const list = []
    if (goods.value.mainImage) {
        list.push(goods.value.mainImage)
    }
    if (goods.value.detailImages && goods.value.detailImages.length > 0) {
        list.push(...goods.value.detailImages)
    }
    // 如果没有图片，给一张占位图
    if (list.length === 0) {
        list.push('https://picsum.photos/seed/default/800/800')
    }
    return list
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
        const data = await request({
            url: `/api/goods/detail/${id}`,
            method: 'GET',
        })
        goods.value = data || {}
    } catch (error) {
        console.error('加载商品详情失败:', error)
        goods.value = {}
    } finally {
        loading.value = false
    }
}

// ---------- 操作 ----------
const goBack = () => {
    router.back()
}

const goHome = () => {
    router.push('/home')
}

const goCart = () => {
    router.push('/cart')
}

const addToCart = async () => {
  try {
    await apiAddToCart({
      goodsId: goods.value.id,
      quantity: 1,
    })
    // 通知角标刷新
    window.dispatchEvent(new CustomEvent('cart-updated'))
    if (confirm('已加入购物车，去购物车查看？')) {
      router.push('/cart')
    }
  } catch (error) {
    console.error('加入购物车失败:', error)
    alert('加入购物车失败：' + error.message)
  }
}

const buyNow = () => {
    console.log('立即购买:', goods.value.id)
    // 后续实现
}

const handleShare = () => {
    console.log('分享商品:', goods.value.id)
}

// ---------- 生命周期 ----------
onMounted(() => {
    loadDetail()
})
</script>

<style scoped>
.detail-page {
    background: #f8f9fa;
    min-height: 100vh;
    padding-bottom: 80px;
}

/* ===== 加载/空状态 ===== */
.loading-state,
.empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 60vh;
    color: #999;
    font-size: 14px;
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

/* ===== 顶部导航 ===== */
.detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    background: #fff;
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
    font-size: 17px;
    font-weight: 600;
    color: #333;
}

.header-actions {
    display: flex;
    align-items: center;
    gap: 14px;
}

.detail-header .cart-icon {
    font-size: 22px;
    cursor: pointer;
    color: #333;
}

.detail-header .share {
    font-size: 20px;
    cursor: pointer;
    color: #666;
}

/* ===== 图片轮播 ===== */
.image-gallery {
    margin: 0 0 12px;
    background: #fff;
}

.gallery-swiper {
    width: 100%;
    height: 360px;
}

.gallery-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

:deep(.swiper-pagination-bullet) {
    background: rgba(255, 255, 255, 0.6);
}

:deep(.swiper-pagination-bullet-active) {
    background: #7c3aed;
}

/* ===== 商品信息 ===== */
.goods-info-section {
    background: #fff;
    padding: 16px 16px 20px;
}

.price-row {
    display: flex;
    align-items: baseline;
    gap: 12px;
    margin-bottom: 6px;
}

.price {
    font-size: 26px;
    font-weight: 700;
    color: #e11d48;
}

.price::before {
    content: '¥';
    font-size: 16px;
    font-weight: 400;
}

.points-price {
    font-size: 14px;
    color: #7c3aed;
}

.name-row {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a2e;
    margin-bottom: 6px;
}

.sales-row {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 13px;
    color: #999;
}

.tag {
    background: #fee2e2;
    color: #ef4444;
    padding: 2px 10px;
    border-radius: 12px;
    font-size: 11px;
}

.desc-row {
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid #f0f0f0;
    font-size: 14px;
    color: #666;
    line-height: 1.6;
}

/* ===== 详情图 ===== */
.detail-images {
    margin-top: 12px;
    background: #fff;
    padding: 0 0 2px;
}

.detail-img-wrapper {
    width: 100%;
}

.detail-img {
    width: 100%;
    display: block;
}

/* ===== 底部操作栏 ===== */
.bottom-bar {
    position: fixed;
    bottom: 60px;
    left: 0;
    right: 0;
    display: flex;
    align-items: center;
    gap: 8px;
    background: #fff;
    padding: 10px 16px;
    box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.06);
    z-index: 99;
    max-width: 480px;
    margin: 0 auto;
}

.btn-home {
    font-size: 24px;
    background: none;
    border: none;
    cursor: pointer;
    padding: 6px 10px;
}

.btn-cart {
    font-size: 22px;
    background: none;
    border: none;
    cursor: pointer;
    padding: 6px 10px;
    position: relative;
}

.btn-cart:active {
    opacity: 0.6;
}

.btn-add-cart,
.btn-buy {
    flex: 1;
    padding: 12px 0;
    border: none;
    border-radius: 24px;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
    transition: opacity 0.2s;
    white-space: nowrap;
}

.btn-add-cart {
    background: #f3e8ff;
    color: #7c3aed;
}

.btn-buy {
    background: #7c3aed;
    color: #fff;
}

.btn-add-cart:active,
.btn-buy:active {
    opacity: 0.7;
}
</style>
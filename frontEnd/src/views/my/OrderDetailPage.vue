<template>
  <div class="order-detail-page">
    <!-- ===== 顶部导航 ===== -->
    <div class="detail-header">
      <span class="back" @click="goBack">‹</span>
      <span class="title">订单详情</span>
    </div>

    <!-- ===== 加载中 ===== -->
    <div v-if="loading" class="loading-state">加载中...</div>

    <!-- ===== 订单详情 ===== -->
    <div v-else-if="order.id" class="detail-content">
      <!-- 状态栏 -->
      <div class="status-section" :class="statusBgClass(order.status)">
        <div class="status-icon">{{ statusIcon(order.status) }}</div>
        <div class="status-info">
          <div class="status-text">{{ order.statusText }}</div>
          <div class="status-time" v-if="order.payTime || order.shipTime || order.finishTime">
            <span v-if="order.payTime">支付时间：{{ formatTime(order.payTime) }}</span>
            <span v-else-if="order.shipTime">发货时间：{{ formatTime(order.shipTime) }}</span>
            <span v-else-if="order.finishTime">完成时间：{{ formatTime(order.finishTime) }}</span>
          </div>
        </div>
      </div>

      <!-- 收货信息 -->
      <div class="info-section">
        <div class="section-title">收货信息</div>
        <div class="info-row">
          <span class="info-label">收货人</span>
          <span class="info-value">{{ order.receiverName }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">手机号</span>
          <span class="info-value">{{ order.receiverPhone }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">收货地址</span>
          <span class="info-value">{{ order.receiverAddress }}</span>
        </div>
      </div>

      <!-- 商品列表 -->
      <div class="goods-section">
        <div class="section-title">商品清单</div>
        <div v-for="item in order.items" :key="item.goodsId" class="goods-item">
          <img
            :src="item.mainImage || 'https://picsum.photos/seed/default/60/60'"
            :alt="item.goodsName"
            class="goods-img"
          />
          <div class="goods-info">
            <div class="goods-name">{{ item.goodsName }}</div>
            <div class="goods-price-row">
              <span class="goods-price">¥{{ item.price }}</span>
              <span class="goods-quantity">×{{ item.quantity }}</span>
            </div>
          </div>
          <div class="goods-total">¥{{ item.totalPrice }}</div>
        </div>
      </div>

      <!-- 订单信息 -->
      <div class="info-section">
        <div class="section-title">订单信息</div>
        <div class="info-row">
          <span class="info-label">订单编号</span>
          <span class="info-value">{{ order.orderNo }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">下单时间</span>
          <span class="info-value">{{ formatTime(order.createTime) }}</span>
        </div>
        <div class="info-row" v-if="order.pointsDeducted > 0">
          <span class="info-label">积分抵扣</span>
          <span class="info-value">-{{ order.pointsDeducted }} 积分</span>
        </div>
        <div class="info-row total-row">
          <span class="info-label">实付金额</span>
          <span class="info-value final-price">¥{{ order.actualAmount }}</span>
        </div>
      </div>

      <!-- 底部操作按钮 -->
      <div class="action-section" v-if="order.status === 1">
        <button class="btn-cancel" @click="cancelOrder">取消订单</button>
        <button class="btn-pay" @click="goPay">去支付</button>
      </div>
      <div class="action-section" v-else-if="order.status === 3">
        <button class="btn-confirm" @click="confirmReceive">确认收货</button>
      </div>
    </div>

    <!-- ===== 订单不存在 ===== -->
    <div v-else class="empty-state">
      <span class="empty-icon">📋</span>
      <span>订单不存在</span>
      <button class="back-btn" @click="goBack">返回</button>
    </div>

    <!-- 底部安全区 -->
    <div class="bottom-safe"></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getOrderDetail } from '@/api'

const router = useRouter()
const route = useRoute()

// ---------- 数据 ----------
const loading = ref(true)
const order = ref({})

// ---------- 加载订单详情 ----------
const loadDetail = async () => {
  const orderId = route.params.orderId
  if (!orderId) {
    router.back()
    return
  }

  loading.value = true
  try {
    const data = await getOrderDetail(orderId)
    order.value = data || {}
  } catch (error) {
    console.error('加载订单详情失败:', error)
    order.value = {}
  } finally {
    loading.value = false
  }
}

// ---------- 状态辅助 ----------
const statusIcon = (status) => {
  switch (status) {
    case 1: return '⏳'
    case 2: return '📦'
    case 3: return '🚚'
    case 4: return '✅'
    case 5: return '❌'
    default: return '📋'
  }
}

const statusBgClass = (status) => {
  switch (status) {
    case 1: return 'bg-pending'
    case 2: return 'bg-shipping'
    case 3: return 'bg-receiving'
    case 4: return 'bg-done'
    case 5: return 'bg-cancel'
    default: return ''
  }
}

// ---------- 时间格式化 ----------
const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
}

// ---------- 操作 ----------
const goBack = () => router.back()
const goPay = () => console.log('去支付:', order.value.id)
const confirmReceive = () => console.log('确认收货:', order.value.id)
const cancelOrder = () => {
  if (!confirm('确定要取消该订单吗？')) return
  console.log('取消订单:', order.value.id)
}

// ---------- 生命周期 ----------
onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.order-detail-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 80px;
}

/* ===== 顶部导航 ===== */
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

/* ===== 加载/空状态 ===== */
.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 50vh;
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

/* ===== 状态栏 ===== */
.status-section {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 16px;
  margin: 12px 12px 0;
  border-radius: 12px;
  color: #fff;
}
.bg-pending { background: linear-gradient(135deg, #f59e0b, #fbbf24); }
.bg-shipping { background: linear-gradient(135deg, #3b82f6, #60a5fa); }
.bg-receiving { background: linear-gradient(135deg, #8b5cf6, #a78bfa); }
.bg-done { background: linear-gradient(135deg, #22c55e, #4ade80); }
.bg-cancel { background: linear-gradient(135deg, #9ca3af, #d1d5db); }

.status-icon {
  font-size: 32px;
}
.status-info {
  flex: 1;
}
.status-text {
  font-size: 18px;
  font-weight: 600;
}
.status-time {
  font-size: 13px;
  opacity: 0.8;
  margin-top: 4px;
}

/* ===== 信息区块 ===== */
.info-section,
.goods-section {
  background: #fff;
  margin: 12px 12px 0;
  border-radius: 12px;
  padding: 0 16px 12px;
  overflow: hidden;
}
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  padding: 12px 0 8px;
  border-bottom: 1px solid #f5f5f5;
  margin-bottom: 8px;
}
.info-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
}
.info-label {
  font-size: 14px;
  color: #999;
}
.info-value {
  font-size: 14px;
  color: #333;
}
.total-row {
  border-top: 1px solid #f0f0f0;
  padding-top: 10px;
  margin-top: 4px;
}
.final-price {
  font-size: 20px;
  font-weight: 700;
  color: #e11d48;
}
.final-price::before {
  content: '¥';
  font-size: 14px;
}

/* ===== 商品列表 ===== */
.goods-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
  border-bottom: 1px solid #f8f8f8;
}
.goods-item:last-child {
  border-bottom: none;
}
.goods-img {
  width: 56px;
  height: 56px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}
.goods-info {
  flex: 1;
}
.goods-name {
  font-size: 14px;
  color: #333;
}
.goods-price-row {
  display: flex;
  gap: 8px;
  margin-top: 2px;
}
.goods-price {
  font-size: 14px;
  font-weight: 600;
  color: #e11d48;
}
.goods-price::before {
  content: '¥';
  font-size: 12px;
}
.goods-quantity {
  font-size: 13px;
  color: #999;
}
.goods-total {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a2e;
}
.goods-total::before {
  content: '¥';
}

/* ===== 底部操作按钮 ===== */
.action-section {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding: 16px 12px;
}
.btn-pay,
.btn-confirm,
.btn-cancel {
  padding: 10px 28px;
  border: none;
  border-radius: 20px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
}
.btn-pay {
  background: #7c3aed;
  color: #fff;
}
.btn-confirm {
  background: #22c55e;
  color: #fff;
}
.btn-cancel {
  background: #f1f3f5;
  color: #666;
}
.btn-pay:active,
.btn-confirm:active,
.btn-cancel:active {
  opacity: 0.7;
}

.bottom-safe {
  height: 20px;
}
</style>
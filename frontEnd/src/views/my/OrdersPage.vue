<template>
  <div class="orders-page">
    <!-- ===== 顶部导航 ===== -->
    <div class="orders-header">
      <span class="back" @click="goBack">‹</span>
      <span class="title">我的订单</span>
    </div>

    <!-- ===== 状态 Tab ===== -->
    <div class="status-tabs">
      <div
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-item"
        :class="{ active: currentStatus === tab.key }"
        @click="switchTab(tab.key)"
      >
        {{ tab.label }}
      </div>
    </div>

    <!-- ===== 订单列表 ===== -->
    <div class="order-list">
      <!-- 加载中 -->
      <div v-if="loading" class="loading-state">加载中...</div>

      <!-- 空状态 -->
      <div v-else-if="orderList.length === 0" class="empty-state">
        <span class="empty-icon">📋</span>
        <span>暂无订单</span>
      </div>

      <!-- 订单卡片 -->
      <div v-else v-for="order in orderList" :key="order.id" class="order-card" @click="goDetail(order.id)">
        <div class="order-header-row">
          <span class="order-no">{{ order.orderNo }}</span>
          <span class="order-status" :class="statusClass(order.status)">
            {{ order.statusText }}
          </span>
        </div>

        <div class="order-items">
          <div v-for="item in order.items" :key="item.goodsId" class="order-item">
            <img
              :src="item.mainImage || 'https://picsum.photos/seed/default/60/60'"
              :alt="item.goodsName"
              class="item-img"
            />
            <div class="item-info">
              <div class="item-name">{{ item.goodsName }}</div>
              <div class="item-price-row">
                <span class="item-price">¥{{ item.price }}</span>
                <span class="item-quantity">×{{ item.quantity }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="order-footer">
          <span class="order-total">共 {{ order.items.length }} 件，实付 ¥{{ order.actualAmount }}</span>
          <button v-if="order.status === 1" class="btn-pay" @click="goPay(order.id)">去支付</button>
          <button v-if="order.status === 3" class="btn-confirm" @click="confirmReceive(order.id)">确认收货</button>
          <button v-if="order.status === 1" class="btn-cancel" @click="cancelOrder(order.id)">取消订单</button>
        </div>
      </div>

      <!-- 加载更多 -->
      <div v-if="hasMore" class="load-more" @click="loadMore">加载更多</div>
      <div v-else-if="orderList.length > 0" class="load-end">— 已加载全部 —</div>
    </div>

    <!-- 底部安全区 -->
    <div class="bottom-safe"></div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderList } from '@/api'

const router = useRouter()

// ---------- 数据 ----------
const loading = ref(false)
const orderList = ref([])
const currentStatus = ref(0)  // 0表示全部
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ---------- 状态 Tab 配置 ----------
const tabs = [
  { key: 0, label: '全部' },
  { key: 1, label: '待付款' },
  { key: 2, label: '待发货' },
  { key: 3, label: '待收货' },
  { key: 4, label: '已完成' },
]

// ---------- 计算属性 ----------
const hasMore = computed(() => {
  return orderList.value.length < total.value
})

// ---------- 加载订单列表 ----------
const loadOrders = async (reset = true) => {
  if (reset) {
    page.value = 1
    orderList.value = []
  }
  if (loading.value) return
  loading.value = true

  try {
    const params = {
      page: page.value,
      size: size.value,
    }
    if (currentStatus.value > 0) {
      params.status = currentStatus.value
    }

    const data = await getOrderList(params)
    if (reset) {
      orderList.value = data.list || []
    } else {
      orderList.value = [...orderList.value, ...(data.list || [])]
    }
    total.value = data.total || 0
  } catch (error) {
    console.error('加载订单列表失败:', error)
    if (reset) orderList.value = []
  } finally {
    loading.value = false
  }
}

// ---------- 切换状态 ----------
const switchTab = (status) => {
  if (currentStatus.value === status) return
  currentStatus.value = status
  loadOrders(true)
}

// ---------- 加载更多 ----------
const loadMore = () => {
  page.value += 1
  loadOrders(false)
}

// ---------- 订单状态样式 ----------
const statusClass = (status) => {
  switch (status) {
    case 1: return 'status-pending'
    case 2: return 'status-shipping'
    case 3: return 'status-receiving'
    case 4: return 'status-done'
    case 5: return 'status-cancel'
    default: return ''
  }
}

// ---------- 操作 ----------
const goDetail = (orderId) => {
  router.push(`/my/order/${orderId}`)
}
const goPay = (orderId) => {
  console.log('去支付:', orderId)
  // 后续对接支付
}

const confirmReceive = (orderId) => {
  console.log('确认收货:', orderId)
  // 后续调用确认收货接口
}

const cancelOrder = (orderId) => {
  if (!confirm('确定要取消该订单吗？')) return
  console.log('取消订单:', orderId)
  // 后续调用取消订单接口
}

const goBack = () => router.back()

// ---------- 生命周期 ----------
onMounted(() => {
  loadOrders(true)
})
</script>

<style scoped>
.orders-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 80px;
}

/* ===== 顶部导航 ===== */
.orders-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #eee;
  position: sticky;
  top: 0;
  z-index: 10;
}
.orders-header .back {
  font-size: 28px;
  cursor: pointer;
  color: #333;
  padding: 0 4px;
}
.orders-header .title {
  flex: 1;
  text-align: center;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-right: 32px;
}

/* ===== 状态 Tab ===== */
.status-tabs {
  display: flex;
  background: #fff;
  padding: 8px 12px;
  border-bottom: 1px solid #f0f0f0;
  position: sticky;
  top: 50px;
  z-index: 9;
}
.tab-item {
  flex: 1;
  text-align: center;
  padding: 6px 0;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}
.tab-item.active {
  color: #7c3aed;
  font-weight: 600;
  border-bottom-color: #7c3aed;
}

/* ===== 加载/空状态 ===== */
.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #999;
  font-size: 14px;
  gap: 12px;
}
.empty-icon {
  font-size: 48px;
}

/* ===== 订单卡片 ===== */
.order-list {
  padding: 12px 12px 20px;
}
.order-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 12px;
  padding: 12px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}
.order-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 10px;
  border-bottom: 1px solid #f5f5f5;
}
.order-no {
  font-size: 13px;
  color: #999;
}
.order-status {
  font-size: 14px;
  font-weight: 600;
}
.status-pending { color: #f59e0b; }
.status-shipping { color: #3b82f6; }
.status-receiving { color: #8b5cf6; }
.status-done { color: #22c55e; }
.status-cancel { color: #999; }

.order-items {
  padding: 10px 0;
}
.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 0;
}
.item-img {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}
.item-info {
  flex: 1;
}
.item-name {
  font-size: 14px;
  color: #333;
}
.item-price-row {
  display: flex;
  gap: 8px;
  align-items: baseline;
  margin-top: 2px;
}
.item-price {
  font-size: 14px;
  font-weight: 600;
  color: #e11d48;
}
.item-price::before {
  content: '¥';
  font-size: 12px;
}
.item-quantity {
  font-size: 13px;
  color: #999;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #f5f5f5;
}
.order-total {
  font-size: 13px;
  color: #666;
}
.btn-pay,
.btn-confirm,
.btn-cancel {
  padding: 6px 16px;
  border: none;
  border-radius: 16px;
  font-size: 13px;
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

/* ===== 加载更多 ===== */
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
.load-more:active {
  opacity: 0.6;
}

.bottom-safe {
  height: 20px;
}
</style>
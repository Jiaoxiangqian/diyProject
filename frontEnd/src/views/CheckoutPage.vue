<template>
  <div class="checkout-page">
    <!-- ===== 顶部导航 ===== -->
    <div class="checkout-header">
      <span class="back" @click="goBack">‹</span>
      <span class="title">确认订单</span>
    </div>

    <!-- ===== 加载中 ===== -->
    <div v-if="loading" class="loading-state">
      <span>加载中...</span>
    </div>

    <!-- ===== 主要内容 ===== -->
    <div v-else-if="previewData" class="checkout-content">
      <!-- 收货信息 -->
      <div class="address-section">
        <div class="section-title">收货信息</div>
        <div class="address-form">
          <div class="form-row">
            <span class="label">收货人</span>
            <input v-model="form.receiverName" placeholder="请输入收货人姓名" class="form-input" />
          </div>
          <div class="form-row">
            <span class="label">手机号</span>
            <input v-model="form.receiverPhone" placeholder="请输入收货人手机号" class="form-input" />
          </div>
          <div class="form-row">
            <span class="label">收货地址</span>
            <input v-model="form.receiverAddress" placeholder="请输入详细地址" class="form-input" />
          </div>
        </div>
      </div>

      <!-- 商品列表 -->
      <div class="goods-section">
        <div class="section-title">商品清单</div>
        <div class="goods-list">
          <div v-for="item in previewData.items" :key="item.goodsId" class="goods-item">
            <img
              :src="item.mainImage || 'https://picsum.photos/seed/default/80/80'"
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
      </div>

      <!-- 积分使用 -->
      <div class="points-section">
        <div class="points-row">
          <span class="points-label">当前积分</span>
          <span class="points-value">{{ previewData.currentPoints }}</span>
        </div>
        <div class="points-row" v-if="previewData.maxPointsDeductible > 0">
          <span class="points-label">使用积分（100积分=1元）</span>
          <div class="points-control">
            <button class="points-btn" @click="adjustPoints(-100)" :disabled="form.usePoints < 100">−</button>
            <span class="points-input">{{ form.usePoints }}</span>
            <button class="points-btn" @click="adjustPoints(100)" :disabled="form.usePoints >= previewData.maxPointsDeductible">+</button>
          </div>
        </div>
        <div class="points-row">
          <span class="points-label">抵扣金额</span>
          <span class="points-deduct">-¥{{ (form.usePoints / 100).toFixed(2) }}</span>
        </div>
      </div>

      <!-- 总价 -->
      <div class="total-section">
        <div class="total-row">
          <span class="total-label">商品总价</span>
          <span class="total-amount">¥{{ previewData.totalAmount }}</span>
        </div>
        <div class="total-row" v-if="form.usePoints > 0">
          <span class="total-label">积分抵扣</span>
          <span class="total-deduct">-¥{{ (form.usePoints / 100).toFixed(2) }}</span>
        </div>
        <div class="total-row final">
          <span class="total-label">实付金额</span>
          <span class="final-price">¥{{ finalAmount }}</span>
        </div>
      </div>

      <!-- 提交按钮 -->
      <div class="submit-section">
        <button class="submit-btn" @click="submitOrder" :disabled="submitting">
          {{ submitting ? '提交中...' : '提交订单' }}
        </button>
      </div>
    </div>

    <!-- ===== 空状态 ===== -->
    <div v-else class="empty-state">
      <span class="empty-icon">🛒</span>
      <span>购物车是空的</span>
      <button class="go-shop-btn" @click="goHome">去逛逛</button>
    </div>

    <!-- ===== 底部安全区 ===== -->
    <div class="bottom-safe"></div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderPreview, createOrder } from '@/api'

const router = useRouter()

// ---------- 数据 ----------
const loading = ref(true)
const previewData = ref(null)
const submitting = ref(false)

// ---------- 表单 ----------
const form = reactive({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  usePoints: 0,
})

// ---------- 计算最终实付 ----------
const finalAmount = computed(() => {
  if (!previewData.value) return '0.00'
  const total = parseFloat(previewData.value.totalAmount)
  const deduct = form.usePoints / 100
  return (total - deduct).toFixed(2)
})

// ---------- 加载预下单信息 ----------
const loadPreview = async () => {
  try {
    const data = await getOrderPreview()
    previewData.value = data
    // 默认使用积分抵扣上限（但不能超过总价）
    if (data.maxPointsDeductible > 0) {
      form.usePoints = Math.min(data.maxPointsDeductible, data.totalAmount * 100)
    }
  } catch (error) {
    console.error('加载预下单失败:', error)
    previewData.value = null
  } finally {
    loading.value = false
  }
}

// ---------- 调整积分 ----------
const adjustPoints = (delta) => {
  const newVal = form.usePoints + delta
  if (newVal < 0) {
    form.usePoints = 0
    return
  }
  if (previewData.value && newVal > previewData.value.maxPointsDeductible) {
    form.usePoints = previewData.value.maxPointsDeductible
    return
  }
  // 不能超过总价对应金额（1元=100积分）
  const totalPoints = previewData.value.totalAmount * 100
  form.usePoints = Math.min(newVal, totalPoints)
}

// ---------- 提交订单 ----------
const submitOrder = async () => {
  // 表单校验
  if (!form.receiverName.trim()) {
    alert('请输入收货人姓名')
    return
  }
  if (!form.receiverPhone.trim() || !/^1[3-9]\d{9}$/.test(form.receiverPhone)) {
    alert('请输入正确的手机号')
    return
  }
  if (!form.receiverAddress.trim()) {
    alert('请输入收货地址')
    return
  }

  submitting.value = true
  try {
    const data = await createOrder({
      receiverName: form.receiverName,
      receiverPhone: form.receiverPhone,
      receiverAddress: form.receiverAddress,
      usePoints: form.usePoints,
    })
    // 下单成功，跳转到订单详情或订单列表
    alert('订单创建成功！订单号：' + data.orderNo)
    router.push('/my/orders')
  } catch (error) {
    console.error('下单失败:', error)
    alert('下单失败：' + error.message)
  } finally {
    submitting.value = false
  }
}

// ---------- 跳转 ----------
const goBack = () => router.back()
const goHome = () => router.push('/home')

// ---------- 生命周期 ----------
onMounted(() => {
  loadPreview()
})
</script>

<style scoped>
.checkout-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 80px;
}

/* ===== 顶部导航 ===== */
.checkout-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #eee;
  position: sticky;
  top: 0;
  z-index: 10;
}
.checkout-header .back {
  font-size: 28px;
  cursor: pointer;
  color: #333;
  padding: 0 4px;
}
.checkout-header .title {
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
.go-shop-btn {
  padding: 10px 40px;
  border: none;
  border-radius: 24px;
  background: #7c3aed;
  color: #fff;
  font-size: 16px;
  cursor: pointer;
}

/* ===== 区块标题 ===== */
.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  padding: 12px 16px 8px;
  background: #fff;
}

/* ===== 收货信息 ===== */
.address-section {
  margin: 12px 0;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
}
.address-form {
  padding: 0 16px 12px;
}
.form-row {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}
.form-row:last-child {
  border-bottom: none;
}
.form-row .label {
  width: 60px;
  font-size: 14px;
  color: #666;
  flex-shrink: 0;
}
.form-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 14px;
  padding: 4px 0;
  background: transparent;
}
.form-input::placeholder {
  color: #ccc;
}

/* ===== 商品列表 ===== */
.goods-section {
  background: #fff;
  border-radius: 12px;
  margin: 12px 0;
  overflow: hidden;
}
.goods-list {
  padding: 0 16px 12px;
}
.goods-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}
.goods-item:last-child {
  border-bottom: none;
}
.goods-img {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}
.goods-info {
  flex: 1;
  padding: 0 12px;
}
.goods-name {
  font-size: 14px;
  color: #333;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.goods-price-row {
  display: flex;
  gap: 8px;
  align-items: baseline;
  margin-top: 4px;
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

/* ===== 积分使用 ===== */
.points-section {
  background: #fff;
  border-radius: 12px;
  margin: 12px 0;
  padding: 12px 16px;
}
.points-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
}
.points-label {
  font-size: 14px;
  color: #666;
}
.points-value {
  font-size: 14px;
  font-weight: 600;
  color: #7c3aed;
}
.points-control {
  display: flex;
  align-items: center;
  gap: 12px;
}
.points-btn {
  width: 28px;
  height: 28px;
  border: 1px solid #ddd;
  border-radius: 50%;
  background: #fff;
  font-size: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}
.points-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}
.points-input {
  font-size: 16px;
  font-weight: 500;
  min-width: 40px;
  text-align: center;
}
.points-deduct {
  font-size: 14px;
  color: #22c55e;
  font-weight: 600;
}

/* ===== 总价 ===== */
.total-section {
  background: #fff;
  border-radius: 12px;
  margin: 12px 0;
  padding: 12px 16px;
}
.total-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
}
.total-label {
  font-size: 14px;
  color: #666;
}
.total-amount {
  font-size: 14px;
  color: #333;
}
.total-deduct {
  font-size: 14px;
  color: #22c55e;
}
.total-row.final {
  border-top: 1px solid #eee;
  padding-top: 12px;
  margin-top: 4px;
}
.total-row.final .total-label {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
}
.final-price {
  font-size: 22px;
  font-weight: 700;
  color: #e11d48;
}
.final-price::before {
  content: '¥';
  font-size: 16px;
}

/* ===== 提交按钮 ===== */
.submit-section {
  padding: 16px 0;
}
.submit-btn {
  width: 100%;
  padding: 14px 0;
  border: none;
  border-radius: 24px;
  background: #7c3aed;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s;
}
.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.submit-btn:active:not(:disabled) {
  opacity: 0.8;
}

.bottom-safe {
  height: 20px;
}
</style>
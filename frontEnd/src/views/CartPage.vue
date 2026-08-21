<template>
  <div class="cart-page">
    <!-- ===== 顶部标题 ===== -->
    <div class="cart-header">
      <span class="back" @click="goBack">‹</span>
      <span class="title">购物车</span>
      <span class="clear-btn" v-if="cartList.length > 0" @click="handleClear">清空</span>
    </div>

    <!-- ===== 空状态 ===== -->
    <div v-if="cartList.length === 0" class="empty-state">
      <span class="empty-icon">🛒</span>
      <span class="empty-text">购物车是空的</span>
      <button class="go-shop-btn" @click="goHome">去逛逛</button>
    </div>

    <!-- ===== 列表 ===== -->
    <div v-else class="cart-list">
      <!-- 全选 -->
      <div class="select-all">
        <label class="checkbox-label" @click="toggleAll">
          <span class="checkbox" :class="{ checked: allSelected }">
            {{ allSelected ? '✓' : '' }}
          </span>
          全选
        </label>
      </div>

      <!-- 商品列表 -->
      <div v-for="item in cartList" :key="item.id" class="cart-item">
        <!-- 勾选框 -->
        <div class="item-check" @click="toggleSelect(item.id, item.selected)">
          <span class="checkbox" :class="{ checked: item.selected === 1 }">
            {{ item.selected === 1 ? '✓' : '' }}
          </span>
        </div>

        <!-- 商品图 -->
        <img
          :src="item.mainImage || 'https://picsum.photos/seed/default/200/200'"
          :alt="item.goodsName"
          class="item-img"
        />

        <!-- 信息 -->
        <div class="item-info">
          <div class="item-name">{{ item.goodsName }}</div>
          <div class="item-price-row">
            <span class="item-price">¥{{ item.price }}</span>
            <span class="item-total">小计：¥{{ item.totalPrice }}</span>
          </div>
          <div class="item-actions">
            <div class="quantity-control">
              <button class="qty-btn" @click="updateQuantity(item.id, item.quantity - 1)">−</button>
              <span class="qty-num">{{ item.quantity }}</span>
              <button class="qty-btn" @click="updateQuantity(item.id, item.quantity + 1)">+</button>
            </div>
            <button class="delete-btn" @click="removeItem(item.id)">删除</button>
          </div>
        </div>
      </div>

      <!-- 底部结算栏 -->
      <div class="bottom-bar">
        <div class="total-info">
          <span class="total-label">合计</span>
          <span class="total-price">¥{{ selectedTotal }}</span>
          <span class="total-count">已选 {{ selectedCount }} 件</span>
        </div>
        <button class="checkout-btn" @click="handleCheckout">去结算</button>
      </div>
    </div>

    <!-- 底部安全区 -->
    <div class="safe-bottom"></div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCartList, updateCart, removeCartItem, selectCartItem, clearCart } from '@/api'

const router = useRouter()
const cartList = ref([])

// ---------- 计算属性 ----------
// 所有选中项的总价
const selectedTotal = computed(() => {
  const total = cartList.value
    .filter(item => item.selected === 1)
    .reduce((sum, item) => sum + (item.totalPrice || 0), 0)
  return total.toFixed(2)
})

// 选中商品数量
const selectedCount = computed(() => {
  return cartList.value.filter(item => item.selected === 1).length
})

// 是否全选
const allSelected = computed(() => {
  return cartList.value.length > 0 && cartList.value.every(item => item.selected === 1)
})

// ---------- 加载购物车 ----------
const loadCart = async () => {
  try {
    const data = await getCartList()
    cartList.value = data || []
    // 通知角标刷新
    window.dispatchEvent(new CustomEvent('cart-updated'))
  } catch (error) {
    console.error('加载购物车失败:', error)
    cartList.value = []
  }
}

// ---------- 修改数量 ----------
const updateQuantity = async (cartId, newQuantity) => {
  if (newQuantity < 1) {
    // 数量为0时直接删除
    await removeItem(cartId)
    return
  }

  try {
    await updateCart({ cartId, quantity: newQuantity })
    // 更新本地数据
    const item = cartList.value.find(i => i.id === cartId)
    if (item) {
      item.quantity = newQuantity
      item.totalPrice = item.price * newQuantity
    }
  } catch (error) {
    console.error('更新数量失败:', error)
  }
}

// ---------- 删除单个 ----------
const removeItem = async (cartId) => {
  if (!confirm('确定要删除该商品吗？')) return
  try {
    await removeCartItem(cartId)
    cartList.value = cartList.value.filter(i => i.id !== cartId)
    window.dispatchEvent(new CustomEvent('cart-updated'))
  } catch (error) {
    console.error('删除失败:', error)
  }
}

// ---------- 勾选/取消勾选 ----------
const toggleSelect = async (cartId, currentSelected) => {
  const newSelected = currentSelected === 1 ? 0 : 1
  try {
    await selectCartItem({ cartId, selected: newSelected })
    const item = cartList.value.find(i => i.id === cartId)
    if (item) {
      item.selected = newSelected
    }
  } catch (error) {
    console.error('切换勾选失败:', error)
  }
}

// ---------- 全选/取消全选 ----------
const toggleAll = async () => {
  const targetSelected = allSelected.value ? 0 : 1
  // 并行调用所有商品的勾选接口
  try {
    const promises = cartList.value.map(item =>
      selectCartItem({ cartId: item.id, selected: targetSelected })
    )
    await Promise.all(promises)
    cartList.value.forEach(item => {
      item.selected = targetSelected
    })
  } catch (error) {
    console.error('全选操作失败:', error)
  }
}

// ---------- 清空购物车 ----------
const handleClear = async () => {
  if (!confirm('确定要清空购物车吗？')) return
  try {
    await clearCart()
    cartList.value = []
  } catch (error) {
    console.error('清空失败:', error)
  }
}

// ---------- 去结算 ----------
const handleCheckout = () => {
  if (selectedCount.value === 0) {
    alert('请至少选择一件商品')
    return
  }
  router.push('/checkout')
}

// ---------- 跳转 ----------
const goBack = () => router.back()
const goHome = () => router.push('/home')

// ---------- 生命周期 ----------
onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.cart-page {
  background: #f8f9fa;
  min-height: 100vh;
  padding: 0 0 80px;
}

/* ===== 顶部 ===== */
.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  position: sticky;
  top: 0;
  z-index: 10;
}
.cart-header .back {
  font-size: 28px;
  cursor: pointer;
  color: #333;
  padding: 0 4px;
}
.cart-header .title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.cart-header .clear-btn {
  font-size: 14px;
  color: #999;
  cursor: pointer;
}

/* ===== 空状态 ===== */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 60vh;
  gap: 12px;
}
.empty-icon {
  font-size: 64px;
}
.empty-text {
  font-size: 16px;
  color: #999;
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

/* ===== 列表 ===== */
.cart-list {
  max-width: 480px;
  margin: 0 auto;
  padding: 0 12px;
}

/* 全选 */
.select-all {
  padding: 12px 4px 8px;
  background: #fff;
  border-radius: 12px 12px 0 0;
  margin-top: 12px;
}
.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
}
.checkbox {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 2px solid #ddd;
  background: #fff;
  font-size: 12px;
  color: #fff;
  transition: all 0.2s;
}
.checkbox.checked {
  background: #7c3aed;
  border-color: #7c3aed;
  color: #fff;
}

/* ===== 购物车商品项 ===== */
.cart-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  background: #fff;
  padding: 12px;
  border-bottom: 1px solid #f5f5f5;
}
.cart-item:last-child {
  border-radius: 0 0 12px 12px;
  border-bottom: none;
}

.item-check {
  display: flex;
  align-items: center;
  padding-top: 4px;
  cursor: pointer;
}
.item-check .checkbox {
  width: 18px;
  height: 18px;
  font-size: 11px;
}

.item-img {
  width: 72px;
  height: 72px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
  background: #f0f0f0;
}
.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.item-name {
  font-size: 15px;
  font-weight: 500;
  color: #1a1a2e;
}
.item-price-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}
.item-price {
  font-size: 16px;
  font-weight: 600;
  color: #e11d48;
}
.item-price::before {
  content: '¥';
  font-size: 12px;
  font-weight: 400;
}
.item-total {
  font-size: 13px;
  color: #666;
}
.item-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 4px;
}
.quantity-control {
  display: flex;
  align-items: center;
  gap: 8px;
}
.qty-btn {
  width: 28px;
  height: 28px;
  border: 1px solid #ddd;
  border-radius: 50%;
  background: #fff;
  font-size: 18px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}
.qty-btn:active {
  background: #f0f0f0;
}
.qty-num {
  font-size: 16px;
  font-weight: 500;
  min-width: 24px;
  text-align: center;
}
.delete-btn {
  font-size: 13px;
  color: #999;
  background: none;
  border: none;
  cursor: pointer;
}

/* ===== 底部结算栏 ===== */
.bottom-bar {
  position: fixed;
  bottom: 60px;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.06);
  z-index: 20;
  max-width: 480px;
  margin: 0 auto;
}
.total-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.total-label {
  font-size: 13px;
  color: #999;
}
.total-price {
  font-size: 22px;
  font-weight: 700;
  color: #e11d48;
}
.total-price::before {
  content: '¥';
  font-size: 14px;
  font-weight: 400;
}
.total-count {
  font-size: 12px;
  color: #999;
}

.checkout-btn {
  padding: 10px 32px;
  border: none;
  border-radius: 24px;
  background: #7c3aed;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
}
.checkout-btn:active {
  opacity: 0.7;
}
.safe-bottom {
  height: 80px;
}
</style>
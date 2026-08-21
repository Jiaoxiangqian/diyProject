<template>
  <div class="cart-badge-wrapper" @click="goCart">
    <slot>
      <span class="cart-icon">🛒</span>
    </slot>
    <span v-if="count > 0" class="badge">{{ count > 99 ? '99+' : count }}</span>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { getCartCount } from '@/api'

const router = useRouter()
const count = ref(0)

// 加载购物车数量
const loadCount = async () => {
  try {
    const data = await getCartCount()
    count.value = data || 0
  } catch (error) {
    console.error('获取购物车数量失败:', error)
    count.value = 0
  }
}

// 跳转购物车
const goCart = () => {
  router.push('/cart')
}

// 监听购物车变化事件（由其他组件触发）
const handleCartUpdate = () => {
  loadCount()
}

onMounted(() => {
  loadCount()
  // 监听自定义事件，当购物车变化时刷新数量
  window.addEventListener('cart-updated', handleCartUpdate)
})

onBeforeUnmount(() => {
  window.removeEventListener('cart-updated', handleCartUpdate)
})

// 暴露刷新方法给父组件
defineExpose({ loadCount })
</script>

<style scoped>
.cart-badge-wrapper {
  position: relative;
  display: inline-flex;
  cursor: pointer;
}
.cart-icon {
  font-size: 22px;
}
.badge {
  position: absolute;
  top: -6px;
  right: -10px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 50%;
  background: #ef4444;
  color: #fff;
  font-size: 11px;
  line-height: 18px;
  text-align: center;
  font-weight: 600;
  box-shadow: 0 2px 6px rgba(239, 68, 68, 0.4);
}
</style>
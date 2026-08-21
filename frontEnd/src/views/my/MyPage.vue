<template>
  <div class="my-page">
    <!-- 用户头 -->
    <div class="user-header">
      <div class="user-info" @click="handleLogin">
        <img :src="userInfo.avatar || 'https://picsum.photos/seed/default/100/100'" alt="avatar" class="avatar" />
        <div class="user-text">
          <span class="username">{{ userInfo.nickname || '点击登录' }}</span>
          <span class="user-id" v-if="userInfo.id">ID: {{ userInfo.id }}</span>
        </div>
      </div>
      <div class="settings-btn" @click="goSettings">⚙️</div>
    </div>

    <!-- 订单条 -->
    <div class="order-bar">
      <div class="order-item" v-for="item in orderStatus" :key="item.label" @click="goOrders(item.status)">
        <span class="order-icon">{{ item.icon }}</span>
        <span class="order-label">{{ item.label }}</span>
        <span class="order-badge" v-if="item.count">{{ item.count }}</span>
      </div>
    </div>

    <!-- 积分券 -->
    <div class="coupon-row">
      <div class="coupon-box" @click="goPoints">
        <span class="coupon-num">{{ userInfo.points || 0 }}</span>
        <span class="coupon-label">我的积分</span>
      </div>
      <div class="coupon-box" @click="goCoupons">
        <span class="coupon-num">{{ userInfo.coupons || 0 }}</span>
        <span class="coupon-label">优惠券</span>
      </div>
      <div class="coupon-box highlight" @click="goPointShop">🎁 积分兑好礼</div>
      <div class="coupon-box highlight" @click="goCouponShop">🏷️ 用券抢好物</div>
    </div>

    <!-- 菜单 -->
    <div class="menu-list">
      <div class="menu-item" v-for="item in menuItems" :key="item.label" @click="menuClick(item)">
        <span class="menu-icon">{{ item.icon }}</span>
        <span class="menu-label">{{ item.label }}</span>
        <span class="menu-arrow">›</span>
      </div>
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { getUserInfo, login } from '@/api'  // 导入接口
import { useRouter } from 'vue-router' 

const router = useRouter()

// ---------- 用户数据 ----------
const userInfo = reactive({
  id: null,
  nickname: '',
  avatar: '',
  points: 0,
  coupons: 0,
})

// ---------- 订单状态（等待订单接口） ----------
const orderStatus = ref([
  { label: '待付款', icon: '💳', status: 'pending', count: 0 },
  { label: '待发货', icon: '📦', status: 'shipping', count: 0 },
  { label: '待收货', icon: '🚚', status: 'receiving', count: 0 },
  { label: '待评价', icon: '✍️', status: 'review', count: 0 },
  { label: '全部订单', icon: '📋', status: 'all', count: 0 },
])

// ---------- 菜单 ----------
const menuItems = ref([
  { icon: '📝', label: '我的发布', path: '/my/posts' },
  { icon: '💰', label: '我的钱包', path: '/my/wallet' },
  { icon: '💎', label: '寻找珍宝', path: '/my/treasure' },
  { icon: '🏛️', label: '宝库墙', path: '/diy/my-designs' },
  { icon: '❤️', label: '我的收藏', path: '/my/favorites' },
  { icon: '👣', label: '浏览足迹', path: '/my/history' },
  { icon: '⚙️', label: '设置', path: '/my/settings' }
])

// ---------- 加载用户信息 ----------
const loadUserInfo = async () => {
  const token = localStorage.getItem('token')
  if (!token) {
    userInfo.nickname = '点击登录'
    userInfo.avatar = ''
    return
  }
  try {
    const data = await getUserInfo()
    // data 是后端返回的 UserInfoResponse
    userInfo.id = data.id
    userInfo.nickname = data.nickname
    userInfo.avatar = data.avatar
    userInfo.points = data.points || 0
    userInfo.coupons = data.coupons || 0
    // 如果有订单统计，更新订单角标
    if (data.orderStats) {
      orderStatus.value[0].count = data.orderStats.pendingPay || 0
      orderStatus.value[1].count = data.orderStats.pendingShip || 0
      orderStatus.value[2].count = data.orderStats.pendingReceive || 0
      orderStatus.value[3].count = data.orderStats.pendingReview || 0
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      userInfo.nickname = '点击登录'
    }
  }
}

// ---------- 登录 ----------
const handleLogin = async () => {
  const token = localStorage.getItem('token')
  if (token) {
    // 已登录，可能跳转个人设置
    return
  }
  // 简单登录弹窗（为了测试，直接写死一个快速登录）
  // 实际应该有一个登录页面
  try {
    // 这里为了方便测试，调用登录接口，你可以改成你自己的逻辑
    const data = await login({
      username: '13800138000',
      password: '123456'
    })
    localStorage.setItem('token', data.token)
    await loadUserInfo()
  } catch (error) {
    alert('登录失败: ' + error.message)
  }
}

// ---------- 其他事件 ----------
const goSettings = () => { console.log('跳转设置页') }
const goOrders = (status) => { router.push('/my/orders')}
const goPoints = () => { console.log('跳转积分详情') }
const goCoupons = () => { console.log('跳转优惠券列表') }
const goPointShop = () => { console.log('跳转积分商城') }
const goCouponShop = () => { console.log('跳转优惠券抢购') }

const menuClick = (item) => {
  if (item.path) {
    router.push(item.path)
  } else {
    console.log('点击菜单:', item.label)
  }
}

// ---------- 组件挂载时加载数据 ----------
onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
/* 样式保持不变，和之前一样 */
.my-page {
  background: #f5f5f5;
  min-height: 100vh;
}
.user-header {
  background: linear-gradient(135deg, #7c3aed, #a78bfa);
  padding: 30px 20px 28px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-radius: 0 0 30px 30px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
}
.avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  border: 3px solid rgba(255,255,255,0.6);
  object-fit: cover;
}
.user-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.username {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
}
.user-id {
  color: rgba(255,255,255,0.7);
  font-size: 12px;
}
.settings-btn {
  color: #fff;
  font-size: 22px;
  cursor: pointer;
  padding: 6px 10px;
}
.order-bar {
  background: #fff;
  margin: -16px 16px 14px;
  padding: 14px 0;
  border-radius: 16px;
  display: flex;
  justify-content: space-around;
  box-shadow: 0 4px 12px rgba(0,0,0,0.06);
  position: relative;
  z-index: 2;
}
.order-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 3px;
  cursor: pointer;
  position: relative;
  min-width: 44px;
}
.order-icon { font-size: 20px; }
.order-label { font-size: 11px; color: #888; }
.order-badge {
  position: absolute;
  top: -6px;
  right: -10px;
  background: #ef4444;
  color: #fff;
  font-size: 10px;
  border-radius: 50%;
  min-width: 18px;
  height: 18px;
  line-height: 18px;
  text-align: center;
  padding: 0 5px;
}
.coupon-row {
  display: grid;
  grid-template-columns: 1fr 1fr 1.2fr 1.2fr;
  gap: 10px;
  margin: 0 16px 16px;
}
.coupon-box {
  background: #fff;
  border-radius: 12px;
  padding: 12px 6px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  cursor: pointer;
  transition: transform 0.15s;
}
.coupon-box:active { transform: scale(0.96); }
.coupon-num {
  font-size: 20px;
  font-weight: 700;
  color: #7c3aed;
}
.coupon-label {
  font-size: 11px;
  color: #999;
  margin-top: 2px;
}
.coupon-box.highlight {
  background: #7c3aed;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 500;
}
.menu-list {
  background: #fff;
  margin: 0 16px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.15s;
}
.menu-item:active { background: #f8f8f8; }
.menu-item:last-child { border-bottom: none; }
.menu-icon { font-size: 18px; margin-right: 14px; }
.menu-label { flex: 1; font-size: 15px; color: #333; }
.menu-arrow { color: #ccc; font-size: 18px; }
.safe-bottom { height: 20px; }
</style>
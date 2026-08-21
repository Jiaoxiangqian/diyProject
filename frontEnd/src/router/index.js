import { createRouter, createWebHistory } from 'vue-router'

// ===== 独立页面 =====
import SearchPage from '@/views/SearchPage.vue' //搜索
import GoodsDetailPage from '@/views/GoodsDetailPage.vue'// 商品详情
import CartPage from '@/views/CartPage.vue' // 购物车
import CheckoutPage from '@/views/CheckoutPage.vue' // 结算页
// ===== 底部 Tab 页面（5个主页面） =====
import HomePage from '@/views/home/HomePage.vue'      // 首页
import ShopPage from '@/views/shop/ShopPage.vue'      // 商城
import DIPage from '@/views/diy/DIPage.vue'           // DIY定制
import ForumPage from '@/views/forum/ForumPage.vue'   // 论坛
import MyPage from '@/views/my/MyPage.vue'            // 我的

// ===== 我的页面子页面 =====
import PointsPage from '@/views/my/PointsPage.vue'    // 积分明细
import SettingsPage from '@/views/my/SettingsPage.vue' // 设置
import OrdersPage from '@/views/my/OrdersPage.vue' // 订单列表
import OrderDetailPage from '@/views/my/OrderDetailPage.vue' // 订单详情

// ===== DIY 子页面 =====
import DiyEditor from '@/views/diy/DiyEditor.vue'
import MyDesigns from '@/views/diy/MyDesigns.vue'
import DesignSquare from '@/views/diy/DesignSquare.vue'
import DesignDetail from '@/views/diy/DesignDetail.vue'
//import CountPage from '@/views/count.vue'
const routes = [
  { path: '/', redirect: '/home' }, 
  { path: '/home', component: HomePage },
  { path: '/shop', component: ShopPage },
  { path: '/diy', component: DIPage },
  { path: '/forum', component: ForumPage },
  { path: '/my', component: MyPage },
  { path: '/my/points', component: PointsPage },
  { path: '/my/settings', component: SettingsPage },
  { path: '/search', component: SearchPage },
  { path: '/goods/:id', component: GoodsDetailPage },
  { path: '/cart', component: CartPage },
  { path: '/checkout', component: CheckoutPage },
  { path: '/my/orders', component: OrdersPage },
  { path: '/my/order/:orderId', component: OrderDetailPage },
  { path: '/diy/editor', component: DiyEditor },
  { path: '/diy/my-designs', component: MyDesigns },
  { path: '/diy/square', component: DesignSquare },
  { path: '/diy/detail/:id', component: DesignDetail },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
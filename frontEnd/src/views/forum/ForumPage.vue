<template>
  <div class="forum-page">
    <!-- ===== 顶部导航 ===== -->
    <div class="forum-header">
      <span class="forum-title">💬 社区论坛</span>
      <div class="header-actions">
        <span class="header-icon" @click="handleSearch">🔍</span>
        <span class="header-icon" @click="handlePublish">✏️</span>
      </div>
    </div>

    <!-- ===== 分类/标签切换（可选） ===== -->
    <div class="tag-scroll">
      <span
        v-for="tag in tags"
        :key="tag.key"
        class="tag-item"
        :class="{ active: currentTag === tag.key }"
        @click="switchTag(tag.key)"
      >
        {{ tag.label }}
      </span>
    </div>

    <!-- ===== 帖子列表 ===== -->
    <div class="post-list">
      <div
        v-for="post in posts"
        :key="post.id"
        class="post-card"
        @click="goPostDetail(post.id)"
      >
        <!-- 用户信息 -->
        <div class="post-user">
          <img :src="post.avatar" :alt="post.nickname" class="avatar" />
          <div class="user-info">
            <span class="nickname">{{ post.nickname }}</span>
            <span class="time">{{ post.time }}</span>
          </div>
        </div>
        <!-- 内容 -->
        <div class="post-content">
          <p class="post-text">{{ post.content }}</p>
          <!-- 图片（支持多图） -->
          <div v-if="post.images && post.images.length" class="post-images" :class="getImageClass(post.images.length)">
            <img
              v-for="(img, idx) in post.images"
              :key="idx"
              :src="img"
              class="post-img"
              @click.stop="previewImage(img)"
            />
          </div>
        </div>
        <!-- 互动栏 -->
        <div class="post-actions">
          <span class="action-item" @click.stop="toggleLike(post.id)">
            <span class="action-icon">{{ post.liked ? '❤️' : '🤍' }}</span>
            <span>{{ post.likes }}</span>
          </span>
          <span class="action-item" @click.stop="goComment(post.id)">
            <span class="action-icon">💬</span>
            <span>{{ post.comments }}</span>
          </span>
          <span class="action-item" @click.stop="sharePost(post.id)">
            <span class="action-icon">↗️</span>
          </span>
        </div>
      </div>
    </div>

    <!-- ===== 底部安全区 ===== -->
    <div class="bottom-safe"></div>

    <!-- ===== 发布浮动按钮 ===== -->
    <div class="publish-fab" @click="handlePublish">✏️ 发布</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

// ---------- 分类标签 ----------
const tags = ref([
  { key: 'all', label: '全部' },
  { key: 'hot', label: '热门' },
  { key: 'new', label: '最新' },
  { key: 'essence', label: '精华' },
])
const currentTag = ref('all')

// ---------- 假数据：帖子列表 ----------
const posts = ref([
  {
    id: 1,
    nickname: '水晶收藏家',
    avatar: 'https://picsum.photos/seed/user1/60/60',
    time: '2小时前',
    content: '当白水晶遇上粉水，简直绝配！分享一下我的新作品～',
    images: [
      'https://picsum.photos/seed/post1a/400/400',
      'https://picsum.photos/seed/post1b/400/400',
    ],
    likes: 86,
    comments: 23,
    liked: false,
  },
  {
    id: 2,
    nickname: '手串DIY达人',
    avatar: 'https://picsum.photos/seed/user2/60/60',
    time: '昨天',
    content: '巴西紫水手串，天然紫水晶，能量满满！喜欢的可以交流。',
    images: ['https://picsum.photos/seed/post2/400/400'],
    likes: 64,
    comments: 15,
    liked: true,
  },
  {
    id: 3,
    nickname: '水晶小白的日常',
    avatar: 'https://picsum.photos/seed/user3/60/60',
    time: '前天',
    content: '粉色草莓晶，少女心爆棚！求搭配建议～',
    images: [
      'https://picsum.photos/seed/post3a/400/400',
      'https://picsum.photos/seed/post3b/400/400',
      'https://picsum.photos/seed/post3c/400/400',
    ],
    likes: 42,
    comments: 9,
    liked: false,
  },
  {
    id: 4,
    nickname: '自然能量疗愈师',
    avatar: 'https://picsum.photos/seed/user4/60/60',
    time: '3天前',
    content: '绿色森林系手串，选用天然绿幽灵，带来平和与成长的力量。',
    images: ['https://picsum.photos/seed/post4/400/400'],
    likes: 37,
    comments: 11,
    liked: false,
  },
  {
    id: 5,
    nickname: '海的女儿',
    avatar: 'https://picsum.photos/seed/user5/60/60',
    time: '4天前',
    content: '蓝色大海的传说——海蓝宝石手串，清澈如海水，戴上它仿佛在海边漫步。',
    images: [
      'https://picsum.photos/seed/post5a/400/400',
      'https://picsum.photos/seed/post5b/400/400',
    ],
    likes: 91,
    comments: 27,
    liked: true,
  },
])

// ---------- 方法 ----------
const switchTag = (key) => {
  currentTag.value = key
  // 实际开发中这里会重新请求接口
  console.log('切换分类:', key)
}

const toggleLike = (id) => {
  const post = posts.value.find(p => p.id === id)
  if (post) {
    post.liked = !post.liked
    post.likes += post.liked ? 1 : -1
  }
}

const goPostDetail = (id) => {
  console.log('跳转帖子详情:', id)
}

const goComment = (id) => {
  console.log('跳转评论页:', id)
}

const sharePost = (id) => {
  console.log('分享帖子:', id)
}

const previewImage = (url) => {
  console.log('预览图片:', url)
  // 可以用 uni.previewImage 或 window.open
}

const handleSearch = () => {
  console.log('打开搜索')
}

const handlePublish = () => {
  console.log('打开发布页')
}

// 辅助方法：根据图片数量决定样式
const getImageClass = (count) => {
  if (count === 1) return 'single'
  if (count === 2) return 'double'
  if (count >= 3) return 'grid'
}
</script>

<style scoped>
.forum-page {
  background: #f8f9fa;
  min-height: 100vh;
  padding: 0 12px 20px;
}

/* ===== 顶部导航 ===== */
.forum-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 0 12px;
  background: #f8f9fa;
  position: sticky;
  top: 0;
  z-index: 10;
}
.forum-title {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a2e;
}
.header-actions {
  display: flex;
  gap: 16px;
}
.header-icon {
  font-size: 20px;
  cursor: pointer;
  padding: 4px;
}

/* ===== 分类标签滚动 ===== */
.tag-scroll {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding: 6px 0 14px;
  scrollbar-width: none;
}
.tag-scroll::-webkit-scrollbar { display: none; }
.tag-item {
  flex-shrink: 0;
  padding: 6px 16px;
  border-radius: 20px;
  background: #f1f3f5;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}
.tag-item.active {
  background: #7c3aed;
  color: #fff;
  font-weight: 600;
}

/* ===== 帖子卡片 ===== */
.post-card {
  background: #fff;
  border-radius: 16px;
  padding: 14px 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: transform 0.1s;
}
.post-card:active {
  transform: scale(0.99);
}

/* 用户信息 */
.post-user {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}
.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}
.user-info {
  display: flex;
  flex-direction: column;
}
.nickname {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
}
.time {
  font-size: 12px;
  color: #aaa;
}

/* 内容 */
.post-text {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  margin: 4px 0 10px;
}

/* 图片 */
.post-images {
  display: grid;
  gap: 4px;
  margin-top: 8px;
}
.post-images.single {
  grid-template-columns: 1fr;
}
.post-images.double {
  grid-template-columns: 1fr 1fr;
}
.post-images.grid {
  grid-template-columns: 1fr 1fr 1fr;
}
.post-img {
  width: 100%;
  aspect-ratio: 1 / 1;
  object-fit: cover;
  border-radius: 8px;
  cursor: zoom-in;
}

/* 互动栏 */
.post-actions {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
}
.action-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #888;
  cursor: pointer;
}
.action-icon {
  font-size: 18px;
}

/* ===== 发布浮动按钮 ===== */
.publish-fab {
  position: fixed;
  bottom: 90px;
  right: 20px;
  background: #7c3aed;
  color: #fff;
  padding: 12px 20px;
  border-radius: 30px;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(124, 58, 237, 0.4);
  cursor: pointer;
  z-index: 100;
  transition: transform 0.15s;
}
.publish-fab:active {
  transform: scale(0.94);
}

.bottom-safe {
  height: 80px;
}
</style>
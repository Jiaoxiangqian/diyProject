<template>
  <div class="points-page">
    <div class="header">
      <span class="back" @click="$router.back()">‹</span>
      <span class="title">积分明细</span>
    </div>

    <div class="summary">
      <span class="label">当前积分</span>
      <span class="value">{{ points }}</span>
    </div>

    <div class="list">
      <div v-for="item in list" :key="item.id" class="item">
        <div class="left">
          <span class="desc">{{ item.description || item.source }}</span>
          <span class="time">{{ formatTime(item.createTime) }}</span>
        </div>
        <span class="amount" :class="item.type === 1 ? 'income' : 'expense'">
          {{ item.type === 1 ? '+' : '' }}{{ item.amount }}
        </span>
      </div>
      <div v-if="list.length === 0" class="empty">暂无积分记录</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPointsLogs } from '@/api'

const points = ref(0)
const list = ref([])

const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  return `${d.getMonth()+1}-${d.getDate()} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
}

onMounted(async () => {
  try {
    const data = await getPointsLogs()
    // data 包含 { list, total }
    list.value = data.list || []
    // 从 store 或 userInfo 获取当前积分
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    points.value = userInfo.points || 0
  } catch (e) {
    console.error('加载积分明细失败', e)
  }
})
</script>

<style scoped>
.points-page { background: #f5f5f5; min-height: 100vh; padding-bottom: 20px; }
.header {
  display: flex; align-items: center; padding: 16px; background: #fff;
  border-bottom: 1px solid #eee;
}
.back { font-size: 28px; cursor: pointer; padding: 0 8px; color: #333; }
.title { font-size: 18px; font-weight: 600; flex: 1; text-align: center; margin-right: 36px; }

.summary {
  background: linear-gradient(135deg, #7c3aed, #a78bfa);
  margin: 16px;
  padding: 24px 20px;
  border-radius: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
}
.summary .label { font-size: 14px; opacity: 0.8; }
.summary .value { font-size: 28px; font-weight: 700; }

.list { background: #fff; margin: 0 16px; border-radius: 16px; overflow: hidden; }
.item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 14px 16px; border-bottom: 1px solid #f5f5f5;
}
.item:last-child { border-bottom: none; }
.left { display: flex; flex-direction: column; gap: 4px; }
.desc { font-size: 15px; color: #333; }
.time { font-size: 12px; color: #999; }
.amount { font-size: 16px; font-weight: 600; }
.income { color: #22c55e; }
.expense { color: #ef4444; }
.empty { text-align: center; padding: 40px 0; color: #999; font-size: 14px; }
</style>
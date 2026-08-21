<template>
  <div class="diy-editor">
    <!-- ===== 顶部工具栏 ===== -->
    <div class="top-bar">
      

      <div class="top-center-info">
        <div class="info-item">
          <span class="info-label">总价</span>
          <span class="info-value price-value">￥{{ totalPrice.toFixed(2) }}</span>
        </div>
        <span class="info-divider">|</span>
        <div class="info-item">
          <span class="info-label">手围</span>
          <span class="info-value" :class="wristClass">{{ wristDisplay }}</span>
        </div>
        <span v-if="fitText" class="fit-chip" :class="fitChipClass">{{ fitText }}</span>
      </div>

      <div class="top-actions">
      
        <span class="action-btn" @click="rulesModal = true">使用须知</span>
      </div>
    </div>

    <!-- ===== 预览区 ===== -->
    <div class="preview-section">
      <div class="preview-canvas"  ref="previewCanvasRef">
        <DiyPreview
          ref="previewRef"
          :beads="selectedBeads"
          @remove-bead="removeBead"
          @add-bead="handleAddBead"
          @reorder="handleReorder"
        />
      </div>

      <!-- 已选珠子清单 -->
      <div v-if="beadSummary.length > 0" class="chips-bar">
        <div class="chips-scroll">
          <div v-for="g in beadSummary" :key="g.specId" class="chip">
            <span class="chip-name">{{ g.materialName }} {{ g.size }}mm</span>
            <span class="chip-count">×{{ g.count }}</span>
            <span class="chip-price">￥{{ (Number(g.price) * g.count).toFixed(2) }}</span>
            <button class="chip-remove" title="删除一颗" @click="removeOne(g)">✕</button>
          </div>
        </div>
        <div class="chips-total">共 {{ selectedBeads.length }} 颗</div>
      </div>

      <div class="preview-actions">
        <button class="btn-clear" :disabled="selectedBeads.length === 0" @click="confirmClear">🗑️ 清空</button>
        <div class="actions-right">
          <button class="btn-save" @click="quickSave">保存</button>
          <button class="btn-complete" @click="finishModal = true">完成设计</button>
        </div>
      </div>
    </div>

    <!-- ===== 珠子选择区 ===== -->
    <div class="bead-selector">
      <!-- 加载中 -->
      <div v-if="loading" class="loading-state">
        <span class="spinner"></span>
        <span>加载珠子数据...</span>
      </div>

      <!-- 加载失败 -->
      <div v-else-if="loadError" class="no-data">
        <div class="error-box">
          <span>⚠️ {{ loadError }}</span>
          <button class="retry-btn" @click="loadBeads">重试</button>
        </div>
      </div>

      <!-- 无数据 -->
      <div v-else-if="categories.length === 0" class="no-data">
        <div class="error-box">
          <span>暂无珠子数据，请检查后端</span>
          <button class="retry-btn" @click="loadBeads">重试</button>
        </div>
      </div>

      <!-- 正常显示 -->
      <template v-else>
        <!-- 左侧分类栏 -->
        <div class="category-sidebar">
          <div
            v-for="cat in categories"
            :key="cat.categoryId"
            class="category-item"
            :class="{ active: currentCategoryId === cat.categoryId && !isSearching }"
            @click="selectCategory(cat.categoryId)"
          >
            {{ cat.categoryName }}
          </div>
        </div>

        <!-- 右侧珠子列表 -->
        <div class="bead-list">
          <div class="search-box">
            <span class="search-icon">🔍</span>
            <input
              v-model="searchKeyword"
              type="text"
              placeholder="搜索名称 / 尺寸，如：8mm"
              class="search-input"
            />
            <span v-if="searchKeyword" class="search-clear" @click="searchKeyword = ''">✕</span>
          </div>

          <div v-if="isSearching" class="search-hint">
            全部分类中搜索到 {{ searchTotal }} 个匹配材质
          </div>

          <div v-if="hasResults" class="bead-cards">
            <template v-for="group in displayGroups" :key="group.key">
              <div v-if="isSearching" class="group-header">{{ group.categoryName }}</div>
              <div v-for="material in group.materials" :key="material.materialId" class="bead-group">
                <div class="material-title">{{ material.materialName }}</div>
                <div class="spec-grid">
                  <div
                    v-for="spec in material.specs"
                    :key="spec.specId"
                    class="spec-item"
                    @click="addBead(spec, material.materialName)"
                  >
                    <img
                      :src="spec.image || material.image || defaultImage"
                      :alt="material.materialName + ' ' + spec.size + 'mm'"
                      class="spec-image"
                      loading="lazy"
                    />
                    <span class="spec-size">{{ spec.size }}mm</span>
                    <span class="spec-price">￥{{ spec.price }}</span>
                    <span v-if="Number(spec.pointsDeductible) > 0" class="spec-points">
                      可抵 {{ spec.pointsDeductible }}
                    </span>
                    <span v-if="specCountMap[spec.specId]" class="spec-badge">
                      {{ specCountMap[spec.specId] }}
                    </span>
                  </div>
                </div>
              </div>
            </template>
          </div>

          <!-- 空状态 -->
          <div v-else class="no-beads">
            <span>暂无匹配的珠子，换个关键词试试</span>
          </div>
        </div>
      </template>
    </div>

    <!-- ===== 使用须知弹窗 ===== -->
    <div v-if="rulesModal" class="modal-mask" @click.self="rulesModal = false">
      <div class="modal">
        <div class="modal-title">使用须知</div>
        <div class="modal-body">
          <p>1. 珠子尺寸以毫米（mm）为单位</p>
          <p>2. 点击左侧珠子卡片即可添加到手串</p>
          <p>3. 在预览区拖拽珠子可调整顺序</p>
          <p>4. 将珠子拖出圆圈，或双击珠子可删除</p>
          <p>5. 价格以人民币计算，可抵扣积分以实际为准</p>
        </div>
        <button class="modal-btn primary" @click="rulesModal = false">知道了</button>
      </div>
    </div>

    <!-- ===== 清空确认 ===== -->
    <div v-if="clearModal" class="modal-mask" @click.self="clearModal = false">
      <div class="modal">
        <div class="modal-title">清空设计</div>
        <div class="modal-body">确定要移除全部 {{ selectedBeads.length }} 颗珠子吗？</div>
        <div class="modal-actions">
          <button class="modal-btn ghost" @click="clearModal = false">取消</button>
          <button class="modal-btn danger" @click="clearAllBeads">确认清空</button>
        </div>
      </div>
    </div>

    <!-- ===== 完成设计 ===== -->
    <div v-if="finishModal" class="modal-mask" @click.self="finishModal = false">
      <div class="modal">
        <div class="modal-title">完成设计</div>
        <div class="modal-body">
          <div class="field">
            <label class="field-label">设计名称</label>
            <input v-model="designName" class="field-input" maxlength="20" placeholder="给我的手串起个名字" />
          </div>
          <div class="field field-row">
            <label class="field-label">公开分享</label>
            <label class="switch">
              <input v-model="isPublic" type="checkbox" />
              <span class="slider"></span>
            </label>
          </div>
          <div class="summary-line">
            共 {{ selectedBeads.length }} 颗 · 手围 {{ wristDisplay }} · ￥{{ totalPrice.toFixed(2) }}
          </div>
        </div>
        <div class="modal-actions">
          <button class="modal-btn ghost" @click="finishModal = false">取消</button>
          <button class="modal-btn primary" :disabled="saving" @click="completeDesign">
            {{ saving ? '保存中...' : '确认完成' }}
          </button>
        </div>
      </div>
    </div>

    <!-- ===== Toast ===== -->
    <transition-group name="toast" tag="div" class="toast-wrap">
      <div v-for="t in toasts" :key="t.id" class="toast" :class="'toast-' + t.type">
        <span class="toast-msg">{{ t.message }}</span>
        <button v-if="t.action" class="toast-action" @click="t.action(); dismissToast(t.id)">
          {{ t.actionText || '撤销' }}
        </button>
        <span class="toast-close" @click="dismissToast(t.id)">✕</span>
      </div>
    </transition-group>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { getBeads, saveDiy } from '@/api'
import DiyPreview from '@/components/DiyPreview.vue'
import html2canvas from 'html2canvas'
import { nextTick } from 'vue'

const router = useRouter()
const previewRef = ref(null)
const previewCanvasRef = ref(null)

// ---------- 状态 ----------
const loading = ref(true)
const loadError = ref('')
const categories = ref([])
const currentCategoryId = ref(null)
const selectedBeads = ref([])
const searchKeyword = ref('')
const designName = ref('我的手串')
const isPublic = ref(false)
const saving = ref(false)
const defaultImage = 'https://picsum.photos/seed/default/80/80'

// ---------- 弹窗 & Toast ----------
const rulesModal = ref(false)
const clearModal = ref(false)
const finishModal = ref(false)

const toasts = ref([])
let toastSeq = 0
const dismissToast = (id) => { toasts.value = toasts.value.filter(t => t.id !== id) }
const showToast = (message, opts = {}) => {
  const id = ++toastSeq
  const duration = opts.duration || 3000
  toasts.value.push({
    id,
    message,
    type: opts.type || 'info',
    action: opts.action,
    actionText: opts.actionText,
  })
  setTimeout(() => dismissToast(id), duration)
}
const captureCover = async () => {
  const el = previewCanvasRef.value
  if (!el) {
    console.warn('预览容器不存在，使用占位图')
    return 'https://picsum.photos/seed/default/400/400'
  }
  try {
    await nextTick()  // 等待 DOM 更新
    const scale = window.devicePixelRatio || 2  // 使用设备像素比，至少 2x
    const canvas = await html2canvas(el, {
      scale: scale,
      backgroundColor: '#f5f3ee',
      useCORS: true,
      logging: false,
      // 不指定 width/height，让 canvas 根据元素尺寸和 scale 自动计算
    })
    // 以高质量 JPEG 输出
    return canvas.toDataURL('image/jpeg', 0.95)
  } catch (error) {
    console.error('截图失败:', error)
    return 'https://picsum.photos/seed/diy' + Date.now() + '/400/400'
  }
}

// ---------- 撤销 / 重做 ----------
const clone = (v) => JSON.parse(JSON.stringify(v))
const history = ref([clone([])])
const historyIndex = ref(0)
const canUndo = computed(() => historyIndex.value > 0)
const canRedo = computed(() => historyIndex.value < history.value.length - 1)

// 记录当前状态（在每次修改前调用）
const recordState = () => {
  history.value = history.value.slice(0, historyIndex.value + 1)
  history.value.push(clone(selectedBeads.value))
  if (history.value.length > 60) history.value.shift()
  historyIndex.value = history.value.length - 1
}
const undo = () => {
  if (!canUndo.value) return
  historyIndex.value--
  selectedBeads.value = clone(history.value[historyIndex.value])
}
const redo = () => {
  if (!canRedo.value) return
  historyIndex.value++
  selectedBeads.value = clone(history.value[historyIndex.value])
}

const onKeydown = (e) => {
  const tag = (e.target.tagName || '').toLowerCase()
  if (tag === 'input' || tag === 'textarea' || e.isComposing) return
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'z') {
    e.preventDefault()
    if (e.shiftKey) redo()
    else undo()
  } else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'y') {
    e.preventDefault()
    redo()
  }
}

// ---------- 计算属性 ----------
const currentCategory = computed(() =>
  categories.value.find(c => c.categoryId === currentCategoryId.value) || null
)
const currentMaterials = computed(() => currentCategory.value?.materials || [])

const isSearching = computed(() => searchKeyword.value.trim() !== '')

// 展示分组：未搜索时 = 当前分类；搜索时 = 全部分类的匹配结果
const displayGroups = computed(() => {
  const kw = searchKeyword.value.trim().toLowerCase()
  if (!kw) {
    const cat = currentCategory.value
    return cat ? [{ key: cat.categoryId, categoryName: cat.categoryName, materials: cat.materials || [] }] : []
  }
  const groups = []
  categories.value.forEach(cat => {
    const matched = (cat.materials || []).filter(m => {
      if (m.materialName.toLowerCase().includes(kw)) return true
      if (cat.categoryName.toLowerCase().includes(kw)) return true
      return (m.specs || []).some(s =>
        String(s.size).includes(kw) || String(s.price).includes(kw)
      )
    })
    if (matched.length) groups.push({ key: cat.categoryId, categoryName: cat.categoryName, materials: matched })
  })
  return groups
})

const hasResults = computed(() => displayGroups.value.some(g => g.materials.length > 0))
const searchTotal = computed(() =>
  displayGroups.value.reduce((s, g) => s + g.materials.length, 0)
)

// ---------- 手围计算 ----------
const wristSize = computed(() => {
  if (selectedBeads.value.length === 0) return 0
  const total = selectedBeads.value.reduce((s, b) => s + (Number(b.size) || 0), 0)
  return total + 20 // +2cm 余量
})
const wristDisplay = computed(() => {
  const size = wristSize.value
  if (size === 0) return '--'
  return `${(size / 10).toFixed(1)} cm`
})
const wristClass = computed(() => {
  const cm = wristSize.value / 10
  if (cm === 0) return ''
  if (cm < 14) return 'wrist-warning'
  if (cm <= 20) return 'wrist-normal'
  return 'wrist-large'
})
const fitText = computed(() => {
  const cm = wristSize.value / 10
  if (cm === 0) return ''
  if (cm < 14) return '偏小'
  if (cm <= 20) return '合适'
  return '偏大'
})
const fitChipClass = computed(() => {
  const cm = wristSize.value / 10
  if (cm === 0) return ''
  if (cm < 14) return 'fit-warning'
  if (cm <= 20) return 'fit-ok'
  return 'fit-large'
})

// ---------- 总价 ----------
const totalPrice = computed(() =>
  selectedBeads.value.reduce((sum, b) => sum + (Number(b.price) || 0), 0)
)

// 每个规格当前已选数量
const specCountMap = computed(() => {
  const map = {}
  selectedBeads.value.forEach(b => {
    map[b.specId] = (map[b.specId] || 0) + 1
  })
  return map
})

// 已选珠子汇总（按规格分组）
const beadSummary = computed(() => {
  const map = new Map()
  selectedBeads.value.forEach(b => {
    const key = String(b.specId)
    const group = map.get(key) || { ...b, count: 0 }
    group.count++
    map.set(key, group)
  })
  return [...map.values()]
})

// ---------- 加载数据 ----------
const loadBeads = async () => {
  loading.value = true
  loadError.value = ''
  try {
    const data = await getBeads()
    categories.value = data || []
    if (categories.value.length > 0) {
      currentCategoryId.value = categories.value[0].categoryId
    } else {
      currentCategoryId.value = null
    }
  } catch (error) {
    console.error('加载珠子失败:', error)
    loadError.value = '加载珠子数据失败，请检查后端服务是否启动'
  } finally {
    loading.value = false
  }
}

// ---------- 分类 & 搜索 ----------
const selectCategory = (categoryId) => {
  currentCategoryId.value = categoryId
  searchKeyword.value = ''
}

// ---------- 添加 / 删除珠子 ----------
const addBead = (spec, materialName) => {
  previewRef.value?.addBeadWithAnimation(spec, materialName)
}

// 动画结束后由预览组件回调
const handleAddBead = (bead) => {
  recordState()
  selectedBeads.value.push(bead)
}

const removeBead = (bead) => {
  const idx = selectedBeads.value.findIndex(b => b.uid ? b.uid === bead.uid : b === bead)
  if (idx === -1) return
  recordState()
  selectedBeads.value.splice(idx, 1)
}

// 从已选清单中删除该规格的一颗
const removeOne = (group) => {
  const bead = selectedBeads.value.find(b => b.specId === group.specId)
  if (bead) removeBead(bead)
}

const handleReorder = (newBeads) => {
  recordState()
  selectedBeads.value = newBeads
}

const confirmClear = () => {
  if (selectedBeads.value.length > 0) clearModal.value = true
}

const clearAllBeads = () => {
  if (selectedBeads.value.length === 0) return
  recordState()
  selectedBeads.value = []
  clearModal.value = false
  showToast('已清空设计', { action: () => undo(), actionText: '撤销' })
}

// ---------- 保存 ----------
const buildPayload = (name, cover) => ({
  name,
  wristSize: Number((wristSize.value / 10).toFixed(1)),
  coverImage: cover || 'https://picsum.photos/seed/diy' + Date.now() + '/400/400',
  isPublic: isPublic.value ? 1 : 0,
  beads: selectedBeads.value.map((b, idx) => ({ specId: b.specId, position: idx })),
})

// 快速保存（草稿，不跳转）
const quickSave = async () => {
  if (selectedBeads.value.length === 0) {
    showToast('请至少添加一颗珠子', { type: 'error' })
    return
  }
  saving.value = true
  try {
    const cover = await captureCover()          // ✅ 截图
    const name = designName.value.trim() || '我的手串'
    await saveDiy(buildPayload(name, cover))   // 传入截图
    showToast('已保存到「我的设计」', {
      type: 'success',
      action: () => router.push('/diy/my-designs'),
      actionText: '查看',
    })
  } catch (error) {
    console.error('保存失败:', error)
    showToast('保存失败：' + (error.message || '未知错误'), { type: 'error' })
  } finally {
    saving.value = false
  }
}

// 完成设计（弹窗确认后保存并跳转）
const completeDesign = async () => {
  if (selectedBeads.value.length === 0) {
    showToast('请至少添加一颗珠子', { type: 'error' })
    return
  }
  if (!designName.value.trim()) {
    showToast('请填写设计名称', { type: 'error' })
    return
  }
  saving.value = true
  try {
    const cover = await captureCover()          // ✅ 截图
    await saveDiy(buildPayload(designName.value.trim(), cover))
    finishModal.value = false
    showToast('设计完成，已保存！', { type: 'success' })
    // ✅ 新增：清空设计，留在当前页面
    selectedBeads.value = []                // 清空珠子
    designName.value = '我的手串'           // 重置名称
    isPublic.value = false                 // 重置公开状态
    // 重置历史记录
    history.value = [[]]
    historyIndex.value = 0
  } catch (error) {
    console.error('保存失败:', error)
    showToast('保存失败：' + (error.message || '未知错误'), { type: 'error' })
  } finally {
    saving.value = false
  }
}

// ---------- 生命周期 ----------
onMounted(() => {
  loadBeads()
  window.addEventListener('keydown', onKeydown)
})
onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
})
</script>

<style scoped>
/* ===== 整体布局：固定视口，不再滚动跳动 ===== */
.diy-editor {
  display: flex;
  flex-direction: column;
  background: #f5f3ee;
  min-height: 116vh;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* ===== 顶部栏 ===== */
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  padding: 0 14px;
  height: 46px;
  background: #ffffff;
  border-bottom: 1px solid #eee;
  flex-shrink: 0;
  z-index: 10;
}

.top-brand {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
}

.brand-logo {
  font-size: 16px;
}

.brand-name {
  font-size: 14px;
  font-weight: 700;
  color: #1a1a2e;
  white-space: nowrap;
}

.top-center-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 auto;
}

.info-item {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #999;
  font-weight: 500;
}

.info-value {
  font-size: 16px;
  font-weight: 600;
}

.price-value {
  color: #e11d48;
}

.info-divider {
  color: #eee;
  font-size: 16px;
}

.wrist-normal { color: #22c55e; }
.wrist-warning { color: #f59e0b; }
.wrist-large { color: #3b82f6; }

.fit-chip {
  font-size: 11px;
  padding: 1px 8px;
  border-radius: 999px;
  font-weight: 500;
}
.fit-ok { color: #16a34a; background: #e8f7ee; }
.fit-warning { color: #d97706; background: #fdf3e3; }
.fit-large { color: #2563eb; background: #eaf1fe; }

.top-actions {
  display: flex;
  align-items: center;
  gap: 6px;
}

.icon-btn {
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 8px;
  background: #f3f1ec;
  color: #555;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.15s;
  line-height: 1;
}

.icon-btn:hover:not(:disabled) {
  background: #e8e4dc;
  color: #7c3aed;
}

.icon-btn:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.action-btn {
  font-size: 13px;
  color: #666;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 12px;
  transition: background 0.2s;
  white-space: nowrap;
}

.action-btn:hover {
  background: #f0f0f0;
}

/* ===== 预览区 ===== */
.preview-section {
  flex: 1 1 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 10px 12px 8px;
  background: #f5f3ee;
}

.preview-canvas {
  width: 100%;
  max-width: 400px;
  aspect-ratio: 1 / 1;
  margin: 0 auto;
  background: #f5f3ee;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

/* ===== 已选清单 chips ===== */
.chips-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
  flex-shrink: 0;
}

.chips-scroll {
  flex: 1;
  display: flex;
  gap: 6px;
  overflow-x: auto;
  scrollbar-width: none;
  min-width: 0;
}

.chips-scroll::-webkit-scrollbar { display: none; }

.chip {
  display: flex;
  align-items: center;
  gap: 5px;
  background: #ffffff;
  border: 1px solid #eee;
  border-radius: 999px;
  padding: 3px 6px 3px 10px;
  font-size: 12px;
  white-space: nowrap;
  flex-shrink: 0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.chip-name {
  color: #333;
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.chip-count {
  color: #7c3aed;
  font-weight: 600;
}

.chip-price {
  color: #e11d48;
  font-weight: 500;
}

.chip-remove {
  width: 18px;
  height: 18px;
  border: none;
  border-radius: 50%;
  background: #f1f3f5;
  color: #999;
  font-size: 10px;
  cursor: pointer;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s;
}

.chip-remove:hover {
  background: #fee2e2;
  color: #ef4444;
}

.chips-total {
  flex-shrink: 0;
  font-size: 12px;
  color: #888;
  background: #fff;
  border-radius: 999px;
  padding: 3px 10px;
  border: 1px solid #eee;
}

/* ===== 操作按钮 ===== */
.preview-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  margin-top: 8px;
  flex-shrink: 0;
}

.actions-right {
  display: flex;
  gap: 10px;
}

.btn-clear {
  padding: 6px 14px;
  border: none;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  background: #f1f3f5;
  color: #666;
  transition: all 0.2s;
}

.btn-clear:hover:not(:disabled) {
  background: #fee2e2;
  color: #ef4444;
}

.btn-clear:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.btn-save,
.btn-complete {
  padding: 6px 20px;
  border: none;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.btn-save {
  background: #7c3aed;
  color: #fff;
}

.btn-complete {
  background: #2d3436;
  color: #fff;
}

.btn-save:hover,
.btn-complete:hover {
  opacity: 0.85;
}

/* ===== 珠子选择区 ===== */
.bead-selector {
  flex-shrink: 0;
  height: clamp(240px, 70vh, 340px);
  display: flex;
  background: #ffffff;
  border-top: 1px solid #eee;
  border-radius: 20px 20px 0 0;
  overflow: hidden;
}

.loading-state,
.no-data {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #999;
  font-size: 14px;
}

.spinner {
  width: 26px;
  height: 26px;
  border: 3px solid #e8e4dc;
  border-top-color: #7c3aed;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.retry-btn {
  padding: 5px 18px;
  border: none;
  border-radius: 14px;
  background: #7c3aed;
  color: #fff;
  font-size: 13px;
  cursor: pointer;
}

.retry-btn:hover {
  opacity: 0.85;
}

/* ===== 左侧分类栏 ===== */
.category-sidebar {
  width: 72px;
  flex-shrink: 0;
  background: #faf8f5;
  padding: 10px 0;
  overflow-y: auto;
  border-right: 1px solid #eee;
}

.category-item {
  padding: 8px 6px;
  text-align: center;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  border-left: 3px solid transparent;
  transition: all 0.2s;
  word-break: break-all;
  line-height: 1.3;
}

.category-item:hover {
  background: #f0ede8;
}

.category-item.active {
  color: #7c3aed;
  font-weight: 600;
  background: #f0ede8;
  border-left-color: #7c3aed;
}

/* ===== 右侧珠子列表 ===== */
.bead-list {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 10px 12px 0;
  overflow: hidden;
  min-width: 0;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 6px;
  background: #f5f3ee;
  border-radius: 18px;
  padding: 5px 14px;
  margin-bottom: 6px;
  flex-shrink: 0;
}

.search-icon {
  font-size: 14px;
  color: #999;
}

.search-input {
  flex: 1;
  border: none;
  background: transparent;
  outline: none;
  font-size: 13px;
  padding: 5px 0;
  min-width: 0;
}

.search-input::placeholder {
  color: #bbb;
}

.search-clear {
  font-size: 12px;
  color: #bbb;
  cursor: pointer;
  padding: 2px 4px;
  border-radius: 50%;
}

.search-clear:hover {
  color: #666;
  background: #e8e4dc;
}

.search-hint {
  font-size: 11px;
  color: #7c3aed;
  margin-bottom: 6px;
  flex-shrink: 0;
}

/* ===== 珠子卡片 ===== */
.bead-cards {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-right: 2px;
  padding-bottom: 12px;
}

.bead-cards::-webkit-scrollbar {
  width: 3px;
}

.bead-cards::-webkit-scrollbar-track {
  background: transparent;
}

.bead-cards::-webkit-scrollbar-thumb {
  background: #ddd;
  border-radius: 4px;
}

.group-header {
  font-size: 12px;
  font-weight: 600;
  color: #7c3aed;
  padding: 2px 4px;
  border-left: 3px solid #7c3aed;
  background: #f5f0ff;
  border-radius: 0 8px 8px 0;
  flex-shrink: 0;
}

.bead-group {
  background: #faf8f5;
  border-radius: 12px;
  padding: 10px 12px;
  flex-shrink: 0;
}

.material-title {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 8px;
  padding-left: 2px;
}

.spec-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(92px, 1fr));
  gap: 10px;
}

.spec-item {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 4px 6px;
  background: #ffffff;
  border-radius: 12px;
  border: 1px solid #eee;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.spec-item:hover {
  border-color: #7c3aed;
  background: #f5f0ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(124, 58, 237, 0.12);
}

.spec-item:active {
  transform: scale(0.95);
}

.spec-image {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #e8e8e8;
  margin-bottom: 4px;
  background: #fff;
}

.spec-size {
  font-size: 13px;
  font-weight: 500;
  color: #333;
}

.spec-price {
  font-size: 14px;
  font-weight: 600;
  color: #e11d48;
}

.spec-points {
  font-size: 10px;
  color: #7c3aed;
  background: #ede8f5;
  padding: 0 6px;
  border-radius: 8px;
  margin-top: 2px;
}

/* 已选数量角标 */
.spec-badge {
  position: absolute;
  top: -6px;
  right: -6px;
  min-width: 18px;
  height: 18px;
  padding: 0 4px;
  border-radius: 999px;
  background: #7c3aed;
  color: #fff;
  font-size: 11px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 6px rgba(124, 58, 237, 0.4);
}

.no-beads {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #bbb;
  font-size: 14px;
}

/* ===== 弹窗 ===== */
.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
  animation: fadeIn 0.2s ease;
}

.modal {
  width: min(320px, 86vw);
  background: #fff;
  border-radius: 18px;
  padding: 20px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.18);
  animation: popIn 0.22s ease;
}

.modal-title {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 12px;
}

.modal-body {
  font-size: 13px;
  color: #555;
  line-height: 1.7;
}

.modal-body p {
  margin: 4px 0;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 16px;
}

.modal-btn {
  padding: 7px 18px;
  border: none;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.15s;
}

.modal-btn:hover {
  opacity: 0.85;
}

.modal-btn.primary {
  background: #7c3aed;
  color: #fff;
  width: 100%;
  margin-top: 6px;
}

.modal-btn.ghost {
  background: #f1f3f5;
  color: #666;
}

.modal-btn.danger {
  background: #ef4444;
  color: #fff;
}

.modal-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 表单 */
.field {
  margin-bottom: 12px;
}

.field-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.field-label {
  display: block;
  font-size: 12px;
  color: #888;
  margin-bottom: 6px;
}

.field-row .field-label {
  margin-bottom: 0;
}

.field-input {
  width: 100%;
  box-sizing: border-box;
  padding: 8px 12px;
  border: 1px solid #e5e2db;
  border-radius: 10px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;
}

.field-input:focus {
  border-color: #7c3aed;
}

.summary-line {
  font-size: 12px;
  color: #888;
  background: #f7f5f0;
  border-radius: 10px;
  padding: 8px 12px;
}

/* 开关 */
.switch {
  position: relative;
  width: 44px;
  height: 24px;
  display: inline-block;
  flex-shrink: 0;
}

.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  position: absolute;
  inset: 0;
  background: #ddd;
  border-radius: 24px;
  transition: 0.2s;
  cursor: pointer;
}

.slider::before {
  content: '';
  position: absolute;
  width: 18px;
  height: 18px;
  left: 3px;
  top: 3px;
  background: #fff;
  border-radius: 50%;
  transition: 0.2s;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);
}

.switch input:checked + .slider {
  background: #7c3aed;
}

.switch input:checked + .slider::before {
  transform: translateX(20px);
}

/* ===== Toast ===== */
.toast-wrap {
  position: fixed;
  bottom: 80px;  /* 上移 */
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  z-index: 200;
  pointer-events: none;
}

.toast {
  display: flex;
  align-items: center;
  gap: 10px;
  max-width: 88vw;
  padding: 10px 16px;
  border-radius: 14px;
  background: rgba(35, 35, 40, 0.92);
  color: #fff;
  font-size: 13px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.25);
  pointer-events: auto;
}

.toast-success { background: rgba(22, 101, 52, 0.94); }
.toast-error { background: rgba(185, 28, 28, 0.94); }

.toast-action {
  border: none;
  background: rgba(255, 255, 255, 0.18);
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 999px;
  cursor: pointer;
  flex-shrink: 0;
}

.toast-action:hover {
  background: rgba(255, 255, 255, 0.3);
}

.toast-close {
  color: rgba(255, 255, 255, 0.6);
  font-size: 11px;
  cursor: pointer;
  flex-shrink: 0;
}

.toast-enter-active,
.toast-leave-active {
  transition: all 0.3s ease;
}

.toast-enter-from {
  opacity: 0;
  transform: translateY(16px);
}

.toast-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

/* ===== 动画 ===== */
@keyframes fadeIn {
  from { opacity: 0; }
}

@keyframes popIn {
  from { transform: scale(0.92); opacity: 0; }
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .top-bar {
    padding: 0 10px;
  }

  .brand-name {
    font-size: 13px;
  }

  .preview-actions {
    gap: 8px;
  }

  .btn-save,
  .btn-complete {
    padding: 5px 14px;
    font-size: 12px;
  }

  .category-sidebar {
    width: 58px;
  }

  .category-item {
    font-size: 11px;
    padding: 6px 4px;
  }

  .bead-list {
    padding: 8px 10px 0;
  }

  .bead-group {
    padding: 8px 10px;
  }

  .spec-grid {
    grid-template-columns: repeat(auto-fill, minmax(78px, 1fr));
    gap: 8px;
  }

  .spec-image {
    width: 42px;
    height: 42px;
  }

  .spec-size {
    font-size: 12px;
  }

  .spec-price {
    font-size: 12px;
  }

  .material-title {
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .brand-name {
    display: none;
  }

  .info-label {
    font-size: 10px;
  }

  .info-value {
    font-size: 14px;
  }

  .bead-selector {
    height: 48vh;
  }

  .category-sidebar {
    width: 48px;
  }

  .category-item {
    font-size: 10px;
    padding: 4px 2px;
  }

  .spec-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 6px;
  }

  .spec-item {
    padding: 6px 4px 4px;
  }

  .spec-image {
    width: 38px;
    height: 38px;
  }

  .spec-size {
    font-size: 10px;
  }

  .spec-price {
    font-size: 11px;
  }

  .spec-points {
    font-size: 8px;
    padding: 0 4px;
  }

  .bead-group {
    padding: 6px 8px;
  }

  .material-title {
    font-size: 12px;
    margin-bottom: 6px;
  }

  .chip-name {
    max-width: 80px;
  }

  .chips-total {
    display: none;
  }
}
</style>

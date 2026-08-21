<template>
  <div class="diy-preview-wrapper">
    <canvas
      ref="canvasRef"
      @mousedown="handleMouseDown"
      @mousemove="handleMouseMove"
      @mouseup="handleMouseUp"
      @mouseleave="handleMouseLeave"
      @dblclick="handleDblClick"
      @touchstart="handleTouchStart"
      @touchmove="handleTouchMove"
      @touchend="handleTouchEnd"
    ></canvas>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'

const props = defineProps({
  beads: { type: Array, default: () => [] },
})
const emit = defineEmits(['remove-bead', 'add-bead', 'reorder'])

const canvasRef = ref(null)
const cw = ref(400)
const ch = ref(300)

const hoverIndex = ref(null)
const dragIndex = ref(null)
const dragAngle = ref(null)
const isDragging = ref(false)
const startPos = ref({ x: 0, y: 0 })
const insertGapIndex = ref(null)
const pointerPos = ref(null)

const animatingBeads = ref([])
const deletingBeads = ref([])
const deleteAnimating = ref(false)
let uidSeed = 0
const newUid = () => `${Date.now().toString(36)}-${++uidSeed}`
let rafPending = false

// ================= 颜色映射 =================
const colorMap = {
  '白水晶': '#f0f4f8', '白水晶圆珠': '#f0f4f8', '白水晶立方体': '#e8eef5',
  '白水晶随形': '#e0e8f0', '白水晶钻切': '#f5f8fc', '白水晶小熊': '#eaeef5',
  '白水晶蝴蝶结': '#eceff5', '白水晶Kitty猫': '#e8ecf2', '白水晶双尖': '#dce6f0',
  '白水晶立方': '#e8eef5', '白水晶小熊(大)': '#eaeef5', '白水晶小熊(小)': '#eceff5',
  '粉水晶': '#f8c8d8', '粉水晶圆珠': '#f8c8d8', '粉水晶随形': '#f0c0d0',
  '粉水晶钻切': '#fcd8e8', '黄水晶': '#f5d060', '黄水晶圆珠': '#f5d060',
  '彩虹黄水晶': '#f0c848', '巴西黄水晶': '#f5d060', '茶晶': '#c4b0a0',
  '茶晶圆珠': '#c4b0a0', '茶晶随形': '#b8a090', '紫水晶': '#c8a0d8',
  '紫水晶圆珠': '#c8a0d8', '紫水晶钻切': '#d8b0e8', '紫水晶随形': '#c098d0',
  '发晶': '#c8b080', '黑发晶': '#5a5a5a', '黑发晶圆珠': '#5a5a5a',
  '草莓晶': '#f0a0a0', '草莓晶圆珠': '#f0a0a0', '兔毛水晶': '#e8d8c8',
  '兔毛水晶圆珠': '#e8d8c8', '黑金超': '#3a3a3a', '黑金超圆珠': '#3a3a3a',
  '幽灵水晶': '#b8c8d8', '幽灵水晶圆珠': '#b8c8d8', '白阿塞': '#f0f4f0',
  '白阿塞圆珠': '#f0f4f0',
}

const getBeadColor = (name) => {
  if (colorMap[name]) return colorMap[name]
  for (const [key, value] of Object.entries(colorMap)) {
    if (name.includes(key)) return value
  }
  return '#cccccc'
}

const lighten = (hex, p) => {
  const num = parseInt(hex.replace('#', ''), 16)
  const amt = Math.round(2.55 * p)
  const R = Math.min(255, (num >> 16) + amt)
  const G = Math.min(255, ((num >> 8) & 0x00FF) + amt)
  const B = Math.min(255, (num & 0x0000FF) + amt)
  return `#${(1 << 24 | R << 16 | G << 8 | B).toString(16).slice(1)}`
}

const darken = (hex, p) => {
  const num = parseInt(hex.replace('#', ''), 16)
  const amt = Math.round(2.55 * p)
  const R = Math.max(0, (num >> 16) - amt)
  const G = Math.max(0, ((num >> 8) & 0x00FF) - amt)
  const B = Math.max(0, (num & 0x0000FF) - amt)
  return `#${(1 << 24 | R << 16 | G << 8 | B).toString(16).slice(1)}`
}

const getBeadPixelSize = (mm) => {
  if (!mm) return 30
  return Math.min(Math.max(28 * Math.pow(Number(mm) / 6, 1.15), 20), 64)
}

// ================= 形状识别 =================
const shapeOf = (name) => {
  const n = name || ''
  if (n.includes('立方')) return 'cube'
  if (n.includes('钻切')) return 'facet'
  if (n.includes('随形')) return 'freeform'
  if (/小熊|kitty|蝴蝶结|花朵|爱心|星|月亮|动物|卡通/i.test(n)) return 'emoji'
  return 'round'
}

const emojiOf = (name) => {
  const n = name || ''
  if (n.includes('小熊')) return '🐻'
  if (/kitty/i.test(n)) return '🐱'
  if (n.includes('蝴蝶结')) return '🎀'
  if (n.includes('花朵')) return '🌸'
  if (n.includes('爱心')) return '❤️'
  if (n.includes('星')) return '⭐'
  if (n.includes('月亮')) return '🌙'
  if (n.includes('动物')) return '🐾'
  return '✨'
}

// ================= 绘制辅助 =================
const roundRectPath = (ctx, x, y, w, h, r) => {
  const rr = Math.min(r, w / 2, h / 2)
  ctx.moveTo(x + rr, y)
  ctx.arcTo(x + w, y, x + w, y + h, rr)
  ctx.arcTo(x + w, y + h, x, y + h, rr)
  ctx.arcTo(x, y + h, x, y, rr)
  ctx.arcTo(x, y, x + w, y, rr)
  ctx.closePath()
}

const blobPath = (ctx, x, y, r) => {
  const spikes = 8
  ctx.moveTo(x + r, y)
  for (let i = 1; i <= spikes; i++) {
    const a = (i / spikes) * Math.PI * 2
    const rr = r * (0.85 + 0.15 * Math.sin(i * 2.4 + 1))
    const ctrlA = a - 0.45
    ctx.quadraticCurveTo(
      x + r * 1.05 * Math.cos(ctrlA),
      y + r * 1.05 * Math.sin(ctrlA),
      x + rr * Math.cos(a),
      y + rr * Math.sin(a)
    )
  }
  ctx.closePath()
}

const drawFacets = (ctx, x, y, r) => {
  ctx.save()
  ctx.strokeStyle = 'rgba(255,255,255,0.5)'
  ctx.lineWidth = 1
  for (let i = 0; i < 4; i++) {
    const a = (i / 4) * Math.PI + 0.35
    ctx.beginPath()
    ctx.moveTo(x, y)
    ctx.lineTo(x + r * Math.cos(a), y + r * Math.sin(a))
    ctx.stroke()
  }
  ctx.strokeStyle = 'rgba(0,0,0,0.07)'
  ctx.beginPath()
  ctx.arc(x, y, r * 0.55, 0, Math.PI * 2)
  ctx.stroke()
  ctx.restore()
}

const drawCubeBevel = (ctx, x, y, r) => {
  const s = r * 0.72
  ctx.save()
  ctx.strokeStyle = 'rgba(255,255,255,0.7)'
  ctx.lineWidth = 2
  ctx.beginPath(); ctx.moveTo(x - s, y - s); ctx.lineTo(x + s, y - s); ctx.stroke()
  ctx.strokeStyle = 'rgba(0,0,0,0.18)'
  ctx.lineWidth = 1.5
  ctx.beginPath(); ctx.moveTo(x - s, y + s); ctx.lineTo(x + s, y + s); ctx.stroke()
  ctx.strokeStyle = 'rgba(255,255,255,0.35)'
  ctx.beginPath()
  ctx.moveTo(x - s, y - s); ctx.lineTo(x, y - s * 0.55); ctx.lineTo(x, y + s * 0.55); ctx.lineTo(x - s, y + s)
  ctx.moveTo(x + s, y - s); ctx.lineTo(x, y - s * 0.55); ctx.lineTo(x, y + s * 0.55); ctx.lineTo(x + s, y + s)
  ctx.stroke()
  ctx.restore()
}

// 绘制一颗珠子（支持形状 / 高亮 / 拖拽 / 透明）
const drawBead = (ctx, x, y, sizePx, color, opts = {}) => {
  const { isHover = false, isDrag = false, alpha = 1, shape = 'round', emoji = '', label = '', ringColor = null, dim = false } = opts
  const radius = sizePx / 2
  const scale = (isHover || isDrag) ? 1.1 : 1.0
  const fr = radius * scale

  ctx.save()
  if (alpha < 1 || dim) ctx.globalAlpha = dim ? 0.72 : alpha

  ctx.shadowColor = 'rgba(0,0,0,0.14)'
  ctx.shadowBlur = 8
  ctx.shadowOffsetX = 2
  ctx.shadowOffsetY = 3

  const grad = ctx.createRadialGradient(x - fr * 0.3, y - fr * 0.3, fr * 0.1, x, y, fr)
  grad.addColorStop(0, lighten(color, 40))
  grad.addColorStop(0.5, color)
  grad.addColorStop(1, darken(color, 30))

  ctx.beginPath()
  if (shape === 'cube') {
    roundRectPath(ctx, x - fr * 0.72, y - fr * 0.72, fr * 1.44, fr * 1.44, fr * 0.26)
  } else if (shape === 'freeform') {
    blobPath(ctx, x, y, fr)
  } else {
    ctx.arc(x, y, fr, 0, Math.PI * 2)
  }
  ctx.fillStyle = grad
  ctx.fill()
  ctx.shadowColor = 'transparent'

  // 高光
  if (shape === 'cube') {
    const lg = ctx.createLinearGradient(x - fr, y - fr, x + fr, y + fr)
    lg.addColorStop(0, 'rgba(255,255,255,0.4)')
    lg.addColorStop(0.4, 'rgba(255,255,255,0)')
    ctx.beginPath()
    roundRectPath(ctx, x - fr * 0.72, y - fr * 0.72, fr * 1.44, fr * 1.44, fr * 0.26)
    ctx.fillStyle = lg
    ctx.fill()
  } else {
    const hl = ctx.createRadialGradient(x - fr * 0.35, y - fr * 0.35, 0, x - fr * 0.35, y - fr * 0.35, fr * 0.45)
    hl.addColorStop(0, 'rgba(255,255,255,0.7)')
    hl.addColorStop(1, 'rgba(255,255,255,0)')
    ctx.beginPath()
    ctx.arc(x, y, fr, 0, Math.PI * 2)
    ctx.fillStyle = hl
    ctx.fill()
  }

  // 描边
  ctx.strokeStyle = 'rgba(255,255,255,0.18)'
  ctx.lineWidth = 1
  ctx.beginPath()
  ctx.arc(x, y, fr - 1, 0, Math.PI * 2)
  ctx.stroke()

  // 形状细节
  if (shape === 'facet') drawFacets(ctx, x, y, fr)
  if (shape === 'cube') drawCubeBevel(ctx, x, y, fr)

  // 卡通表情
  if (shape === 'emoji') {
    ctx.font = `${Math.round(fr * 1.05)}px "Segoe UI Emoji", "Apple Color Emoji", sans-serif`
    ctx.textAlign = 'center'
    ctx.textBaseline = 'middle'
    ctx.fillText(emoji, x, y + fr * 0.05)
  }

  // 悬停 / 拖拽光环
  if (isHover || isDrag) {
    ctx.shadowColor = ringColor ? 'rgba(239,68,68,0.5)' : 'rgba(124,58,237,0.4)'
    ctx.shadowBlur = 20
    ctx.strokeStyle = ringColor || (isDrag ? 'rgba(124,58,237,0.85)' : 'rgba(124,58,237,0.5)')
    ctx.lineWidth = 2.5
    ctx.beginPath()
    ctx.arc(x, y, fr + 3, 0, Math.PI * 2)
    ctx.stroke()
  }

  ctx.restore()

  // 悬停标签（仅悬停/拖拽时显示，避免杂乱）
  if (label && alpha > 0.3) {
    ctx.save()
    ctx.globalAlpha = alpha
    ctx.fillStyle = 'rgba(60,50,40,0.85)'
    ctx.font = '600 11px sans-serif'
    ctx.textAlign = 'center'
    ctx.textBaseline = 'bottom'
    const labelY = Math.max(y - fr - 6, 16)
    ctx.fillText(label, x, labelY)
    ctx.restore()
  }
}

// 弹力绳
const drawCord = (ctx, cx, cy, radius, empty) => {
  ctx.save()
  ctx.beginPath()
  ctx.arc(cx, cy, radius, 0, Math.PI * 2)
  ctx.setLineDash(empty ? [6, 9] : [])
  ctx.strokeStyle = empty ? 'rgba(190,170,150,0.45)' : 'rgba(176,143,108,0.55)'
  ctx.lineWidth = empty ? 2 : 3.5
  ctx.lineCap = 'round'
  ctx.stroke()
  ctx.setLineDash([])
  if (!empty) {
    ctx.fillStyle = 'rgba(176,143,108,0.9)'
    ctx.beginPath()
    ctx.arc(cx, cy - radius, 4.5, 0, Math.PI * 2)
    ctx.fill()
  }
  ctx.restore()
}

// 拖拽时的插入引导：缝隙刻度 + 虚影珠
const drawDropGuides = (ctx, positions, gapIdx, dragIdx, cx, cy, radius, allBeads) => {
  const count = positions.length
  if (count < 2 || gapIdx === null) return
  const prevIdx = (gapIdx - 1 + count) % count
  const p1 = positions[prevIdx]
  const p2 = positions[gapIdx % count]
  const midAngle = Math.atan2((p1.y + p2.y) / 2 - cy, (p1.x + p2.x) / 2 - cx)
  const gx = cx + radius * Math.cos(midAngle)
  const gy = cy + radius * Math.sin(midAngle)

  ctx.save()
  // 虚影珠
  const dragged = allBeads[dragIdx]
  if (dragged) {
    const color = getBeadColor(dragged.materialName || dragged.name || '')
    drawBead(ctx, gx, gy, getBeadPixelSize(dragged.size), color, {
      alpha: 0.45,
      shape: shapeOf(dragged.materialName || dragged.name || ''),
      emoji: emojiOf(dragged.materialName || dragged.name || ''),
    })
  }
  // 缝隙刻度
  ctx.strokeStyle = '#7c3aed'
  ctx.lineWidth = 3
  ctx.lineCap = 'round'
  ctx.beginPath()
  ctx.arc(cx, cy, radius, p1.angle - 0.09, p1.angle + 0.09)
  ctx.stroke()
  ctx.beginPath()
  ctx.arc(cx, cy, radius, p2.angle - 0.09, p2.angle + 0.09)
  ctx.stroke()
  ctx.restore()
}

// ================= 位置计算 =================
const getPositions = (beads, radius, cx, cy) => {
  const count = beads.length
  if (count === 0) return []
  const positions = []
  for (let i = 0; i < count; i++) {
    const angle = -Math.PI / 2 + (i / count) * Math.PI * 2
    positions.push({
      x: cx + radius * Math.cos(angle),
      y: cy + radius * Math.sin(angle),
      angle,
    })
  }
  return positions
}

// 珠子相接排列：周长 ≈ 直径之和
const calcRadius = (beads, cw, ch) => {
  const minDim = Math.min(cw, ch)
  // 基础最小半径（可定制）
  let baseMinR = 0.24
  // 当珠子数量 <= 3 时，提高最小半径系数
  if (beads.length <= 3) {
    // 数量为 0,1,2,3 分别对应系数 0.38, 0.36, 0.33, 0.30（线性）
    const factor = 0.38 - Math.min(beads.length, 3) * 0.03
    baseMinR = Math.max(baseMinR, factor)
  }
  const minR = minDim * baseMinR

  if (beads.length === 0) {
    // 空状态使用 0.3 倍，也可以改为 minR
    return minDim * 0.3
  }

  // 根据珠子总尺寸计算理论半径
  const total = beads.reduce((s, b) => s + getBeadPixelSize(b.size), 0)
  let r = total / (Math.PI * 2)
  r = Math.max(r, minR)          // 不低于动态最小半径
  r = Math.min(r, minDim * 0.42) // 不超过最大半径
  return r
}

const currentRadius = () => {
  return Math.min(calcRadius(props.beads, cw.value, ch.value), Math.min(cw.value, ch.value) * 0.42)
}

const inDeleteZone = (mx, my) => {
  const r = currentRadius()
  return Math.hypot(mx - cw.value / 2, my - ch.value / 2) > r * 1.5
}

const getEventPos = (event) => {
  if (event.touches && event.touches.length > 0) return { x: event.touches[0].clientX, y: event.touches[0].clientY }
  if (event.changedTouches && event.changedTouches.length > 0) return { x: event.changedTouches[0].clientX, y: event.changedTouches[0].clientY }
  return { x: event.clientX, y: event.clientY }
}

// ================= 主绘制 =================
const draw = () => {
  const canvas = canvasRef.value
  if (!canvas) return
  const wrapper = canvas.parentElement
  if (!wrapper) return
  const rect = wrapper.getBoundingClientRect()
  const dprVal = window.devicePixelRatio || 1
  cw.value = Math.max(1, rect.width)
  ch.value = Math.max(1, rect.height)

  canvas.width = Math.max(1, Math.round(rect.width * dprVal))
  canvas.height = Math.max(1, Math.round(rect.height * dprVal))
  canvas.style.width = rect.width + 'px'
  canvas.style.height = rect.height + 'px'

  const ctx = canvas.getContext('2d')
  ctx.setTransform(dprVal, 0, 0, dprVal, 0, 0)
  ctx.clearRect(0, 0, rect.width, rect.height)

  const width = rect.width
  const height = rect.height
  const cx = width / 2
  const cy = height / 2

  const deletingIds = new Set(deletingBeads.value.map(d => d.bead.uid))
  const visible = props.beads.filter(b => !deletingIds.has(b.uid))
  const allBeads = [...visible, ...animatingBeads.value]
  const radius = calcRadius(allBeads, width, height)
  const finalRadius = Math.min(radius, Math.min(width, height) * 0.42)

  let positions = getPositions(allBeads, finalRadius, cx, cy)

  if (dragIndex.value !== null && isDragging.value && dragAngle.value !== null && dragIndex.value < positions.length) {
    positions[dragIndex.value] = {
      x: cx + finalRadius * Math.cos(dragAngle.value),
      y: cy + finalRadius * Math.sin(dragAngle.value),
      angle: dragAngle.value,
    }
  }

  drawCord(ctx, cx, cy, finalRadius, allBeads.length === 0)
  if (isDragging.value) drawDropGuides(ctx, positions, insertGapIndex.value, dragIndex.value, cx, cy, finalRadius, allBeads)

  const isDel = isDragging.value && pointerPos.value ? inDeleteZone(pointerPos.value.x, pointerPos.value.y) : false

  for (let i = 0; i < allBeads.length; i++) {
    const bead = allBeads[i]
    const pos = positions[i]
    if (!pos) continue

    const animating = animatingBeads.value.includes(bead)
    let px = pos.x
    let py = pos.y
    let alpha = 1
    if (animating) {
      const t = Math.min(bead.progress || 0, 1)
      const ease = 1 - Math.pow(1 - t, 3)
      px = pos.x + ((bead.startX || cx) - pos.x) * (1 - ease)
      py = pos.y + ((bead.startY || cy) - pos.y) * (1 - ease)
      alpha = Math.min(1, t * 3)
    }

    const isHover = hoverIndex.value === i && dragIndex.value === null && !isDragging.value && !animating
    const isDrag = dragIndex.value === i && isDragging.value
    const color = getBeadColor(bead.materialName || bead.name || '')
    const sizePx = getBeadPixelSize(bead.size)

    drawBead(ctx, px, py, sizePx, color, {
      isHover,
      isDrag,
      alpha,
      dim: isDragging.value && !isDrag,
      shape: shapeOf(bead.materialName || bead.name || ''),
      emoji: emojiOf(bead.materialName || bead.name || ''),
      label: (isHover || isDrag) && !animating ? `${bead.size}mm` : '',
      ringColor: isDrag && isDel ? '#ef4444' : null,
    })
  }

  // 删除飞行动画中的珠子
  for (const item of deletingBeads.value) {
    const color = getBeadColor(item.bead.materialName || item.bead.name || '')
    drawBead(ctx, item.x, item.y, getBeadPixelSize(item.bead.size), color, {
      alpha: item.alpha,
      shape: shapeOf(item.bead.materialName || item.bead.name || ''),
      emoji: emojiOf(item.bead.materialName || item.bead.name || ''),
    })
  }

  // 删除区提示
  if (isDragging.value && pointerPos.value && isDel) {
    ctx.save()
    ctx.strokeStyle = 'rgba(239,68,68,0.85)'
    ctx.setLineDash([6, 6])
    ctx.lineWidth = 2
    ctx.beginPath()
    ctx.arc(cx, cy, finalRadius * 1.5, 0, Math.PI * 2)
    ctx.stroke()
    ctx.setLineDash([])
    ctx.fillStyle = '#ef4444'
    ctx.font = '600 12px sans-serif'
    ctx.textAlign = 'center'
    ctx.fillText('松手删除', pointerPos.value.x, Math.max(pointerPos.value.y - 14, 18))
    ctx.restore()
  }

  // 空状态引导
  if (allBeads.length === 0 && !isDragging.value) {
    ctx.save()
    ctx.fillStyle = 'rgba(120,110,100,0.55)'
    ctx.font = '600 15px sans-serif'
    ctx.textAlign = 'center'
    ctx.textBaseline = 'middle'
    ctx.fillStyle = 'rgba(150,140,130,0.55)'
    ctx.font = '12px sans-serif'
    ctx.restore()
  }
}

const scheduleDraw = () => {
  if (rafPending) return
  rafPending = true
  requestAnimationFrame(() => { rafPending = false; draw() })
}

// ================= 添加珠子动画（真实从底部飞入） =================
const addBeadWithAnimation = (spec, materialName) => {
  const newBead = {
    uid: newUid(),
    specId: spec.specId,
    materialName,
    size: spec.size,
    price: spec.price,
    pointsDeductible: spec.pointsDeductible || 0,
    image: spec.image || null,
    startX: cw.value / 2,
    startY: ch.value + 60,
    progress: 0,
  }
  animatingBeads.value.push(newBead)
  const startTime = performance.now()
  const duration = 320
  const tick = (now) => {
    const t = Math.min((now - startTime) / duration, 1)
    newBead.progress = t
    draw()
    if (t < 1) {
      requestAnimationFrame(tick)
    } else {
      const idx = animatingBeads.value.indexOf(newBead)
      if (idx > -1) animatingBeads.value.splice(idx, 1)
      emit('add-bead', {
        uid: newBead.uid,
        specId: newBead.specId,
        materialName: newBead.materialName,
        size: newBead.size,
        price: newBead.price,
        pointsDeductible: newBead.pointsDeductible,
        image: newBead.image,
      })
      draw()
    }
  }
  requestAnimationFrame(tick)
}

// ================= 删除飞行动画 =================
const startDeleteAnimation = (bead, startX, startY, dirX, dirY) => {
  const len = Math.hypot(dirX, dirY)
  if (!len) {
    emit('remove-bead', bead)
    return
  }
  deletingBeads.value.push({
    bead,
    x: startX,
    y: startY,
    vx: (dirX / len) * 9,
    vy: (dirY / len) * 9,
    alpha: 1,
    progress: 0,
  })
  if (!deleteAnimating.value) {
    deleteAnimating.value = true
    animateDelete()
  }
}

const animateDelete = () => {
  if (deletingBeads.value.length === 0) {
    deleteAnimating.value = false
    draw()
    return
  }
  const toRemove = []
  for (let i = 0; i < deletingBeads.value.length; i++) {
    const item = deletingBeads.value[i]
    item.x += item.vx
    item.y += item.vy
    item.progress += 0.03
    item.alpha = Math.max(0, 1 - item.progress * 1.1)
    if (item.alpha <= 0 || item.progress >= 1) {
      toRemove.push(i)
      emit('remove-bead', item.bead)
    }
  }
  for (let i = toRemove.length - 1; i >= 0; i--) deletingBeads.value.splice(toRemove[i], 1)
  draw()
  requestAnimationFrame(animateDelete)
}

// ================= 命中检测 =================
const beadIndexAt = (event) => {
  const canvas = canvasRef.value
  if (!canvas) return null
  const rect = canvas.getBoundingClientRect()
  const pos = getEventPos(event)
  const mx = pos.x - rect.left
  const my = pos.y - rect.top
  const allBeads = [...props.beads]
  const radius = currentRadius()
  const positions = getPositions(allBeads, radius, cw.value / 2, ch.value / 2)
  for (let i = 0; i < allBeads.length; i++) {
    const p = positions[i]
    if (!p) continue
    const r = getBeadPixelSize(allBeads[i].size) / 2 + 10
    if (Math.hypot(mx - p.x, my - p.y) <= r) return i
  }
  return null
}

// ================= 事件处理 =================
const handleMouseDown = (event) => {
  const canvas = canvasRef.value
  if (!canvas) return
  const rect = canvas.getBoundingClientRect()
  const pos = getEventPos(event)
  startPos.value = { x: pos.x - rect.left, y: pos.y - rect.top }
  isDragging.value = false
  dragAngle.value = null
  insertGapIndex.value = null
  pointerPos.value = null
  dragIndex.value = beadIndexAt(event)
}

const handleMouseMove = (event) => {
  const canvas = canvasRef.value
  if (!canvas) return
  const rect = canvas.getBoundingClientRect()
  const pos = getEventPos(event)
  const mouseX = pos.x - rect.left
  const mouseY = pos.y - rect.top

  // 悬停检测
  if (dragIndex.value === null) {
    const idx = beadIndexAt(event)
    hoverIndex.value = idx
    canvas.style.cursor = idx !== null ? 'grab' : 'default'
    scheduleDraw()
    return
  }

  // 拖拽
  const dx = mouseX - startPos.value.x
  const dy = mouseY - startPos.value.y
  if (Math.hypot(dx, dy) > 5) {
    isDragging.value = true
    canvas.style.cursor = 'grabbing'
    const cx = cw.value / 2
    const cy = ch.value / 2
    dragAngle.value = Math.atan2(mouseY - cy, mouseX - cx)
    pointerPos.value = { x: mouseX, y: mouseY }

    const count = props.beads.length
    if (count > 0) {
      const offsetAngle = dragAngle.value + Math.PI / 2
      const normalized = ((offsetAngle % (Math.PI * 2)) + Math.PI * 2) % (Math.PI * 2)
      const step = (Math.PI * 2) / count
      insertGapIndex.value = Math.round(normalized / step) % count
    }
  }
  scheduleDraw()
}

const resetDrag = () => {
  dragIndex.value = null
  isDragging.value = false
  dragAngle.value = null
  insertGapIndex.value = null
  pointerPos.value = null
}

const handleMouseUp = (event) => {
  if (dragIndex.value === null) {
    insertGapIndex.value = null
    return
  }
  const canvas = canvasRef.value
  if (!canvas) {
    resetDrag()
    return
  }
  const rect = canvas.getBoundingClientRect()
  const pos = getEventPos(event)
  const mouseX = pos.x - rect.left
  const mouseY = pos.y - rect.top

  // 单纯点击（不拖拽）→ 不做处理
  const dx = mouseX - startPos.value.x
  const dy = mouseY - startPos.value.y
  if (Math.hypot(dx, dy) < 5) {
    resetDrag()
    draw()
    return
  }

  const allBeads = [...props.beads]
  const idx = dragIndex.value
  if (idx >= 0 && idx < allBeads.length) {
    const radius = currentRadius()
    const cx = cw.value / 2
    const cy = ch.value / 2
    const distToCenter = Math.hypot(mouseX - cx, mouseY - cy)

    if (distToCenter > radius * 1.5) {
      // 拖出圆环 → 删除
      const positions = getPositions(allBeads, radius, cx, cy)
      const startX = positions[idx]?.x ?? cx
      const startY = positions[idx]?.y ?? cy
      startDeleteAnimation(allBeads[idx], startX, startY, mouseX - cx, mouseY - cy)
    } else {
      // 拖入缝隙 → 排序
      const gap = insertGapIndex.value
      if (gap !== null && gap !== idx) {
        const newBeads = [...allBeads]
        const beadItem = newBeads.splice(idx, 1)[0]
        let insertPos = gap
        if (insertPos > idx) insertPos -= 1
        newBeads.splice(insertPos, 0, beadItem)
        emit('reorder', newBeads)
      }
    }
  }

  resetDrag()
  draw()
}

const handleMouseLeave = () => {
  hoverIndex.value = null
  if (isDragging.value) resetDrag()
  const canvas = canvasRef.value
  if (canvas) canvas.style.cursor = 'default'
  scheduleDraw()
}

// 双击删除
const handleDblClick = (event) => {
  if (isDragging.value) return
  const idx = beadIndexAt(event)
  if (idx === null) return
  const allBeads = [...props.beads]
  const bead = allBeads[idx]
  const radius = currentRadius()
  const positions = getPositions(allBeads, radius, cw.value / 2, ch.value / 2)
  const pos = positions[idx] || { x: cw.value / 2, y: ch.value / 2 }
  startDeleteAnimation(bead, pos.x, pos.y, 0.7, -1)
}

const handleTouchStart = (e) => { e.preventDefault(); handleMouseDown(e) }
const handleTouchMove = (e) => { e.preventDefault(); handleMouseMove(e) }
const handleTouchEnd = (e) => { e.preventDefault(); handleMouseUp(e) }

// ================= 生命周期 =================
let resizeObserver = null
onMounted(() => {
  const el = canvasRef.value?.parentElement
  if (el) {
    resizeObserver = new ResizeObserver(() => draw())
    resizeObserver.observe(el)
  }
  nextTick(() => draw())
})
onBeforeUnmount(() => {
  if (resizeObserver) resizeObserver.disconnect()
})
watch(() => props.beads, () => nextTick(() => draw()), { deep: true })

defineExpose({ draw, addBeadWithAnimation })
</script>

<style scoped>
.diy-preview-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  background: linear-gradient(145deg, #f8f6f2, #efece6);
  border-radius: 24px;
  overflow: hidden;
  flex: 1;
  min-height: 0;
  touch-action: none;
  user-select: none;
  -webkit-user-select: none;
}

.diy-preview-wrapper canvas {
  display: block;
  width: 100%;
  height: 100%;
  cursor: default;
  touch-action: none;
  pointer-events: auto;
}

.hint-chip {
  position: absolute;
  top: 10px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 5;
  padding: 4px 12px;
  font-size: 11px;
  color: rgba(90, 80, 70, 0.75);
  background: rgba(255, 255, 255, 0.72);
  border-radius: 999px;
  backdrop-filter: blur(6px);
  pointer-events: none;
  white-space: nowrap;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

@media (max-width: 480px) {
  .hint-chip {
    font-size: 10px;
    padding: 3px 10px;
  }
}
</style>

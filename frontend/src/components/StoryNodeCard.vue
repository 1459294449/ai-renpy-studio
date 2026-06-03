<template>
  <div class="story-node-card" :class="[`type-${data.nodeType}`, `theme-${theme}`]" @click.stop="handleClick">
    <!-- 渐变色头部 -->
    <div class="node-header">
      <div class="node-type-badge">{{ nodeTypeLabel }}</div>
      <div class="node-title">{{ data.title }}</div>
      <div class="node-label-name">{{ data.labelName }}</div>
    </div>

    <!-- 内容预览 -->
    <div class="node-preview">
      <div v-for="(info, idx) in previewBlocks" :key="idx" class="preview-item">
        <span class="preview-type">{{ info.prefix }}:</span>
        <span class="preview-content">{{ info.text }}</span>
      </div>
      <div v-if="extraBlockCount > 0" class="more-items">
        +{{ extraBlockCount }} 更多...
      </div>
    </div>

    <!-- 分支信息 -->
    <div class="node-footer" v-if="choiceCount > 0">
      <el-tag size="small" type="info">{{ choiceCount }} 个分支</el-tag>
    </div>

    <Handle type="target" :position="Position.Left" />
    <Handle type="source" :position="Position.Right" />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Handle, Position } from '@vue-flow/core'

const props = withDefaults(defineProps<{
  data: {
    title: string
    labelName: string
    nodeType: string
    blocks: any[]
    choiceCount: number
  }
  id?: string
  theme?: 'dark' | 'light'
}>(), {
  theme: 'dark'
})

const emit = defineEmits<{
  (e: 'click', event: MouseEvent): void
}>()

function handleClick(event: MouseEvent) {
  emit('click', event)
}

const nodeTypeLabel = computed(() => {
  switch (props.data.nodeType) {
    case 'start': return '开始'
    case 'ending': return '结局'
    default: return '剧情'
  }
})

const previewBlocks = computed(() => {
  const lines: { prefix: string; text: string }[] = []
  const blocks = props.data.blocks || []
  for (const block of blocks.slice(0, 2)) {
    if (block.type === 'scene') {
      lines.push({ prefix: '场景', text: block.assetKey || '未设置' })
    } else if (block.type === 'show') {
      lines.push({ prefix: '显示', text: `${block.characterKey || '?'} - ${block.assetKey || '?'}` })
    } else if (block.type === 'say') {
      const txt = block.text || '无内容'
      lines.push({ prefix: '对白', text: txt.length > 15 ? txt.slice(0, 15) + '...' : txt })
    } else if (block.type === 'narration') {
      const txt = block.text || '无内容'
      lines.push({ prefix: '旁白', text: txt.length > 15 ? txt.slice(0, 15) + '...' : txt })
    } else if (block.type === 'hide') {
      lines.push({ prefix: '隐藏', text: block.characterKey || block.assetKey || '' })
    }
  }
  return lines
})

const extraBlockCount = computed(() => Math.max(0, (props.data.blocks || []).length - 2))
const choiceCount = computed(() => props.data.choiceCount || 0)
</script>

<style scoped>
.story-node-card {
  width: 240px;
  /* ===== 玻璃态卡片效果 ===== */
  background: rgba(22, 27, 34, 0.88);
  backdrop-filter: blur(16px) saturate(1.8);
  -webkit-backdrop-filter: blur(16px) saturate(1.8);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  box-shadow:
    0 4px 24px rgba(0, 0, 0, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.05);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.story-node-card:hover {
  transform: translateY(-4px);
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.5),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.15);
}

.story-node-card.theme-light {
  background: rgba(255, 255, 255, 0.92);
  border-color: rgba(15, 23, 42, 0.12);
  box-shadow:
    0 8px 28px rgba(15, 23, 42, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.85);
}

.story-node-card.theme-light:hover {
  box-shadow:
    0 14px 36px rgba(15, 23, 42, 0.16),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  border-color: rgba(15, 23, 42, 0.18);
}

/* 节点类型专属光晕 */
.type-start:hover {
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.5),
    0 0 30px rgba(103, 194, 58, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

.theme-light.type-start:hover {
  box-shadow:
    0 14px 36px rgba(15, 23, 42, 0.16),
    0 0 28px rgba(103, 194, 58, 0.18);
}

.theme-light.type-normal:hover {
  box-shadow:
    0 14px 36px rgba(15, 23, 42, 0.16),
    0 0 28px rgba(64, 158, 255, 0.18);
}

.theme-light.type-ending:hover {
  box-shadow:
    0 14px 36px rgba(15, 23, 42, 0.16),
    0 0 28px rgba(230, 162, 60, 0.18);
}

.type-normal:hover {
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.5),
    0 0 30px rgba(64, 158, 255, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

.type-ending:hover {
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.5),
    0 0 30px rgba(230, 162, 60, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

/* 渐变色头部 */
.type-start .node-header {
  background: linear-gradient(135deg, #3d8c40 0%, #67c23a 50%, #85ce61 100%);
}

.type-normal .node-header {
  background: linear-gradient(135deg, #2674b9 0%, #409eff 50%, #66b1ff 100%);
}

.type-ending .node-header {
  background: linear-gradient(135deg, #c48b2f 0%, #e6a23c 50%, #ebb563 100%);
}

.node-header {
  padding: 14px 16px;
  color: #fff;
  position: relative;
  overflow: hidden;
}

/* 头部光泽效果 */
.node-header::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 60%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.15), transparent);
  transform: skewX(-20deg);
  transition: left 0.5s ease;
}

.story-node-card:hover .node-header::after {
  left: 150%;
}

.node-type-badge {
  display: inline-block;
  padding: 3px 10px;
  background: rgba(255, 255, 255, 0.25);
  border-radius: 6px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.5px;
  margin-bottom: 8px;
  backdrop-filter: blur(4px);
  text-shadow: 0 1px 2px rgba(0,0,0,0.2);
}

.node-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 4px;
  color: #fff;
  letter-spacing: 0.3px;
}

.node-label-name {
  font-size: 11px;
  opacity: 0.85;
  font-family: 'SF Mono', 'Fira Code', monospace;
  letter-spacing: 0.5px;
}

.node-preview {
  padding: 14px 16px;
  min-height: 48px;
  background: rgba(255, 255, 255, 0.02);
  border-top: 1px solid rgba(255, 255, 255, 0.04);
  border-bottom: 1px solid rgba(255, 255, 255, 0.04);
}

.theme-light .node-preview {
  background: rgba(248, 250, 252, 0.82);
  border-top-color: rgba(15, 23, 42, 0.08);
  border-bottom-color: rgba(15, 23, 42, 0.08);
}

.preview-item {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  display: flex;
  align-items: center;
  gap: 6px;
}

.theme-light .preview-item {
  color: rgba(15, 23, 42, 0.62);
}

.preview-item::before {
  content: '›';
  color: rgba(255, 255, 255, 0.3);
  font-weight: bold;
}

.theme-light .preview-item::before {
  color: rgba(15, 23, 42, 0.28);
}

.preview-type {
  color: rgba(255, 255, 255, 0.4);
  font-size: 11px;
  min-width: 36px;
  font-weight: 500;
}

.theme-light .preview-type {
  color: rgba(15, 23, 42, 0.48);
}

.preview-content {
  color: rgba(255, 255, 255, 0.85);
}

.theme-light .preview-content {
  color: rgba(15, 23, 42, 0.82);
}

.more-items {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.35);
  text-align: center;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed rgba(255, 255, 255, 0.06);
}

.theme-light .more-items {
  color: rgba(15, 23, 42, 0.42);
  border-top-color: rgba(15, 23, 42, 0.08);
}

.node-footer {
  padding: 10px 16px;
  background: rgba(0, 0, 0, 0.2);
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.theme-light .node-footer {
  background: rgba(248, 250, 252, 0.9);
}

/* 分支标签重写 */
.node-footer :deep(.el-tag) {
  background: rgba(64, 158, 255, 0.15);
  border: 1px solid rgba(64, 158, 255, 0.25);
  color: rgba(102, 177, 255, 0.9);
  font-weight: 500;
  backdrop-filter: blur(8px);
}

.theme-light .node-footer :deep(.el-tag) {
  background: rgba(64, 158, 255, 0.1);
  border-color: rgba(64, 158, 255, 0.22);
  color: #2563eb;
}

/* 确保卡片接收点击事件 */
.vue-flow__node-storyNode {
  pointer-events: auto !important;
}
</style>

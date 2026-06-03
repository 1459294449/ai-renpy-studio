<template>
  <div class="flow-editor-container" :class="`theme-${editorTheme}`">
    <div class="flow-toolbar">
      <el-button type="primary" size="small" @click="$emit('addNode')">添加节点</el-button>
      <el-button type="success" size="small" plain @click="autoLayout">树状排列</el-button>
      <el-button size="small" @click="handleFitView">适应画布</el-button>
      <el-tooltip :content="editorTheme === 'dark' ? '切换亮色主题' : '切换暗色主题'" placement="bottom">
        <el-button class="theme-switch" circle size="small" @click="toggleEditorTheme">
          <el-icon>
            <Sunny v-if="editorTheme === 'dark'" />
            <Moon v-else />
          </el-icon>
        </el-button>
      </el-tooltip>
    </div>
    <VueFlow
      v-model:nodes="flowNodes"
      v-model:edges="flowEdges"
      :default-viewport="initialViewport"
      :min-zoom="0.3"
      :max-zoom="2"
      :snap-to-grid="true"
      :snap-grid="[20, 20]"
      @connect="onConnect"
      @node-drag-stop="onNodeDragStop"
      @pane-click="onPaneClick"
      @viewport-change-end="saveViewport"
    >
      <!-- 暗色点阵网格背景 -->
      <Background
        :variant="BackgroundVariant.Dots"
        :gap="24"
        :size="1.5"
        :pattern-color="backgroundPatternColor"
      />

      <!-- 最小化/全屏控制 -->
      <Controls position="bottom-left" />
      <MiniMap
        :node-color="miniMapNodeColors"
        :mask-color="miniMapMaskColor"
        :style="{ bottom: 140, left: 12 }"
      />

      <template #node-storyNode="nodeProps">
        <StoryNodeCard
          :data="nodeProps.data"
          :id="nodeProps.id"
          :theme="editorTheme"
          @click="onStoryNodeClick(nodeProps)"
        />
      </template>
    </VueFlow>

    <!-- 空状态 -->
    <div v-if="nodes.length === 0" class="empty-state">
      <el-empty description="暂无节点，点击添加第一个节点" />
      <el-button type="primary" @click="$emit('addNode')" size="large">添加节点</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { VueFlow, useVueFlow, type Node as FlowNode, type Edge, type Connection, MarkerType } from '@vue-flow/core'
import { Background, BackgroundVariant } from '@vue-flow/background'
import { Controls } from '@vue-flow/controls'
import { MiniMap } from '@vue-flow/minimap'
import { Moon, Sunny } from '@element-plus/icons-vue'
import '@vue-flow/core/dist/style.css'
import '@vue-flow/core/dist/theme-default.css'
import '@vue-flow/controls/dist/style.css'
import '@vue-flow/minimap/dist/style.css'
import StoryNodeCard from './StoryNodeCard.vue'
import type { Node } from '../api/nodeApi'
import type { Choice } from '../api/choiceApi'

const props = defineProps<{
  nodes: Node[]
  choices: Choice[]
  selectedNodeId?: number | null
  storageKey?: string
}>()

const emit = defineEmits<{
  (e: 'selectNode', node: Node): void
  (e: 'deselectNode'): void
  (e: 'addNode'): void
  (e: 'connectNodes', sourceNodeId: number, targetNodeId: number): void
  (e: 'updateNodePosition', nodeId: number, x: number, y: number): void
}>()

const { fitView, getViewport } = useVueFlow()

const flowNodes = ref<FlowNode[]>([])
const flowEdges = ref<Edge[]>([])
const editorTheme = ref<'dark' | 'light'>(
  localStorage.getItem('editor-flow-theme') === 'light' ? 'light' : 'dark'
)

const isLightTheme = computed(() => editorTheme.value === 'light')
const backgroundPatternColor = computed(() =>
  isLightTheme.value ? 'rgba(30, 41, 59, 0.16)' : 'rgba(255, 255, 255, 0.06)'
)
const miniMapMaskColor = computed(() =>
  isLightTheme.value ? 'rgba(248, 250, 252, 0.78)' : 'rgba(13, 17, 23, 0.85)'
)

type TreePosition = { x: number; y: number }
type StoredViewport = { x: number; y: number; zoom: number }

const fallbackViewport: StoredViewport = { x: 50, y: 80, zoom: 0.85 }
const initialViewport = computed(() => loadStoredViewport() ?? fallbackViewport)

const treeLayoutConfig = {
  originX: 80,
  originY: 90,
  xSpacing: 300,
  ySpacing: 165
}

// MiniMap 节点颜色映射
const miniMapNodeColors = (node: FlowNode) => {
  const type = (node.data as any)?.nodeType
  switch (type) {
    case 'start': return 'rgba(103, 194, 58, 0.8)'
    case 'ending': return 'rgba(230, 162, 60, 0.8)'
    default: return 'rgba(64, 158, 255, 0.8)'
  }
}

watch(
  () => [props.nodes, props.choices, editorTheme.value],
  () => {
    buildFlowData()
  },
  { deep: true, immediate: true }
)

function buildFlowData() {
  const defaultPositionMap = createCompactTreeLayout()
  const nextNodes: FlowNode[] = props.nodes.map((node, index) => ({
    id: String(node.id),
    type: 'storyNode',
    position: {
      x: node.positionX ?? (node.id != null ? defaultPositionMap.get(node.id)?.x : undefined) ?? 100 + index * treeLayoutConfig.xSpacing,
      y: node.positionY ?? (node.id != null ? defaultPositionMap.get(node.id)?.y : undefined) ?? 100 + (index % 3) * treeLayoutConfig.ySpacing
    },
    data: {
      ...node,
      choiceCount: props.choices.filter(c => c.sourceNodeId === node.id).length
    }
  }))
  flowNodes.value = nextNodes

  const nextEdges: Edge[] = props.choices
    .filter(c => c.targetNodeId != null)
    .map((choice, index) => {
      // 根据源节点类型确定颜色
      const sourceNode = props.nodes.find(n => n.id === choice.sourceNodeId)
      const nodeType = sourceNode?.nodeType || 'normal'
      const colorMap: Record<string, string> = {
        start: 'rgba(103, 194, 58, 0.8)',
        ending: 'rgba(230, 162, 60, 0.8)',
        normal: 'rgba(64, 158, 255, 0.8)'
      }
      const color = colorMap[nodeType] || colorMap.normal

      const choiceText = (choice.choiceText ?? '').trim()
      return {
        id: `edge-${choice.id ?? index}`,
        source: String(choice.sourceNodeId),
        target: String(choice.targetNodeId),
        label: choiceText || undefined,
        animated: true,
        style: {
          stroke: color,
          strokeWidth: 2.5,
          strokeOpacity: 0.7,
          filter: `drop-shadow(0 0 4px ${color.replace('0.8', '0.3')})`
        },
        labelStyle: {
          fontSize: '12px',
          fill: isLightTheme.value ? 'rgba(15, 23, 42, 0.82)' : 'rgba(255, 255, 255, 0.85)',
          fontWeight: 500,
          textShadow: isLightTheme.value ? '0 1px 2px rgba(255,255,255,0.8)' : '0 1px 3px rgba(0,0,0,0.5)'
        },
        labelBgStyle: {
          fill: isLightTheme.value ? 'rgba(255, 255, 255, 0.96)' : 'rgba(22, 27, 34, 0.9)',
          fillOpacity: 1,
          stroke: color.replace('0.8', '0.3'),
          strokeWidth: 1
        },
        labelBgPadding: [6, 8] as [number, number],
        labelBgBorderRadius: 6,
        markerEnd: { type: MarkerType.ArrowClosed, color }
      }
    })
  flowEdges.value = nextEdges
}

function onStoryNodeClick(nodeProps: { id: string; data: any }) {
  const nodeId = Number(nodeProps.id)
  const node = props.nodes.find(n => n.id === nodeId)
  if (node) {
    emit('selectNode', node)
  }
}

function onPaneClick() {
  emit('deselectNode')
}

function onNodeDragStop(event: { node: FlowNode }) {
  const nodeId = Number(event.node.id)
  emit('updateNodePosition', nodeId, event.node.position.x, event.node.position.y)
}

function onConnect(connection: Connection) {
  const sourceNodeId = Number(connection.source)
  const targetNodeId = Number(connection.target)
  if (!Number.isFinite(sourceNodeId) || !Number.isFinite(targetNodeId)) return
  emit('connectNodes', sourceNodeId, targetNodeId)
}

function getViewportStorageKey() {
  return props.storageKey || 'editor-flow-viewport'
}

function loadStoredViewport(): StoredViewport | null {
  const raw = localStorage.getItem(getViewportStorageKey())
  if (!raw) return null

  try {
    const parsed = JSON.parse(raw) as Partial<StoredViewport>
    if (
      Number.isFinite(parsed.x) &&
      Number.isFinite(parsed.y) &&
      Number.isFinite(parsed.zoom)
    ) {
      return {
        x: Number(parsed.x),
        y: Number(parsed.y),
        zoom: Number(parsed.zoom)
      }
    }
  } catch {
    localStorage.removeItem(getViewportStorageKey())
  }

  return null
}

function saveViewport(viewport: StoredViewport) {
  if (
    !Number.isFinite(viewport.x) ||
    !Number.isFinite(viewport.y) ||
    !Number.isFinite(viewport.zoom)
  ) return

  localStorage.setItem(getViewportStorageKey(), JSON.stringify({
    x: viewport.x,
    y: viewport.y,
    zoom: viewport.zoom
  }))
}

function createCompactTreeLayout() {
  const positionMap = new Map<number, TreePosition>()
  const nodeById = new Map<number, Node>()
  for (const node of props.nodes) {
    if (node.id != null) nodeById.set(node.id, node)
  }

  const childrenMap = new Map<number, number[]>()
  const incomingNodeIds = new Set<number>()
  const orderedChoices = [...props.choices].sort((a, b) =>
    (a.sortOrder ?? 0) - (b.sortOrder ?? 0) || (a.id ?? 0) - (b.id ?? 0)
  )

  for (const choice of orderedChoices) {
    const { sourceNodeId, targetNodeId } = choice
    if (targetNodeId == null || targetNodeId === sourceNodeId) continue
    if (!nodeById.has(sourceNodeId) || !nodeById.has(targetNodeId)) continue

    if (!childrenMap.has(sourceNodeId)) childrenMap.set(sourceNodeId, [])
    const children = childrenMap.get(sourceNodeId)!
    if (!children.includes(targetNodeId)) children.push(targetNodeId)
    incomingNodeIds.add(targetNodeId)
  }

  const startNodeIds = props.nodes
    .filter(node => node.id != null && node.nodeType === 'start')
    .map(node => node.id!)
  const rootNodeIds = props.nodes
    .filter(node => node.id != null && !incomingNodeIds.has(node.id) && node.nodeType !== 'start')
    .map(node => node.id!)
  const roots = [...new Set([...startNodeIds, ...rootNodeIds])]
  const placedNodeIds = new Set<number>()
  let leafIndex = 0

  const placeNode = (nodeId: number, depth: number, stack: Set<number>): number => {
    const existingPosition = positionMap.get(nodeId)
    if (existingPosition) return existingPosition.y - treeLayoutConfig.originY

    placedNodeIds.add(nodeId)
    stack.add(nodeId)

    const childYList: number[] = []
    for (const childId of childrenMap.get(nodeId) ?? []) {
      if (stack.has(childId) || placedNodeIds.has(childId)) continue
      childYList.push(placeNode(childId, depth + 1, stack))
    }

    stack.delete(nodeId)

    const y = childYList.length > 0
      ? (Math.min(...childYList) + Math.max(...childYList)) / 2
      : leafIndex++ * treeLayoutConfig.ySpacing

    positionMap.set(nodeId, {
      x: treeLayoutConfig.originX + depth * treeLayoutConfig.xSpacing,
      y: treeLayoutConfig.originY + y
    })

    return y
  }

  const orderedRoots = roots.length > 0
    ? roots
    : props.nodes.filter(node => node.id != null).map(node => node.id!)

  for (const rootId of orderedRoots) {
    if (!placedNodeIds.has(rootId)) {
      placeNode(rootId, 0, new Set<number>())
    }
  }

  for (const node of props.nodes) {
    if (node.id != null && !placedNodeIds.has(node.id)) {
      placeNode(node.id, 0, new Set<number>())
    }
  }

  return positionMap
}

function autoLayout() {
  const positionMap = createCompactTreeLayout()
  const currentNodes = flowNodes.value as unknown as FlowNode[]
  const laidOutNodes = currentNodes.map((flowNode): FlowNode => {
    const nodeId = Number(flowNode.id)
    const pos = positionMap.get(nodeId)
    if (pos) {
      emit('updateNodePosition', nodeId, pos.x, pos.y)
      return { ...flowNode, position: pos }
    }
    return flowNode
  })

  flowNodes.value = laidOutNodes as typeof flowNodes.value
  requestAnimationFrame(() => {
    fitView({ padding: 0.18 }).then(saveCurrentViewport)
  })
}

function handleFitView() {
  fitView({ padding: 0.2 }).then(saveCurrentViewport)
}

function saveCurrentViewport() {
  saveViewport(getViewport())
}

function toggleEditorTheme() {
  editorTheme.value = editorTheme.value === 'dark' ? 'light' : 'dark'
  localStorage.setItem('editor-flow-theme', editorTheme.value)
}
</script>

<style scoped>
.flow-editor-container {
  width: 100%;
  height: 100%;
  position: relative;
  /* ===== 新增：暗色点阵网格背景 ===== */
  background-color: #0d1117;
  background-image:
    radial-gradient(circle at 50% 50%, #1a1f28 0%, #0d1117 70%),
    radial-gradient(circle at 1px 1px, rgba(255,255,255,0.08) 1px, transparent 0);
  background-size: 100% 100%, 24px 24px;
  border-radius: 8px;
  overflow: hidden;
  /* 添加噪点纹理 */
  position: relative;
}

.flow-editor-container.theme-light {
  background-color: #f8fafc;
  background-image:
    radial-gradient(circle at 50% 50%, #ffffff 0%, #eef2f7 72%),
    radial-gradient(circle at 1px 1px, rgba(30, 41, 59, 0.18) 1px, transparent 0);
}

.flow-editor-container::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 200 200' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='noise'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.85' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23noise)'/%3E%3C/svg%3E");
  opacity: 0.025;
  pointer-events: none;
  z-index: 0;
}

.flow-editor-container.theme-light::before {
  opacity: 0.018;
  mix-blend-mode: multiply;
}

.flow-toolbar {
  position: absolute;
  top: 12px;
  right: 12px;
  z-index: 10;
  display: flex;
  gap: 8px;
  padding: 8px;
  background: rgba(13, 17, 23, 0.8);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(16px);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.4);
}

.theme-light .flow-toolbar {
  background: rgba(255, 255, 255, 0.86);
  border-color: rgba(15, 23, 42, 0.12);
  box-shadow: 0 8px 28px rgba(15, 23, 42, 0.14);
}

/* ===== 工具栏按钮质感升级 ===== */
.flow-toolbar .el-button {
  background: rgba(22, 27, 34, 0.9) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  backdrop-filter: blur(12px);
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  color: rgba(255, 255, 255, 0.8) !important;
  font-weight: 500;
}

.theme-light .flow-toolbar .el-button {
  background: rgba(255, 255, 255, 0.95) !important;
  border-color: rgba(15, 23, 42, 0.14) !important;
  color: rgba(15, 23, 42, 0.78) !important;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.06);
}

.flow-toolbar .el-button:hover {
  background: rgba(35, 45, 60, 0.95) !important;
  border-color: rgba(255, 255, 255, 0.2) !important;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.4);
  color: #fff !important;
}

.theme-light .flow-toolbar .el-button:hover {
  background: #fff !important;
  border-color: rgba(64, 158, 255, 0.3) !important;
  color: rgba(15, 23, 42, 0.95) !important;
  box-shadow: 0 8px 22px rgba(15, 23, 42, 0.14);
}

.flow-toolbar .theme-switch {
  width: 28px;
}

/* 按钮类型特殊颜色 */
.flow-toolbar .el-button--primary {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.25), rgba(64, 158, 255, 0.15)) !important;
  border-color: rgba(64, 158, 255, 0.3) !important;
}

.flow-toolbar .el-button--primary:hover {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.4), rgba(64, 158, 255, 0.25)) !important;
  border-color: rgba(64, 158, 255, 0.5) !important;
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.25) !important;
}

.flow-toolbar .el-button--success {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.2), rgba(103, 194, 58, 0.1)) !important;
  border-color: rgba(103, 194, 58, 0.25) !important;
}

.flow-toolbar .el-button--success:hover {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.35), rgba(103, 194, 58, 0.2)) !important;
  border-color: rgba(103, 194, 58, 0.4) !important;
  box-shadow: 0 6px 20px rgba(103, 194, 58, 0.2) !important;
}

.empty-state {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  z-index: 5;
}

/* 空状态样式增强 */
.empty-state :deep(.el-empty__description) {
  color: rgba(255, 255, 255, 0.4);
  font-size: 15px;
}

.theme-light .empty-state :deep(.el-empty__description) {
  color: rgba(15, 23, 42, 0.52);
}

.empty-state :deep(.el-button--primary) {
  margin-top: 20px;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.2), rgba(64, 158, 255, 0.1));
  border: 1px solid rgba(64, 158, 255, 0.3);
  backdrop-filter: blur(12px);
  transition: all 0.25s ease;
}

.empty-state :deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.35), rgba(64, 158, 255, 0.2));
  border-color: rgba(64, 158, 255, 0.5);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.25);
}

.theme-light .empty-state :deep(.el-button--primary) {
  background: rgba(64, 158, 255, 0.1);
  border-color: rgba(64, 158, 255, 0.28);
  color: #2563eb;
}
</style>

<style>
/* Vue Flow 全局样式覆盖 - 暗色主题适配 */
.vue-flow__node-storyNode {
  padding: 0 !important;
  border: none !important;
  background: transparent !important;
  border-radius: 8px !important;
}

.vue-flow__node-storyNode.selected {
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.6), 0 0 24px rgba(64, 158, 255, 0.3) !important;
  border-radius: 8px !important;
  filter: drop-shadow(0 0 12px rgba(64, 158, 255, 0.4));
}

.vue-flow__edge-label {
  pointer-events: none;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.vue-flow__pane {
  cursor: grab;
}

.vue-flow__pane:active {
  cursor: grabbing;
}

/* Vue Flow 画布区域 */
.vue-flow__viewport {
  background: transparent !important;
}

/* 控制点样式 */
.vue-flow__handle {
  background: rgba(64, 158, 255, 0.8) !important;
  border: 2px solid #fff !important;
  box-shadow: 0 0 8px rgba(64, 158, 255, 0.5);
  width: 10px !important;
  height: 10px !important;
  transition: all 0.2s ease;
}

.vue-flow__handle:hover {
  background: rgba(64, 158, 255, 1) !important;
  transform: scale(1.2);
  box-shadow: 0 0 12px rgba(64, 158, 255, 0.8);
}

/* ===== Controls 暗色主题 ===== */
.vue-flow__controls {
  background: rgba(22, 27, 34, 0.9) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  border-radius: 8px !important;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3) !important;
  backdrop-filter: blur(12px);
}

.vue-flow__controls-button {
  background: transparent !important;
  border: none !important;
  color: rgba(255, 255, 255, 0.7) !important;
  width: 28px !important;
  height: 28px !important;
  transition: all 0.2s ease;
}

.vue-flow__controls-button:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  color: #fff !important;
}

.vue-flow__controls-button svg {
  fill: currentColor !important;
}

/* ===== MiniMap 暗色主题 ===== */
.vue-flow__minimap {
  background: rgba(22, 27, 34, 0.9) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  border-radius: 8px !important;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3) !important;
  backdrop-filter: blur(12px);
}

/* MiniMap 节点样式 */
.vue-flow__minimap-node {
  fill: rgba(64, 158, 255, 0.6) !important;
  stroke: rgba(255, 255, 255, 0.2) !important;
}

/* MiniMap 掩码 */
.vue-flow__minimap-mask {
  fill: rgba(13, 17, 23, 0.8) !important;
}

.theme-light .vue-flow__node-storyNode.selected {
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.5), 0 0 24px rgba(37, 99, 235, 0.18) !important;
  filter: drop-shadow(0 8px 18px rgba(37, 99, 235, 0.18));
}

.theme-light .vue-flow__handle {
  border-color: #fff !important;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.28);
}

.theme-light .vue-flow__controls {
  background: rgba(255, 255, 255, 0.92) !important;
  border-color: rgba(15, 23, 42, 0.12) !important;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.12) !important;
}

.theme-light .vue-flow__controls-button {
  color: rgba(15, 23, 42, 0.65) !important;
}

.theme-light .vue-flow__controls-button:hover {
  background: rgba(15, 23, 42, 0.08) !important;
  color: rgba(15, 23, 42, 0.95) !important;
}

.theme-light .vue-flow__minimap {
  background: rgba(255, 255, 255, 0.92) !important;
  border-color: rgba(15, 23, 42, 0.12) !important;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.12) !important;
}

.theme-light .vue-flow__minimap-node {
  stroke: rgba(15, 23, 42, 0.2) !important;
}

.theme-light .vue-flow__minimap-mask {
  fill: rgba(248, 250, 252, 0.78) !important;
}
</style>

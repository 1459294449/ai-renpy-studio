<template>
  <el-dialog
    v-model="visible"
    :show-close="true"
    :fullscreen="true"
    class="vn-player-dialog"
    @close="handleClose"
  >
    <div class="vn-stage" @click="handleStageClick">
      <!-- 背景 -->
      <transition name="bg-fade">
        <img
          v-if="background"
          :key="background"
          :src="background"
          class="vn-background"
          alt=""
        />
        <div v-else class="vn-background vn-bg-blank" />
      </transition>

      <!-- 立绘 -->
      <transition-group name="sprite" tag="div" class="vn-sprites">
        <img
          v-for="(sprite, key) in sprites"
          :key="key"
          :src="sprite.url"
          :class="['vn-sprite', 'vn-sprite-' + sprite.position, 'vn-sprite-size-' + sprite.size]"
          alt=""
        />
      </transition-group>

      <!-- 选项 -->
      <div v-if="showChoices" class="vn-choices" @click.stop>
        <div class="vn-choices-title">请做出选择</div>
        <button
          v-for="choice in currentChoices"
          :key="choice.id"
          class="vn-choice-btn"
          @click="selectChoice(choice)"
        >
          {{ choice.choiceText }}
        </button>
      </div>

      <!-- 对话框 -->
      <div v-if="dialogue && !showChoices" class="vn-dialogue-box">
        <div v-if="dialogue.speakerName" class="vn-speaker">
          {{ dialogue.speakerName }}
        </div>
        <div class="vn-text">{{ dialogue.text }}</div>
        <div class="vn-advance-hint">点击继续 ▶</div>
      </div>

      <!-- 结局提示 -->
      <div v-if="isEnded" class="vn-ending-overlay" @click.stop>
        <div class="vn-ending-box">
          <div class="vn-ending-title">— END —</div>
          <div class="vn-ending-node">{{ currentNodeTitle }}</div>
          <button class="vn-choice-btn" @click="restartGame">重新开始</button>
          <button class="vn-choice-btn vn-choice-secondary" @click="handleClose">关闭</button>
        </div>
      </div>

      <!-- 关闭按钮 -->
      <button class="vn-close-btn" @click.stop="handleClose">✕ 退出预览</button>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { Node } from '../api/nodeApi'
import type { Choice } from '../api/choiceApi'
import type { Asset } from '../api/assetApi'
import type { Character } from '../api/characterApi'

interface SpriteState {
  url: string
  position: string
  size: string
}

const props = defineProps<{
  modelValue: boolean
  nodes: Node[]
  choices: Choice[]
  assets: Asset[]
  characters: Character[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v)
})

// 播放器状态
const currentNode = ref<Node | null>(null)
const blockIndex = ref(0)
const background = ref('')
const sprites = ref<Record<string, SpriteState>>({})
const dialogue = ref<{ speakerName: string; text: string } | null>(null)
const showChoices = ref(false)
const isEnded = ref(false)
const currentNodeTitle = ref('')

const branchChoices = computed(() =>
  props.choices
    .filter(c => c.sourceNodeId === currentNode.value?.id && c.targetNodeId != null)
    .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0))
)

const currentChoices = computed(() =>
  branchChoices.value.map(choice => ({
    ...choice,
    targetNodeId: choice.targetNodeId!,
    choiceText: getChoiceMenuText(choice)
  }))
)

let currentAudio: HTMLAudioElement | null = null
let currentMusic: HTMLAudioElement | null = null

function getAssetUrl(assetKey: string): string {
  const asset = props.assets.find(a => a.assetKey === assetKey)
  return normalizeAssetUrl(asset?.filePath)
}

function normalizeAssetUrl(filePath?: string): string {
  if (!filePath) return ''
  const normalized = filePath.replace(/\\/g, '/')
  const publicIndex = normalized.toLowerCase().lastIndexOf('/frontend/public/')
  if (publicIndex >= 0) {
    return normalized.slice(publicIndex + '/frontend/public'.length)
  }
  if (/^[a-z]:\//i.test(normalized)) {
    const fileName = normalized.split('/').pop()
    return fileName ? `/${fileName}` : ''
  }
  return normalized
}

function getCharacterName(characterKey: string): string {
  const char = props.characters.find(c => c.characterKey === characterKey)
  return char?.displayName ?? characterKey
}

function startGame() {
  const startNode = props.nodes.find(n => n.nodeType === 'start') ?? props.nodes[0]
  if (!startNode) return
  background.value = ''
  sprites.value = {}
  dialogue.value = null
  stopMusic()
  showChoices.value = false
  isEnded.value = false
  blockIndex.value = 0
  jumpToNode(startNode)
}

function jumpToNode(node: Node) {
  stopVoice()
  currentNode.value = node
  currentNodeTitle.value = node.title
  blockIndex.value = 0
  dialogue.value = null
  showChoices.value = false
  processNextBlock()
}

function processNextBlock() {
  if (!currentNode.value) return
  const blocks = currentNode.value.blocks

  // 跳过非对话类 block，直接执行并前进
  while (blockIndex.value < blocks.length) {
    const block = blocks[blockIndex.value]
    blockIndex.value++

    switch (block.type) {
      case 'scene':
        background.value = getAssetUrl(block.assetKey ?? '')
        sprites.value = {} // 切换场景清空立绘
        continue // 继续执行下一块
      case 'show': {
        const url = getAssetUrl(block.assetKey ?? '')
        const pos = block.position || 'center'
        const size = getSpriteSize(block.spriteSize)
        const key = block.assetKey ?? pos
        sprites.value = { ...sprites.value, [key]: { url, position: pos, size } }
        continue
      }
      case 'hide': {
        const hideKey = block.characterKey ?? block.assetKey ?? ''
        const updated = { ...sprites.value }
        // 按 key 或 characterKey 匹配删除
        for (const k of Object.keys(updated)) {
          if (k === hideKey || updated[k].url.includes(hideKey)) {
            delete updated[k]
          }
        }
        sprites.value = updated
        continue
      }
      case 'music':
        if (block.musicAction === 'stop') {
          stopMusic()
        } else {
          playMusic(getAssetUrl(block.assetKey ?? ''))
        }
        continue
      case 'say':
        dialogue.value = {
          speakerName: getCharacterName(block.characterKey ?? ''),
          text: block.text ?? ''
        }
        playVoice(block.voiceFilePath)
        return // 等待点击
      case 'narration':
        dialogue.value = {
          speakerName: '',
          text: block.text ?? ''
        }
        playVoice(block.voiceFilePath)
        return // 等待点击
      default:
        continue
    }
  }

  // 所有 block 执行完毕
  dialogue.value = null
  const branches = branchChoices.value
  if (isSequentialChoice(branches)) {
    const targetNode = props.nodes.find(n => n.id === branches[0].targetNodeId)
    if (targetNode) {
      jumpToNode(targetNode)
    } else {
      isEnded.value = true
    }
  } else if (branches.length > 0) {
    showChoices.value = true
  } else if (currentNode.value.nodeType === 'ending') {
    isEnded.value = true
  } else {
    // 普通节点无分支 → 视为结局
    isEnded.value = true
  }
}

function handleStageClick() {
  if (showChoices.value || isEnded.value) return
  stopVoice()
  processNextBlock()
}

function selectChoice(choice: Choice) {
  stopVoice()
  showChoices.value = false
  const targetNode = props.nodes.find(n => n.id === choice.targetNodeId)
  if (targetNode) {
    jumpToNode(targetNode)
  } else {
    isEnded.value = true
  }
}

function isSequentialChoice(choices: Choice[]): boolean {
  return choices.length === 1 && !normalizeChoiceText(choices[0].choiceText)
}

function getChoiceMenuText(choice: Choice): string {
  const targetNode = props.nodes.find(n => n.id === choice.targetNodeId)
  return normalizeChoiceText(choice.choiceText) || targetNode?.title || '继续'
}

function normalizeChoiceText(value?: string | null): string {
  return (value ?? '').trim()
}

function getSpriteSize(value?: string): string {
  return value === 'small' || value === 'large' ? value : 'medium'
}

function restartGame() {
  startGame()
}

function handleClose() {
  stopVoice()
  stopMusic()
  visible.value = false
}

function playVoice(url?: string) {
  stopVoice()
  if (!url) return
  currentAudio = new Audio(url)
  currentAudio.play().catch(() => {
    currentAudio = null
  })
}

function stopVoice() {
  if (currentAudio) {
    currentAudio.pause()
    currentAudio = null
  }
}

function playMusic(url?: string) {
  if (!url) return
  if (currentMusic?.src === new URL(url, window.location.href).href) return
  stopMusic()
  currentMusic = new Audio(url)
  currentMusic.loop = true
  currentMusic.volume = 0.55
  currentMusic.play().catch(() => {
    currentMusic = null
  })
}

function stopMusic() {
  if (currentMusic) {
    currentMusic.pause()
    currentMusic = null
  }
}

// 每次打开时自动开始
watch(visible, (v) => {
  if (v) startGame()
})
</script>

<style>
.vn-player-dialog .el-dialog__header {
  display: none;
}
.vn-player-dialog .el-dialog__body {
  padding: 0;
  height: 100vh;
  overflow: hidden;
}
</style>

<style scoped>
.vn-stage {
  position: relative;
  width: 100%;
  height: 100vh;
  background: #000;
  cursor: pointer;
  overflow: hidden;
  user-select: none;
}

.vn-background {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: 1;
}
.vn-bg-blank {
  background: #1a1a2e;
}

.vn-sprites {
  position: absolute;
  inset: 0;
  z-index: 2;
  pointer-events: none;
}
.vn-sprite {
  position: absolute;
  bottom: 140px;
  object-fit: contain;
}
.vn-sprite-size-small { height: 58%; }
.vn-sprite-size-medium { height: 70%; }
.vn-sprite-size-large { height: 82%; }
.vn-sprite-left   { left: 8%; }
.vn-sprite-center { left: 50%; transform: translateX(-50%); }
.vn-sprite-right  { right: 8%; }

.vn-dialogue-box {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 10;
  background: rgba(10, 10, 30, 0.88);
  border-top: 2px solid rgba(255, 255, 255, 0.15);
  padding: 20px 40px 24px;
  min-height: 130px;
}
.vn-speaker {
  font-size: 18px;
  font-weight: bold;
  color: #7ec8e3;
  margin-bottom: 10px;
}
.vn-text {
  font-size: 17px;
  color: #f0f0f0;
  line-height: 1.7;
  letter-spacing: 0.03em;
}
.vn-advance-hint {
  position: absolute;
  bottom: 16px;
  right: 32px;
  font-size: 13px;
  color: rgba(255,255,255,0.35);
  animation: blink 1.4s infinite;
}
@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.2; }
}

.vn-choices {
  position: absolute;
  inset: 0;
  z-index: 20;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0,0,0,0.55);
  gap: 16px;
  padding: 40px;
}
.vn-choices-title {
  color: rgba(255,255,255,0.6);
  font-size: 14px;
  margin-bottom: 8px;
}
.vn-choice-btn {
  min-width: 320px;
  padding: 14px 32px;
  background: rgba(255,255,255,0.1);
  border: 1px solid rgba(255,255,255,0.3);
  border-radius: 6px;
  color: #fff;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s, border-color 0.2s;
}
.vn-choice-btn:hover {
  background: rgba(126, 200, 227, 0.25);
  border-color: #7ec8e3;
}
.vn-choice-secondary {
  background: transparent;
  border-color: rgba(255,255,255,0.15);
  color: rgba(255,255,255,0.5);
  font-size: 14px;
  padding: 10px 24px;
  min-width: 120px;
}

.vn-ending-overlay {
  position: absolute;
  inset: 0;
  z-index: 30;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0,0,0,0.7);
}
.vn-ending-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}
.vn-ending-title {
  color: #fff;
  font-size: 32px;
  letter-spacing: 0.2em;
  font-style: italic;
}
.vn-ending-node {
  color: rgba(255,255,255,0.5);
  font-size: 14px;
}

.vn-close-btn {
  position: absolute;
  top: 16px;
  right: 20px;
  z-index: 50;
  background: rgba(0,0,0,0.5);
  border: 1px solid rgba(255,255,255,0.2);
  border-radius: 4px;
  color: rgba(255,255,255,0.7);
  font-size: 13px;
  padding: 6px 14px;
  cursor: pointer;
  transition: background 0.2s;
}
.vn-close-btn:hover {
  background: rgba(255,255,255,0.15);
}

/* 背景切换动画 */
.bg-fade-enter-active, .bg-fade-leave-active { transition: opacity 0.6s; }
.bg-fade-enter-from, .bg-fade-leave-to { opacity: 0; }

/* 立绘动画 */
.sprite-enter-active { transition: opacity 0.4s, transform 0.4s; }
.sprite-leave-active { transition: opacity 0.3s; }
.sprite-enter-from { opacity: 0; transform: translateY(20px); }
.sprite-leave-to   { opacity: 0; }
</style>

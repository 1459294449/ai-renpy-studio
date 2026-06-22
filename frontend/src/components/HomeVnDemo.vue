<template>
  <div class="home-vn-demo" :class="{ 'choice-active': showChoices }" @click="handleStageClick">
    <div class="vn-bg" :class="sceneClass" :style="backgroundStyle"></div>
    <div class="vn-vignette"></div>
    <div class="vn-light"></div>

    <button
      class="music-toggle"
      :class="{ muted: !musicEnabled, blocked: musicBlocked }"
      type="button"
      :aria-label="musicButtonText"
      :aria-pressed="musicEnabled"
      :title="musicButtonText"
      @click.stop="toggleMusic"
    >
      <span class="music-dot"></span>
    </button>

    <div class="vn-title-layer">
      <h1>AI Ren'Py Studio</h1>
      <p>
        视觉小说是一种融合文字叙事、角色立绘、背景场景与分支选择的互动故事形式，
        创作者可以通过剧情节点与选项，引导玩家体验多线剧情和沉浸式演出。
        AI Ren'Py Studio 面向视觉小说创作者，整合角色、场景、剧情节点与分支选择，
        让灵感快速变成可预览、可导出的 Ren'Py 作品。
      </p>
    </div>

    <div v-if="spriteUrl" class="vn-sprite-wrap" :class="{ speaking: isSpeaking }">
      <img :src="spriteUrl" class="vn-sprite" alt="" />
      <div class="sprite-shadow"></div>
    </div>

    <div v-if="showChoices" class="choice-panel" @click.stop>
      <button
        v-for="choice in visibleChoices"
        :key="choice.label"
        class="choice-btn"
        :class="{ auto: autoChoiceLabel === choice.label }"
        @click="selectChoice(choice)"
      >
        {{ choice.label }}
      </button>
    </div>

    <div v-else class="dialogue-box">
      <span class="vn-deco vn-deco-flower" aria-hidden="true"></span>
      <span class="vn-deco vn-deco-star" aria-hidden="true"></span>
      <div class="speaker-row">
        <span v-if="speakerName" class="speaker-name">{{ speakerName }}</span>
        <span v-else class="speaker-name narration">旁白</span>
      </div>
      <p class="dialogue-text">{{ visibleText }}</p>
      <div class="advance-hint">
        <button class="vn-action primary dialogue-action" @click.stop="$emit('start')">开始创作</button>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import api from '../api/index'
import { assetApi } from '../api/assetApi'
import { characterApi } from '../api/characterApi'
import { nodeApi } from '../api/nodeApi'
import type { Asset } from '../api/assetApi'
import type { Character } from '../api/characterApi'
import type { Choice } from '../api/choiceApi'
import type { ContentBlock, Node } from '../api/nodeApi'

type ScriptLine =
  | {
      kind: 'say' | 'narration'
      speaker?: string
      text: string
      scene?: 'room' | 'library' | 'nodes'
    }
  | {
      kind: 'choice'
      scene?: 'room' | 'library' | 'nodes'
      choices: { label: string; target: number }[]
    }

interface VisibleChoice {
  label: string
  target: number
}

defineEmits<{
  start: []
  workflow: []
}>()

const HOME_DEMO_PROJECT_ID = 1
const HOME_DEMO_BGM_URL = '/uploads/generated/music/2/bgm_game_20260531232120.mp3'
const HOME_DEMO_MAX_VOLUME = 0.72
const DEMO_TYPING_INTERVAL_MS = 10
const DEMO_TEXT_PAUSE_MS = 575
const DEMO_CHOICE_PAUSE_MS = 650
const DEMO_CHOICE_CONFIRM_MS = 225
const DEMO_USER_RESUME_MS = 3500

const demoScript: ScriptLine[] = [
  {
    kind: 'narration',
    text: '夜色落在空白的剧本页上，最后一个分支还没有名字。',
    scene: 'room'
  },
  {
    kind: 'say',
    speaker: '爱丽丝',
    text: '你终于来了。我一直在等这个故事的作者。',
    scene: 'room'
  },
  {
    kind: 'say',
    speaker: '爱丽丝',
    text: '只要选一个方向，我们就能把它变成真正的视觉小说。',
    scene: 'room'
  },
  {
    kind: 'choice',
    scene: 'room',
    choices: [
      { label: '让 AI 生成角色立绘', target: 4 },
      { label: '打开剧情节点编辑器', target: 6 }
    ]
  },
  {
    kind: 'say',
    speaker: '爱丽丝',
    text: '那么，从我的第一张表情开始吧。笑容、犹豫、心动，都交给你来决定。',
    scene: 'library'
  },
  {
    kind: 'narration',
    text: '画面被点亮，角色从设定稿里走向了故事。',
    scene: 'library'
  },
  {
    kind: 'say',
    speaker: '爱丽丝',
    text: '看，这里是开端，那里是结局。中间的每一次选择，都会改变我们抵达的地方。',
    scene: 'nodes'
  },
  {
    kind: 'narration',
    text: '一个节点亮了起来。故事开始流动。',
    scene: 'nodes'
  }
]

const currentIndex = ref(0)
const visibleText = ref('')
const fullText = ref('')
const isTyping = ref(false)
const userTouched = ref(false)
const autoChoiceLabel = ref('')
const projectLoaded = ref(false)
const projectNodes = ref<Node[]>([])
const projectChoices = ref<Choice[]>([])
const projectAssets = ref<Asset[]>([])
const projectCharacters = ref<Character[]>([])
const currentNode = ref<Node | null>(null)
const blockIndex = ref(0)
const backgroundUrl = ref('')
const spriteUrl = ref('')
const speakerName = ref('')
const projectChoiceMode = ref(false)
const musicEnabled = ref(true)
const musicPlaying = ref(false)
const musicBlocked = ref(false)
const musicVolume = ref(HOME_DEMO_MAX_VOLUME)

let typingTimer: number | undefined
let autoTimer: number | undefined
let autoResumeTimer: number | undefined
let bgmAudio: HTMLAudioElement | null = null
let scrollRaf = 0
const processedSpriteCache = new Map<string, string>()

const currentLine = computed(() => demoScript[currentIndex.value])

const sceneClass = computed(() => {
  if (projectLoaded.value) return ''
  const scene = currentLine.value.scene ?? 'room'
  return `scene-${scene}`
})

const backgroundStyle = computed(() => {
  if (!projectLoaded.value || !backgroundUrl.value) return undefined
  return {
    backgroundImage: `linear-gradient(180deg, rgba(70, 46, 68, 0.08), rgba(9, 8, 18, 0.1)), url(${backgroundUrl.value})`
  }
})

const isSpeaking = computed(() => {
  if (projectLoaded.value) return !!speakerName.value
  return currentLine.value.kind === 'say'
})

const showChoices = computed(() => {
  if (projectLoaded.value) return projectChoiceMode.value
  return currentLine.value.kind === 'choice'
})

const projectBranchChoices = computed(() => {
  if (!projectLoaded.value || !currentNode.value) return []
  return projectChoices.value
    .filter(choice => choice.sourceNodeId === currentNode.value?.id && choice.targetNodeId != null)
    .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0))
})

const visibleChoices = computed<VisibleChoice[]>(() => {
  if (projectLoaded.value && currentNode.value) {
    return projectBranchChoices.value.map(choice => ({
      label: getChoiceMenuText(choice),
      target: choice.targetNodeId!
    }))
  }

  if (currentLine.value.kind === 'choice') {
    return currentLine.value.choices
  }

  return []
})

const musicButtonText = computed(() => {
  if (musicBlocked.value && musicEnabled.value) return '点击播放'
  return musicEnabled.value ? '关闭音乐' : '播放音乐'
})

watch(currentIndex, () => {
  if (!projectLoaded.value) playCurrentLine()
})

onMounted(() => {
  setupDemoMusic()
  loadProjectDemo()
})

onBeforeUnmount(() => {
  clearTimers()
  teardownDemoMusic()
})

function clearTimers() {
  window.clearTimeout(typingTimer)
  window.clearTimeout(autoTimer)
  window.clearTimeout(autoResumeTimer)
}

function playCurrentLine() {
  clearTimers()
  autoChoiceLabel.value = ''
  projectChoiceMode.value = false

  const line = currentLine.value
  if (line.kind === 'choice') {
    visibleText.value = ''
    isTyping.value = false
    if (!userTouched.value) {
      autoTimer = window.setTimeout(() => {
        autoChoiceLabel.value = line.choices[0].label
        autoTimer = window.setTimeout(() => selectChoice(line.choices[0]), DEMO_CHOICE_CONFIRM_MS)
      }, DEMO_CHOICE_PAUSE_MS)
    }
    return
  }

  typeText(line.text)
}

function typeText(text: string) {
  fullText.value = text
  visibleText.value = ''
  isTyping.value = true
  let charIndex = 0

  const tick = () => {
    visibleText.value = text.slice(0, charIndex)
    charIndex += 1

    if (charIndex <= text.length) {
      typingTimer = window.setTimeout(tick, DEMO_TYPING_INTERVAL_MS)
      return
    }

    isTyping.value = false
    if (!userTouched.value) {
      autoTimer = window.setTimeout(advanceAfterText, DEMO_TEXT_PAUSE_MS)
    }
  }

  tick()
}

function handleStageClick() {
  userTouched.value = true
  if (musicEnabled.value && (!musicPlaying.value || musicBlocked.value)) {
    playDemoMusic()
  }
  window.clearTimeout(autoTimer)
  window.clearTimeout(autoResumeTimer)

  if (showChoices.value) return

  if (isTyping.value) {
    window.clearTimeout(typingTimer)
    visibleText.value = getCurrentFullText()
    isTyping.value = false
  } else {
    advanceAfterText()
  }

  autoResumeTimer = window.setTimeout(() => {
    userTouched.value = false
    if (!isTyping.value && !showChoices.value) {
      autoTimer = window.setTimeout(advanceAfterText, DEMO_TEXT_PAUSE_MS)
    }
  }, DEMO_USER_RESUME_MS)
}

function getCurrentFullText() {
  if (projectLoaded.value) return fullText.value
  const line = currentLine.value
  return line.kind === 'choice' ? '' : line.text
}

function advanceAfterText() {
  if (projectLoaded.value) {
    processNextProjectBlock()
  } else {
    nextLine()
  }
}

function nextLine() {
  if (currentIndex.value >= demoScript.length - 1) {
    currentIndex.value = 0
    return
  }
  currentIndex.value += 1
}

function selectChoice(choice: VisibleChoice) {
  userTouched.value = false
  if (projectLoaded.value) {
    const targetNode = projectNodes.value.find(node => node.id === choice.target)
    if (targetNode) {
      jumpToProjectNode(targetNode)
    } else {
      restartProjectDemo()
    }
    return
  }

  currentIndex.value = choice.target
}

async function loadProjectDemo() {
  try {
    const [nodesRes, assetsRes, charactersRes, choicesRes] = await Promise.all([
      nodeApi.getNodes(HOME_DEMO_PROJECT_ID),
      assetApi.getAssets(HOME_DEMO_PROJECT_ID),
      characterApi.getCharacters(HOME_DEMO_PROJECT_ID),
      api.get<Choice[]>(`/choices/project/${HOME_DEMO_PROJECT_ID}`)
    ])

    if (!nodesRes.data.length) {
      throw new Error('Project demo has no nodes')
    }

    projectNodes.value = nodesRes.data
    projectAssets.value = assetsRes.data
    projectCharacters.value = charactersRes.data
    projectChoices.value = choicesRes.data
    projectLoaded.value = true
    restartProjectDemo()
  } catch (error) {
    projectLoaded.value = false
    backgroundUrl.value = ''
    spriteUrl.value = ''
    playCurrentLine()
  }
}

function restartProjectDemo() {
  const startNode = projectNodes.value.find(node => node.nodeType === 'start') ?? projectNodes.value[0]
  if (!startNode) {
    projectLoaded.value = false
    playCurrentLine()
    return
  }

  backgroundUrl.value = ''
  setSpriteUrl(findFirstSpriteUrl())
  speakerName.value = ''
  visibleText.value = ''
  fullText.value = ''
  projectChoiceMode.value = false
  jumpToProjectNode(startNode)
}

function jumpToProjectNode(node: Node) {
  clearTimers()
  currentNode.value = node
  blockIndex.value = 0
  projectChoiceMode.value = false
  speakerName.value = ''
  visibleText.value = ''
  fullText.value = ''
  processNextProjectBlock()
}

function processNextProjectBlock() {
  clearTimers()
  autoChoiceLabel.value = ''
  if (!currentNode.value) return

  const blocks = currentNode.value.blocks ?? []

  while (blockIndex.value < blocks.length) {
    const block = blocks[blockIndex.value]
    blockIndex.value += 1

    if (applyProjectBlock(block)) {
      return
    }
  }

  const branches = projectBranchChoices.value
  if (isSequentialChoice(branches)) {
    const targetNode = projectNodes.value.find(node => node.id === branches[0].targetNodeId)
    if (targetNode) {
      jumpToProjectNode(targetNode)
    } else {
      restartProjectDemo()
    }
    return
  }

  const choices = visibleChoices.value
  if (choices.length > 0) {
    speakerName.value = ''
    visibleText.value = ''
    projectChoiceMode.value = true
    if (!userTouched.value) {
      autoTimer = window.setTimeout(() => {
        autoChoiceLabel.value = choices[0].label
        autoTimer = window.setTimeout(() => selectChoice(choices[0]), DEMO_CHOICE_CONFIRM_MS)
      }, DEMO_CHOICE_PAUSE_MS)
    }
  } else {
    autoTimer = window.setTimeout(restartProjectDemo, DEMO_CHOICE_PAUSE_MS)
  }
}

function isSequentialChoice(choices: Choice[]): boolean {
  return choices.length === 1 && !normalizeChoiceText(choices[0].choiceText)
}

function getChoiceMenuText(choice: Choice) {
  const targetNode = projectNodes.value.find(node => node.id === choice.targetNodeId)
  return normalizeChoiceText(choice.choiceText) || targetNode?.title || '继续'
}

function normalizeChoiceText(value?: string | null) {
  return (value ?? '').trim()
}

function applyProjectBlock(block: ContentBlock) {
  switch (block.type) {
    case 'scene':
      backgroundUrl.value = getAssetUrl(block.assetKey ?? '') || backgroundUrl.value
      spriteUrl.value = ''
      return false
    case 'show':
      setSpriteUrl(getAssetUrl(block.assetKey ?? '') || findSpriteByCharacter(block.characterKey) || spriteUrl.value)
      return false
    case 'hide':
      spriteUrl.value = ''
      return false
    case 'say':
      speakerName.value = getCharacterName(block.characterKey ?? '')
      typeText(block.text ?? '')
      return true
    case 'narration':
      speakerName.value = ''
      typeText(block.text ?? '')
      return true
    default:
      return false
  }
}

function getAssetUrl(assetKey: string) {
  const asset = projectAssets.value.find(asset => asset.assetKey === assetKey)
  return normalizeAssetUrl(asset?.filePath)
}

function normalizeAssetUrl(filePath?: string) {
  if (!filePath) return ''
  const normalized = filePath.replace(/\\/g, '/')
  const publicIndex = normalized.toLowerCase().lastIndexOf('/frontend/public/')
  if (publicIndex >= 0) {
    return normalized.slice(publicIndex + '/frontend/public'.length)
  }
  if (/^[a-z]:\//i.test(normalized)) {
    const uploadsIndex = normalized.toLowerCase().lastIndexOf('/uploads/')
    if (uploadsIndex >= 0) {
      return normalized.slice(uploadsIndex)
    }
    return ''
  }
  return normalized
}

function getCharacterName(characterKey: string) {
  return projectCharacters.value.find(character => character.characterKey === characterKey)?.displayName ?? characterKey
}

function findSpriteByCharacter(characterKey?: string) {
  if (!characterKey) return ''
  const asset = projectAssets.value.find(asset =>
    asset.assetType === 'characterSprite' && asset.assetKey.includes(characterKey)
  )
  return normalizeAssetUrl(asset?.filePath)
}

function findFirstSpriteUrl() {
  const asset = projectAssets.value.find(asset => asset.assetType === 'characterSprite')
  return normalizeAssetUrl(asset?.filePath)
}

function setSpriteUrl(url: string) {
  spriteUrl.value = url
  processCheckerboardSprite(url).then(processedUrl => {
    if (spriteUrl.value === url && processedUrl) {
      spriteUrl.value = processedUrl
    }
  })
}

async function processCheckerboardSprite(url: string): Promise<string> {
  if (!url || processedSpriteCache.has(url)) {
    return processedSpriteCache.get(url) ?? url
  }

  const image = await loadImage(url)
  if (!image) return url

  const canvas = document.createElement('canvas')
  canvas.width = image.naturalWidth
  canvas.height = image.naturalHeight
  const ctx = canvas.getContext('2d', { willReadFrequently: true })
  if (!ctx || canvas.width < 16 || canvas.height < 16) return url

  ctx.drawImage(image, 0, 0)
  let frame: ImageData
  try {
    frame = ctx.getImageData(0, 0, canvas.width, canvas.height)
  } catch {
    processedSpriteCache.set(url, url)
    return url
  }
  const visited = new Uint8Array(canvas.width * canvas.height)
  const queue: [number, number][] = []
  let transparentCount = 0

  for (let x = 0; x < canvas.width; x += 1) {
    enqueueCheckerPixel(frame, visited, queue, canvas.width, x, 0)
    enqueueCheckerPixel(frame, visited, queue, canvas.width, x, canvas.height - 1)
  }
  for (let y = 0; y < canvas.height; y += 1) {
    enqueueCheckerPixel(frame, visited, queue, canvas.width, 0, y)
    enqueueCheckerPixel(frame, visited, queue, canvas.width, canvas.width - 1, y)
  }

  const directions = [
    [-1, -1], [0, -1], [1, -1],
    [-1, 0], [1, 0],
    [-1, 1], [0, 1], [1, 1]
  ]

  while (queue.length > 0) {
    const [x, y] = queue.shift()!
    frame.data[(y * canvas.width + x) * 4 + 3] = 0
    transparentCount += 1

    for (const [dx, dy] of directions) {
      const nx = x + dx
      const ny = y + dy
      if (nx >= 0 && nx < canvas.width && ny >= 0 && ny < canvas.height) {
        enqueueCheckerPixel(frame, visited, queue, canvas.width, nx, ny)
      }
    }
  }

  if (transparentCount / (canvas.width * canvas.height) < 0.08) {
    processedSpriteCache.set(url, url)
    return url
  }

  ctx.putImageData(frame, 0, 0)
  let processedUrl: string
  try {
    processedUrl = canvas.toDataURL('image/png')
  } catch {
    processedSpriteCache.set(url, url)
    return url
  }
  processedSpriteCache.set(url, processedUrl)
  return processedUrl
}

function enqueueCheckerPixel(
  frame: ImageData,
  visited: Uint8Array,
  queue: [number, number][],
  width: number,
  x: number,
  y: number
) {
  const index = y * width + x
  if (visited[index]) return
  visited[index] = 1
  if (isCheckerPixel(frame, index * 4)) {
    queue.push([x, y])
  }
}

function isCheckerPixel(frame: ImageData, offset: number) {
  const r = frame.data[offset]
  const g = frame.data[offset + 1]
  const b = frame.data[offset + 2]
  const a = frame.data[offset + 3]
  // 已透明像素：允许 flood-fill 穿过以保证连通性
  if (a < 40) return true
  const brightness = (r + g + b) / 3
  const spread = Math.max(r, g, b) - Math.min(r, g, b)
  // 放宽白/近白底判定：容忍轻微色偏与渐变（检查剧本与 JPEG 伪影）
  return a > 180 && brightness >= 150 && spread < 42
}

function loadImage(url: string): Promise<HTMLImageElement | null> {
  return new Promise(resolve => {
    const image = new Image()
    image.crossOrigin = 'anonymous'
    image.onload = () => resolve(image)
    image.onerror = () => resolve(null)
    image.src = url
  })
}

function setupDemoMusic() {
  bgmAudio = new Audio(HOME_DEMO_BGM_URL)
  bgmAudio.loop = true
  bgmAudio.preload = 'auto'
  bgmAudio.volume = musicVolume.value
  window.addEventListener('scroll', requestMusicVolumeUpdate, { passive: true })
  window.addEventListener('resize', requestMusicVolumeUpdate)
  updateMusicVolume()
  playDemoMusic()
}

function teardownDemoMusic() {
  if (scrollRaf) {
    window.cancelAnimationFrame(scrollRaf)
    scrollRaf = 0
  }
  window.removeEventListener('scroll', requestMusicVolumeUpdate)
  window.removeEventListener('resize', requestMusicVolumeUpdate)
  if (bgmAudio) {
    bgmAudio.pause()
    bgmAudio.src = ''
    bgmAudio = null
  }
}

function toggleMusic() {
  if (musicBlocked.value && musicEnabled.value) {
    playDemoMusic()
    return
  }

  musicEnabled.value = !musicEnabled.value
  if (musicEnabled.value) {
    updateMusicVolume()
    playDemoMusic()
    return
  }

  musicBlocked.value = false
  if (bgmAudio) {
    bgmAudio.pause()
  }
  musicPlaying.value = false
}

async function playDemoMusic() {
  if (!bgmAudio || !musicEnabled.value) return
  try {
    updateMusicVolume()
    await bgmAudio.play()
    musicPlaying.value = true
    musicBlocked.value = false
  } catch {
    musicPlaying.value = false
    musicBlocked.value = true
  }
}

function requestMusicVolumeUpdate() {
  if (scrollRaf) return
  scrollRaf = window.requestAnimationFrame(() => {
    scrollRaf = 0
    updateMusicVolume()
  })
}

function updateMusicVolume() {
  if (!bgmAudio) return

  const maxScroll = Math.max(document.documentElement.scrollHeight - window.innerHeight, 1)
  const scrollProgress = Math.min(Math.max(window.scrollY / maxScroll, 0), 1)
  const fadeRatio = Math.pow(scrollProgress, 1.55)
  const nextVolume = HOME_DEMO_MAX_VOLUME * (1 - fadeRatio)

  musicVolume.value = Number(nextVolume.toFixed(3))
  bgmAudio.volume = musicEnabled.value ? musicVolume.value : 0
}
</script>

<style scoped>
.home-vn-demo {
  --anime-pink: #ff74ad;
  --anime-hot-pink: #ff3f93;
  --anime-cyan: #74e5ff;
  --anime-lilac: #caa8ff;
  --anime-cream: #fff7dd;
  --anime-ink: #22162e;
  /* VN dialogue palette (default: dark/gold theme) */
  --vn-accent: 226, 185, 88;
  --vn-accent-strong: 178, 143, 64;
  --vn-box-1: 51, 39, 21;
  --vn-box-2: 21, 17, 12;
  --vn-text: 247, 230, 187;
  --vn-name: 247, 226, 168;
  /* cute cartoon box: light cream base + dark ink text */
  --vn-cute-1: 251, 247, 235;
  --vn-cute-2: 244, 236, 218;
  --vn-ink: 96, 70, 34;
  --vn-title-top: #fffdf5;
  --vn-title-mid: #f3ead4;
  --vn-title-bottom: #d8bd80;
  --vn-title-shadow: 18, 24, 24;
  --vn-title-glow: 255, 246, 218;
  --vn-title-stroke: 255, 255, 255;
  position: relative;
  width: 100%;
  min-height: 100vh;
  overflow: hidden;
  background: #141218;
  font-family: 'Inter', 'Segoe UI', 'Microsoft YaHei UI', 'Microsoft YaHei', sans-serif;
  cursor: pointer;
  user-select: none;
}

/* Vintage theme: warm green base + orange-gold accent */
.theme-vintage .home-vn-demo {
  --vn-accent: 212, 128, 62;
  --vn-accent-strong: 187, 104, 48;
  --vn-box-1: 40, 65, 57;
  --vn-box-2: 13, 20, 18;
  --vn-text: 240, 231, 207;
  --vn-name: 232, 224, 200;
  --vn-cute-1: 244, 245, 233;
  --vn-cute-2: 226, 232, 214;
  --vn-ink: 58, 70, 50;
  --vn-title-top: #fff9df;
  --vn-title-mid: #eadfb4;
  --vn-title-bottom: #bfc47a;
  --vn-title-shadow: 33, 49, 40;
  --vn-title-glow: 238, 220, 154;
  --vn-title-stroke: 255, 250, 232;
}

/* Burgundy theme: wine base + pink-red accent */
.theme-burgundy .home-vn-demo {
  --vn-accent: 220, 109, 134;
  --vn-accent-strong: 177, 77, 104;
  --vn-box-1: 74, 24, 44;
  --vn-box-2: 24, 9, 17;
  --vn-text: 255, 226, 234;
  --vn-name: 255, 241, 244;
  --vn-cute-1: 253, 244, 248;
  --vn-cute-2: 248, 230, 238;
  --vn-ink: 110, 38, 66;
  --vn-title-top: #fff7f4;
  --vn-title-mid: #f1d7dc;
  --vn-title-bottom: #d889a3;
  --vn-title-shadow: 58, 16, 34;
  --vn-title-glow: 255, 218, 226;
  --vn-title-stroke: 255, 246, 250;
}

/* Sakura theme: 简约白 + soft pink accent */
.theme-sakura .home-vn-demo {
  --vn-accent: 244, 143, 177;
  --vn-accent-strong: 236, 64, 122;
  --vn-box-1: 255, 235, 244;
  --vn-box-2: 252, 240, 246;
  --vn-text: 74, 59, 65;
  --vn-name: 216, 27, 96;
  --vn-cute-1: 255, 251, 253;
  --vn-cute-2: 252, 238, 245;
  --vn-ink: 150, 52, 90;
  --vn-title-top: #ffffff;
  --vn-title-mid: #fbdbe7;
  --vn-title-bottom: #ee94b2;
  --vn-title-shadow: 120, 60, 85;
  --vn-title-glow: 255, 220, 233;
  --vn-title-stroke: 255, 250, 252;
  background: #fff5f8;
}

/* Sakura: 亮色 Hero 背景，让白主题在首屏可见 */
.theme-sakura .scene-room {
  background:
    linear-gradient(180deg, #fff0f6 0%, #ffe3ee 58%, #ffd6e6 100%);
}

.theme-sakura .scene-library {
  background:
    radial-gradient(circle at 72% 24%, rgba(255, 192, 220, 0.45), transparent 36%),
    linear-gradient(120deg, #fff4f9 0%, #ffe1ee 52%, #ffeef5 100%);
}

.theme-sakura .scene-nodes {
  background:
    radial-gradient(circle at 50% 34%, rgba(255, 183, 213, 0.5), transparent 38%),
    linear-gradient(135deg, rgba(255, 240, 246, 0.6), rgba(255, 214, 230, 0.5)),
    linear-gradient(145deg, #fff5fa 0%, #ffe0ec 52%, #fff0f6 100%);
}

.theme-sakura .vn-vignette {
  background:
    radial-gradient(circle at 50% 35%, transparent 0%, rgba(255, 200, 222, 0.12) 55%, rgba(236, 64, 122, 0.16) 100%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.12), rgba(255, 214, 230, 0.18));
}

.theme-sakura .home-vn-demo.choice-active .vn-vignette {
  background:
    radial-gradient(circle at 50% 45%, rgba(255, 214, 230, 0.2) 0%, rgba(236, 64, 122, 0.2) 50%, rgba(216, 27, 96, 0.3) 100%),
    linear-gradient(180deg, rgba(255, 224, 236, 0.4), rgba(236, 64, 122, 0.22));
}

.theme-sakura .vn-light {
  background: linear-gradient(105deg, rgba(255, 255, 255, 0.35) 0%, transparent 26%);
}

.theme-sakura .vn-title-layer p {
  color: #5a3344;
  text-shadow:
    0 1px 0 rgba(255, 255, 255, 0.9),
    0 2px 12px rgba(244, 143, 177, 0.45),
    0 0 18px rgba(255, 255, 255, 0.6);
}

.vn-bg,
.vn-vignette,
.vn-light {
  position: absolute;
  inset: 0;
}

.vn-bg {
  z-index: 0;
  background-size: cover;
  background-position: center;
  transition: filter 0.6s ease, transform 0.8s ease, background 0.6s ease;
}

.scene-room {
  background:
    linear-gradient(180deg, #241623 0%, #141218 58%, #0d0c12 100%);
}

.scene-library {
  background:
    radial-gradient(circle at 72% 24%, rgba(116, 229, 255, 0.2), transparent 32%),
    linear-gradient(120deg, #1c1830 0%, #2a1828 52%, #11121b 100%);
}

.scene-nodes {
  background:
    radial-gradient(circle at 50% 34%, rgba(202, 168, 255, 0.22), transparent 35%),
    linear-gradient(135deg, rgba(18, 21, 36, 0.35), rgba(78, 38, 72, 0.2)),
    linear-gradient(145deg, #15172b 0%, #312044 52%, #130f1d 100%);
}

.vn-vignette {
  z-index: 1;
  background:
    radial-gradient(circle at 50% 35%, transparent 0%, rgba(0, 0, 0, 0.12) 50%, rgba(0, 0, 0, 0.52) 100%),
    linear-gradient(180deg, rgba(0, 0, 0, 0.16), rgba(0, 0, 0, 0.36));
  transition: background 0.25s ease;
}

.home-vn-demo.choice-active .vn-vignette {
  background:
    radial-gradient(circle at 50% 45%, rgba(0, 0, 0, 0.16) 0%, rgba(0, 0, 0, 0.46) 44%, rgba(0, 0, 0, 0.78) 100%),
    linear-gradient(180deg, rgba(0, 0, 0, 0.38), rgba(0, 0, 0, 0.72));
}

.home-vn-demo.choice-active .vn-title-layer,
.home-vn-demo.choice-active .vn-sprite-wrap,
.home-vn-demo.choice-active .dialogue-box {
  filter: brightness(0.58) saturate(0.8);
}

.vn-light {
  z-index: 2;
  background: linear-gradient(105deg, rgba(255, 255, 255, 0.08) 0%, transparent 22%);
  pointer-events: none;
}

.music-toggle {
  position: absolute;
  z-index: 16;
  top: 92px;
  right: clamp(16px, 3vw, 48px);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 34px;
  height: 34px;
  padding: 0;
  border: 1px solid rgba(255, 229, 246, 0.62);
  border-radius: 50%;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.18), transparent 54%),
    linear-gradient(135deg, rgba(255, 63, 147, 0.62), rgba(38, 30, 74, 0.82));
  color: #fff8dd;
  cursor: pointer;
  box-shadow:
    0 10px 26px rgba(0, 0, 0, 0.32),
    0 0 20px rgba(255, 116, 173, 0.24),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(12px);
  transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.music-toggle:hover {
  transform: translateY(-1px);
  border-color: rgba(116, 229, 255, 0.88);
  box-shadow:
    0 12px 30px rgba(0, 0, 0, 0.36),
    0 0 24px rgba(116, 229, 255, 0.28),
    0 0 28px rgba(255, 116, 173, 0.28),
    inset 0 1px 0 rgba(255, 255, 255, 0.32);
}

.music-toggle.muted {
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.12), transparent 54%),
    linear-gradient(135deg, rgba(116, 229, 255, 0.18), rgba(31, 23, 58, 0.78));
  color: rgba(255, 248, 221, 0.78);
}

.music-toggle.blocked {
  border-color: rgba(116, 229, 255, 0.78);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.18), transparent 54%),
    linear-gradient(135deg, rgba(116, 229, 255, 0.46), rgba(93, 67, 160, 0.86));
}

.music-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--anime-cyan);
  box-shadow:
    0 0 0 4px rgba(116, 229, 255, 0.14),
    0 0 12px rgba(116, 229, 255, 0.86);
  animation: musicPulse 1.7s ease-in-out infinite;
}

.music-toggle.muted .music-dot {
  background: rgba(255, 248, 221, 0.42);
  box-shadow: none;
  animation: none;
}

.vn-title-layer {
  position: absolute;
  z-index: 5;
  top: 42%;
  left: 24px;
  right: 24px;
  text-align: center;
  transform: translateY(-50%);
  animation: titleIn 900ms ease both;
}

.vn-title-layer h1 {
  position: relative;
  display: inline-block;
  overflow: hidden;
  margin: 0;
  padding-bottom: 0;
  font-size: clamp(50px, 8vw, 118px);
  line-height: 1.2;
  font-weight: 800;
  letter-spacing: 0;
  color: transparent;
  background: linear-gradient(
    180deg,
    var(--vn-title-top) 0%,
    var(--vn-title-mid) 44%,
    var(--vn-title-bottom) 100%
  );
  background-size: 100% 140%;
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-stroke: 1.5px rgba(var(--vn-title-stroke), 0.52);
  text-shadow:
    0 1px 0 rgba(255, 255, 255, 0.36),
    0 3px 0 rgba(var(--vn-title-shadow), 0.16),
    0 8px 14px rgba(var(--vn-title-shadow), 0.24),
    0 0 18px rgba(var(--vn-title-glow), 0.18);
  filter: none;
  animation: titleIn 900ms ease both, titleWarmBreath 4.8s ease-in-out infinite 900ms, titleAnimeFloat 3.6s ease-in-out infinite 900ms;
}

.vn-title-layer h1::after {
  content: none;
}

.vn-title-layer p {
  max-width: min(820px, calc(100% - 48px));
  margin: -44px auto 0;
  color: #fff8ec;
  font-size: clamp(14px, 1.32vw, 19px);
  line-height: 1.9;
  font-weight: 800;
  letter-spacing: 0.012em;
  -webkit-text-stroke: 0.4px rgba(0, 0, 0, 0.45);
  text-shadow:
    0 1px 0 rgba(0, 0, 0, 0.95),
    0 0 1px rgba(0, 0, 0, 0.85),
    0 2px 16px rgba(0, 0, 0, 0.62),
    0 0 18px rgba(255, 209, 140, 0.28);
}

.vn-sprite-wrap {
  position: absolute;
  z-index: 4;
  left: clamp(-380px, -17vw, -220px);
  bottom: -64px;
  width: min(920px, 58vw);
  transform: none;
  animation: spriteIn 800ms ease both;
  transition: filter 0.35s ease, transform 0.35s ease;
}

.vn-sprite-wrap.speaking {
  filter: drop-shadow(0 0 22px rgba(255, 210, 220, 0.22));
  transform: translateY(-5px);
}

.vn-sprite {
  position: relative;
  z-index: 2;
  display: block;
  width: 100%;
  height: auto;
  max-height: 930px;
  object-fit: contain;
  object-position: center bottom;
}

.sprite-shadow {
  position: absolute;
  z-index: 1;
  left: 20%;
  right: 20%;
  bottom: 3%;
  height: 42px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.35);
  filter: blur(18px);
}

.dialogue-box {
  position: absolute;
  z-index: 10;
  left: clamp(16px, 3.5vw, 60px);
  right: clamp(16px, 3.5vw, 60px);
  bottom: clamp(20px, 3.5vh, 42px);
  min-height: 166px;
  padding: 32px clamp(30px, 4vw, 56px) 58px;
  border: 4px solid rgba(var(--vn-accent), 0.92);
  border-radius: 30px;
  background:
    linear-gradient(180deg, rgba(var(--vn-accent), 0.12), transparent 42%),
    linear-gradient(180deg, rgba(var(--vn-cute-1), 0.97), rgba(var(--vn-cute-2), 0.98));
  box-shadow:
    0 20px 46px rgba(0, 0, 0, 0.34),
    0 5px 0 rgba(var(--vn-accent-strong), 0.45),
    inset 0 2px 0 rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(6px);
}

.dialogue-box::before {
  content: '';
  position: absolute;
  inset: 11px;
  border: 2px dashed rgba(var(--vn-accent), 0.5);
  border-radius: 21px;
  pointer-events: none;
}

/* cute corner decorations */
.vn-deco {
  position: absolute;
  z-index: 3;
  pointer-events: none;
}

.vn-deco-flower {
  top: -15px;
  left: 16px;
  width: 14px;
  height: 14px;
  background: #fff;
  border-radius: 50%;
  box-shadow:
    0 -13px 0 rgba(var(--vn-accent), 1),
    0 13px 0 rgba(var(--vn-accent), 1),
    -13px 0 0 rgba(var(--vn-accent), 1),
    13px 0 0 rgba(var(--vn-accent), 1);
}

.vn-deco-star {
  top: -17px;
  right: 22px;
  width: 26px;
  height: 26px;
  background: rgba(var(--vn-accent), 1);
  clip-path: polygon(50% 0%, 61% 35%, 98% 35%, 68% 57%, 79% 91%, 50% 70%, 21% 91%, 32% 57%, 2% 35%, 39% 35%);
  filter: drop-shadow(0 3px 3px rgba(0, 0, 0, 0.25));
}

.speaker-row {
  position: absolute;
  top: -20px;
  left: clamp(40px, 6vw, 104px);
  min-height: 38px;
}

.speaker-name {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 132px;
  padding: 8px 26px 9px;
  border-radius: 999px;
  border: 3px solid #fff;
  background: linear-gradient(180deg, rgba(var(--vn-accent), 1), rgba(var(--vn-accent-strong), 1));
  color: #fff;
  font-size: 15px;
  font-weight: 900;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.28);
  box-shadow:
    0 7px 16px rgba(var(--vn-accent-strong), 0.42),
    0 0 0 2px rgba(var(--vn-accent), 0.32);
}

.speaker-name.narration {
  background: linear-gradient(180deg, rgba(var(--vn-accent), 0.92), rgba(var(--vn-accent-strong), 0.96));
  color: #fff;
  box-shadow:
    0 7px 16px rgba(var(--vn-accent-strong), 0.38),
    0 0 0 2px rgba(var(--vn-accent), 0.3);
}

.dialogue-text {
  margin: 16px 0 0;
  min-height: 42px;
  color: rgb(var(--vn-ink));
  font-size: clamp(18px, 2vw, 23px);
  line-height: 1.7;
  font-weight: 800;
  letter-spacing: 0.01em;
  text-shadow: 0 1px 0 rgba(255, 255, 255, 0.55);
}

.advance-hint {
  position: absolute;
  right: 22px;
  bottom: 16px;
  display: inline-flex;
  align-items: center;
  gap: 7px;
}

.dialogue-action {
  min-width: 118px;
  height: 38px;
  font-size: 14px;
}

.advance-arrow {
  color: #d8ac45;
  text-shadow: 0 0 12px rgba(216, 172, 69, 0.55);
  animation: hintBlink 1.2s ease-in-out infinite;
}

.click-ripple {
  width: 14px;
  height: 14px;
  border: 1px solid rgba(247, 230, 187, 0.72);
  border-radius: 50%;
  animation: clickPulse 1.8s ease-in-out infinite;
}

.choice-panel {
  position: absolute;
  z-index: 18;
  left: 50%;
  bottom: clamp(188px, 27vh, 260px);
  display: flex;
  width: min(520px, calc(100% - 56px));
  flex-direction: column;
  gap: 14px;
  transform: translateX(-50%);
}

.choice-btn {
  position: relative;
  overflow: hidden;
  min-height: 56px;
  border: 2px solid rgba(var(--vn-accent), 0.86);
  border-radius: 8px;
  background:
    linear-gradient(180deg, rgba(var(--vn-accent), 0.18), rgba(var(--vn-accent), 0.03) 42%, transparent 58%),
    linear-gradient(135deg, rgba(var(--vn-box-1), 0.98), rgba(18, 22, 38, 0.98) 48%, rgba(5, 9, 18, 0.98));
  color: rgb(var(--vn-name));
  font-size: 18px;
  font-weight: 900;
  text-shadow:
    0 2px 0 rgba(0, 0, 0, 0.92),
    0 0 12px rgba(var(--vn-accent), 0.18);
  cursor: pointer;
  box-shadow:
    0 16px 34px rgba(0, 0, 0, 0.58),
    0 0 0 1px rgba(var(--vn-accent), 0.18),
    inset 0 1px 0 rgba(var(--vn-accent), 0.28),
    inset 0 -14px 24px rgba(0, 0, 0, 0.32);
  backdrop-filter: blur(10px);
  transition: transform 0.2s ease, background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.choice-btn::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(105deg, transparent 0%, rgba(var(--vn-accent), 0.22) 42%, transparent 62%);
  transform: translateX(-120%);
  animation: buttonSweep 2.8s ease-in-out infinite;
  pointer-events: none;
}

.choice-btn:hover,
.choice-btn.auto {
  transform: translateY(-2px);
  border-color: rgba(var(--vn-accent), 0.98);
  background:
    linear-gradient(180deg, rgba(var(--vn-accent), 0.26), rgba(var(--vn-accent), 0.06) 42%, transparent 58%),
    linear-gradient(135deg, rgba(var(--vn-accent-strong), 0.5), rgba(35, 39, 62, 0.98) 50%, rgba(8, 15, 30, 0.98));
  box-shadow:
    0 18px 42px rgba(0, 0, 0, 0.62),
    0 0 28px rgba(var(--vn-accent), 0.34),
    0 0 0 1px rgba(var(--vn-accent), 0.26),
    inset 0 1px 0 rgba(var(--vn-accent), 0.36),
    inset 0 -16px 28px rgba(0, 0, 0, 0.3);
}

.vn-actions {
  position: absolute;
  z-index: 14;
  left: 50%;
  bottom: 12px;
  display: flex;
  gap: 14px;
  transform: translateX(-50%);
}

.vn-action {
  position: relative;
  overflow: hidden;
  min-width: 132px;
  height: 46px;
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  color: #fff;
  font-size: 15px;
  font-weight: 900;
  text-shadow: 0 1px 0 rgba(42, 18, 58, 0.76);
  cursor: pointer;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.26);
  transition: transform 0.2s ease, background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.vn-action::after {
  content: '';
  position: absolute;
  top: -20%;
  bottom: -20%;
  left: -45%;
  width: 36%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.55), transparent);
  transform: skewX(-18deg);
  animation: buttonSweep 3.2s ease-in-out infinite;
  pointer-events: none;
}

.vn-action:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 30px rgba(255, 143, 171, 0.22);
}

.vn-action.primary {
  border-color: var(--accent-primary, rgba(255, 238, 230, 0.72));
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.16), transparent 54%),
    linear-gradient(135deg, rgba(22, 22, 28, 0.94), rgba(10, 11, 18, 0.94));
  color: #fff;
  box-shadow:
    0 8px 24px rgba(0, 0, 0, 0.26),
    0 0 18px color-mix(in srgb, var(--accent-primary, #fff) 32%, transparent),
    inset 0 0 0 1px color-mix(in srgb, var(--accent-primary, #fff) 28%, transparent);
}

.vn-action.secondary {
  border-color: rgba(116, 229, 255, 0.32);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.12), transparent 50%),
    linear-gradient(135deg, rgba(116, 229, 255, 0.18), rgba(31, 23, 58, 0.74));
  backdrop-filter: blur(12px);
}

@keyframes titleIn {
  from {
    opacity: 0;
    transform: translateY(calc(-50% + 18px));
  }
  to {
    opacity: 1;
    transform: translateY(-50%);
  }
}

@keyframes titleWarmBreath {
  0% {
    background-position: 50% 0%;
    text-shadow:
      0 1px 0 rgba(255, 255, 255, 0.3),
      0 3px 0 rgba(var(--vn-title-shadow), 0.14),
      0 8px 14px rgba(var(--vn-title-shadow), 0.22),
      0 0 14px rgba(var(--vn-title-glow), 0.14);
  }
  50% {
    background-position: 50% 100%;
    text-shadow:
      0 1px 0 rgba(255, 255, 255, 0.42),
      0 3px 0 rgba(var(--vn-title-shadow), 0.18),
      0 10px 16px rgba(var(--vn-title-shadow), 0.25),
      0 0 22px rgba(var(--vn-title-glow), 0.24);
  }
  100% {
    background-position: 50% 0%;
    text-shadow:
      0 1px 0 rgba(255, 255, 255, 0.3),
      0 3px 0 rgba(var(--vn-title-shadow), 0.14),
      0 8px 14px rgba(var(--vn-title-shadow), 0.22),
      0 0 14px rgba(var(--vn-title-glow), 0.14);
  }
}

@keyframes titleAnimeFloat {
  0%, 100% {
    translate: 0 0;
  }
  50% {
    translate: 0 -4px;
  }
}

@keyframes buttonSweep {
  0% { transform: translateX(-130%) skewX(-18deg); opacity: 0; }
  18% { opacity: 0.9; }
  46% { transform: translateX(360%) skewX(-18deg); opacity: 0; }
  100% { transform: translateX(360%) skewX(-18deg); opacity: 0; }
}

@keyframes musicPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(0.72);
    opacity: 0.72;
  }
}

@keyframes spriteIn {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes hintBlink {
  0%, 100% { opacity: 1; transform: translateX(0); }
  50% { opacity: 0.35; transform: translateX(4px); }
}

@keyframes clickPulse {
  0% { box-shadow: 0 0 0 0 rgba(255, 255, 255, 0.36); }
  70% { box-shadow: 0 0 0 10px rgba(255, 255, 255, 0); }
  100% { box-shadow: 0 0 0 0 rgba(255, 255, 255, 0); }
}

@media (max-width: 900px) {
  .home-vn-demo {
    min-height: 100vh;
  }

  .vn-title-layer {
    top: 34%;
  }

  .music-toggle {
    top: 82px;
    right: 16px;
    width: 32px;
    height: 32px;
  }

  .vn-title-layer h1 {
    font-size: clamp(32px, 10.5vw, 70px);
    -webkit-text-stroke-width: 1.2px;
  }

  .vn-title-layer h1::before {
    -webkit-text-stroke-width: 7px;
    transform: translate(3px, 6px);
  }

  .vn-title-layer p {
    max-width: calc(100% - 28px);
    padding: 5px 12px 7px;
    font-size: clamp(12px, 3.4vw, 14px);
    line-height: 1.65;
  }

  .vn-sprite-wrap {
    left: clamp(-104px, -18vw, -48px);
    width: min(520px, 68vw);
    bottom: -28px;
  }

  .dialogue-box {
    left: 12px;
    right: 12px;
    bottom: 12px;
    min-height: 180px;
    padding: 24px 20px 60px;
    border-radius: 24px;
  }

  .dialogue-text {
    font-size: 17px;
  }

  .advance-hint {
    right: 18px;
    bottom: 14px;
  }

  .vn-actions {
    width: calc(100% - 32px);
    bottom: 10px;
  }

  .vn-action {
    flex: 1;
    min-width: 0;
  }

  .choice-panel {
    bottom: 190px;
  }
}
</style>

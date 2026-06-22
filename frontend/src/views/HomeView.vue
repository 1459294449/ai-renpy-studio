<template>
  <div class="home-page" :class="{ 'theme-vintage': currentTheme === 'vintage', 'theme-burgundy': currentTheme === 'burgundy', 'theme-sakura': currentTheme === 'sakura' }">
    <!-- 导航栏 -->
    <header class="navbar">
      <div class="navbar-inner">
        <div class="nav-brand">
          <div class="brand-icon">
            <svg viewBox="0 0 32 32" width="28" height="28" fill="none">
              <rect x="2" y="4" width="28" height="24" rx="4" stroke="#fff" stroke-width="2"/>
              <path d="M8 14l4-4 4 4 4-6 4 6" stroke="#67C23A" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <rect x="8" y="20" width="16" height="2" rx="1" fill="#909399"/>
              <rect x="8" y="24" width="10" height="2" rx="1" fill="#909399"/>
            </svg>
          </div>
          <span class="brand-text">AI Ren'Py Studio</span>
        </div>
        <nav class="nav-links">
          <a href="#workflow" class="nav-link">创作流程</a>
          <a href="#gallery" class="nav-link">艺术画廊</a>
        </nav>
        <div class="nav-actions">
          <button class="theme-toggle" @click="toggleTheme" :title="themeToggleTitle">
            <svg v-if="currentTheme === 'burgundy'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2s6 6.5 6 11a6 6 0 0 1-12 0c0-4.5 6-11 6-11z"/></svg>
            <svg v-else-if="currentTheme === 'vintage'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/><line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/></svg>
            <svg v-else-if="currentTheme === 'sakura'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3c1.5 2 1.5 4 0 6-1.5-2-1.5-4 0-6zM20.5 9c-2 1.5-4 1.5-6 0 2-1.5 4-1.5 6 0zM17.3 19c-1.6-1.9-1.6-3.9 0-5.8 1.6 1.9 1.6 3.9 0 5.8zM6.7 19c1.6-1.9 1.6-3.9 0-5.8-1.6 1.9-1.6 3.9 0 5.8zM3.5 9c2 1.5 4 1.5 6 0-2-1.5-4-1.5-6 0z"/><circle cx="12" cy="12" r="1.6"/></svg>
            <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>
          </button>
          <button v-if="isLoggedIn" class="btn-ghost" @click="goToDashboard">进入工作台</button>
          <template v-else>
            <button class="btn-ghost" @click="goToRegister">注册</button>
            <button class="btn-primary-sm" @click="goToLogin">登录</button>
          </template>
        </div>
      </div>
    </header>

    <!-- Hero 区域 -->
    <section class="hero">
      <div class="hero-bg">
        <div class="hero-glow hero-glow-1"></div>
        <div class="hero-glow hero-glow-2"></div>
        <div class="hero-glow hero-glow-3"></div>
        <div class="hero-grid"></div>
      </div>
      <div class="hero-inner">
        <HomeVnDemo @start="goToLogin" @workflow="scrollTo('workflow')" />
      </div>
    </section>

    <!-- 创作流程 -->
    <section id="workflow" class="section workflow-section">
      <div class="section-inner">
        <div class="section-header">
          <h2 class="section-title">创作流程</h2>
        </div>
        <div class="workflow-steps">
          <div class="workflow-step" v-for="(step, i) in workflowSteps" :key="i">
            <div class="step-number">{{ String(i + 1).padStart(2, '0') }}</div>
            <div class="step-content">
              <h3 class="step-title">{{ step.title }}</h3>
              <p class="step-desc">{{ step.desc }}</p>
            </div>
            <div class="step-connector" v-if="i < workflowSteps.length - 1">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="rgba(255,255,255,0.3)" stroke-width="2"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 艺术画廊 -->
    <section id="gallery" class="section gallery-section">
      <div class="section-inner">
        <div class="section-header">
          <h2 class="section-title">艺术画廊</h2>
        </div>
        <div v-if="galleryItems.length" class="art-gallery-shell">
          <div ref="galleryCanvasHost" class="art-gallery-canvas"></div>
          <div class="gallery-vignette"></div>
        </div>
        <div v-else class="gallery-empty">
          <p>还没有作品，登录后开始创作吧！</p>
        </div>
      </div>
    </section>

    <!-- CTA -->
    <section class="section cta-section">
      <div class="cta-inner">
        <button class="btn-primary btn-lg" @click="goToLogin">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4M10 17l5-5-5-5M13.8 12H3"/></svg>
          开始创作
        </button>
      </div>
    </section>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-inner">
        <div class="footer-brand">
          <span class="brand-text-sm">AI Ren'Py Studio</span>
          <p class="footer-desc">基于 Ren'Py 引擎的 AI 视觉互动小说创作平台</p>
        </div>
        <div class="footer-copy">&copy; {{ new Date().getFullYear() }} AI Ren'Py Studio. 课程设计项目.</div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as THREE from 'three'
import api from '../api/index'
import { useThemeStore } from '../stores/themeStore'
import HomeVnDemo from '../components/HomeVnDemo.vue'

interface GalleryAsset {
  assetKey: string
  assetName: string
  assetType: 'background' | 'characterSprite' | 'otherImage' | string
  filePath: string
}

const router = useRouter()
const isLoggedIn = computed(() => !!localStorage.getItem('token'))

function goToLogin() {
  if (isLoggedIn.value) {
    router.push('/projects')
  } else {
    router.push('/login')
  }
}

function goToRegister() {
  router.push('/register')
}

const themeStore = useThemeStore()
const currentTheme = computed(() => themeStore.currentTheme)
const themeToggleTitle = computed(() => {
  const map: Record<string, string> = {
    dark: '切换复古主题',
    vintage: '切换酒红主题',
    burgundy: '切换简约白主题',
    sakura: '切换暗黑主题'
  }
  return map[currentTheme.value]
})

function toggleTheme() {
  themeStore.toggleTheme()
}

function goToDashboard() {
  router.push('/projects')
}

function scrollTo(id: string) {
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' })
}

const workflowSteps = [
  { title: '创建项目', desc: '填写项目名称与描述，创建一个新的视觉小说项目' },
  { title: '设计角色与场景', desc: 'AI 生成角色立绘与背景美术，管理项目资源' },
  { title: '编排剧情', desc: '在节点编辑器中编写对话、添加分支选项，构建故事' },
  { title: '预览与导出', desc: '在线预览游戏效果，导出 Ren\'Py 工程或 ZIP 包' }
]

const galleryItems = ref<GalleryAsset[]>([])
const galleryCanvasHost = ref<HTMLDivElement | null>(null)

let galleryRenderer: THREE.WebGLRenderer | null = null
let galleryScene: THREE.Scene | null = null
let galleryCamera: THREE.PerspectiveCamera | null = null
let galleryGroup: THREE.Group | null = null
let galleryFrame = 0
let galleryResizeObserver: ResizeObserver | null = null
let galleryPathOffset = 0
let galleryRotationOffset = 0
let galleryLastFrameTime = 0
let galleryInteractionPauseUntil = 0
let galleryPointerState: { pointerId: number; x: number; y: number } | null = null
const galleryPath = {
  radius: 3.15,
  yStep: 0.58,
  angleStep: Math.PI * 0.34,
  speed: 0.42,
  rotationSpeed: 0.12
}

onMounted(async () => {
  try {
    const res = await api.get('/assets/gallery', { params: { limit: 18 } })
    galleryItems.value = res.data
    await nextTick()
    initArtGallery()
  } catch (e) {
    // 首页画廊加载失败时静默处理
  }
})

onBeforeUnmount(() => {
  disposeArtGallery()
})

function initArtGallery() {
  const host = galleryCanvasHost.value
  if (!host || galleryItems.value.length === 0) return
  disposeArtGallery()

  galleryScene = new THREE.Scene()
  galleryCamera = new THREE.PerspectiveCamera(42, 1, 0.1, 100)
  galleryCamera.position.set(0, 0.4, 8)

  galleryRenderer = new THREE.WebGLRenderer({ antialias: true, alpha: true })
  galleryRenderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  galleryRenderer.setClearColor(0x000000, 0)
  host.appendChild(galleryRenderer.domElement)
  bindGalleryInteraction(galleryRenderer.domElement)

  galleryGroup = new THREE.Group()
  galleryScene.add(galleryGroup)

  const ambientLight = new THREE.AmbientLight(0xffffff, 1.25)
  galleryScene.add(ambientLight)
  const keyLight = new THREE.DirectionalLight(0x9cc7ff, 1.6)
  keyLight.position.set(3, 5, 4)
  galleryScene.add(keyLight)

  buildGalleryCards(galleryItems.value)
  resizeArtGallery()
  galleryResizeObserver = new ResizeObserver(resizeArtGallery)
  galleryResizeObserver.observe(host)
  animateArtGallery()
}

function buildGalleryCards(items: GalleryAsset[]) {
  if (!galleryGroup) return
  const loader = new THREE.TextureLoader()
  const displayItems = expandGalleryItems(items)
  const center = (displayItems.length - 1) / 2

  displayItems.forEach((item, index) => {
    const texture = loader.load(item.filePath)
    texture.colorSpace = THREE.SRGBColorSpace
    texture.anisotropy = 8

    const geometry = createCurvedCardGeometry(2.18, 1.28, 24, 10, -0.12)
    const material = new THREE.MeshStandardMaterial({
      map: texture,
      roughness: 0.62,
      metalness: 0.04,
      side: THREE.DoubleSide,
      transparent: item.assetType === 'characterSprite',
      alphaTest: item.assetType === 'characterSprite' ? 0.04 : 0
    })
    const mesh = new THREE.Mesh(geometry, material)
    setGalleryCardTransform(mesh, index - center)
    mesh.userData.galleryIndex = index % items.length
    mesh.userData.pathIndex = index
    mesh.userData.pathCount = displayItems.length
    galleryGroup!.add(mesh)
  })
}

function setGalleryCardTransform(mesh: THREE.Object3D, offset: number) {
  const angle = offset * galleryPath.angleStep
  mesh.position.set(
    Math.sin(angle) * galleryPath.radius,
    -offset * galleryPath.yStep,
    Math.cos(angle) * galleryPath.radius
  )
  mesh.rotation.y = angle
  mesh.rotation.x = -0.08
  mesh.rotation.z = 0
}

function expandGalleryItems(items: GalleryAsset[]): GalleryAsset[] {
  if (items.length >= 9) return items
  const expanded: GalleryAsset[] = []
  while (expanded.length < 9) {
    expanded.push(...items)
  }
  return expanded.slice(0, 9)
}

function createCurvedCardGeometry(width: number, height: number, widthSegments: number, heightSegments: number, curve: number) {
  const geometry = new THREE.PlaneGeometry(width, height, widthSegments, heightSegments)
  const position = geometry.attributes.position
  for (let i = 0; i < position.count; i++) {
    const x = position.getX(i)
    const z = -Math.cos((x / width) * Math.PI) * curve + curve
    position.setZ(i, z)
  }
  position.needsUpdate = true
  geometry.computeVertexNormals()
  return geometry
}

function animateArtGallery() {
  if (!galleryRenderer || !galleryScene || !galleryCamera || !galleryGroup) return
  galleryFrame = requestAnimationFrame(animateArtGallery)
  const now = performance.now()
  const deltaTime = galleryLastFrameTime ? Math.min((now - galleryLastFrameTime) / 1000, 0.05) : 0
  galleryLastFrameTime = now
  if (now > galleryInteractionPauseUntil && !galleryPointerState) {
    galleryPathOffset -= deltaTime * galleryPath.speed
    galleryRotationOffset -= deltaTime * galleryPath.rotationSpeed
  }
  updateGalleryCardPath()
  galleryGroup.rotation.y = galleryRotationOffset
  galleryGroup.rotation.x = -0.16
  galleryRenderer.render(galleryScene, galleryCamera)
}

function updateGalleryCardPath() {
  if (!galleryGroup) return
  galleryGroup.children.forEach(child => {
    const pathIndex = child.userData.pathIndex
    const pathCount = child.userData.pathCount
    if (typeof pathIndex !== 'number' || typeof pathCount !== 'number') return
    const center = (pathCount - 1) / 2
    const movingIndex = positiveModulo(pathIndex + galleryPathOffset, pathCount)
    setGalleryCardTransform(child, movingIndex - center)
  })
}

function bindGalleryInteraction(canvas: HTMLCanvasElement) {
  canvas.addEventListener('pointerdown', handleGalleryPointerDown)
  canvas.addEventListener('pointermove', handleGalleryPointerMove)
  canvas.addEventListener('pointerup', handleGalleryPointerEnd)
  canvas.addEventListener('pointercancel', handleGalleryPointerEnd)
}

function unbindGalleryInteraction(canvas: HTMLCanvasElement) {
  canvas.removeEventListener('pointerdown', handleGalleryPointerDown)
  canvas.removeEventListener('pointermove', handleGalleryPointerMove)
  canvas.removeEventListener('pointerup', handleGalleryPointerEnd)
  canvas.removeEventListener('pointercancel', handleGalleryPointerEnd)
}

function handleGalleryPointerDown(event: PointerEvent) {
  galleryPointerState = { pointerId: event.pointerId, x: event.clientX, y: event.clientY }
  galleryInteractionPauseUntil = performance.now() + 1600
  ;(event.currentTarget as HTMLCanvasElement).setPointerCapture(event.pointerId)
}

function handleGalleryPointerMove(event: PointerEvent) {
  if (!galleryPointerState || galleryPointerState.pointerId !== event.pointerId) return
  const deltaX = event.clientX - galleryPointerState.x
  const deltaY = event.clientY - galleryPointerState.y
  galleryRotationOffset += deltaX * 0.006
  galleryPathOffset += deltaY * 0.012
  galleryPointerState = { pointerId: event.pointerId, x: event.clientX, y: event.clientY }
  galleryInteractionPauseUntil = performance.now() + 1600
}

function handleGalleryPointerEnd(event: PointerEvent) {
  if (!galleryPointerState || galleryPointerState.pointerId !== event.pointerId) return
  const canvas = event.currentTarget as HTMLCanvasElement
  if (canvas.hasPointerCapture(event.pointerId)) {
    canvas.releasePointerCapture(event.pointerId)
  }
  galleryPointerState = null
  galleryInteractionPauseUntil = performance.now() + 1600
}

function positiveModulo(value: number, divisor: number) {
  return ((value % divisor) + divisor) % divisor
}

function resizeArtGallery() {
  const host = galleryCanvasHost.value
  if (!host || !galleryRenderer || !galleryCamera) return
  const width = Math.max(host.clientWidth, 320)
  const height = Math.max(host.clientHeight, 360)
  galleryRenderer.setSize(width, height, false)
  galleryCamera.aspect = width / height
  galleryCamera.position.z = width < 720 ? 9.5 : 8
  galleryCamera.updateProjectionMatrix()
}

function disposeArtGallery() {
  if (galleryFrame) {
    cancelAnimationFrame(galleryFrame)
    galleryFrame = 0
  }
  galleryResizeObserver?.disconnect()
  galleryResizeObserver = null
  if (galleryRenderer?.domElement) {
    unbindGalleryInteraction(galleryRenderer.domElement)
  }
  galleryGroup?.children.forEach(child => {
    const mesh = child as THREE.Mesh
    mesh.geometry?.dispose()
    const material = mesh.material as THREE.MeshStandardMaterial
    material.map?.dispose()
    material.dispose()
  })
  galleryRenderer?.dispose()
  galleryRenderer?.domElement.remove()
  galleryRenderer = null
  galleryScene = null
  galleryCamera = null
  galleryGroup = null
  galleryPointerState = null
  galleryLastFrameTime = 0
}
</script>

<style scoped>
/* ===== CSS Variables for Theme System ===== */
.home-page {
  /* Default Theme Variables */
  --bg-primary: #0a0a0a;
  --bg-navbar: rgba(10, 10, 10, 0.85);
  --bg-card: rgba(255, 255, 255, 0.03);
  --bg-code: #1a1b2e;
  --bg-editor: #1d1e32;
  --border-color: rgba(255, 255, 255, 0.08);
  --text-primary: #ffffff;
  --text-secondary: rgba(255, 255, 255, 0.55);
  --text-muted: rgba(255, 255, 255, 0.4);
  --accent-primary: #fff;
  --accent-secondary: rgba(255, 255, 255, 0.7);
  --btn-primary-bg: #fff;
  --btn-primary-color: #0a0a0a;
  --editor-nodes-bg: #1d1e32;
  --editor-node-bg: #252640;
  --editor-node-border: rgba(100, 110, 160, 0.2);
  
  min-height: 100vh;
  background: var(--bg-primary);
  color: var(--text-primary);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Inter', sans-serif;
  overflow-x: hidden;
}

/* ===== Navbar ===== */
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: var(--bg-navbar);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--border-color);
}

.navbar-inner {
  padding: 0 40px;
  height: 72px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.nav-brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-icon {
  display: flex;
  align-items: center;
}

.brand-text {
  font-size: 26px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.02em;
}

.nav-links {
  display: flex;
  margin-left: auto;
  gap: 32px;
}

.nav-link {
  color: var(--text-secondary);
  text-decoration: none;
  font-size: 19px;
  font-weight: 500;
  transition: color 0.2s;
}

.nav-link:hover {
  color: var(--text-primary);
}

.nav-actions {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-left: 24px;
}

/* ===== Buttons ===== */
.btn-ghost {
  background: transparent;
  border: none;
  color: var(--text-secondary);
  font-size: 19px;
  font-weight: 500;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.2s;
}

.btn-ghost:hover {
  color: var(--text-primary);
  background: rgba(255, 255, 255, 0.08);
}

.btn-primary-sm,
.btn-primary {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  background: var(--btn-primary-bg);
  border: none;
  color: var(--btn-primary-color);
  font-weight: 600;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
}

.btn-primary-sm {
  padding: 8px 20px;
  font-size: 19px;
  font-weight: 500;
}

.btn-primary-sm:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 20px rgba(255, 255, 255, 0.2);
}

.btn-primary {
  padding: 14px 32px;
  font-size: 16px;
  border-radius: 12px;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(255, 255, 255, 0.2);
}

.btn-primary.btn-lg {
  padding: 16px 40px;
  font-size: 17px;
  border-radius: 14px;
}

.btn-outline {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.15);
  color: rgba(255, 255, 255, 0.7);
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  padding: 14px 32px;
  border-radius: 12px;
  transition: all 0.3s;
}

.btn-outline:hover {
  border-color: rgba(255, 255, 255, 0.4);
  color: #fff;
  background: rgba(255, 255, 255, 0.05);
}

/* ===== Hero ===== */
.hero {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  overflow: hidden;
}

.hero-inner {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: none;
}

.hero-showcases {
  display: flex;
  gap: 80px;
  align-items: stretch;
  justify-content: center;
  width: 100%;
  margin: 32px auto 0;
  transform: scale(0.625);
  transform-origin: center center;
}

.hero-editor {
  flex: 1;
  min-width: 0;
  max-width: 570px;
  display: flex;
  flex-direction: column;
}

.hero-editor .editor-window {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.hero-editor .editor-canvas {
  flex: none;
}

.hero-editor .editor-preview {
  flex: 1;
}

.hero-showcases .hero-code {
  flex: 1;
  width: auto;
  max-width: 570px;
  display: flex;
  flex-direction: column;
}

.hero-showcases .hero-code .code-window {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.hero-showcases .hero-code .code-body {
  flex: 1;
}

.showcase-arrow {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  position: relative;
}

.arrow-glow {
  position: absolute;
  width: 80px;
  height: 80px;
  background: radial-gradient(circle, rgba(200, 220, 255, 0.12) 0%, transparent 70%);
  border-radius: 50%;
  animation: arrowPulse 3s ease-in-out infinite;
}

.showcase-arrow svg {
  position: relative;
  z-index: 1;
  filter: drop-shadow(0 0 8px rgba(200, 220, 255, 0.3));
  animation: arrowFloat 3s ease-in-out infinite;
}

@keyframes arrowPulse {
  0%, 100% { transform: scale(1); opacity: 0.6; }
  50% { transform: scale(1.3); opacity: 1; }
}

@keyframes arrowFloat {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(4px); }
}


.hero-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.hero-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
  opacity: 0.3;
}

.hero-glow-1 {
  width: 600px;
  height: 600px;
  background: rgba(255, 255, 255, 0.06);
  top: -200px;
  right: -100px;
  animation: float1 8s ease-in-out infinite;
}

.hero-glow-2 {
  width: 500px;
  height: 500px;
  background: rgba(255, 255, 255, 0.04);
  bottom: -150px;
  left: -100px;
  animation: float2 10s ease-in-out infinite;
}

.hero-glow-3 {
  width: 400px;
  height: 400px;
  background: rgba(255, 255, 255, 0.03);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: float3 12s ease-in-out infinite;
}

.hero-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.03) 1px, transparent 1px);
  background-size: 60px 60px;
  mask-image: radial-gradient(ellipse 80% 60% at 50% 50%, black 40%, transparent 100%);
}

@keyframes float1 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(-40px, 30px); }
}

@keyframes float2 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(30px, -40px); }
}

@keyframes float3 {
  0%, 100% { transform: translate(-50%, -50%) scale(1); }
  50% { transform: translate(-50%, -50%) scale(1.15); }
}

.hero-content {
  width: 100%;
  text-align: center;
}

.hero-title {
  font-size: 100px;
  font-weight: 700;
  line-height: 1.1;
  background: linear-gradient(
    180deg,
    rgba(255,255,255,0.35) 0%,
    rgba(200,210,230,0.7) 30%,
    #ffffff 50%,
    rgba(200,210,230,0.7) 70%,
    rgba(255,255,255,0.35) 100%
  );
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.03em;
  margin: 0 0 16px;
  position: relative;
  display: inline-block;
  filter: drop-shadow(0 0 40px rgba(180, 200, 255, 0.15));
}

.hero-title::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 60%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.08) 30%,
    rgba(200, 220, 255, 0.35) 50%,
    rgba(255, 255, 255, 0.08) 70%,
    transparent 100%
  );
  animation: lightSweep 5s ease-in-out infinite;
  pointer-events: none;
}

@keyframes lightSweep {
  0% { left: -100%; }
  40% { left: 150%; }
  100% { left: 150%; }
}

.hero-subtitle {
  font-size: 24px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.45);
  margin: 0 auto 28px;
  max-width: 540px;
}

.hero-actions {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
}

.hero-link {
  font-size: 18px;
  font-weight: 500;
  color: #fff;
  cursor: pointer;
  transition: all 0.2s;
  text-decoration: none;
  padding: 14px 32px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 6px;
}

.hero-link:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.5);
}

.hero-link-muted {
  border-color: rgba(255, 255, 255, 0.15);
  color: rgba(255, 255, 255, 0.7);
}

.hero-link-muted:hover {
  color: #fff;
  border-color: rgba(255, 255, 255, 0.4);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-number {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
}

.stat-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.stat-divider {
  width: 1px;
  height: 32px;
  background: rgba(255, 255, 255, 0.1);
}

/* ===== Code Window ===== */
.hero-code {
  flex: 1;
  min-width: 0;
}

.code-window {
  background: var(--bg-code);
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  border: 1px solid var(--editor-node-border);
  aspect-ratio: 4 / 3;
  display: flex;
  flex-direction: column;
}

.code-titlebar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 18px;
  background: var(--bg-navbar);
  border-bottom: 1px solid var(--editor-node-border);
}

.code-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.code-filename {
  margin-left: 8px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.35);
  font-family: 'Menlo', 'Consolas', monospace;
}

.code-body {
  padding: 24px;
  margin: 0;
  font-family: 'Menlo', 'Consolas', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.8;
  color: #c9d1d9;
  overflow: hidden;
  flex: 1;
}

.code-body code {
  font-family: inherit;
}

.code-body .ck { color: #ff7b72; }
.code-body .cf { color: #d2a8ff; }
.code-body .cn { color: #79c0ff; }
.code-body .cs { color: #a5d6ff; }

/* ===== Editor Showcase ===== */
.editor-window {
  background: var(--bg-code);
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 30px 80px rgba(0, 0, 0, 0.5);
  border: 1px solid var(--editor-node-border);
  aspect-ratio: 4 / 3;
  display: flex;
  flex-direction: column;
}

.editor-window .code-titlebar {
  background: #151627;
  border-bottom: 1px solid var(--editor-node-border);
}

.editor-window .code-filename {
  color: var(--text-muted);
}

.editor-canvas {
  display: flex;
  flex-direction: column;
  flex: 1;
  overflow: hidden;
}

.editor-nodes {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0;
  padding: 20px 16px;
  background: var(--editor-nodes-bg);
  flex: 1;
}

.demo-node {
  background: var(--editor-node-bg);
  border: 1px solid var(--editor-node-border);
  border-radius: 8px;
  padding: 10px 12px;
  min-width: 130px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
}

.node-start {
  border-left: 3px solid #4ade80;
}

.node-scene {
  border-left: 3px solid #60a5fa;
}

.node-branch {
  border-left: 3px solid #fb923c;
}

.node-badge {
  display: inline-block;
  font-size: 8px;
  font-weight: 600;
  padding: 1px 6px;
  border-radius: 3px;
  margin-bottom: 3px;
}

.badge-green {
  background: rgba(74, 222, 128, 0.2);
  color: #4ade80;
}

.badge-blue {
  background: rgba(96, 165, 250, 0.2);
  color: #60a5fa;
}

.badge-purple {
  background: rgba(168, 85, 247, 0.2);
  color: #a855f7;
}

.badge-orange {
  background: rgba(251, 146, 60, 0.2);
  color: #fb923c;
}

.node-title {
  font-size: 13px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 2px;
}

.node-label {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.35);
  margin-bottom: 5px;
}

.node-details {
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  padding-top: 4px;
  margin-top: 2px;
}

.node-detail-item {
  font-size: 9px;
  color: rgba(255, 255, 255, 0.5);
  line-height: 1.7;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.node-detail-item::before {
  content: '•';
  margin-right: 4px;
  color: rgba(255, 255, 255, 0.25);
}

.node-detail-more {
  font-size: 9px;
  color: rgba(255, 255, 255, 0.25);
  padding-left: 12px;
}

.node-branch-count {
  display: inline-block;
  font-size: 9px;
  color: rgba(255, 255, 255, 0.4);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 3px;
  padding: 1px 6px;
  margin-top: 4px;
}

.node-lines {
  position: relative;
  width: 110px;
  height: 110px;
  flex-shrink: 0;
}

.node-connector-v2 {
  width: 100%;
  height: 100%;
}

.conn-label {
  position: absolute;
  font-size: 9px;
  color: rgba(255, 255, 255, 0.4);
  background: rgba(255, 255, 255, 0.06);
  padding: 1px 5px;
  border-radius: 3px;
  white-space: nowrap;
}

.conn-label-top {
  top: 12px;
  left: 50%;
  transform: translateX(-50%);
}

.conn-label-bottom {
  bottom: 12px;
  left: 50%;
  transform: translateX(-50%);
}

.demo-nodes-right {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.conn-path {
  animation: dashFlow 2s linear infinite, connGlowTop 9s ease-in-out infinite;
}

.conn-path-bottom {
  animation: dashFlow 2s linear infinite, connGlowBottom 9s ease-in-out infinite;
}

@keyframes dashFlow {
  0% { stroke-dashoffset: 0; }
  100% { stroke-dashoffset: -18; }
}

@keyframes connGlowTop {
  0%, 28% { stroke: rgba(255,255,255,0.5); stroke-width: 2; filter: none; }
  33%, 60% { stroke: #ff6b9d; stroke-width: 3; filter: drop-shadow(0 0 4px rgba(255,107,157,0.8)); }
  66%, 100% { stroke: rgba(255,255,255,0.5); stroke-width: 2; filter: none; }
}

@keyframes connGlowBottom {
  0%, 60% { stroke: rgba(255,255,255,0.5); stroke-width: 2; filter: none; }
  66%, 94% { stroke: #ff6b9d; stroke-width: 3; filter: drop-shadow(0 0 4px rgba(255,107,157,0.8)); }
  100% { stroke: rgba(255,255,255,0.5); stroke-width: 2; filter: none; }
}

.editor-preview {
  position: relative;
  height: 260px;
  overflow: hidden;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.preview-state {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}

.preview-state-dialogue {
  animation: fadeDialogue 9s ease-in-out infinite;
}

.preview-state-library {
  animation: fadeLibrary 9s ease-in-out infinite;
}

.preview-state-field {
  animation: fadeField 9s ease-in-out infinite;
}

@keyframes fadeDialogue {
  0%, 28% { opacity: 1; }
  33%, 95% { opacity: 0; }
  100% { opacity: 1; }
}

@keyframes fadeLibrary {
  0%, 28% { opacity: 0; }
  33%, 60% { opacity: 1; }
  66%, 100% { opacity: 0; }
}

@keyframes fadeField {
  0%, 60% { opacity: 0; }
  66%, 94% { opacity: 1; }
  100% { opacity: 0; }
}

.preview-scene-bg {
  position: absolute;
  inset: 0;
}

.preview-bg-classroom {
  background: linear-gradient(180deg, #7ab0d4 0%, #d4a574 40%, #8b6540 100%);
}

.preview-bg-library {
  background: linear-gradient(180deg, #a0c0e0 0%, #d0b090 50%, #6b5030 100%);
}

.preview-bg-field {
  background: linear-gradient(180deg, #ff9040 0%, #ffb050 30%, #ff6040 60%, #4a2030 100%);
}

.preview-char-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  background:
    radial-gradient(ellipse at 50% 18%, rgba(255, 255, 255, 0.28), transparent 18%),
    radial-gradient(ellipse at 50% 48%, rgba(255, 196, 214, 0.34), transparent 36%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.08), rgba(255, 255, 255, 0));
  z-index: 1;
}

.preview-char-dim {
  opacity: 0.6;
}

.preview-dialogue {
  position: relative;
  z-index: 2;
  background: rgba(0, 0, 0, 0.6);
  padding: 10px 16px;
}

.preview-name {
  display: inline-block;
  font-size: 11px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #ff6b8a, #e84070);
  padding: 3px 12px;
  border-radius: 4px;
  margin-bottom: 4px;
}

.preview-text {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  margin: 4px 0 0;
  overflow: hidden;
  white-space: nowrap;
  border-right: 2px solid rgba(255, 255, 255, 0.7);
  animation: typing 4s steps(14) infinite, blink 0.6s step-end infinite;
  width: 14ch;
}

@keyframes typing {
  0% { width: 0; }
  60% { width: 14ch; }
  100% { width: 14ch; }
}

@keyframes blink {
  0%, 100% { border-color: rgba(255, 255, 255, 0.7); }
  50% { border-color: transparent; }
}

.preview-choices {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 16px 32px;
}

.preview-choice {
  padding: 12px 20px;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: rgba(0, 0, 0, 0.3);
  border: 1.5px solid rgba(255, 150, 180, 0.6);
  border-radius: 8px;
  transition: all 0.3s ease;
}

.preview-choice-active {
  background: rgba(255, 100, 150, 0.4);
  border-color: rgba(255, 150, 180, 0.9);
  box-shadow: 0 0 15px rgba(255, 150, 180, 0.4);
}

/* ===== Sections ===== */
.section {
  padding: 120px 40px;
}

.section-inner {
  max-width: 1200px;
  margin: 0 auto;
}

.section-header {
  text-align: center;
  margin-bottom: 64px;
}

.section-tag {
  display: inline-block;
  font-size: 15px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  color: var(--text-secondary);
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  padding: 5px 16px;
  border-radius: 16px;
  margin-bottom: 16px;
}

.section-title {
  font-size: 56px;
  font-weight: 800;
  color: var(--text-primary);
  margin: 0 0 14px;
  letter-spacing: -0.02em;
}

.section-desc {
  font-size: 22px;
  color: var(--text-muted);
  margin: 0;
}

/* ===== Features ===== */
.features-section {
  background: var(--bg-primary);
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 28px;
}

.feature-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-left: 3px solid rgba(255, 255, 255, 0.15);
  border-radius: 4px 16px 16px 4px;
  padding: 36px;
  transition: all 0.3s;
}

.feature-card:hover {
  background: rgba(255, 255, 255, 0.06);
  border-left-color: rgba(255, 255, 255, 0.4);
  transform: translateY(-4px);
}

.feature-num {
  font-size: 42px;
  font-weight: 800;
  color: rgba(255, 255, 255, 0.08);
  font-family: 'Georgia', serif;
  letter-spacing: -0.04em;
  margin-bottom: 16px;
  line-height: 1;
}

.feature-title {
  font-size: 26px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 12px;
}

.feature-desc {
  font-size: 18px;
  line-height: 1.7;
  color: var(--text-muted);
  margin: 0 0 16px;
}

.feature-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.feature-tag {
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.6);
  background: rgba(255, 255, 255, 0.08);
  padding: 3px 10px;
  border-radius: 6px;
}

/* ===== Workflow ===== */
.workflow-section {
  background: var(--bg-primary);
}

.workflow-steps {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  gap: 40px;
}

.workflow-step {
  flex: 1;
  max-width: 400px;
  text-align: center;
  position: relative;
}

.step-number {
  font-size: 90px;
  font-weight: 800;
  color: rgba(255, 255, 255, 0.4);
  line-height: 1;
  margin-bottom: 16px;
}

.step-title {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 14px;
}

.step-desc {
  font-size: 20px;
  color: var(--text-muted);
  line-height: 1.7;
  margin: 0;
}

.step-connector {
  position: absolute;
  right: -20px;
  top: 28px;
  opacity: 0.4;
}

/* ===== Gallery ===== */
.gallery-section {
  background: var(--bg-primary);
  padding-block: 72px;
}

.gallery-section .section-inner {
  max-width: 1680px;
}

.art-gallery-shell {
  position: relative;
  height: min(880px, 88vh);
  min-height: 520px;
  overflow: hidden;
  background:
    linear-gradient(rgba(255,255,255,0.026) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,255,255,0.026) 1px, transparent 1px),
    radial-gradient(circle at 50% 42%, rgba(88, 148, 255, 0.18), transparent 36%),
    #020304;
  background-size: 64px 64px, 64px 64px, 100% 100%, 100% 100%;
  border: none;
  /* 四边羽化淡出，保留深色背景但与页面背景平滑过渡 */
  -webkit-mask-image:
    linear-gradient(to right, transparent 0, #000 8%, #000 92%, transparent 100%),
    linear-gradient(to bottom, transparent 0, #000 10%, #000 90%, transparent 100%);
  -webkit-mask-composite: source-in;
  mask-image:
    linear-gradient(to right, transparent 0, #000 8%, #000 92%, transparent 100%),
    linear-gradient(to bottom, transparent 0, #000 10%, #000 90%, transparent 100%);
  mask-composite: intersect;
}

.art-gallery-canvas {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.art-gallery-canvas :deep(canvas) {
  display: block;
  width: 100% !important;
  height: 100% !important;
  cursor: grab;
  touch-action: pan-y;
}

.art-gallery-canvas :deep(canvas:active) {
  cursor: grabbing;
}

.gallery-vignette {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background:
    linear-gradient(90deg, rgba(0,0,0,0.72), transparent 18%, transparent 82%, rgba(0,0,0,0.72)),
    linear-gradient(0deg, rgba(0,0,0,0.72), transparent 24%, transparent 80%, rgba(0,0,0,0.45));
}

.gallery-empty {
  text-align: center;
  padding: 60px 0;
  color: var(--text-muted);
  font-size: 16px;
}

/* ===== CTA ===== */
.cta-section {
  padding: 80px 32px;
}

.cta-inner {
  max-width: 700px;
  margin: 0 auto;
  text-align: center;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 24px;
  padding: 64px 48px;
  position: relative;
  overflow: hidden;
}

.cta-glow {
  position: absolute;
  width: 400px;
  height: 400px;
  background: rgba(255, 255, 255, 0.04);
  border-radius: 50%;
  top: -200px;
  left: 50%;
  transform: translateX(-50%);
  filter: blur(80px);
}

.cta-title {
  font-size: 52px;
  font-weight: 800;
  color: var(--text-primary);
  margin: 0 0 14px;
  position: relative;
}

.cta-desc {
  font-size: 22px;
  color: var(--text-muted);
  margin: 0 0 32px;
  position: relative;
}

/* ===== Footer ===== */
.footer {
  border-top: 1px solid var(--border-color);
  padding: 40px 32px;
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.brand-text-sm {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
}

.footer-desc {
  font-size: 12px;
  color: var(--text-secondary);
  margin: 4px 0 0;
}

.footer-copy {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.15);
}

/* ===== Responsive ===== */
@media (max-width: 900px) {
  .hero {
    padding: 0;
    align-items: center;
  }
  .hero-showcases {
    flex-direction: column;
    align-items: center;
  }
  .hero-code {
    width: 100%;
    max-width: 380px;
  }
  .hero-title {
    font-size: 36px;
  }
  .hero-subtitle {
    font-size: 15px;
  }
  .features-grid {
    grid-template-columns: 1fr;
  }
  .art-gallery-shell {
    height: 70vh;
    min-height: 460px;
  }
  .workflow-steps {
    flex-direction: column;
    align-items: center;
  }
  .step-connector {
    display: none;
  }
  .nav-links {
    display: none;
  }
}

/* ===== Theme Toggle Button ===== */
.theme-toggle {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: rgba(255, 255, 255, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
}

.theme-toggle:hover {
  background: rgba(255, 255, 255, 0.12);
  border-color: rgba(255, 255, 255, 0.25);
  color: #fff;
  transform: rotate(15deg);
}

/* ===== Vintage Theme (Version 1: 复古绿金) ===== */
.theme-vintage {
  --bg-primary: #111A19;
  --bg-navbar: rgba(17, 26, 25, 0.85);
  --bg-card: rgba(40, 65, 57, 0.2);
  --bg-code: #1a1e2e;
  --bg-editor: #151825;
  --border-color: rgba(128, 144, 118, 0.15);
  --text-primary: #E8E0C8;
  --text-secondary: #809076;
  --text-muted: rgba(232, 224, 200, 0.55);
  --accent-primary: #BB6830;
  --accent-secondary: #d4803e;
  --btn-primary-bg: linear-gradient(135deg, #BB6830, #d4803e);
  --btn-primary-color: #fff;
  --editor-nodes-bg: #e0d9cb;
  --editor-node-bg: #f5efe5;
  --editor-node-border: rgba(92, 83, 69, 0.2);
  background: linear-gradient(180deg, #111A19, #0d1412);
  color: #E8E0C8;
}

/* Vintage overrides */
.theme-vintage .hero-title {
  background: linear-gradient(180deg, #E8E0C8 0%, rgba(232, 224, 200, 0.5) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  filter: drop-shadow(0 0 40px rgba(187, 104, 48, 0.2));
}

.theme-vintage .hero-title::after {
  background: linear-gradient(90deg, transparent 0%, rgba(187, 104, 48, 0.1) 30%, rgba(212, 128, 62, 0.35) 50%, rgba(187, 104, 48, 0.1) 70%, transparent 100%);
}

.theme-vintage .nav-link:hover {
  color: var(--accent-primary);
}

.theme-vintage .btn-primary-sm:hover,
.theme-vintage .btn-primary:hover {
  background: var(--accent-secondary);
}

.theme-vintage .hero-glow-1 {
  background: rgba(40, 65, 57, 0.4);
}

.theme-vintage .hero-glow-2 {
  background: rgba(187, 104, 48, 0.25);
}

.theme-vintage .hero-glow-3 {
  background: rgba(128, 144, 118, 0.2);
}

/* Vintage editor specifics */
.theme-vintage .code-titlebar {
  background: var(--bg-editor);
}

.theme-vintage .editor-window .code-titlebar {
  background: #cec6b5;
}

.theme-vintage .editor-window .code-filename {
  color: #5c5345;
}

.theme-vintage .editor-window {
  background: #d9d2c3;
  border-color: rgba(187, 104, 48, 0.2);
}

.theme-vintage .node-title {
  color: #2d2820;
}

.theme-vintage .node-label,
.theme-vintage .node-detail-item,
.theme-vintage .node-detail-more,
.theme-vintage .node-branch-count {
  color: rgba(45, 40, 32, 0.5);
}

.theme-vintage .conn-label {
  color: rgba(45, 40, 32, 0.6);
  background: rgba(245, 239, 229, 0.9);
}

.theme-vintage .arrow-glow {
  background: radial-gradient(circle, rgba(187, 104, 48, 0.2) 0%, transparent 70%);
}

.theme-vintage .showcase-arrow svg {
  filter: drop-shadow(0 0 8px rgba(187, 104, 48, 0.4));
}

/* Vintage feature cards */
.theme-vintage .feature-card {
  border-left-color: rgba(187, 104, 48, 0.5);
}

.theme-vintage .feature-card:hover {
  background: rgba(40, 65, 57, 0.35);
  border-left-color: var(--accent-primary);
}

.theme-vintage .feature-num {
  color: rgba(187, 104, 48, 0.2);
}

/* Vintage CTA */
.theme-vintage .cta-inner {
  background: rgba(40, 65, 57, 0.25);
  border-color: rgba(187, 104, 48, 0.2);
}

.theme-vintage .cta-glow {
  background: rgba(187, 104, 48, 0.15);
}

/* ===== Burgundy Theme ===== */
.theme-burgundy {
  --bg-primary: #1b0813;
  --bg-navbar: rgba(27, 8, 19, 0.86);
  --bg-card: rgba(109, 31, 58, 0.18);
  --bg-code: #24101b;
  --bg-editor: #1c0b15;
  --border-color: rgba(177, 77, 104, 0.16);
  --text-primary: #fff7fa;
  --text-secondary: #d7b6bf;
  --text-muted: rgba(255, 247, 250, 0.68);
  --accent-primary: #b14d68;
  --accent-secondary: #dc6d86;
  --btn-primary-bg: linear-gradient(135deg, #8d2948, #b14d68);
  --btn-primary-color: #fff;
  --editor-nodes-bg: #21101a;
  --editor-node-bg: #2c1421;
  --editor-node-border: rgba(177, 77, 104, 0.24);
  background: linear-gradient(180deg, #1b0813, #15060e);
  color: #fff7fa;
}

.theme-burgundy .hero-title {
  background: linear-gradient(180deg, #fff7fa 0%, rgba(255, 247, 250, 0.64) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  filter: drop-shadow(0 0 40px rgba(177, 77, 104, 0.22));
}

.theme-burgundy .hero-title::after {
  background: linear-gradient(90deg, transparent 0%, rgba(177, 77, 104, 0.12) 30%, rgba(220, 109, 134, 0.36) 50%, rgba(177, 77, 104, 0.12) 70%, transparent 100%);
}

.theme-burgundy .nav-link:hover {
  color: var(--accent-secondary);
}

.theme-burgundy .btn-primary-sm:hover,
.theme-burgundy .btn-primary:hover {
  background: var(--accent-secondary);
}

.theme-burgundy .hero-glow-1 {
  background: rgba(109, 31, 58, 0.32);
}

.theme-burgundy .hero-glow-2 {
  background: rgba(177, 77, 104, 0.24);
}

.theme-burgundy .hero-glow-3 {
  background: rgba(255, 247, 250, 0.08);
}

.theme-burgundy .hero-grid {
  background-image:
    linear-gradient(rgba(177, 77, 104, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(177, 77, 104, 0.035) 1px, transparent 1px);
}

.theme-burgundy .code-titlebar {
  background: var(--bg-editor);
}

.theme-burgundy .editor-window .code-titlebar {
  background: #1c0b15;
}

.theme-burgundy .editor-window .code-filename {
  color: rgba(255, 247, 250, 0.68);
}

.theme-burgundy .editor-window {
  background: #21101a;
  border-color: rgba(177, 77, 104, 0.2);
}

.theme-burgundy .node-title {
  color: #fff7fa;
}

.theme-burgundy .node-label,
.theme-burgundy .node-detail-item,
.theme-burgundy .node-detail-more,
.theme-burgundy .node-branch-count {
  color: rgba(255, 247, 250, 0.64);
}

.theme-burgundy .conn-label {
  color: rgba(255, 247, 250, 0.7);
  background: rgba(177, 77, 104, 0.12);
}

.theme-burgundy .arrow-glow {
  background: radial-gradient(circle, rgba(177, 77, 104, 0.2) 0%, transparent 70%);
}

.theme-burgundy .showcase-arrow svg {
  filter: drop-shadow(0 0 8px rgba(177, 77, 104, 0.42));
}

.theme-burgundy .feature-card {
  border-left-color: rgba(177, 77, 104, 0.5);
}

.theme-burgundy .feature-card:hover {
  background: rgba(109, 31, 58, 0.28);
  border-left-color: var(--accent-secondary);
}

.theme-burgundy .feature-num {
  color: rgba(177, 77, 104, 0.22);
}

.theme-burgundy .step-number {
  color: rgba(177, 77, 104, 0.36);
}

.theme-burgundy .art-gallery-shell {
  background:
    linear-gradient(rgba(177, 77, 104, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(177, 77, 104, 0.035) 1px, transparent 1px),
    radial-gradient(circle at 50% 42%, rgba(177, 77, 104, 0.18), transparent 36%),
    #12050c;
  background-size: 64px 64px, 64px 64px, 100% 100%, 100% 100%;
  border-color: rgba(177, 77, 104, 0.16);
}

.theme-burgundy .cta-section {
  position: relative;
  overflow: visible;
}

.theme-burgundy .cta-section::before {
  content: none;
}

.theme-burgundy .cta-inner {
  background: transparent;
  border: none;
  border-radius: 0;
  box-shadow: none;
  overflow: visible;
}

.theme-burgundy .cta-inner::before,
.theme-burgundy .cta-inner::after {
  content: none;
}

.theme-burgundy .cta-inner > * {
  position: relative;
  z-index: 1;
}

.theme-burgundy .cta-inner .btn-primary.btn-lg {
  position: relative;
  overflow: hidden;
  isolation: isolate;
  background:
    radial-gradient(circle at 16% 20%, rgba(255, 199, 212, 0.28), transparent 30%),
    linear-gradient(115deg, #8d2948 0%, #b14d68 48%, #dc6d86 100%);
  background-size: 180% 180%;
  box-shadow:
    0 10px 28px rgba(177, 77, 104, 0.28),
    inset 0 1px 0 rgba(255, 255, 255, 0.18);
  animation: burgundyButtonGlow 5.8s ease-in-out infinite alternate;
}

.theme-burgundy .cta-inner .btn-primary.btn-lg::before {
  content: '';
  position: absolute;
  inset: -80% -45%;
  z-index: 0;
  background:
    linear-gradient(105deg, transparent 38%, rgba(255, 234, 239, 0.34) 49%, rgba(255, 184, 202, 0.16) 54%, transparent 64%);
  transform: translateX(-58%) rotate(8deg);
  animation: burgundyButtonSweep 3.8s ease-in-out infinite;
  mix-blend-mode: screen;
}

.theme-burgundy .cta-inner .btn-primary.btn-lg svg {
  position: relative;
  z-index: 1;
}

.theme-burgundy .cta-inner .btn-primary.btn-lg:hover {
  background:
    radial-gradient(circle at 16% 20%, rgba(255, 199, 212, 0.34), transparent 30%),
    linear-gradient(115deg, #9a3150 0%, #c35a75 48%, #e67890 100%);
  box-shadow:
    0 12px 34px rgba(220, 109, 134, 0.36),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
}

@keyframes burgundyButtonSweep {
  0%, 24% {
    transform: translateX(-58%) rotate(8deg);
    opacity: 0;
  }
  38%, 62% {
    opacity: 1;
  }
  78%, 100% {
    transform: translateX(58%) rotate(8deg);
    opacity: 0;
  }
}

@keyframes burgundyButtonGlow {
  0% {
    background-position: 0% 35%;
    filter: brightness(0.98);
  }
  100% {
    background-position: 100% 65%;
    filter: brightness(1.08);
  }
}

/* ===== Sakura (简约白) Theme ===== */
.theme-sakura {
  --bg-primary: #fff5f8;
  --bg-navbar: rgba(255, 245, 248, 0.86);
  --bg-card: rgba(255, 255, 255, 0.72);
  --bg-code: #fde9f0;
  --bg-editor: #ffffff;
  --border-color: rgba(244, 143, 177, 0.2);
  --text-primary: #4a3b41;
  --text-secondary: rgba(74, 59, 65, 0.6);
  --text-muted: rgba(74, 59, 65, 0.45);
  --accent-primary: #ec407a;
  --accent-secondary: #d81b60;
  --btn-primary-bg: linear-gradient(135deg, #f48fb1, #ec6f9e);
  --btn-primary-color: #fff;
  --editor-nodes-bg: #ffffff;
  --editor-node-bg: #fff5f8;
  --editor-node-border: rgba(244, 143, 177, 0.24);
  background: linear-gradient(180deg, #fff5f8, #fdeef3);
  color: #4a3b41;
}

.theme-sakura .brand-icon svg rect[stroke="#fff"] {
  stroke: #4a3b41;
}

.theme-sakura .hero-title {
  background: linear-gradient(180deg, #ec407a 0%, rgba(216, 27, 96, 0.7) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  filter: drop-shadow(0 0 30px rgba(244, 143, 177, 0.3));
}

.theme-sakura .hero-title::after {
  background: linear-gradient(90deg, transparent 0%, rgba(244, 143, 177, 0.14) 30%, rgba(236, 64, 122, 0.4) 50%, rgba(244, 143, 177, 0.14) 70%, transparent 100%);
}

.theme-sakura .nav-link:hover {
  color: var(--accent-primary);
}

.theme-sakura .btn-primary-sm:hover,
.theme-sakura .btn-primary:hover {
  background: var(--accent-secondary);
}

.theme-sakura .hero-glow-1 {
  background: rgba(244, 143, 177, 0.28);
}

.theme-sakura .hero-glow-2 {
  background: rgba(255, 205, 220, 0.34);
}

.theme-sakura .hero-glow-3 {
  background: rgba(236, 64, 122, 0.08);
}

.theme-sakura .hero-grid {
  background-image:
    linear-gradient(rgba(244, 143, 177, 0.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(244, 143, 177, 0.06) 1px, transparent 1px);
}

.theme-sakura .node-title {
  color: #4a3b41;
}

.theme-sakura .node-label,
.theme-sakura .node-detail-item,
.theme-sakura .node-detail-more,
.theme-sakura .node-branch-count {
  color: rgba(74, 59, 65, 0.55);
}

.theme-sakura .conn-label {
  color: rgba(74, 59, 65, 0.7);
  background: rgba(255, 245, 248, 0.92);
}

.theme-sakura .arrow-glow {
  background: radial-gradient(circle, rgba(244, 143, 177, 0.22) 0%, transparent 70%);
}

.theme-sakura .showcase-arrow svg {
  filter: drop-shadow(0 0 8px rgba(244, 143, 177, 0.45));
}

.theme-sakura .feature-card {
  border-left-color: rgba(244, 143, 177, 0.5);
}

.theme-sakura .feature-card:hover {
  background: rgba(255, 255, 255, 0.7);
  border-left-color: var(--accent-primary);
}

.theme-sakura .feature-num {
  color: rgba(244, 143, 177, 0.28);
}

.theme-sakura .step-number {
  color: rgba(244, 143, 177, 0.4);
}

.theme-sakura .step-connector svg {
  stroke: rgba(236, 64, 122, 0.4);
}

.theme-sakura .art-gallery-shell {
  background:
    linear-gradient(rgba(244, 143, 177, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(244, 143, 177, 0.05) 1px, transparent 1px),
    radial-gradient(circle at 50% 42%, rgba(244, 143, 177, 0.16), transparent 36%),
    #fffafc;
  background-size: 64px 64px, 64px 64px, 100% 100%, 100% 100%;
  border-color: rgba(244, 143, 177, 0.2);
}

.theme-sakura .cta-inner {
  background: rgba(255, 255, 255, 0.7);
  border-color: rgba(244, 143, 177, 0.22);
}

.theme-sakura .cta-glow {
  background: rgba(244, 143, 177, 0.18);
}

</style>

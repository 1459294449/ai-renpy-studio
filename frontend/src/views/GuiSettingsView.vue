<template>
  <div class="gui-settings-page" v-loading="loading">
    <!-- 页头 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">GUI 设置</h1>
        <p class="page-subtitle">默认采用 Ren'Py 新建项目的启动 GUI 与界面布局</p>
      </div>
    </div>

    <div class="settings-layout">
      <!-- 左侧导航 -->
      <div class="settings-nav">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          class="nav-item"
          :class="{ active: activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          <span class="nav-icon">{{ tab.icon }}</span>
          <span>{{ tab.label }}</span>
        </button>
      </div>

      <!-- 中间内容 -->
      <div class="settings-content">
        <!-- 通用设置 -->
        <div v-if="activeTab === 'general'" class="settings-section">
          <h3 class="section-title">通用设置</h3>

          <div class="form-row">
            <label class="form-label">在游戏主菜单显示游戏名称</label>
            <el-switch v-model="config.showGameTitle" />
          </div>

          <div class="form-row">
            <label class="form-label">游戏版本</label>
            <el-input v-model="config.gameVersion" style="max-width: 200px" />
          </div>

          <h4 class="sub-title">音效设置</h4>
          <div class="form-row">
            <el-checkbox v-model="config.enableSound">启用音效</el-checkbox>
          </div>
          <div class="form-row">
            <el-checkbox v-model="config.enableNotify">启用提示</el-checkbox>
          </div>
          <div class="form-row">
            <el-checkbox v-model="config.enableVoice">启用语音</el-checkbox>
          </div>
        </div>

        <!-- 颜色主题 -->
        <div v-if="activeTab === 'theme'" class="settings-section">
          <h3 class="section-title">颜色主题</h3>

          <div class="form-row">
            <label class="form-label">主题色</label>
            <div class="color-picker-row">
              <el-color-picker v-model="config.themeColor" />
              <span class="color-hex">{{ config.themeColor }}</span>
            </div>
          </div>

          <div class="form-row">
            <label class="form-label">文本色</label>
            <div class="color-picker-row">
              <el-color-picker v-model="config.textColor" />
              <span class="color-hex">{{ config.textColor }}</span>
            </div>
          </div>

          <div class="form-row">
            <label class="form-label">对话框背景色</label>
            <div class="color-picker-row">
              <el-color-picker v-model="config.dialogBgColor" show-alpha />
              <span class="color-hex">{{ config.dialogBgColor }}</span>
            </div>
          </div>

          <div class="form-row">
            <label class="form-label">对话框边框色</label>
            <div class="color-picker-row">
              <el-color-picker v-model="config.dialogBorderColor" />
              <span class="color-hex">{{ config.dialogBorderColor }}</span>
            </div>
          </div>

          <div class="form-row">
            <label class="form-label">名牌色</label>
            <div class="color-picker-row">
              <el-color-picker v-model="config.nameplateColor" />
              <span class="color-hex">{{ config.nameplateColor }}</span>
            </div>
          </div>
        </div>

        <!-- 字体设置 -->
        <div v-if="activeTab === 'font'" class="settings-section">
          <h3 class="section-title">字体设置</h3>

          <div class="form-row">
            <label class="form-label">对话文字大小</label>
            <el-input-number v-model="config.fontSize" :min="12" :max="48" />
          </div>

          <div class="form-row">
            <label class="form-label">字体</label>
            <el-select v-model="config.fontFamily" style="max-width: 240px">
              <el-option label="DejaVuSans（Ren'Py 默认）" value="DejaVuSans" />
              <el-option label="Noto Sans SC" value="Noto Sans SC" />
              <el-option label="Source Han Sans" value="Source Han Sans" />
              <el-option label="Microsoft YaHei" value="Microsoft YaHei" />
              <el-option label="SimHei" value="SimHei" />
            </el-select>
          </div>

          <div class="form-row">
            <label class="form-label">名牌文字大小</label>
            <el-input-number v-model="config.nameplateFontSize" :min="12" :max="48" />
          </div>
        </div>

        <!-- 界面图片 -->
        <div v-if="activeTab === 'images'" class="settings-section">
          <h3 class="section-title">界面图片</h3>

          <div class="form-row vertical">
            <label class="form-label">项目封面图（Ren'Py 启动界面封面）</label>
            <div class="image-select-row">
              <el-select
                v-model="coverImage"
                clearable
                placeholder="选择资源库中的背景图"
                style="width: 100%"
              >
                <el-option
                  v-for="a in bgAssets"
                  :key="a.id"
                  :label="a.assetName"
                  :value="a.filePath"
                />
              </el-select>
              <el-button type="success" :loading="coverGenerating" @click="openCoverAiDialog">
                <el-icon><MagicStick /></el-icon>
                AI 生成
              </el-button>
            </div>
            <div v-if="coverImage" class="image-preview cover-preview">
              <el-image :src="coverImage" fit="cover" />
            </div>
          </div>

          <div class="form-row vertical">
            <label class="form-label">主菜单背景图</label>
            <el-select
              v-model="config.mainMenuBg"
              clearable
              placeholder="留空时使用项目封面"
              style="width: 100%"
            >
              <el-option
                v-for="a in bgAssets"
                :key="a.id"
                :label="a.assetName"
                :value="a.filePath"
              />
            </el-select>
            <div v-if="effectiveMainMenuBg" class="image-preview">
              <el-image :src="effectiveMainMenuBg" fit="cover" style="height: 120px; border-radius: 8px" />
            </div>
          </div>

          <div class="form-row vertical">
            <label class="form-label">对话框底图</label>
            <el-input v-model="config.dialogBoxImage" placeholder="图片 URL 或资源路径（可选）" />
          </div>

          <div class="form-row vertical">
            <label class="form-label">名牌底图</label>
            <el-input v-model="config.nameplateImage" placeholder="图片 URL 或资源路径（可选）" />
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="form-actions">
          <el-button type="primary" :loading="saving" @click="handleSave">保存设置</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <!-- 右侧预览 -->
      <div class="preview-panel">
        <h3 class="preview-title">实时预览</h3>

        <div class="preview-tabs">
          <button
            v-for="pt in previewTabs"
            :key="pt.key"
            class="preview-tab-btn"
            :class="{ active: previewMode === pt.key }"
            @click="previewMode = pt.key"
          >{{ pt.label }}</button>
        </div>

        <!-- 剧情预览 -->
        <div v-if="previewMode === 'dialogue'" class="preview-scene">
          <div class="preview-stage" :style="stageStyle">
            <div class="renpy-textbox" :style="dialogStyle">
              <div class="renpy-namebox" :style="nameplateStyle">Start</div>
              <p class="renpy-dialogue-text" :style="textStyle">
                这是一段示例对话，用于预览对话框、名称框与字体配色效果。
              </p>
            </div>
          </div>
        </div>

        <!-- 选项预览 -->
        <div v-if="previewMode === 'choice'" class="preview-scene">
          <div class="preview-stage" :style="stageStyle">
            <div class="renpy-choice-vbox">
              <button class="renpy-choice-btn" :style="choiceBtnStyle">前往城镇</button>
              <button class="renpy-choice-btn" :style="choiceBtnStyle">留在原地</button>
              <button class="renpy-choice-btn" :style="choiceBtnStyle">探索森林</button>
            </div>
          </div>
        </div>

        <!-- 主菜单预览 -->
        <div v-if="previewMode === 'menu'" class="preview-scene">
          <div class="preview-stage" :style="stageStyle">
            <div class="renpy-menu-frame"></div>
            <div class="renpy-navigation">
              <button class="renpy-nav-btn" :style="menuBtnStyle">Start</button>
              <button class="renpy-nav-btn" :style="menuBtnStyle">Load</button>
              <button class="renpy-nav-btn" :style="menuBtnStyle">Preferences</button>
              <button class="renpy-nav-btn" :style="menuBtnStyle">About</button>
              <button class="renpy-nav-btn" :style="menuBtnStyle">Help</button>
              <button class="renpy-nav-btn" :style="menuBtnStyle">Quit</button>
            </div>
            <div v-if="config.showGameTitle" class="renpy-main-title">
              <h2 :style="{ color: config.themeColor }">{{ editorStore.currentProject?.name || '游戏名称' }}</h2>
              <p :style="{ color: config.textColor }">{{ config.gameVersion }}</p>
            </div>
          </div>
        </div>

        <!-- 配置摘要 -->
        <div class="config-summary">
          <h4 class="summary-title">配置摘要</h4>
          <div class="summary-row">
            <span class="summary-label">主题色</span>
            <span class="summary-swatch" :style="{ background: config.themeColor }"></span>
            <span class="summary-value">{{ config.themeColor }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">文本色</span>
            <span class="summary-swatch" :style="{ background: config.textColor }"></span>
            <span class="summary-value">{{ config.textColor }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">字号</span>
            <span class="summary-value">{{ config.fontSize }}px · {{ config.fontFamily }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">版本</span>
            <span class="summary-value">v{{ config.gameVersion }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">主菜单背景</span>
            <span class="summary-value">{{ effectiveMainMenuBg ? '已设置' : '未设置' }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- AI 生成封面图 -->
    <el-dialog v-model="coverAiDialogVisible" title="AI 生成封面图" width="520px">
      <el-form label-position="top">
        <el-form-item label="封面描述 Prompt" required>
          <el-input
            v-model="coverAiForm.prompt"
            type="textarea"
            :rows="3"
            placeholder="如：夜晚的海边车站，远处城市灯光，视觉小说主菜单封面"
          />
        </el-form-item>
        <el-form-item label="资源标识">
          <el-input v-model="coverAiForm.assetKey" placeholder="如: cover_main" />
        </el-form-item>
        <el-form-item label="资源名称">
          <el-input v-model="coverAiForm.assetName" placeholder="如: 项目封面图" />
        </el-form-item>
        <el-form-item label="模型">
          <el-select v-model="coverAiForm.model" style="width: 100%">
            <el-option label="wan2.7-image（默认）" value="wan2.7-image" />
            <el-option label="wanx2.1-t2i-turbo（快速）" value="wanx2.1-t2i-turbo" />
            <el-option label="wanx2.1-t2i-plus（高质量）" value="wanx2.1-t2i-plus" />
          </el-select>
        </el-form-item>
        <el-form-item label="输出分辨率">
          <el-select v-model="coverAiForm.size" style="width: 100%">
            <el-option label="1K" value="1K" />
            <el-option label="2K（默认）" value="2K" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="coverAiDialogVisible = false">取消</el-button>
        <el-button type="success" :loading="coverGenerating" @click="handleGenerateCover">
          {{ coverGenerating ? '生成中，请稍候...' : '开始生成' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'
import { guiConfigApi, type GuiConfig } from '../api/guiConfigApi'
import { assetApi, type Asset } from '../api/assetApi'
import { projectApi } from '../api/projectApi'
import { useEditorStore } from '../stores/editorStore'

const route = useRoute()
const editorStore = useEditorStore()
const projectId = computed(() => Number(route.params.projectId))

const loading = ref(false)
const saving = ref(false)
const activeTab = ref<'general' | 'theme' | 'font' | 'images'>('general')
const previewMode = ref<'dialogue' | 'choice' | 'menu'>('dialogue')

const tabs = [
  { key: 'general' as const, label: '通用设置', icon: '⚙' },
  { key: 'theme' as const, label: '颜色主题', icon: '🎨' },
  { key: 'font' as const, label: '字体设置', icon: '🔤' },
  { key: 'images' as const, label: '界面图片', icon: '🖼' }
]

const previewTabs = [
  { key: 'dialogue' as const, label: '剧情' },
  { key: 'choice' as const, label: '选项' },
  { key: 'menu' as const, label: '主菜单' }
]

const config = reactive<GuiConfig>({
  showGameTitle: true,
  gameVersion: '1.0',
  enableSound: true,
  enableNotify: true,
  enableVoice: true,
  themeColor: '#00b8c3',
  textColor: '#ffffff',
  dialogBgColor: 'rgba(0,0,0,0.65)',
  dialogBorderColor: '#000000',
  nameplateColor: '#00b8c3',
  fontSize: 22,
  fontFamily: 'DejaVuSans',
  nameplateFontSize: 30,
  mainMenuBg: undefined,
  dialogBoxImage: undefined,
  nameplateImage: undefined
})

const bgAssets = ref<Asset[]>([])
const coverImage = ref('')
const coverAiDialogVisible = ref(false)
const coverGenerating = ref(false)
const coverAiForm = reactive({
  prompt: '',
  assetKey: 'cover_main',
  assetName: '项目封面图',
  model: 'wan2.7-image',
  size: '2K'
})

onMounted(async () => {
  const project = await editorStore.ensureCurrentProject(projectId.value)
  coverImage.value = project?.coverImage || ''
  await loadConfig()
  await loadAssets()
})

async function loadConfig() {
  loading.value = true
  try {
    const res = await guiConfigApi.getConfig(projectId.value)
    Object.assign(config, res.data)
  } catch {
    ElMessage.error('加载 GUI 配置失败')
  } finally {
    loading.value = false
  }
}

async function loadAssets() {
  try {
    const res = await assetApi.getAssets(projectId.value)
    bgAssets.value = res.data.filter(a => a.assetType === 'background')
  } catch { /* ignore */ }
}

async function handleSave() {
  saving.value = true
  try {
    const [configRes, projectRes] = await Promise.all([
      guiConfigApi.updateConfig(projectId.value, config),
      projectApi.updateProject(projectId.value, { coverImage: coverImage.value || '' })
    ])
    Object.assign(config, configRes.data)
    editorStore.setCurrentProject(projectRes.data)
    ElMessage.success('GUI 设置已保存')
  } catch {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

async function handleReset() {
  try {
    const res = await guiConfigApi.resetConfig(projectId.value)
    Object.assign(config, res.data)
    ElMessage.success('已重置为 Ren\'Py SDK 默认配置')
  } catch {
    ElMessage.error('重置失败')
  }
}

function openCoverAiDialog() {
  const project = editorStore.currentProject
  Object.assign(coverAiForm, {
    prompt: project?.description || project?.settingText || '',
    assetKey: 'cover_main',
    assetName: `${project?.name || '项目'} 封面图`,
    model: 'wan2.7-image',
    size: '2K'
  })
  coverAiDialogVisible.value = true
}

async function handleGenerateCover() {
  if (!coverAiForm.prompt.trim()) {
    ElMessage.warning('请先填写封面描述')
    return
  }
  coverGenerating.value = true
  try {
    const res = await assetApi.aiGenerateBackground({
      ...coverAiForm,
      projectId: projectId.value
    })
    upsertBackgroundAsset(res.data)
    coverImage.value = res.data.filePath || ''
    if (!config.mainMenuBg) {
      config.mainMenuBg = coverImage.value
    }
    const projectRes = await projectApi.updateProject(projectId.value, { coverImage: coverImage.value })
    editorStore.setCurrentProject(projectRes.data)
    coverAiDialogVisible.value = false
    ElMessage.success('封面图已生成')
  } catch {
    ElMessage.error('生成失败，请检查 DashScope API Key 或账号余额')
  } finally {
    coverGenerating.value = false
  }
}

function upsertBackgroundAsset(asset: Asset) {
  const index = bgAssets.value.findIndex(a => a.id === asset.id || a.assetKey === asset.assetKey)
  if (index >= 0) {
    bgAssets.value[index] = asset
  } else {
    bgAssets.value.push(asset)
  }
}

// ===== 计算样式 =====
const effectiveMainMenuBg = computed(() => config.mainMenuBg || coverImage.value)

const stageStyle = computed(() => ({
  backgroundImage: effectiveMainMenuBg.value ? `url(${effectiveMainMenuBg.value})` : undefined
}))

const dialogStyle = computed(() => ({
  background: config.dialogBgColor,
  borderColor: config.dialogBorderColor
}))

const nameplateStyle = computed(() => ({
  background: config.nameplateColor,
  color: config.textColor,
  fontSize: Math.max(10, Math.round(config.nameplateFontSize * 0.42)) + 'px',
  fontFamily: config.fontFamily
}))

const textStyle = computed(() => ({
  color: config.textColor,
  fontSize: Math.max(10, Math.round(config.fontSize * 0.42)) + 'px',
  fontFamily: config.fontFamily
}))

const choiceBtnStyle = computed(() => ({
  color: config.textColor,
  background: `linear-gradient(90deg, rgba(0,0,0,0.68), ${config.dialogBgColor})`,
  boxShadow: `inset 0 0 0 1px ${config.themeColor}44`
}))

const menuBtnStyle = computed(() => ({
  color: config.textColor
}))
</script>

<style scoped>
.gui-settings-page {
  min-height: 100%;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #fff;
}

.page-subtitle {
  margin: 6px 0 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.4);
}

/* ===== 三栏布局 ===== */
.settings-layout {
  display: flex;
  gap: 20px;
  min-height: calc(100vh - 200px);
}

/* 左侧导航 */
.settings-nav {
  width: 180px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: rgba(255, 255, 255, 0.5);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  text-align: left;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.04);
  color: rgba(255, 255, 255, 0.8);
}

.nav-item.active {
  background: rgba(255, 255, 255, 0.08);
  color: #fff;
}

.nav-icon {
  font-size: 16px;
}

/* 中间内容 */
.settings-content {
  flex: 1;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  padding: 28px;
}

.settings-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-title {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.sub-title {
  margin: 8px 0 0;
  font-size: 15px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.7);
}

.form-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.form-row.vertical {
  flex-direction: column;
  align-items: flex-start;
}

.form-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  white-space: nowrap;
}

.gui-settings-page :deep(.el-input .el-input__inner),
.gui-settings-page :deep(.el-input-number .el-input__inner),
.gui-settings-page :deep(.el-select__selected-item),
.gui-settings-page :deep(.el-select__selected-item span),
.gui-settings-page :deep(.el-select__placeholder) {
  color: #263445;
}

.gui-settings-page :deep(.el-input .el-input__wrapper),
.gui-settings-page :deep(.el-input-number .el-input__wrapper),
.gui-settings-page :deep(.el-select__wrapper) {
  background: #f7f9fc;
  box-shadow: 0 0 0 1px #d8dee8 inset;
}

.gui-settings-page :deep(.el-input .el-input__inner::placeholder) {
  color: #6b7280;
}

.gui-settings-page :deep(.el-input-number__decrease),
.gui-settings-page :deep(.el-input-number__increase) {
  background: #eef2f7;
  border-color: #d8dee8;
  color: #5d6878;
}

.gui-settings-page :deep(.el-input-number__decrease:hover),
.gui-settings-page :deep(.el-input-number__increase:hover) {
  color: #1f2937;
  background: #e4eaf2;
}

.color-picker-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.color-hex {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  font-family: monospace;
}

.image-preview {
  margin-top: 8px;
}

.image-select-row {
  width: 100%;
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 10px;
  align-items: center;
}

.image-select-row :deep(.el-button) {
  margin-left: 0;
}

.cover-preview {
  width: 100%;
}

.cover-preview :deep(.el-image) {
  width: 100%;
  height: 180px;
  border-radius: 8px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.04);
}

.form-actions {
  margin-top: 28px;
  display: flex;
  gap: 12px;
}

/* 右侧预览 */
.preview-panel {
  width: 420px;
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.preview-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.preview-tabs {
  display: flex;
  gap: 4px;
  background: rgba(255, 255, 255, 0.04);
  border-radius: 6px;
  padding: 3px;
}

.preview-tab-btn {
  flex: 1;
  border: none;
  background: transparent;
  color: rgba(255, 255, 255, 0.5);
  font-size: 13px;
  font-weight: 500;
  padding: 6px 0;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.preview-tab-btn.active {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.preview-scene {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.preview-stage {
  aspect-ratio: 16 / 9;
  width: 100%;
  border-radius: 4px;
  background:
    radial-gradient(circle at 72% 28%, rgba(0, 184, 195, 0.18), transparent 28%),
    linear-gradient(135deg, #1b2330 0%, #111117 55%, #26242b 100%);
  background-size: cover;
  background-position: center;
  position: relative;
  overflow: hidden;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.08);
}

.preview-stage::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, rgba(0, 0, 0, 0.4), transparent 48%),
    linear-gradient(0deg, rgba(0, 0, 0, 0.52), transparent 44%);
  pointer-events: none;
}

.renpy-textbox {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 25.7%;
  border-top: 1px solid;
  padding: 5.5% 20.9% 4% 20.9%;
  box-sizing: border-box;
}

.renpy-namebox {
  position: absolute;
  left: 18.75%;
  top: 0;
  transform: translateY(-12%);
  padding: 2px 8px;
  border-radius: 2px;
  font-weight: 600;
  line-height: 1.2;
  white-space: nowrap;
}

.renpy-dialogue-text {
  margin: 0;
  line-height: 1.45;
  position: relative;
  z-index: 1;
}

.renpy-choice-vbox {
  position: absolute;
  left: 50%;
  top: 37.5%;
  transform: translate(-50%, -50%);
  width: 61.7%;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.renpy-choice-btn {
  min-height: 28px;
  border: none;
  border-radius: 2px;
  padding: 5px 18px;
  font-size: 13px;
  font-family: inherit;
  cursor: default;
  text-align: center;
  line-height: 1.25;
}

.renpy-menu-frame {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 21.9%;
  background: linear-gradient(90deg, rgba(0, 0, 0, 0.68), rgba(0, 0, 0, 0.25));
}

.renpy-navigation {
  position: absolute;
  left: 3.1%;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  gap: 3px;
  align-items: flex-start;
}

.renpy-nav-btn {
  border: none;
  background: transparent;
  padding: 2px 0;
  font-size: 13px;
  font-family: inherit;
  line-height: 1.2;
  text-align: left;
  cursor: default;
}

.renpy-main-title {
  position: absolute;
  right: 1.6%;
  bottom: 3%;
  max-width: 62.5%;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  text-align: right;
  gap: 2px;
}

.renpy-main-title h2 {
  margin: 0;
  font-size: 23px;
  line-height: 1.05;
  font-weight: 700;
  overflow-wrap: anywhere;
}

.renpy-main-title p {
  margin: 0;
  font-size: 11px;
  line-height: 1.2;
}

/* 配置摘要 */
.config-summary {
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  padding-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.summary-title {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.6);
}

.summary-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.summary-label {
  color: rgba(255, 255, 255, 0.4);
  min-width: 70px;
}

.summary-swatch {
  width: 14px;
  height: 14px;
  border-radius: 3px;
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.summary-value {
  color: rgba(255, 255, 255, 0.7);
  font-family: monospace;
}
</style>

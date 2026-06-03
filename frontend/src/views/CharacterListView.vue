<template>
  <div class="character-list-page" v-loading="loading">
    <div class="page-header">
      <h1 class="page-title">角色管理</h1>
      <el-button type="primary" @click="openAddDialog">
        <el-icon><Plus /></el-icon>
        添加角色
      </el-button>
    </div>

    <div class="characters-grid">
      <el-card
        v-for="character in editorStore.characters"
        :key="character.id"
        class="character-card"
        shadow="hover"
        @click="openDetail(character)"
      >
        <div class="character-card-content">
          <div class="character-avatar">
            <el-image
              v-if="getSpriteUrl(character)"
              :src="getSpriteUrl(character)"
              fit="cover"
              class="avatar-image"
              :preview-src-list="[getSpriteUrl(character)]"
              preview-teleported
              @click.stop
            />
            <el-avatar v-else :size="64">
              <el-icon size="32"><UserFilled /></el-icon>
            </el-avatar>
          </div>

          <div class="character-info">
            <h3 class="character-name">{{ character.displayName }}</h3>
            <p class="character-key">{{ character.characterKey }}</p>
            <el-tag v-if="character.gender" size="small" class="gender-tag">
              {{ getGenderLabel(character.gender) }}
            </el-tag>
            <p class="character-description">
              {{ character.description || '暂无描述' }}
            </p>
            <div class="voice-status">
              <el-tag :type="character.voiceId ? 'success' : 'info'" size="small">
                {{ character.voiceId ? '已生成音色' : '未生成音色' }}
              </el-tag>
            </div>
          </div>

          <div class="character-actions">
            <el-button
              type="warning"
              text
              :loading="generatingVoiceId === character.id"
              @click.stop="handleGenerateVoice(character)"
            >
              <el-icon><Microphone /></el-icon>
              生成音色
            </el-button>
            <el-button
              type="primary"
              text
              :disabled="!character.voiceSamplePath"
              @click.stop="playAudio(character.voiceSamplePath)"
            >
              <el-icon><VideoPlay /></el-icon>
              试听
            </el-button>
            <el-button
              type="success"
              text
              :loading="generatingId === character.id"
              @click.stop="handleGenerateSprite(character)"
            >
              <el-icon><MagicStick /></el-icon>
              AI 立绘
            </el-button>
            <el-button
              type="success"
              text
              :loading="generatingExpressionId === character.id"
              @click.stop="openExpressionDialog(character)"
            >
              <el-icon><Grid /></el-icon>
              表情合集
            </el-button>
            <el-button type="primary" text @click="openEditDialog(character)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" text @click="handleDelete(character)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </div>
        </div>
      </el-card>

      <el-card class="character-card create-card" shadow="hover" @click="openAddDialog">
        <div class="create-card-content">
          <el-icon size="32" color="#c0c4cc"><Plus /></el-icon>
          <span>添加新角色</span>
        </div>
      </el-card>
    </div>

    <el-empty
      v-if="!loading && editorStore.characters.length === 0"
      description="还没有角色，点击右上角添加一个吧"
    />

    <!-- 角色资料卡 -->
    <el-dialog
      v-model="detailVisible"
      :show-close="true"
      width="640px"
      class="detail-dialog"
    >
      <template #header>
        <span style="font-size: 18px; font-weight: 600; color: #fff">角色资料卡</span>
      </template>
      <div v-if="detailChar" class="detail-card" style="display: flex; flex-direction: column;">
        <!-- 头图区 -->
        <div class="detail-hero" style="width: 100%; height: 280px; background: rgba(255,255,255,0.03); border-radius: 12px; display: flex; align-items: center; justify-content: center; overflow: hidden; margin-bottom: 20px;">
          <el-image
            v-if="getSpriteUrl(detailChar)"
            :src="getSpriteUrl(detailChar)"
            fit="contain"
            style="max-width: 100%; max-height: 100%;"
          />
          <div v-else class="detail-hero-placeholder">
            <el-icon size="64" color="rgba(255,255,255,0.15)"><UserFilled /></el-icon>
            <p>暂无立绘</p>
          </div>
        </div>

        <!-- 信息区 -->
        <div class="detail-body">
          <h2 class="detail-name">{{ detailChar.displayName }}</h2>
          <span class="detail-key">{{ detailChar.characterKey }}</span>

          <div class="detail-section">
            <h4 class="detail-label">性别</h4>
            <p class="detail-text">{{ getGenderLabel(detailChar.gender) }}</p>
          </div>

          <div class="detail-section">
            <h4 class="detail-label">角色简介</h4>
            <p class="detail-text">{{ detailChar.description || '暂无描述' }}</p>
          </div>

          <div class="detail-section">
            <h4 class="detail-label">性格设定</h4>
            <p class="detail-text">{{ detailChar.personality || '暂未设定' }}</p>
          </div>

          <div class="detail-section">
            <h4 class="detail-label">外貌描述</h4>
            <p class="detail-text">{{ detailChar.appearance || '暂未描述' }}</p>
          </div>

          <div class="detail-section">
            <div class="detail-label-row">
              <h4 class="detail-label">音色</h4>
              <el-button text size="small" @click="openVoicePromptEditor(detailChar)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
            </div>
            <p class="detail-text">{{ detailChar.voicePrompt || '暂未设置音色 prompt' }}</p>
            <div class="voice-detail-actions">
              <el-button
                size="small"
                type="warning"
                :loading="generatingVoiceId === detailChar.id"
                @click="handleGenerateVoice(detailChar)"
              >
                <el-icon><Microphone /></el-icon> 生成音色
              </el-button>
              <el-button
                size="small"
                :disabled="!detailChar.voiceSamplePath"
                @click="playAudio(detailChar.voiceSamplePath)"
              >
                <el-icon><VideoPlay /></el-icon> 播放示例
              </el-button>
            </div>
          </div>

          <div v-if="detailSpriteAsset" class="detail-section">
            <h4 class="detail-label">立绘生成 Prompt</h4>
            <p class="detail-prompt">{{ detailSpriteAsset.prompt }}</p>
          </div>

          <div class="detail-meta">
            <span v-if="detailChar.createdAt">创建: {{ formatDate(detailChar.createdAt) }}</span>
            <span v-if="detailChar.updatedAt">更新: {{ formatDate(detailChar.updatedAt) }}</span>
          </div>
        </div>

        <!-- 底部操作 -->
        <div class="detail-actions">
          <el-button type="primary" @click="detailVisible = false; openEditDialog(detailChar!)">
            <el-icon><Edit /></el-icon> 编辑角色
          </el-button>
          <el-button
            type="success"
            :loading="generatingId === detailChar.id"
            @click="handleGenerateSprite(detailChar!)"
          >
            <el-icon><MagicStick /></el-icon> AI 生成立绘
          </el-button>
          <el-button
            type="success"
            :loading="generatingExpressionId === detailChar.id"
            @click="openExpressionDialog(detailChar!)"
          >
            <el-icon><Grid /></el-icon> 生成表情合集
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 新增 / 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑角色' : '添加角色'"
      width="520px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-position="top"
      >
        <el-form-item label="角色标识 (characterKey)" prop="characterKey">
          <el-input
            v-model="form.characterKey"
            placeholder="如: alice, bob"
            :disabled="isEditing"
          />
        </el-form-item>

        <el-form-item label="展示名称" prop="displayName">
          <el-input v-model="form.displayName" placeholder="如: 爱丽丝" />
        </el-form-item>

        <el-form-item label="性别">
          <el-select v-model="form.gender" placeholder="选择角色性别" style="width: 100%">
            <el-option label="女" value="female" />
            <el-option label="男" value="male" />
            <el-option label="其他/自定义" value="other" />
          </el-select>
        </el-form-item>

        <el-form-item label="角色简介">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="简要描述角色..."
          />
        </el-form-item>

        <el-form-item label="性格设定">
          <el-input
            v-model="form.personality"
            type="textarea"
            :rows="3"
            placeholder="描述角色的性格特点..."
          />
        </el-form-item>

        <el-form-item label="外貌描述">
          <el-input
            v-model="form.appearance"
            type="textarea"
            :rows="3"
            placeholder="详细描述角色外貌，用于 AI 生成立绘"
          />
        </el-form-item>

        <el-form-item ref="voicePromptFormItemRef" label="音色 Prompt">
          <el-input
            v-model="form.voicePrompt"
            type="textarea"
            :rows="3"
            placeholder="如：少女感、清亮、语速稍快、带一点活泼情绪"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">
          保存
        </el-button>
      </template>
    </el-dialog>

    <!-- 表情合集生成对话框 -->
    <el-dialog
      v-model="expressionDialogVisible"
      title="生成表情合集"
      width="620px"
    >
      <div v-if="expressionTarget" class="expression-dialog-body">
        <div class="expression-target">
          <span>{{ expressionTarget.displayName }}</span>
          <el-tag size="small">{{ expressionTarget.characterKey }}</el-tag>
        </div>
        <el-checkbox
          v-model="allExpressionsChecked"
          :indeterminate="expressionIndeterminate"
          @change="toggleAllExpressions"
        >
          全选
        </el-checkbox>
        <el-checkbox-group v-model="selectedExpressions" class="expression-grid">
          <el-checkbox
            v-for="expression in defaultExpressions"
            :key="expression"
            :label="expression"
            border
          >
            {{ expression }}
          </el-checkbox>
        </el-checkbox-group>
        <el-checkbox v-model="overwriteExpressions">
          覆盖已存在表情资源
        </el-checkbox>
        <el-alert
          title="后端会按 3x3 / 2x2 自动分批生成合集并切图入库；如果已有资源带文字，请勾选覆盖后重新生成。"
          type="info"
          :closable="false"
          show-icon
        />
      </div>
      <template #footer>
        <el-button @click="expressionDialogVisible = false">取消</el-button>
        <el-button
          type="success"
          :loading="generatingExpressionId === expressionTarget?.id"
          :disabled="selectedExpressions.length === 0"
          @click="handleGenerateExpressionSheet"
        >
          生成选中表情
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  Plus,
  UserFilled,
  MagicStick,
  Edit,
  Delete,
  Microphone,
  VideoPlay,
  Grid
} from '@element-plus/icons-vue'
import { characterApi, type Character } from '../api/characterApi'
import { assetApi } from '../api/assetApi'
import { useEditorStore } from '../stores/editorStore'

const route = useRoute()
const editorStore = useEditorStore()

const projectId = computed(() => Number(route.params.projectId))

const loading = ref(false)
const saving = ref(false)
const generatingId = ref<number | null>(null)
const generatingExpressionId = ref<number | null>(null)
const generatingVoiceId = ref<number | null>(null)
const expressionDialogVisible = ref(false)
const expressionTarget = ref<Character | null>(null)
const selectedExpressions = ref<string[]>([])
const overwriteExpressions = ref(false)
let previewAudio: HTMLAudioElement | null = null

const detailVisible = ref(false)
const detailChar = ref<Character | null>(null)

const detailSpriteAsset = computed(() => {
  if (!detailChar.value) return null
  return editorStore.assets.find(
    a => a.assetType === 'characterSprite' && a.assetKey === `${detailChar.value!.characterKey}_normal`
  ) || null
})

function openDetail(character: Character) {
  detailChar.value = character
  detailVisible.value = true
}

function formatDate(iso?: string): string {
  if (!iso) return ''
  const d = new Date(iso)
  if (isNaN(d.getTime())) return ''
  const pad = (n: number) => n.toString().padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

const dialogVisible = ref(false)
const isEditing = ref(false)
const formRef = ref<FormInstance>()
const voicePromptFormItemRef = ref<{ $el?: HTMLElement }>()

const form = reactive<Partial<Character>>({
  id: undefined,
  projectId: 0,
  characterKey: '',
  displayName: '',
  gender: '',
  description: '',
  personality: '',
  appearance: '',
  voicePrompt: ''
})

const formRules: FormRules = {
  characterKey: [
    { required: true, message: '请输入角色标识', trigger: 'blur' },
    {
      pattern: /^[a-z][a-z0-9_]*$/,
      message: '以小写字母开头，只能包含小写字母、数字、下划线',
      trigger: 'blur'
    }
  ],
  displayName: [
    { required: true, message: '请输入展示名称', trigger: 'blur' }
  ]
}

onMounted(async () => {
  await editorStore.ensureCurrentProject(projectId.value)
  await reload()
})

async function reload() {
  loading.value = true
  try {
    const [charsRes, assetsRes] = await Promise.all([
      characterApi.getCharacters(projectId.value),
      assetApi.getAssets(projectId.value)
    ])
    editorStore.setCharacters(charsRes.data)
    editorStore.setAssets(assetsRes.data)
  } catch (e) {
    ElMessage.error('加载角色数据失败')
  } finally {
    loading.value = false
  }
}

function openAddDialog() {
  isEditing.value = false
  Object.assign(form, {
    id: undefined,
    projectId: projectId.value,
    characterKey: '',
    displayName: '',
    gender: '',
    description: '',
    personality: '',
    appearance: '',
    voicePrompt: ''
  })
  dialogVisible.value = true
}

async function handleGenerateVoice(character: Character) {
  if (!character.id) return
  if (!character.voicePrompt?.trim()) {
    ElMessage.warning('请先填写音色 Prompt')
    openVoicePromptEditor(character)
    return
  }
  generatingVoiceId.value = character.id
  try {
    const res = await characterApi.generateVoice(character.id)
    const idx = editorStore.characters.findIndex(c => c.id === character.id)
    if (idx >= 0) editorStore.characters[idx] = res.data
    if (detailChar.value?.id === character.id) detailChar.value = res.data
    ElMessage.success('音色已生成')
    if (res.data.voiceSamplePath) playAudio(res.data.voiceSamplePath)
  } catch (e: any) {
    const msg = e.response?.data?.error || e.response?.data?.message || '音色生成失败'
    ElMessage.error(msg)
  } finally {
    generatingVoiceId.value = null
  }
}

function openVoicePromptEditor(character: Character) {
  openEditDialog(character)
  nextTick(() => {
    voicePromptFormItemRef.value?.$el?.scrollIntoView({
      behavior: 'smooth',
      block: 'center'
    })
  })
}

function playAudio(url?: string) {
  if (!url) return
  previewAudio?.pause()
  previewAudio = new Audio(url)
  previewAudio.play().catch(() => ElMessage.warning('音频播放失败'))
}

function getGenderLabel(gender?: Character['gender']): string {
  const map: Record<string, string> = {
    female: '女',
    male: '男',
    other: '其他/自定义'
  }
  return gender ? map[gender] || gender : '暂未设置'
}

function openEditDialog(character: Character) {
  isEditing.value = true
  Object.assign(form, character)
  dialogVisible.value = true
}

async function handleSave() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      if (isEditing.value && form.id) {
        const res = await characterApi.updateCharacter(form.id, form as Character)
        const idx = editorStore.characters.findIndex(c => c.id === form.id)
        if (idx >= 0) editorStore.characters[idx] = res.data
        ElMessage.success('角色已更新')
      } else {
        const payload: Character = {
          ...(form as Character),
          projectId: projectId.value
        }
        const res = await characterApi.createCharacter(payload)
        editorStore.characters.push(res.data)
        ElMessage.success('角色已添加')
      }
      dialogVisible.value = false
    } catch (e) {
      ElMessage.error(isEditing.value ? '更新失败' : '添加失败')
    } finally {
      saving.value = false
    }
  })
}

async function handleDelete(character: Character) {
  if (!character.id) return
  try {
    await ElMessageBox.confirm(
      `确定要删除角色 "${character.displayName}" 吗？`,
      '确认删除',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
    await characterApi.deleteCharacter(character.id)
    editorStore.setCharacters(
      editorStore.characters.filter(c => c.id !== character.id)
    )
    ElMessage.success('角色已删除')
  } catch (e) {
    /* cancelled */
  }
}

async function handleGenerateSprite(character: Character) {
  if (!character.id) return
  generatingId.value = character.id
  ElMessage.info('正在生成立绘，请稍候（可能需要 30-60 秒）...')
  try {
    const res = await characterApi.generateSprite(character.id)
    ElMessage.success(res.data.message || '立绘生成成功')
    const assetsRes = await assetApi.getAssets(projectId.value)
    editorStore.setAssets(assetsRes.data)
  } catch (e: any) {
    const msg = e.response?.data?.error || '生成失败'
    ElMessage.error(msg)
  } finally {
    generatingId.value = null
  }
}

function openExpressionDialog(character: Character) {
  expressionTarget.value = character
  selectedExpressions.value = [...defaultExpressions]
  overwriteExpressions.value = false
  expressionDialogVisible.value = true
}

const allExpressionsChecked = computed({
  get: () => selectedExpressions.value.length === defaultExpressions.length,
  set: (checked: boolean) => {
    selectedExpressions.value = checked ? [...defaultExpressions] : []
  }
})

const expressionIndeterminate = computed(() =>
  selectedExpressions.value.length > 0 && selectedExpressions.value.length < defaultExpressions.length
)

function toggleAllExpressions(checked: boolean) {
  selectedExpressions.value = checked ? [...defaultExpressions] : []
}

async function handleGenerateExpressionSheet() {
  const character = expressionTarget.value
  if (!character?.id || selectedExpressions.value.length === 0) return
  generatingExpressionId.value = character.id
  ElMessage.info('正在生成表情合集并自动切图，请稍候（可能需要数分钟）...')
  try {
    const res = await characterApi.generateExpressionSheet(character.id, {
      expressions: selectedExpressions.value,
      overwrite: overwriteExpressions.value,
      model: 'wan2.7-image',
      size: '2K'
    })
    ElMessage.success(res.data.message || `已生成 ${res.data.sprites.length} 个表情立绘`)
    const assetsRes = await assetApi.getAssets(projectId.value)
    editorStore.setAssets(assetsRes.data)
    expressionDialogVisible.value = false
  } catch (e: any) {
    const msg = e.response?.data?.error || e.response?.data?.message || '表情合集生成失败'
    ElMessage.error(msg)
  } finally {
    generatingExpressionId.value = null
  }
}

const defaultExpressions = [
  '微笑',
  '憋笑',
  '认真',
  '无奈',
  '笑容灿烂',
  '疑惑',
  '脸红',
  '好奇',
  '得意',
  '若有所思',
  '惊讶',
  '尴尬',
  '愣住',
  '期待',
  '害羞',
  '神秘微笑',
  '意外'
]

function getSpriteUrl(character: Character): string {
  const asset = editorStore.assets.find(
    a =>
      a.assetType === 'characterSprite' &&
      a.assetKey === `${character.characterKey}_normal`
  )
  return asset?.filePath || ''
}
</script>

<style scoped>
.character-list-page {
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #fff;
}

.characters-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.character-list-page :deep(.el-card) {
  background: rgba(255, 255, 255, 0.03);
  border-color: rgba(255, 255, 255, 0.08);
}

.character-card-content {
  display: flex;
  gap: 16px;
}

.character-avatar {
  flex-shrink: 0;
  width: 64px;
  height: 64px;
}

.avatar-image {
  width: 64px;
  height: 64px;
  border-radius: 50%;
}

.character-info {
  flex: 1;
  min-width: 0;
}

.character-name {
  margin: 0 0 4px;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.character-key {
  margin: 0 0 8px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.35);
  font-family: monospace;
}

.gender-tag {
  margin-bottom: 8px;
}

.character-description {
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.45);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.voice-status {
  margin-top: 8px;
}

.character-actions {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.create-card {
  border: 2px dashed rgba(255, 255, 255, 0.12);
  background: rgba(255, 255, 255, 0.02);
  cursor: pointer;
}

.create-card:hover {
  border-color: rgba(255, 255, 255, 0.3);
  background: rgba(255, 255, 255, 0.05);
}

.create-card-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 30px 20px;
  color: rgba(255, 255, 255, 0.4);
}

.character-card {
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.character-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
}

/* ===== Detail Card ===== */
.detail-card {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.detail-hero {
  width: 100%;
  height: 280px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  margin-bottom: 20px;
}

.detail-hero-img {
  max-width: 100%;
  max-height: 100%;
}

.detail-hero-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.25);
  font-size: 14px;
}

.detail-body {
  padding: 0 4px;
}

.detail-name {
  margin: 0 0 4px;
  font-size: 22px;
  font-weight: 700;
  color: #fff;
}

.detail-key {
  display: inline-block;
  margin-bottom: 16px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.3);
  font-family: monospace;
  background: rgba(255, 255, 255, 0.05);
  padding: 2px 8px;
  border-radius: 4px;
}

.detail-section {
  margin-bottom: 14px;
}

.detail-label {
  margin: 0 0 4px;
  font-size: 13px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.5);
  letter-spacing: 0.5px;
}

.detail-label-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 4px;
}

.detail-label-row .detail-label {
  margin-bottom: 0;
}

.detail-text {
  margin: 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.75);
  line-height: 1.6;
}

.detail-prompt {
  margin: 0;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  line-height: 1.5;
  font-family: monospace;
  background: rgba(255, 255, 255, 0.04);
  padding: 8px 12px;
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.06);
  word-break: break-all;
}

.detail-meta {
  display: flex;
  gap: 16px;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  font-size: 12px;
  color: rgba(255, 255, 255, 0.3);
}

.detail-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  justify-content: flex-end;
}

.voice-detail-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.expression-dialog-body {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.expression-target {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  font-weight: 600;
}

.expression-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.expression-grid :deep(.el-checkbox) {
  margin-right: 0;
  height: 36px;
  display: flex;
  align-items: center;
}
</style>

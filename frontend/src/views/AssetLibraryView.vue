<template>
  <div class="asset-library-page" v-loading="loading">
    <div class="page-header">
      <h1 class="page-title">资源库</h1>
      <div class="header-btns">
        <el-button
          v-if="activeTab === 'background' || activeTab === 'all'"
          type="success"
          @click="openAiDialog"
        >
          <el-icon><MagicStick /></el-icon>
          AI 生成背景图
        </el-button>
        <el-button
          v-if="activeTab === 'audio' || activeTab === 'all'"
          type="warning"
          @click="openAiMusicDialog"
        >
          <el-icon><Headset /></el-icon>
          AI 生成音乐
        </el-button>
        <el-button type="primary" @click="openUploadDialog">
          <el-icon><Upload /></el-icon>
          上传资源
        </el-button>
      </div>
    </div>

    <!-- 类型 tab -->
    <el-tabs v-model="activeTab" class="asset-tabs">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane name="background">
        <template #label>
          <span><el-icon><Picture /></el-icon> 背景图</span>
        </template>
      </el-tab-pane>
      <el-tab-pane name="characterSprite">
        <template #label>
          <span><el-icon><User /></el-icon> 角色立绘</span>
        </template>
      </el-tab-pane>
      <el-tab-pane name="otherImage">
        <template #label>
          <span><el-icon><Document /></el-icon> 其他图片</span>
        </template>
      </el-tab-pane>
      <el-tab-pane name="audio">
        <template #label>
          <span><el-icon><Headset /></el-icon> 音频</span>
        </template>
      </el-tab-pane>
    </el-tabs>

    <div v-if="activeTab === 'characterSprite'" class="character-sprite-filter">
      <el-segmented
        v-model="activeCharacterKey"
        :options="characterFilterOptions"
      />
    </div>

    <!-- 资源网格 -->
    <div class="assets-grid">
      <el-card
        v-for="asset in filteredAssets"
        :key="asset.id"
        class="asset-card"
        shadow="hover"
        @click="openDetail(asset)"
      >
        <div class="asset-preview">
          <audio
            v-if="asset.assetType === 'audio' && asset.filePath"
            :src="asset.filePath"
            controls
            class="asset-audio"
            @click.stop
          />
          <el-image
            v-else-if="asset.filePath"
            :src="getAssetDisplayUrl(asset)"
            fit="contain"
            class="asset-thumb"
            :preview-src-list="[getAssetDisplayUrl(asset)]"
            preview-teleported
            @click.stop
          />
          <el-icon v-else size="48" color="#c0c4cc"><Picture /></el-icon>
        </div>

        <div class="asset-info">
          <h4 class="asset-name">{{ asset.assetName }}</h4>
          <p class="asset-key">{{ asset.assetKey }}</p>
          <el-tooltip
            v-if="asset.prompt"
            :content="asset.prompt"
            placement="top"
            :show-after="300"
          >
            <p class="asset-prompt">
              <el-icon><MagicStick /></el-icon>
              <span>{{ asset.prompt }}</span>
            </p>
          </el-tooltip>
          <div class="asset-meta">
            <el-tag :type="getTypeTag(asset.assetType)" size="small">
              {{ getTypeLabel(asset.assetType) }}
            </el-tag>
            <span v-if="asset.createdAt" class="asset-date">{{ formatDate(asset.createdAt) }}</span>
          </div>
        </div>

        <div class="asset-actions">
          <el-button
            v-if="isExpressionSheetAsset(asset)"
            type="primary"
            text
            size="small"
            :loading="splittingSheetId === asset.id"
            @click.stop="openSplitExpressionSheetDialog(asset)"
          >
            <el-icon><MagicStick /></el-icon>
            切分表情
          </el-button>
          <el-button
            v-if="asset.assetType === 'characterSprite'"
            type="primary"
            text
            size="small"
            :loading="removingBackgroundId === asset.id"
            @click.stop="handleRemoveBackground(asset)"
          >
            <el-icon><MagicStick /></el-icon>
            重新抠图
          </el-button>
          <el-button type="danger" text size="small" @click.stop="handleDelete(asset)">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </div>
      </el-card>
    </div>

    <el-empty
      v-if="!loading && filteredAssets.length === 0"
      description="该类型下暂无资源"
    />

    <!-- 资源资料卡 -->
    <el-dialog
      v-model="detailVisible"
      :show-close="true"
      width="640px"
      class="detail-dialog"
    >
      <template #header>
        <span style="font-size: 18px; font-weight: 600; color: #fff">资源资料卡</span>
      </template>
      <div v-if="detailAsset" class="detail-card" style="display: flex; flex-direction: column;">
        <!-- 图片区 -->
        <div class="detail-hero" style="width: 100%; height: 280px; background: rgba(255,255,255,0.03); border-radius: 12px; display: flex; align-items: center; justify-content: center; overflow: hidden; margin-bottom: 20px;">
          <audio
            v-if="detailAsset.assetType === 'audio' && detailAsset.filePath"
            :src="detailAsset.filePath"
            controls
            class="asset-audio"
          />
          <el-image
            v-else-if="detailAsset.filePath"
            :src="getAssetDisplayUrl(detailAsset)"
            fit="contain"
            style="max-width: 100%; max-height: 100%;"
          />
          <div v-else class="detail-hero-placeholder">
            <el-icon size="64" color="rgba(255,255,255,0.15)"><Picture /></el-icon>
            <p>暂无图片</p>
          </div>
        </div>

        <!-- 信息区 -->
        <div class="detail-body">
          <h2 class="detail-name">{{ detailAsset.assetName }}</h2>
          <span class="detail-key">{{ detailAsset.assetKey }}</span>
          <el-tag :type="getTypeTag(detailAsset.assetType)" size="small" style="margin-left: 8px">
            {{ getTypeLabel(detailAsset.assetType) }}
          </el-tag>

          <div v-if="detailAsset.prompt" class="detail-section">
            <h4 class="detail-label">生成 Prompt</h4>
            <p class="detail-prompt">{{ detailAsset.prompt }}</p>
          </div>

          <div v-if="detailAsset.filePath" class="detail-section">
            <h4 class="detail-label">文件路径</h4>
            <p class="detail-filepath">{{ detailAsset.filePath }}</p>
          </div>

          <div v-if="detailCharacter" class="detail-section">
            <h4 class="detail-label">关联角色</h4>
            <p class="detail-text">{{ detailCharacter.displayName }} ({{ detailCharacter.characterKey }})</p>
          </div>

          <div class="detail-meta">
            <span v-if="detailAsset.createdAt">创建: {{ formatDate(detailAsset.createdAt) }}</span>
          </div>
        </div>

        <!-- 底部操作 -->
        <div class="detail-actions">
          <el-button
            v-if="isExpressionSheetAsset(detailAsset)"
            type="primary"
            :loading="splittingSheetId === detailAsset?.id"
            @click="openSplitExpressionSheetDialog(detailAsset!)"
          >
            <el-icon><MagicStick /></el-icon> 切分表情
          </el-button>
          <el-button
            v-if="detailAsset.assetType === 'characterSprite'"
            type="primary"
            :loading="removingBackgroundId === detailAsset?.id"
            @click="handleRemoveBackground(detailAsset!)"
          >
            <el-icon><MagicStick /></el-icon> 重新抠图
          </el-button>
          <el-button type="danger" @click="handleDelete(detailAsset!); detailVisible = false">
            <el-icon><Delete /></el-icon> 删除资源
          </el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="splitDialogVisible" title="切分表情合集" width="760px">
      <el-form label-position="top">
        <el-form-item label="关联角色">
          <el-select v-model="splitForm.characterId" style="width: 100%">
            <el-option
              v-for="character in editorStore.characters"
              :key="character.id"
              :label="`${character.displayName} (${character.characterKey})`"
              :value="character.id!"
            />
          </el-select>
        </el-form-item>

        <div class="split-grid-settings">
          <el-form-item label="列数">
            <el-input-number v-model="splitForm.columns" :min="1" :max="5" @change="syncSplitExpressions" />
          </el-form-item>
          <el-form-item label="行数">
            <el-input-number v-model="splitForm.rows" :min="1" :max="5" @change="syncSplitExpressions" />
          </el-form-item>
          <el-form-item label="覆盖同名资源">
            <el-switch v-model="splitForm.overwrite" />
          </el-form-item>
        </div>

        <el-alert
          title="表情名会用于资源库命名，例如：苏晓晓_微笑，assetKey 会保存为 su_xiaoxiao_smile。空名称会跳过该格。"
          type="info"
          :closable="false"
          show-icon
          style="margin-bottom: 14px"
        />

        <div class="split-expression-grid" :style="{ gridTemplateColumns: `repeat(${splitForm.columns}, minmax(0, 1fr))` }">
          <div
            v-for="(_, index) in splitCellCount"
            :key="index"
            class="split-expression-cell"
          >
            <div class="split-cell-preview" :style="getSplitCellPreviewStyle(index)">
              <span class="split-cell-index">{{ index + 1 }}</span>
            </div>
            <el-select
              v-model="splitForm.expressions[index]"
              size="small"
              filterable
              clearable
              :placeholder="`第 ${index + 1} 格表情名`"
            >
              <el-option
                v-for="name in defaultExpressionNames"
                :key="name"
                :label="name"
                :value="name"
              />
            </el-select>
          </div>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="splitDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="splittingSheetId === splitForm.asset?.id" @click="handleSplitExpressionSheet">
          确认切分并保存
        </el-button>
      </template>
    </el-dialog>

    <!-- AI 生成音乐对话框 -->
    <el-dialog v-model="musicDialogVisible" title="AI 生成背景音乐" width="520px">
      <el-form
        ref="musicFormRef"
        :model="musicForm"
        :rules="musicFormRules"
        label-position="top"
      >
        <el-form-item label="音乐描述 Prompt" prop="prompt">
          <el-input
            v-model="musicForm.prompt"
            type="textarea"
            :rows="3"
            placeholder="如: 舒缓、温暖、循环感强，适合校园黄昏场景"
          />
        </el-form-item>
        <el-form-item label="歌词/结构（可选）">
          <el-input
            v-model="musicForm.lyrics"
            type="textarea"
            :rows="3"
            placeholder="纯背景音乐可留空；如果需要歌曲，可输入歌词"
          />
        </el-form-item>
        <el-form-item label="资源标识 (assetKey)" prop="assetKey">
          <el-input v-model="musicForm.assetKey" placeholder="如: bgm_school_evening" />
        </el-form-item>
        <el-form-item label="资源名称" prop="assetName">
          <el-input v-model="musicForm.assetName" placeholder="如: 校园黄昏 BGM" />
        </el-form-item>
        <el-form-item label="人声类型">
          <el-select v-model="musicForm.gender" style="width: 100%">
            <el-option label="女声" value="female" />
            <el-option label="男声" value="male" />
          </el-select>
        </el-form-item>
        <el-form-item label="输出格式">
          <el-select v-model="musicForm.format" style="width: 100%">
            <el-option label="MP3" value="mp3" />
            <el-option label="WAV" value="wav" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="musicDialogVisible = false">取消</el-button>
        <el-button type="warning" :loading="musicGenerating" @click="handleAiMusicGenerate">
          {{ musicGenerating ? '生成中，请稍候...' : '开始生成' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- AI 生成背景图对话框 -->
    <el-dialog v-model="aiDialogVisible" title="AI 生成背景图" width="520px">
      <el-form
        ref="aiFormRef"
        :model="aiForm"
        :rules="aiFormRules"
        label-position="top"
      >
        <el-form-item label="场景描述 Prompt" prop="prompt">
          <el-input
            v-model="aiForm.prompt"
            type="textarea"
            :rows="3"
            placeholder="如: 日式教室，阳光透过窗户洒落，午后氛围"
          />
        </el-form-item>
        <el-alert
          title="背景将按 Ren'Py 规格生成：1920x1080、16:9、无人物。游戏运行分辨率固定为 1280x720。"
          type="info"
          :closable="false"
          show-icon
          style="margin-bottom: 16px"
        />
        <el-form-item label="资源标识 (assetKey)" prop="assetKey">
          <el-input v-model="aiForm.assetKey" placeholder="如: bg_classroom" />
        </el-form-item>
        <el-form-item label="资源名称" prop="assetName">
          <el-input v-model="aiForm.assetName" placeholder="如: 教室背景" />
        </el-form-item>
        <el-form-item label="模型">
          <el-select v-model="aiForm.model" style="width: 100%">
            <el-option label="wan2.7-image（默认）" value="wan2.7-image" />
            <el-option label="wanx2.1-t2i-turbo（快速）" value="wanx2.1-t2i-turbo" />
            <el-option label="wanx2.1-t2i-plus（高质量）" value="wanx2.1-t2i-plus" />
          </el-select>
        </el-form-item>
        <el-form-item label="输出分辨率">
          <el-select v-model="aiForm.size" style="width: 100%">
            <el-option label="1K" value="1K" />
            <el-option label="2K（默认）" value="2K" />
          </el-select>
        </el-form-item>
        <el-form-item label="组图输出模式">
          <el-switch v-model="aiForm.enableSequential" />
          <span style="margin-left: 8px; color: #909399; font-size: 12px">启用后按顺序生成多图</span>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="aiDialogVisible = false">取消</el-button>
        <el-button type="success" :loading="aiGenerating" @click="handleAiGenerate">
          {{ aiGenerating ? '生成中，请稍候...' : '开始生成' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 上传对话框 -->
    <el-dialog v-model="uploadDialogVisible" title="上传资源" width="520px">
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-position="top"
      >
        <el-form-item label="资源标识 (assetKey)" prop="assetKey">
          <el-input v-model="form.assetKey" placeholder="如: bg_classroom, alice_normal" />
        </el-form-item>

        <el-form-item label="资源名称" prop="assetName">
          <el-input v-model="form.assetName" placeholder="如: 教室背景" />
        </el-form-item>

        <el-form-item label="资源类型" prop="assetType">
          <el-select v-model="form.assetType" style="width: 100%">
            <el-option label="背景图" value="background" />
            <el-option label="角色立绘" value="characterSprite" />
            <el-option label="其他图片" value="otherImage" />
            <el-option label="音频/音乐" value="audio" />
          </el-select>
        </el-form-item>

        <el-form-item label="文件路径 (filePath)" prop="filePath">
          <el-input v-model="form.filePath" placeholder="资源的相对/绝对路径或 URL" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  Upload,
  Picture,
  User,
  Document,
  Headset,
  Delete,
  MagicStick
} from '@element-plus/icons-vue'
import { assetApi, type Asset } from '../api/assetApi'
import { characterApi, type Character } from '../api/characterApi'
import { useEditorStore } from '../stores/editorStore'

const route = useRoute()
const editorStore = useEditorStore()

const projectId = computed(() => Number(route.params.projectId))

const loading = ref(false)
const saving = ref(false)
const aiGenerating = ref(false)
const musicGenerating = ref(false)
const splittingSheetId = ref<number | null>(null)
const removingBackgroundId = ref<number | null>(null)
const assetImageVersions = ref<Record<number, number>>({})

const detailVisible = ref(false)
const detailAsset = ref<Asset | null>(null)
const splitDialogVisible = ref(false)
const defaultExpressionNames = [
  '微笑', '憋笑', '认真', '无奈', '笑容灿烂', '疑惑',
  '脸红', '好奇', '得意', '若有所思', '惊讶', '尴尬',
  '愣住', '期待', '害羞', '神秘微笑', '意外'
]
const splitForm = reactive<{
  asset: Asset | null
  characterId: number | null
  columns: number
  rows: number
  overwrite: boolean
  expressions: string[]
}>({
  asset: null,
  characterId: null,
  columns: 3,
  rows: 2,
  overwrite: true,
  expressions: []
})

const splitCellCount = computed(() => splitForm.columns * splitForm.rows)

const detailCharacter = computed(() => {
  if (!detailAsset.value || detailAsset.value.assetType !== 'characterSprite') return null
  const key = detailAsset.value.assetKey.replace(/_normal$/, '')
  return editorStore.characters.find(c => c.characterKey === key) || null
})

function openDetail(asset: Asset) {
  detailAsset.value = asset
  detailVisible.value = true
}

const activeTab = ref<'all' | Asset['assetType']>('all')
const activeCharacterKey = ref('all')
const uploadDialogVisible = ref(false)
const aiDialogVisible = ref(false)
const musicDialogVisible = ref(false)
const formRef = ref<FormInstance>()
const aiFormRef = ref<FormInstance>()
const musicFormRef = ref<FormInstance>()

const form = reactive<Partial<Asset>>({
  projectId: 0,
  assetKey: '',
  assetName: '',
  assetType: 'background',
  filePath: ''
})

const formRules: FormRules = {
  assetKey: [{ required: true, message: '请输入资源标识', trigger: 'blur' }],
  assetName: [{ required: true, message: '请输入资源名称', trigger: 'blur' }],
  assetType: [{ required: true, message: '请选择资源类型', trigger: 'change' }]
}

const aiForm = reactive({
  prompt: '', assetKey: '', assetName: '',
  model: 'wan2.7-image', size: '2K', enableSequential: false
})
const aiFormRules: FormRules = {
  prompt: [{ required: true, message: '请输入场景描述', trigger: 'blur' }],
  assetKey: [{ required: true, message: '请输入资源标识', trigger: 'blur' }],
  assetName: [{ required: true, message: '请输入资源名称', trigger: 'blur' }]
}

const musicForm = reactive({
  prompt: '', lyrics: '', assetKey: '', assetName: '',
  model: 'music-2.6-free', gender: 'female', format: 'mp3'
})
const musicFormRules: FormRules = {
  prompt: [{ required: true, message: '请输入音乐描述', trigger: 'blur' }],
  assetKey: [{ required: true, message: '请输入资源标识', trigger: 'blur' }],
  assetName: [{ required: true, message: '请输入资源名称', trigger: 'blur' }]
}

onMounted(async () => {
  await editorStore.ensureCurrentProject(projectId.value)
  await reload()
})

async function reload() {
  loading.value = true
  try {
    const [assetsRes, charsRes] = await Promise.all([
      assetApi.getAssets(projectId.value),
      characterApi.getCharacters(projectId.value)
    ])
    editorStore.setAssets(assetsRes.data)
    editorStore.setCharacters(charsRes.data)
  } catch (e) {
    ElMessage.error('加载资源失败')
  } finally {
    loading.value = false
  }
}

const filteredAssets = computed(() => {
  if (activeTab.value === 'all') return editorStore.assets
  let assets = editorStore.assets.filter(a => a.assetType === activeTab.value)
  if (activeTab.value === 'characterSprite' && activeCharacterKey.value !== 'all') {
    assets = assets.filter(asset => spriteCharacterKey(asset) === activeCharacterKey.value)
  }
  return assets
})

const characterFilterOptions = computed(() => [
  { label: '全部角色', value: 'all' },
  ...editorStore.characters.map(character => ({
    label: character.displayName || character.characterKey,
    value: character.characterKey
  }))
])

function openAiDialog() {
  Object.assign(aiForm, {
    prompt: '', assetKey: '', assetName: '',
    model: 'wan2.7-image', size: '2K', enableSequential: false
  })
  aiDialogVisible.value = true
}

function openAiMusicDialog() {
  Object.assign(musicForm, {
    prompt: '', lyrics: '', assetKey: '', assetName: '',
    model: 'music-2.6-free', gender: 'female', format: 'mp3'
  })
  musicDialogVisible.value = true
}

async function handleAiGenerate() {
  if (!aiFormRef.value) return
  await aiFormRef.value.validate(async (valid) => {
    if (!valid) return
    aiGenerating.value = true
    try {
      const res = await assetApi.aiGenerateBackground({
        ...aiForm,
        projectId: projectId.value
      })
      editorStore.assets.push(res.data)
      ElMessage.success('背景图生成成功')
      aiDialogVisible.value = false
    } catch (e) {
      ElMessage.error('生成失败，请检查 DashScope API Key 或账号余额')
    } finally {
      aiGenerating.value = false
    }
  })
}

async function handleAiMusicGenerate() {
  if (!musicFormRef.value) return
  await musicFormRef.value.validate(async (valid) => {
    if (!valid) return
    musicGenerating.value = true
    try {
      const res = await assetApi.aiGenerateMusic({
        ...musicForm,
        projectId: projectId.value
      })
      editorStore.assets.push(res.data)
      activeTab.value = 'audio'
      ElMessage.success('音乐生成成功')
      musicDialogVisible.value = false
    } catch (e: any) {
      const responseData = e.response?.data
      const msg = responseData?.error || responseData?.message || (typeof responseData === 'string' ? responseData : '') || '生成失败，请检查音乐生成 API Key、权限或账号余额'
      ElMessage.error(msg)
    } finally {
      musicGenerating.value = false
    }
  })
}

function openUploadDialog() {
  Object.assign(form, {
    projectId: projectId.value,
    assetKey: '',
    assetName: '',
    assetType: 'background',
    filePath: ''
  })
  uploadDialogVisible.value = true
}

async function handleSave() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      const payload: Asset = {
        ...(form as Asset),
        projectId: projectId.value
      }
      const res = await assetApi.createAsset(payload)
      editorStore.assets.push(res.data)
      ElMessage.success('资源已上传')
      uploadDialogVisible.value = false
    } catch (e) {
      ElMessage.error('上传失败')
    } finally {
      saving.value = false
    }
  })
}

async function handleDelete(asset: Asset) {
  if (!asset.id) return
  try {
    await ElMessageBox.confirm(
      `确定要删除资源 "${asset.assetName}" 吗？`,
      '确认删除',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
    await assetApi.deleteAsset(asset.id)
    editorStore.setAssets(editorStore.assets.filter(a => a.id !== asset.id))
    ElMessage.success('资源已删除')
  } catch (e) {
    /* cancelled */
  }
}

async function handleRemoveBackground(asset: Asset) {
  if (!asset.id) return
  removingBackgroundId.value = asset.id
  try {
    const res = await assetApi.removeBackground(asset.id)
    editorStore.setAssets(editorStore.assets.map(item => item.id === asset.id ? res.data : item))
    if (detailAsset.value?.id === asset.id) detailAsset.value = res.data
    assetImageVersions.value = {
      ...assetImageVersions.value,
      [asset.id]: Date.now()
    }
    ElMessage.success('抠图已保存回资源库')
  } catch (e: any) {
    const msg = e.response?.data?.error || e.response?.data?.message || '抠图失败'
    ElMessage.error(msg)
  } finally {
    removingBackgroundId.value = null
  }
}

function getAssetDisplayUrl(asset: Asset) {
  if (!asset.filePath) return ''
  if (!asset.id) return asset.filePath
  const version = assetImageVersions.value[asset.id]
  if (!version) return asset.filePath
  const separator = asset.filePath.includes('?') ? '&' : '?'
  return `${asset.filePath}${separator}v=${version}`
}

function openSplitExpressionSheetDialog(asset: Asset) {
  if (!asset.id) return
  const character = findExpressionSheetCharacter(asset)
  if (!character?.id) {
    ElMessage.error('没有找到与该表情合集匹配的角色')
    return
  }

  const defaults = defaultSplitExpressions(asset)
  Object.assign(splitForm, {
    asset,
    characterId: character.id,
    columns: defaults.columns,
    rows: defaults.rows,
    overwrite: true,
    expressions: defaults.expressions
  })
  syncSplitExpressions()
  splitDialogVisible.value = true
}

async function handleSplitExpressionSheet() {
  const asset = splitForm.asset
  if (!asset?.id || !splitForm.characterId) return
  const expressions = splitForm.expressions
    .slice(0, splitCellCount.value)
    .map(value => value.trim())

  if (!expressions.some(Boolean)) {
    ElMessage.warning('请至少填写一个表情名')
    return
  }

  splittingSheetId.value = asset.id
  try {
    const res = await characterApi.splitExpressionSheet(splitForm.characterId, {
      assetId: asset.id,
      overwrite: splitForm.overwrite,
      expressions,
      columns: splitForm.columns,
      rows: splitForm.rows
    })
    const assetsRes = await assetApi.getAssets(projectId.value)
    editorStore.setAssets(assetsRes.data)
    ElMessage.success(res.data.message || `已切分并保存 ${res.data.count} 个表情`)
    splitDialogVisible.value = false
    detailVisible.value = false
    activeTab.value = 'characterSprite'
  } catch (e: any) {
    const msg = e.response?.data?.error || e.response?.data?.message || '表情合集切分失败'
    ElMessage.error(msg)
  } finally {
    splittingSheetId.value = null
  }
}

function syncSplitExpressions() {
  const count = splitCellCount.value
  while (splitForm.expressions.length < count) {
    splitForm.expressions.push(defaultExpressionNames[splitForm.expressions.length] || '')
  }
  if (splitForm.expressions.length > count) {
    splitForm.expressions.splice(count)
  }
}

function defaultSplitExpressions(asset: Asset) {
  const match = (asset.assetKey || '').match(/_expression_sheet_(\d+)_/)
  const sheetIndex = match ? Math.max(1, Number(match[1])) : 1
  const start = sheetIndex === 1 ? 0 : 9 + (sheetIndex - 2) * 4
  const expressions = defaultExpressionNames.slice(start, start + 6)
  while (expressions.length < 6) expressions.push('')
  return {
    columns: 3,
    rows: 2,
    expressions
  }
}

function getSplitCellPreviewStyle(index: number) {
  const asset = splitForm.asset
  const columns = Math.max(1, splitForm.columns)
  const rows = Math.max(1, splitForm.rows)
  const col = index % columns
  const row = Math.floor(index / columns)
  const x = columns === 1 ? 0 : (col * 100) / (columns - 1)
  const y = rows === 1 ? 0 : (row * 100) / (rows - 1)
  return {
    backgroundImage: asset?.filePath ? `url("${asset.filePath}")` : 'none',
    backgroundSize: `${columns * 100}% ${rows * 100}%`,
    backgroundPosition: `${x}% ${y}%`
  }
}

function isExpressionSheetAsset(asset: Asset | null): asset is Asset {
  if (!asset) return false
  return asset.assetType === 'otherImage' && /expression[_-]sheet/i.test(asset.assetKey || '')
}

function findExpressionSheetCharacter(asset: Asset): Character | null {
  const key = asset.assetKey || ''
  const marker = key.match(/(.+?)[_-]expression[_-]sheet/i)
  const characterKey = marker?.[1]
  if (characterKey) {
    const matched = editorStore.characters.find(c => c.characterKey === characterKey)
    if (matched) return matched
  }
  return editorStore.characters.find(c => key.startsWith(`${c.characterKey}_`)) || null
}

function spriteCharacterKey(asset: Asset): string {
  const key = asset.assetKey || ''
  const character = editorStore.characters
    .slice()
    .sort((a, b) => b.characterKey.length - a.characterKey.length)
    .find(item => key === item.characterKey || key.startsWith(`${item.characterKey}_`))
  return character?.characterKey || ''
}

function getTypeLabel(type: Asset['assetType']): string {
  const map: Record<Asset['assetType'], string> = {
    background: '背景图',
    characterSprite: '角色立绘',
    otherImage: '其他图片',
    audio: '音频'
  }
  return map[type] || type
}

function getTypeTag(type: Asset['assetType']): 'success' | 'primary' | 'info' | '' {
  const map: Record<Asset['assetType'], 'success' | 'primary' | 'info' | ''> = {
    background: 'success',
    characterSprite: 'primary',
    otherImage: 'info',
    audio: ''
  }
  return map[type] || ''
}

function formatDate(iso: string): string {
  const d = new Date(iso)
  if (isNaN(d.getTime())) return ''
  const pad = (n: number) => n.toString().padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}
</script>

<style scoped>
.asset-library-page {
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

.header-btns {
  display: flex;
  gap: 10px;
}

.asset-tabs {
  margin-bottom: 20px;
}

.asset-library-page :deep(.el-tabs__item) {
  color: rgba(255, 255, 255, 0.5);
}

.asset-library-page :deep(.el-tabs__item.is-active) {
  color: #fff;
}

.asset-library-page :deep(.el-tabs__active-bar) {
  background-color: #fff;
}

.asset-library-page :deep(.el-tabs__nav-wrap::after) {
  background-color: rgba(255, 255, 255, 0.08);
}

.character-sprite-filter {
  margin: -6px 0 18px;
  overflow-x: auto;
}

.character-sprite-filter :deep(.el-segmented) {
  max-width: 100%;
}

.assets-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}

.asset-library-page :deep(.el-card) {
  background: rgba(255, 255, 255, 0.03);
  border-color: rgba(255, 255, 255, 0.08);
}

.asset-preview {
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.04);
  border-radius: 8px;
  margin-bottom: 12px;
}

.asset-thumb {
  max-width: 100%;
  max-height: 110px;
}

.asset-audio {
  width: 92%;
}

.asset-info {
  margin-bottom: 12px;
}

.asset-name {
  margin: 0 0 4px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.asset-key {
  margin: 0 0 8px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.35);
  font-family: monospace;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.asset-prompt {
  margin: 0 0 8px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.45);
  display: flex;
  align-items: flex-start;
  gap: 4px;
  line-height: 1.4;
  max-height: 2.8em;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.asset-prompt .el-icon {
  flex-shrink: 0;
  margin-top: 2px;
  color: rgba(255, 255, 255, 0.3);
}

.asset-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
}

.asset-date {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.25);
}

.asset-actions {
  display: flex;
  justify-content: flex-end;
}

.split-grid-settings {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.split-expression-grid {
  display: grid;
  gap: 12px;
}

.split-expression-cell {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.split-cell-preview {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 8px;
  background-color: rgba(255, 255, 255, 0.04);
  background-repeat: no-repeat;
  overflow: hidden;
}

.split-cell-index {
  position: absolute;
  top: 6px;
  left: 6px;
  min-width: 20px;
  height: 20px;
  border-radius: 999px;
  background: rgba(0, 0, 0, 0.62);
  color: rgba(255, 255, 255, 0.88);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
}

.asset-card {
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.asset-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
}

/* ===== Detail Card ===== */
.detail-card {
  display: flex;
  flex-direction: column;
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

.detail-filepath {
  margin: 0;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  font-family: monospace;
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
</style>

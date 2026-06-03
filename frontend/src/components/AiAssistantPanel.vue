<template>
  <div class="ai-assistant-panel">
    <div class="ai-panel-header">
      <span class="ai-panel-title">创作助手</span>
      <el-tag size="small" type="info" effect="plain">辅助工具</el-tag>
    </div>

    <div class="ai-panel-body">
      <!-- 功能选择 -->
      <el-segmented v-model="activeMode" :options="modeOptions" size="small" block />

      <!-- 对白生成 -->
      <div v-if="activeMode === 'dialogue'" class="ai-section">
        <el-input
          v-model="dialogueHint"
          type="textarea"
          :rows="2"
          placeholder="描述你想要的对白方向，如：角色表达犹豫和不安"
          size="small"
        />
        <div class="ai-action-row">
          <el-select v-model="selectedCharacterKey" placeholder="选择角色" size="small" style="flex:1">
            <el-option
              v-for="c in characters"
              :key="c.characterKey"
              :label="c.displayName"
              :value="c.characterKey"
            />
          </el-select>
          <el-button
            type="primary"
            size="small"
            :loading="generating"
            @click="handleGenerateDialogue"
          >生成</el-button>
        </div>
      </div>

      <!-- 旁白生成 -->
      <div v-if="activeMode === 'narration'" class="ai-section">
        <el-input
          v-model="narrationHint"
          type="textarea"
          :rows="2"
          placeholder="描述场景氛围，如：夕阳下的教室，略带伤感"
          size="small"
        />
        <div class="ai-action-row">
          <el-button
            type="primary"
            size="small"
            :loading="generating"
            @click="handleGenerateNarration"
          >生成旁白</el-button>
        </div>
      </div>

      <!-- 图片提示词 -->
      <div v-if="activeMode === 'imagePrompt'" class="ai-section">
        <el-input
          v-model="imageDescription"
          type="textarea"
          :rows="2"
          placeholder="用中文描述画面内容，如：雨后的日式校园走廊，阳光穿过玻璃窗"
          size="small"
        />
        <div class="ai-action-row">
          <el-button
            type="primary"
            size="small"
            :loading="generating"
            @click="handleGenerateImagePrompt"
          >生成提示词</el-button>
        </div>
      </div>

      <!-- 结果展示 -->
      <div v-if="resultText" class="ai-result">
        <div class="ai-result-header">
          <span class="ai-result-label">生成结果</span>
          <el-button text size="small" @click="handleApply">采纳</el-button>
          <el-button text size="small" type="info" @click="resultText = ''">清除</el-button>
        </div>
        <div class="ai-result-content">{{ resultText }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { aiAssistantApi } from '../api/aiAssistantApi'
import type { Character } from '../api/characterApi'

const props = defineProps<{
  projectId: number
  nodeId: number
  characters: Character[]
}>()

const emit = defineEmits<{
  (e: 'applyDialogue', characterKey: string, text: string): void
  (e: 'applyNarration', text: string): void
  (e: 'applyImagePrompt', prompt: string): void
}>()

const modeOptions = [
  { label: '对白', value: 'dialogue' },
  { label: '旁白', value: 'narration' },
  { label: '图片提示词', value: 'imagePrompt' }
]

const activeMode = ref<'dialogue' | 'narration' | 'imagePrompt'>('dialogue')
const generating = ref(false)
const resultText = ref('')

const dialogueHint = ref('')
const narrationHint = ref('')
const imageDescription = ref('')
const selectedCharacterKey = ref('')

async function handleGenerateDialogue() {
  if (!selectedCharacterKey.value) {
    ElMessage.warning('请先选择角色')
    return
  }
  generating.value = true
  try {
    const res = await aiAssistantApi.generateDialogue(
      props.projectId, props.nodeId, selectedCharacterKey.value, dialogueHint.value
    )
    resultText.value = res.data.text
  } catch {
    ElMessage.error('生成失败，请检查网络或 API 配置')
  } finally {
    generating.value = false
  }
}

async function handleGenerateNarration() {
  generating.value = true
  try {
    const res = await aiAssistantApi.generateNarration(
      props.projectId, props.nodeId, narrationHint.value
    )
    resultText.value = res.data.text
  } catch {
    ElMessage.error('生成失败，请检查网络或 API 配置')
  } finally {
    generating.value = false
  }
}

async function handleGenerateImagePrompt() {
  if (!imageDescription.value.trim()) {
    ElMessage.warning('请输入画面描述')
    return
  }
  generating.value = true
  try {
    const res = await aiAssistantApi.generateImagePrompt(props.projectId, imageDescription.value)
    resultText.value = res.data.prompt
  } catch {
    ElMessage.error('生成失败，请检查网络或 API 配置')
  } finally {
    generating.value = false
  }
}

function handleApply() {
  if (!resultText.value) return
  if (activeMode.value === 'dialogue') {
    emit('applyDialogue', selectedCharacterKey.value, resultText.value)
  } else if (activeMode.value === 'narration') {
    emit('applyNarration', resultText.value)
  } else if (activeMode.value === 'imagePrompt') {
    emit('applyImagePrompt', resultText.value)
  }
  ElMessage.success('已采纳')
  resultText.value = ''
}
</script>

<style scoped>
.ai-assistant-panel {
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.02);
  overflow: hidden;
}

.ai-panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.ai-panel-title {
  font-size: 13px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.8);
}

.ai-panel-body {
  padding: 12px 14px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ai-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.ai-action-row {
  display: flex;
  gap: 8px;
  align-items: center;
}

.ai-result {
  border: 1px solid rgba(64, 158, 255, 0.2);
  border-radius: 6px;
  background: rgba(64, 158, 255, 0.04);
  padding: 10px;
}

.ai-result-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.ai-result-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  flex: 1;
}

.ai-result-content {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.85);
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>

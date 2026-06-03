<template>
  <div class="project-editor" v-loading="loading">
    <!-- 顶部工具栏 -->
    <div class="editor-toolbar">
      <div class="toolbar-left">
        <h2 class="project-name">
          {{ editorStore.currentProject?.name || '节点编辑器' }}
        </h2>
        <el-tag type="info" size="small">
          {{ editorStore.nodes.length }} 节点
        </el-tag>
      </div>
      <div class="toolbar-right">
        <el-button type="success" @click="showVnPlayer = true">
          <el-icon><VideoPlay /></el-icon>
          预览游戏
        </el-button>
        <el-button type="success" plain @click="handleGenerateScript">
          <el-icon><View /></el-icon>
          预览脚本
        </el-button>
        <el-button type="primary" plain @click="handleWebBuild" :loading="webBuildLoading">
          <el-icon><Monitor /></el-icon>
          在线运行
        </el-button>
        <el-button type="warning" plain @click="handleExport">
          <el-icon><Download /></el-icon>
          导出工程
        </el-button>
        <el-button type="primary" @click="showAddNodeDialog = true">
          <el-icon><Plus /></el-icon>
          添加节点
        </el-button>
      </div>
    </div>

    <!-- 节点画布 -->
    <div class="editor-canvas">
      <NodeFlowEditor
        :nodes="editorStore.nodes"
        :choices="allChoices"
        :selected-node-id="editorStore.currentNode?.id ?? null"
        :storage-key="`project-editor-flow-${projectId}`"
        @select-node="onFlowNodeSelect"
        @deselect-node="onFlowNodeDeselect"
        @add-node="showAddNodeDialog = true"
        @connect-nodes="onConnectNodes"
        @update-node-position="onUpdateNodePosition"
      />
    </div>

    <!-- 节点详情抽屉 -->
    <el-drawer
      v-model="showNodeDrawer"
      title="节点详情"
      direction="rtl"
      size="450px"
      :close-on-click-modal="false"
      :before-close="handleDrawerBeforeClose"
      class="node-detail-drawer"
    >
      <div v-if="!editorStore.currentNode" class="no-selection">
        <el-empty description="请选择一个节点" />
      </div>

      <div v-else class="drawer-inner">
        <div class="node-detail-scroll">
          <!-- 基本信息 -->
          <el-card class="detail-card" shadow="never">
            <template #header>
              <div class="card-header"><span>基本信息</span></div>
            </template>
            <el-form :model="editorStore.currentNode" label-position="top">
              <el-form-item label="节点标题">
                <el-input
                  v-model="editorStore.currentNode.title"
                  placeholder="输入节点标题"
                />
              </el-form-item>
              <el-form-item label="Label 名称">
                <el-input
                  v-model="editorStore.currentNode.labelName"
                  placeholder="renpy_label_name"
                  :disabled="editorStore.currentNode.nodeType === 'start'"
                />
              </el-form-item>
              <el-form-item label="节点类型">
                <el-select
                  v-model="editorStore.currentNode.nodeType"
                  style="width: 100%"
                >
                  <el-option
                    label="开始"
                    value="start"
                    :disabled="editorStore.currentNode.nodeType !== 'start'"
                  />
                  <el-option label="普通剧情" value="normal" />
                  <el-option label="结局" value="ending" />
                </el-select>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 内容块 -->
          <el-card class="detail-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>内容块</span>
                <el-dropdown @command="addBlock">
                  <el-button type="primary" size="small">
                    <el-icon><Plus /></el-icon>
                    添加
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="scene">
                        <el-icon><Picture /></el-icon> 场景
                      </el-dropdown-item>
                      <el-dropdown-item command="show">
                        <el-icon><User /></el-icon> 显示立绘
                      </el-dropdown-item>
                      <el-dropdown-item command="hide">
                        <el-icon><Hide /></el-icon> 隐藏立绘
                      </el-dropdown-item>
                      <el-dropdown-item command="music">
                        <el-icon><Headset /></el-icon> 背景音乐
                      </el-dropdown-item>
                      <el-dropdown-item command="say">
                        <el-icon><ChatDotRound /></el-icon> 角色对白
                      </el-dropdown-item>
                      <el-dropdown-item command="narration">
                        <el-icon><Document /></el-icon> 旁白
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </template>

            <div class="blocks-list">
              <div
                v-for="(block, index) in editorStore.currentNode.blocks"
                :key="index"
                class="block-stack"
              >
                <div
                  class="block-item-card"
                  :class="{
                    'is-dragging': draggingBlockIndex === index,
                    'is-drag-over': dragOverBlockIndex === index && draggingBlockIndex !== index
                  }"
                  :style="getBlockStyle(block.type)"
                  @dragover.prevent="onBlockDragOver(index)"
                  @dragleave="onBlockDragLeave(index)"
                  @drop.prevent="onBlockDrop(index)"
                  @dragend="onBlockDragEnd"
                >
                  <div class="block-header">
                    <button
                      class="block-drag-handle"
                      type="button"
                      draggable="true"
                      title="拖动排序"
                      @dragstart="onBlockDragStart(index, $event)"
                    >
                      <span aria-hidden="true"></span>
                    </button>
                    <span class="block-index">#{{ index + 1 }}</span>
                    <span class="block-type-label">
                      <el-icon><component :is="getBlockTypeMeta(block.type).icon" /></el-icon>
                      {{ getBlockTypeMeta(block.type).label }}
                    </span>
                    <div class="block-actions">
                      <el-button
                        type="danger"
                        text
                        size="small"
                        @click="editorStore.removeBlock(index)"
                      >
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </div>
                  </div>

                  <div class="block-content-form">
                    <template v-if="block.type === 'scene'">
                      <AssetSelector
                        v-model="block.assetKey"
                        type="background"
                        placeholder="选择背景图"
                      />
                    </template>

                    <template v-else-if="block.type === 'show'">
                      <div class="show-block-fields">
                      <CharacterSelector
                        v-model="block.characterKey"
                        placeholder="选择角色"
                      />
                      <AssetSelector
                        v-model="block.assetKey"
                        type="characterSprite"
                        :character-key="block.characterKey"
                        placeholder="选择立绘"
                      />
                      <div class="show-control-row">
                        <span class="show-control-label">位置</span>
                        <el-radio-group v-model="block.position" size="small">
                          <el-radio-button value="left">左</el-radio-button>
                          <el-radio-button value="center">中</el-radio-button>
                          <el-radio-button value="right">右</el-radio-button>
                        </el-radio-group>
                      </div>
                      <div class="show-control-row">
                        <span class="show-control-label">大小</span>
                        <el-radio-group
                          :model-value="block.spriteSize || 'medium'"
                          size="small"
                          @update:model-value="setBlockSpriteSize(block, $event)"
                        >
                          <el-radio-button value="small">小</el-radio-button>
                          <el-radio-button value="medium">中</el-radio-button>
                          <el-radio-button value="large">大</el-radio-button>
                        </el-radio-group>
                      </div>
                    </div>
                  </template>

                  <template v-else-if="block.type === 'hide'">
                    <CharacterSelector
                      v-model="block.characterKey"
                      placeholder="选择要隐藏的角色"
                    />
                  </template>

                  <template v-else-if="block.type === 'music'">
                    <div class="music-block-fields">
                      <el-radio-group v-model="block.musicAction" size="small">
                        <el-radio-button value="play">播放/切换</el-radio-button>
                        <el-radio-button value="stop">停止</el-radio-button>
                      </el-radio-group>
                      <AssetSelector
                        v-if="block.musicAction !== 'stop'"
                        v-model="block.assetKey"
                        type="audio"
                        placeholder="选择背景音乐"
                      />
                      <el-button
                        v-if="block.musicAction !== 'stop'"
                        size="small"
                        :disabled="!block.assetKey"
                        @click="playAudio(getAssetFilePath(block.assetKey))"
                      >
                        <el-icon><VideoPlay /></el-icon>
                        试听
                      </el-button>
                    </div>
                  </template>

                  <template v-else-if="block.type === 'say'">
                    <CharacterSelector
                      v-model="block.characterKey"
                      placeholder="说话角色"
                    />
                    <el-input
                      v-model="block.text"
                      type="textarea"
                      :rows="3"
                      placeholder="输入对白内容..."
                      style="margin-top: 8px"
                    />
                    <div class="voice-actions">
                      <div v-if="block.voiceFilePath" class="voice-status-line">
                        <el-tag type="success" size="small">已生成语音</el-tag>
                        <span class="voice-file-name">{{ getVoiceFileLabel(block) }}</span>
                      </div>
                      <el-button
                        type="warning"
                        plain
                        size="small"
                        :loading="generatingVoiceBlock === index"
                        :disabled="!block.characterKey || !block.text"
                        @click="generateBlockVoice(index)"
                      >
                        <el-icon><Microphone /></el-icon>
                        {{ block.voiceFilePath ? '重新生成语音' : '生成语音' }}
                      </el-button>
                      <el-button
                        size="small"
                        :disabled="!block.voiceFilePath"
                        @click="playAudio(block.voiceFilePath)"
                      >
                        <el-icon><VideoPlay /></el-icon>
                        播放
                      </el-button>
                    </div>
                  </template>

                  <template v-else-if="block.type === 'narration'">
                    <el-input
                      v-model="block.text"
                      type="textarea"
                      :rows="3"
                      placeholder="输入旁白内容..."
                    />
                    <div class="voice-actions">
                      <div v-if="block.voiceFilePath" class="voice-status-line">
                        <el-tag type="success" size="small">已生成语音</el-tag>
                        <span class="voice-file-name">{{ getVoiceFileLabel(block) }}</span>
                      </div>
                      <el-button
                        type="warning"
                        plain
                        size="small"
                        :loading="generatingVoiceBlock === index"
                        :disabled="!block.text"
                        @click="generateBlockVoice(index)"
                      >
                        <el-icon><Microphone /></el-icon>
                        {{ block.voiceFilePath ? '重新生成旁白语音' : '生成旁白语音' }}
                      </el-button>
                      <el-button
                        size="small"
                        :disabled="!block.voiceFilePath"
                        @click="playAudio(block.voiceFilePath)"
                      >
                        <el-icon><VideoPlay /></el-icon>
                        播放
                      </el-button>
                    </div>
                  </template>
                  </div>
                </div>

                <div class="block-insert-zone">
                  <div class="block-insert-line"></div>
                  <el-dropdown
                    trigger="click"
                    @command="insertBlockAfter(index, $event)"
                  >
                    <button class="block-insert-button" type="button" title="在此处添加内容块">
                      <el-icon><Plus /></el-icon>
                    </button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item command="scene">
                          <el-icon><Picture /></el-icon> 场景
                        </el-dropdown-item>
                        <el-dropdown-item command="show">
                          <el-icon><User /></el-icon> 显示立绘
                        </el-dropdown-item>
                        <el-dropdown-item command="hide">
                          <el-icon><Hide /></el-icon> 隐藏立绘
                        </el-dropdown-item>
                        <el-dropdown-item command="music">
                          <el-icon><Headset /></el-icon> 背景音乐
                        </el-dropdown-item>
                        <el-dropdown-item command="say">
                          <el-icon><ChatDotRound /></el-icon> 角色对白
                        </el-dropdown-item>
                        <el-dropdown-item command="narration">
                          <el-icon><Document /></el-icon> 旁白
                        </el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </div>
              </div>

              <el-empty
                v-if="editorStore.currentNode.blocks.length === 0"
                description="暂无内容块"
                :image-size="60"
              />

              <div
                v-if="editorStore.currentNode.blocks.length > 0"
                class="blocks-add-bottom"
              >
                <el-dropdown @command="addBlock">
                  <el-button type="primary" plain size="small" style="width: 100%">
                    <el-icon><Plus /></el-icon>
                    添加内容块
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="scene">
                        <el-icon><Picture /></el-icon> 场景
                      </el-dropdown-item>
                      <el-dropdown-item command="show">
                        <el-icon><User /></el-icon> 显示立绘
                      </el-dropdown-item>
                      <el-dropdown-item command="hide">
                        <el-icon><Hide /></el-icon> 隐藏立绘
                      </el-dropdown-item>
                      <el-dropdown-item command="music">
                        <el-icon><Headset /></el-icon> 背景音乐
                      </el-dropdown-item>
                      <el-dropdown-item command="say">
                        <el-icon><ChatDotRound /></el-icon> 角色对白
                      </el-dropdown-item>
                      <el-dropdown-item command="narration">
                        <el-icon><Document /></el-icon> 旁白
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </el-card>

          <!-- 节点摘要 -->
          <el-card class="detail-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>节点摘要</span>
              </div>
            </template>
            <el-input
              v-model="editorStore.currentNode.summary"
              type="textarea"
              :rows="2"
              placeholder="一句话概括本节点剧情（保存时可选 AI 自动生成）"
            />
          </el-card>

          <!-- 分支选项 -->
          <el-card class="detail-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>分支选项</span>
                <el-button
                  type="primary"
                  size="small"
                  @click="openAddChoiceDialog()"
                >
                  <el-icon><Plus /></el-icon>
                  添加分支
                </el-button>
              </div>
            </template>

            <div v-if="editorChoices.length === 0" class="empty-branches">
              <el-empty description="暂无分支选项" :image-size="60" />
            </div>

            <div v-else class="branches-list">
              <div
                v-for="(choice, index) in editorChoices"
                :key="choice.id"
                class="branch-item"
              >
                <div class="branch-header">
                  <div class="branch-order">{{ index + 1 }}</div>
                  <div class="branch-actions">
                    <el-button
                      type="danger"
                      text
                      size="small"
                      @click="handleDeleteChoice(choice.id!)"
                    >
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                </div>
                <div class="branch-form">
                  <el-input
                    v-model="choice.choiceText"
                    placeholder="选项文本（留空表示顺承跳转）"
                    size="small"
                  />
                  <el-select
                    v-model="choice.targetNodeId"
                    placeholder="选择目标节点"
                    size="small"
                    style="margin-top: 6px"
                  >
                    <el-option
                      v-for="n in editorStore.nodes.filter(nn => nn.id !== editorStore.currentNode?.id)"
                      :key="n.id"
                      :label="n.title"
                      :value="n.id!"
                    >
                      <div class="branch-target-option">
                        <el-tag :type="getNodeTag(n.nodeType)" size="small">
                          {{ getNodeTypeLabel(n.nodeType) }}
                        </el-tag>
                        <span>{{ n.title }}</span>
                      </div>
                    </el-option>
                  </el-select>
                </div>
              </div>
            </div>
          </el-card>

          <!-- AI 创作助手 -->
          <el-card class="detail-card" shadow="never">
            <template #header>
              <div class="card-header"><span>创作助手</span></div>
            </template>
            <AiAssistantPanel
              :project-id="projectId"
              :node-id="editorStore.currentNode.id!"
              :characters="editorStore.characters"
              @apply-dialogue="onApplyDialogue"
              @apply-narration="onApplyNarration"
              @apply-image-prompt="onApplyImagePrompt"
            />
          </el-card>
        </div>

        <!-- 底部操作栏 -->
        <div class="panel-actions">
          <el-tooltip
            :content="deleteBlockedReason"
            placement="top"
            :disabled="canDeleteNode"
          >
            <span>
              <el-button
                type="danger"
                plain
                size="large"
                :disabled="!canDeleteNode"
                @click="confirmDeleteNode"
              >
                <el-icon><Delete /></el-icon>
                删除节点
              </el-button>
            </span>
          </el-tooltip>
          <div class="panel-actions-right">
            <el-button type="primary" size="large" @click="handleSave">
              <el-icon><Check /></el-icon>
              保存修改
            </el-button>
            <el-button size="large" @click="showNodeDrawer = false">取消</el-button>
          </div>
        </div>
      </div>
    </el-drawer>

    <!-- 新增节点对话框 -->
    <el-dialog v-model="showAddNodeDialog" title="新增节点" width="500px">
      <el-form :model="newNode" label-position="top">
        <el-form-item label="节点标题" required>
          <el-input v-model="newNode.title" placeholder="输入节点标题" />
        </el-form-item>
        <el-form-item label="Label" required>
          <el-input v-model="newNode.labelName" placeholder="renpy_label" />
        </el-form-item>
        <el-form-item label="节点类型" required>
          <el-select v-model="newNode.nodeType" style="width: 100%">
            <el-option label="开始" value="start" />
            <el-option label="普通剧情" value="normal" />
            <el-option label="结局" value="ending" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddNodeDialog = false">取消</el-button>
        <el-button type="primary" @click="addNode">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新增分支对话框 -->
    <el-dialog v-model="showAddChoiceDialog" :title="choiceDialogTitle" width="500px">
      <el-form :model="newChoice" label-position="top">
        <el-form-item label="分支文本" :required="choiceTextRequired">
          <el-input v-model="newChoice.choiceText" :placeholder="choiceTextPlaceholder" />
        </el-form-item>
        <el-form-item label="目标节点" required>
          <el-select v-model="newChoice.targetNodeId" style="width: 100%">
            <el-option
              v-for="node in availableChoiceTargets"
              :key="node.id"
              :label="node.title"
              :value="node.id!"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddChoiceDialog = false">取消</el-button>
        <el-button type="primary" @click="addChoice">确定</el-button>
      </template>
    </el-dialog>

    <!-- 脚本预览对话框 -->
    <el-dialog v-model="showScriptDialog" title="生成的 script.rpy" width="700px">
      <el-input v-model="generatedScript" type="textarea" :rows="20" readonly />
    </el-dialog>

    <!-- VN 游戏预览播放器 -->
    <VnPlayer
      v-model="showVnPlayer"
      :nodes="editorStore.nodes"
      :choices="allChoices"
      :assets="editorStore.assets"
      :characters="editorStore.characters"
    />

    <!-- Ren'Py Web Build 预览对话框 -->
    <el-dialog
      v-model="showRenpyPreview"
      title="Ren'Py 在线运行"
      :fullscreen="true"
      class="renpy-preview-dialog"
      destroy-on-close
    >
      <div v-if="webBuildStatus === 'QUEUED' || webBuildStatus === 'BUILDING'" class="renpy-build-loading">
        <div class="build-orbit" aria-hidden="true">
          <span class="orbit-ring ring-one"></span>
          <span class="orbit-ring ring-two"></span>
          <span class="orbit-core"></span>
        </div>
        <div class="build-copy">
          <div class="build-title">正在构建 Ren'Py Web 版本</div>
          <div class="build-status-text">{{ webBuildMessage }}</div>
        </div>
        <div class="build-progress-wrap">
          <div class="build-progress-track">
            <div class="build-progress-fill" :style="{ width: webBuildProgress + '%' }"></div>
            <div class="build-progress-shine"></div>
          </div>
          <span class="build-progress-value">{{ webBuildProgress }}%</span>
        </div>
        <div class="build-steps">
          <div
            v-for="step in buildSteps"
            :key="step.threshold"
            class="build-step"
            :class="{ active: webBuildProgress >= step.threshold, current: currentBuildStep.threshold === step.threshold }"
          >
            <span class="build-step-dot"></span>
            <span>{{ step.label }}</span>
          </div>
        </div>
      </div>
      <div v-else-if="webBuildStatus === 'FAILED'" class="renpy-build-error">
        <el-result icon="error" title="构建失败" :sub-title="webBuildMessage">
          <template #extra>
            <el-button type="primary" @click="handleWebBuild">重试</el-button>
            <el-button @click="showRenpyPreview = false">关闭</el-button>
          </template>
        </el-result>
      </div>
      <iframe
        v-else-if="webBuildStatus === 'SUCCESS' && renpyPreviewUrl"
        :src="renpyPreviewUrl"
        class="renpy-iframe"
        frameborder="0"
        allowfullscreen
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import VnPlayer from '../components/VnPlayer.vue'
import {
  View,
  VideoPlay,
  Download,
  Plus,
  Picture,
  User,
  Hide,
  ChatDotRound,
  Document,
  Delete,
  Check,
  Monitor,
  Microphone,
  Headset
} from '@element-plus/icons-vue'
import NodeFlowEditor from '../components/NodeFlowEditor.vue'
import AiAssistantPanel from '../components/AiAssistantPanel.vue'
import AssetSelector from '../components/common/AssetSelector.vue'
import CharacterSelector from '../components/common/CharacterSelector.vue'
import { useEditorStore } from '../stores/editorStore'
import { characterApi } from '../api/characterApi'
import { assetApi } from '../api/assetApi'
import { nodeApi, type Node, type ContentBlock } from '../api/nodeApi'
import { choiceApi, type Choice } from '../api/choiceApi'
import { exportApi, webBuildApi, type BuildInfo } from '../api/aiApi'
import { aiAssistantApi } from '../api/aiAssistantApi'

const route = useRoute()
const editorStore = useEditorStore()

const projectId = computed(() => Number(route.params.projectId))

const loading = ref(false)
const showNodeDrawer = ref(false)
const showAddNodeDialog = ref(false)
const showAddChoiceDialog = ref(false)
const showScriptDialog = ref(false)
const showVnPlayer = ref(false)

const allChoices = ref<Choice[]>([])
const generatedScript = ref('')

const showRenpyPreview = ref(false)
const webBuildLoading = ref(false)
const webBuildStatus = ref<BuildInfo['status'] | ''>('')
const webBuildMessage = ref('')
const webBuildProgress = ref(0)
const renpyPreviewUrl = ref('')
let buildPollTimer: ReturnType<typeof setInterval> | null = null
const generatingVoiceBlock = ref<number | null>(null)
const draggingBlockIndex = ref<number | null>(null)
const dragOverBlockIndex = ref<number | null>(null)
let previewAudio: HTMLAudioElement | null = null
const nodePositionSaveTimers = new Map<number, ReturnType<typeof setTimeout>>()

const buildSteps = [
  { threshold: 10, label: '保存剧情节点' },
  { threshold: 25, label: '生成 Ren\'Py 脚本' },
  { threshold: 45, label: '打包素材与 GUI' },
  { threshold: 70, label: '调用 SDK 构建 Web' },
  { threshold: 95, label: '准备在线运行' }
]

const currentBuildStep = computed(() =>
  [...buildSteps].reverse().find(step => webBuildProgress.value >= step.threshold) ?? buildSteps[0]
)

const newNode = reactive<Partial<Node>>({
  projectId: 0,
  title: '',
  labelName: '',
  nodeType: 'normal',
  blocks: []
})

const newChoice = reactive<Partial<Choice>>({
  projectId: 0,
  sourceNodeId: 0,
  targetNodeId: null,
  choiceText: ''
})

const choiceTextRequired = computed(() => {
  const sourceNodeId = Number(newChoice.sourceNodeId)
  return sourceNodeId > 0 && getOutgoingChoices(sourceNodeId).length > 0
})

const choiceDialogTitle = computed(() =>
  choiceTextRequired.value ? '添加选择分支' : '添加顺承关系'
)

const choiceTextPlaceholder = computed(() =>
  choiceTextRequired.value ? '请输入玩家可见的选择文本' : '可留空，表示剧情顺承跳转'
)

const availableChoiceTargets = computed(() => {
  const sourceNodeId = Number(newChoice.sourceNodeId || editorStore.currentNode?.id || 0)
  const currentTargetId = newChoice.targetNodeId
  return editorStore.nodes.filter(node => {
    if (node.id === sourceNodeId) return false
    return node.id === currentTargetId || !hasExistingConnection(sourceNodeId, node.id!)
  })
})

const blockTypeMeta: Record<ContentBlock['type'], {
  label: string
  color: string
  soft: string
  icon: typeof Picture
}> = {
  scene: {
    label: '场景',
    color: '#2dd4bf',
    soft: 'rgba(45, 212, 191, 0.1)',
    icon: Picture
  },
  show: {
    label: '显示立绘',
    color: '#a78bfa',
    soft: 'rgba(167, 139, 250, 0.1)',
    icon: User
  },
  hide: {
    label: '隐藏立绘',
    color: '#94a3b8',
    soft: 'rgba(148, 163, 184, 0.1)',
    icon: Hide
  },
  music: {
    label: '背景音乐',
    color: '#38bdf8',
    soft: 'rgba(56, 189, 248, 0.1)',
    icon: Headset
  },
  say: {
    label: '角色对白',
    color: '#fb7185',
    soft: 'rgba(251, 113, 133, 0.1)',
    icon: ChatDotRound
  },
  narration: {
    label: '旁白',
    color: '#fbbf24',
    soft: 'rgba(251, 191, 36, 0.1)',
    icon: Document
  }
}

const editorChoices = computed(() => {
  if (!editorStore.currentNode) return []
  return allChoices.value.filter(
    c => c.sourceNodeId === editorStore.currentNode?.id
  )
})

const canDeleteNode = computed(() => {
  if (!editorStore.currentNode) return false
  if (editorStore.currentNode.nodeType === 'start') return false
  return (
    allChoices.value.filter(
      c => c.targetNodeId === editorStore.currentNode!.id
    ).length === 0
  )
})

const deleteBlockedReason = computed(() => {
  if (!editorStore.currentNode) return '删除当前节点'
  if (editorStore.currentNode.nodeType === 'start') return '不能删除起始节点'
  const incoming = allChoices.value.filter(
    c => c.targetNodeId === editorStore.currentNode!.id
  )
  if (incoming.length > 0) {
    return `有 ${incoming.length} 条分支指向该节点，请先删除或修改相关分支`
  }
  return '删除当前节点'
})

onMounted(async () => {
  loading.value = true
  try {
    await editorStore.ensureCurrentProject(projectId.value)
    const [charsRes, assetsRes, nodesRes] = await Promise.all([
      characterApi.getCharacters(projectId.value),
      assetApi.getAssets(projectId.value),
      nodeApi.getNodes(projectId.value)
    ])
    editorStore.setCharacters(charsRes.data)
    editorStore.setAssets(assetsRes.data)
    editorStore.setNodes(nodesRes.data)
    await loadAllChoices()
  } catch (e) {
    ElMessage.error('加载项目数据失败')
  } finally {
    loading.value = false
  }
})

async function loadAllChoices() {
  const promises = editorStore.nodes.map(n =>
    choiceApi.getChoices(n.id!).catch(() => ({ data: [] as Choice[] }))
  )
  const results = await Promise.all(promises)
  allChoices.value = results.flatMap(r => r.data)
  editorStore.setChoices(allChoices.value)
}

function onFlowNodeSelect(node: Node) {
  editorStore.setCurrentNode(node)
  showNodeDrawer.value = true
}

function onFlowNodeDeselect() {
  if (editorStore.currentNode) {
    nodeApi.updateNode(editorStore.currentNode.id!, editorStore.currentNode)
  }
  editorStore.setCurrentNode(null)
  showNodeDrawer.value = false
}

function handleDrawerBeforeClose(done: () => void) {
  if (editorStore.currentNode) {
    nodeApi
      .updateNode(editorStore.currentNode.id!, editorStore.currentNode)
      .then(() => ElMessage.success('已自动保存'))
      .catch(() => ElMessage.error('保存失败'))
      .finally(() => done())
  } else {
    done()
  }
}

function onUpdateNodePosition(nodeId: number, x: number, y: number) {
  const node = editorStore.nodes.find(n => n.id === nodeId)
  if (node) {
    node.positionX = x
    node.positionY = y
    scheduleNodePositionSave(node)
  }
}

function scheduleNodePositionSave(node: Node) {
  if (!node.id) return

  const existingTimer = nodePositionSaveTimers.get(node.id)
  if (existingTimer) clearTimeout(existingTimer)

  const timer = setTimeout(() => {
    nodePositionSaveTimers.delete(node.id!)
    nodeApi.updateNode(node.id!, node).catch(() => {
      ElMessage.error('节点位置保存失败')
    })
  }, 300)

  nodePositionSaveTimers.set(node.id, timer)
}

function flushNodePositionSaves() {
  const pendingNodeIds = [...nodePositionSaveTimers.keys()]
  pendingNodeIds.forEach(nodeId => {
    const timer = nodePositionSaveTimers.get(nodeId)
    if (timer) clearTimeout(timer)
    nodePositionSaveTimers.delete(nodeId)

    const node = editorStore.nodes.find(n => n.id === nodeId)
    if (node?.id) {
      nodeApi.updateNode(node.id, node).catch(() => {
        ElMessage.error('节点位置保存失败')
      })
    }
  })
}

async function onConnectNodes(sourceNodeId: number, targetNodeId: number) {
  if (sourceNodeId === targetNodeId) {
    ElMessage.warning('不能连接到自身节点')
    return
  }
  const sourceNode = editorStore.nodes.find(n => n.id === sourceNodeId)
  const targetNode = editorStore.nodes.find(n => n.id === targetNodeId)
  if (!sourceNode || !targetNode) {
    ElMessage.warning('连接的节点不存在')
    return
  }
  if (hasExistingConnection(sourceNodeId, targetNodeId)) {
    ElMessage.warning('该连接已存在')
    return
  }

  if (getOutgoingChoices(sourceNodeId).length === 0) {
    try {
      await createChoice({
        projectId: projectId.value,
        sourceNodeId,
        targetNodeId,
        choiceText: ''
      }, '顺承关系已创建')
    } catch {
      ElMessage.error('连接创建失败')
    }
    return
  }

  openAddChoiceDialog(sourceNodeId, targetNodeId)
}

function addBlock(type: ContentBlock['type']) {
  const block = createBlock(type)
  editorStore.addBlock(block)
}

function insertBlockAfter(index: number, command: string | number | object) {
  if (!editorStore.currentNode) return
  const type = command as ContentBlock['type']
  editorStore.currentNode.blocks.splice(index + 1, 0, createBlock(type))
}

function createBlock(type: ContentBlock['type']): ContentBlock {
  if (type === 'music') {
    return { type, musicAction: 'play' }
  }
  if (type === 'show') {
    return { type, position: 'center', spriteSize: 'medium' }
  }
  return { type }
}

function setBlockSpriteSize(block: ContentBlock, value: string | number | boolean | undefined) {
  block.spriteSize = value === 'small' || value === 'large' ? value : 'medium'
}

function onBlockDragStart(index: number, event: DragEvent) {
  draggingBlockIndex.value = index
  dragOverBlockIndex.value = index
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'move'
    event.dataTransfer.setData('text/plain', String(index))
  }
}

function onBlockDragOver(index: number) {
  if (draggingBlockIndex.value === null) return
  dragOverBlockIndex.value = index
}

function onBlockDragLeave(index: number) {
  if (dragOverBlockIndex.value === index) {
    dragOverBlockIndex.value = null
  }
}

function onBlockDrop(targetIndex: number) {
  const sourceIndex = draggingBlockIndex.value
  const blocks = editorStore.currentNode?.blocks
  if (sourceIndex === null || !blocks || sourceIndex === targetIndex) {
    onBlockDragEnd()
    return
  }

  const [movedBlock] = blocks.splice(sourceIndex, 1)
  blocks.splice(targetIndex, 0, movedBlock)
  onBlockDragEnd()
}

function onBlockDragEnd() {
  draggingBlockIndex.value = null
  dragOverBlockIndex.value = null
}

async function generateBlockVoice(index: number) {
  if (!editorStore.currentNode?.id) return
  generatingVoiceBlock.value = index
  try {
    await nodeApi.updateNode(editorStore.currentNode.id, editorStore.currentNode)
    const res = await nodeApi.generateBlockVoice(editorStore.currentNode.id, index)
    editorStore.setCurrentNode(res.data)
    const nodeIndex = editorStore.nodes.findIndex(n => n.id === res.data.id)
    if (nodeIndex >= 0) editorStore.nodes[nodeIndex] = res.data
    const assetsRes = await assetApi.getAssets(projectId.value)
    editorStore.setAssets(assetsRes.data)
    ElMessage.success('语音已生成并插入当前内容块')
    const audioUrl = res.data.blocks[index]?.voiceFilePath
    if (audioUrl) playAudio(audioUrl)
  } catch (e: any) {
    const msg = e.response?.data?.error || e.response?.data?.message || '语音生成失败'
    ElMessage.error(msg)
  } finally {
    generatingVoiceBlock.value = null
  }
}

function playAudio(url?: string) {
  if (!url) return
  previewAudio?.pause()
  previewAudio = new Audio(url)
  previewAudio.play().catch(() => ElMessage.warning('音频播放失败'))
}

function getVoiceFileLabel(block: ContentBlock): string {
  if (block.voiceAssetKey) return block.voiceAssetKey
  if (!block.voiceFilePath) return ''
  return block.voiceFilePath.split('/').pop() || block.voiceFilePath
}

function getAssetFilePath(assetKey?: string): string {
  if (!assetKey) return ''
  return editorStore.assets.find(asset => asset.assetKey === assetKey)?.filePath || ''
}

function getBlockTypeMeta(type: ContentBlock['type']) {
  return blockTypeMeta[type] ?? blockTypeMeta.narration
}

function getBlockStyle(type: ContentBlock['type']) {
  const meta = getBlockTypeMeta(type)
  return {
    '--block-color': meta.color,
    '--block-soft': meta.soft
  }
}

function getNodeTypeLabel(type: Node['nodeType']): string {
  return type === 'start' ? '开始' : type === 'ending' ? '结局' : '剧情'
}

function getNodeTag(type: Node['nodeType']): 'success' | 'warning' | 'primary' {
  return type === 'start' ? 'success' : type === 'ending' ? 'warning' : 'primary'
}

async function confirmDeleteNode() {
  if (!editorStore.currentNode || !canDeleteNode.value) return
  try {
    await ElMessageBox.confirm(
      `确定删除节点「${editorStore.currentNode.title}」吗？`,
      '删除节点',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
    await nodeApi.deleteNode(editorStore.currentNode.id!)
    editorStore.setNodes(
      editorStore.nodes.filter(n => n.id !== editorStore.currentNode!.id)
    )
    showNodeDrawer.value = false
    editorStore.setCurrentNode(null)
    ElMessage.success('节点已删除')
  } catch {
    /* cancelled */
  }
}

async function handleSave() {
  if (!editorStore.currentNode) return
  const node = editorStore.currentNode

  // 如果摘要为空，提示用户是否手动填写
  if (!node.summary || node.summary.trim() === '') {
    try {
      await ElMessageBox.confirm(
        '当前节点尚无摘要，是否手动填写？点击「取消」将由 AI 自动生成。',
        '节点摘要',
        { confirmButtonText: '我来写', cancelButtonText: 'AI 生成', distinguishCancelAndClose: true }
      )
      // 用户选择手动写 → 不自动保存，让用户回去填
      ElMessage.info('请在「节点摘要」栏填写后再次保存')
      return
    } catch (action) {
      if (action === 'cancel') {
        // AI 自动生成摘要
        try {
          ElMessage.info('正在生成摘要...')
          const res = await aiAssistantApi.generateSummary(node.id!)
          node.summary = res.data.summary
        } catch {
          ElMessage.warning('AI 摘要生成失败，将直接保存')
        }
      }
      // close 动作 → 不填摘要直接保存
    }
  }

  try {
    await nodeApi.updateNode(node.id!, node)
    await saveEditorChoices()
    ElMessage.success('保存成功')
  } catch {
    ElMessage.error('保存失败')
  }
}

function onApplyDialogue(characterKey: string, text: string) {
  if (!editorStore.currentNode) return
  editorStore.addBlock({ type: 'say', characterKey, text })
}

function onApplyNarration(text: string) {
  if (!editorStore.currentNode) return
  editorStore.addBlock({ type: 'narration', text })
}

function onApplyImagePrompt(prompt: string) {
  // 将生成的提示词复制到剪贴板供用户使用
  navigator.clipboard.writeText(prompt).then(() => {
    ElMessage.success('提示词已复制到剪贴板')
  }).catch(() => {
    ElMessage.info('提示词：' + prompt)
  })
}

function addNode() {
  if (!newNode.title || !newNode.labelName) {
    ElMessage.warning('请填写必填项')
    return
  }
  const payload: Node = {
    ...(newNode as Node),
    projectId: projectId.value,
    blocks: []
  }
  nodeApi.createNode(payload).then(res => {
    editorStore.nodes.push(res.data)
    showAddNodeDialog.value = false
    Object.assign(newNode, { title: '', labelName: '', nodeType: 'normal' })
    ElMessage.success('节点添加成功')
  })
}

function openAddChoiceDialog(sourceNodeId = editorStore.currentNode?.id ?? 0, targetNodeId: number | null = null) {
  Object.assign(newChoice, {
    projectId: projectId.value,
    sourceNodeId,
    targetNodeId,
    choiceText: ''
  })
  showAddChoiceDialog.value = true
}

function addChoice() {
  const sourceNodeId = Number(newChoice.sourceNodeId)
  if (!sourceNodeId) {
    ElMessage.warning('请选择源节点')
    return
  }
  const targetNodeId = newChoice.targetNodeId
  if (targetNodeId == null) {
    ElMessage.warning('请选择目标节点')
    return
  }
  if (hasExistingConnection(sourceNodeId, targetNodeId)) {
    ElMessage.warning('该连接已存在')
    return
  }
  if (choiceTextRequired.value && !normalizeChoiceText(newChoice.choiceText)) {
    ElMessage.warning('该节点已有后续，请填写选择文本')
    return
  }
  createChoice({
    ...(newChoice as Choice),
    projectId: projectId.value,
    sourceNodeId,
    targetNodeId,
    choiceText: normalizeChoiceText(newChoice.choiceText)
  }).then(() => {
    showAddChoiceDialog.value = false
  }).catch(() => {
    ElMessage.error('分支添加失败')
  })
}

async function createChoice(payload: Choice, successMessage = '分支添加成功') {
  const res = await choiceApi.createChoice(payload)
  allChoices.value.push(res.data)
  editorStore.setChoices(allChoices.value)
  ElMessage.success(successMessage)
}

async function saveEditorChoices() {
  if (!editorStore.currentNode) return
  const choicesToSave = editorChoices.value.filter(choice => choice.id != null)
  await Promise.all(
    choicesToSave.map(choice =>
      choiceApi.updateChoice(choice.id!, {
        ...choice,
        projectId: projectId.value,
        sourceNodeId: editorStore.currentNode!.id!,
        choiceText: normalizeChoiceText(choice.choiceText)
      })
    )
  )
  allChoices.value = allChoices.value.map(choice => ({
    ...choice,
    choiceText: normalizeChoiceText(choice.choiceText)
  }))
  editorStore.setChoices(allChoices.value)
}

function normalizeChoiceText(value?: string | null): string {
  return (value ?? '').trim()
}

function getOutgoingChoices(sourceNodeId: number): Choice[] {
  return allChoices.value.filter(choice => choice.sourceNodeId === sourceNodeId)
}

function hasExistingConnection(sourceNodeId: number, targetNodeId: number): boolean {
  return allChoices.value.some(
    choice => choice.sourceNodeId === sourceNodeId && choice.targetNodeId === targetNodeId
  )
}

async function handleDeleteChoice(choiceId: number) {
  try {
    await choiceApi.deleteChoice(choiceId)
    allChoices.value = allChoices.value.filter(c => c.id !== choiceId)
    editorStore.setChoices(allChoices.value)
    ElMessage.success('分支已删除')
  } catch {
    ElMessage.error('删除失败')
  }
}

async function handleGenerateScript() {
  try {
    if (editorStore.currentNode?.id) {
      await nodeApi.updateNode(editorStore.currentNode.id, editorStore.currentNode)
    }
    const res = await exportApi.generateScript(projectId.value)
    generatedScript.value = res.data.script || buildScriptLocally()
    showScriptDialog.value = true
  } catch {
    // 后端接口不可用时，退化为本地拼装
    generatedScript.value = buildScriptLocally()
    showScriptDialog.value = true
  }
}

function buildScriptLocally(): string {
  let script = '# Generated Ren\'Py Script\n\n'
  script += buildMusicHelpers()
  script += buildCharacterDefinitions()
  for (const node of editorStore.nodes) {
    script += `label ${node.labelName}:\n`
    for (const block of node.blocks) {
      switch (block.type) {
        case 'scene':
          script += `    scene ${block.assetKey ?? ''}${
            block.transition ? ' with ' + block.transition : ''
          }\n`
          break
        case 'show':
          script += `    show ${block.assetKey ?? ''}${
            getPortraitTransform(block.position, block.spriteSize) ? ' at ' + getPortraitTransform(block.position, block.spriteSize) : ''
          }\n`
          break
        case 'hide':
          script += `    hide ${block.characterKey ?? block.assetKey ?? ''}\n`
          break
        case 'music':
          if (block.musicAction === 'stop') {
            script += '    $ ai_stop_music()\n'
          } else if (getRenpyAudioPath(block.assetKey)) {
            script += `    $ ai_play_music("${getRenpyAudioPath(block.assetKey)}")\n`
          }
          break
        case 'say':
          if (getRenpyVoicePath(block)) {
            script += `    voice "${getRenpyVoicePath(block)}"\n`
          }
          script += `    ${safeRenpyIdentifier(block.characterKey, 'narrator')} "${escapeRenpyString(block.text ?? '')}"\n`
          break
        case 'narration':
          if (getRenpyVoicePath(block)) {
            script += `    voice "${getRenpyVoicePath(block)}"\n`
          }
          script += `    "${escapeRenpyString(block.text ?? '')}"\n`
          break
      }
    }
    const branches = allChoices.value.filter(c => c.sourceNodeId === node.id)
    if (branches.length > 0) {
      if (isSequentialChoice(branches)) {
        const target = editorStore.nodes.find(n => n.id === branches[0].targetNodeId)
        script += `    jump ${target?.labelName ?? 'unknown'}\n`
      } else {
        script += `    menu:\n`
        for (const c of branches) {
          const target = editorStore.nodes.find(n => n.id === c.targetNodeId)
          script += `        "${escapeRenpyString(getChoiceMenuText(c, target))}":\n`
          script += `            jump ${target?.labelName ?? 'unknown'}\n`
        }
      }
    }
    script += '\n'
  }
  return script || '(暂无脚本内容)'
}

function buildMusicHelpers(): string {
  return [
    'default ai_current_bgm = None',
    '',
    'init python:',
    '    def ai_play_music(track):',
    '        if store.ai_current_bgm != track:',
    '            renpy.music.play(track, channel="music", loop=True)',
    '            store.ai_current_bgm = track',
    '',
    '    def ai_stop_music():',
    '        renpy.music.stop(channel="music")',
    '        store.ai_current_bgm = None',
    '',
    ''
  ].join('\n')
}

function isSequentialChoice(choices: Choice[]): boolean {
  return choices.length === 1 && !hasChoiceText(choices[0])
}

function hasChoiceText(choice: Choice): boolean {
  return normalizeChoiceText(choice.choiceText).length > 0
}

function getChoiceMenuText(choice: Choice, target?: Node): string {
  return normalizeChoiceText(choice.choiceText) || target?.title || '继续'
}

function buildCharacterDefinitions(): string {
  const defined = new Set<string>()
  let script = ''
  for (const character of editorStore.characters) {
    const key = safeRenpyIdentifier(character.characterKey, '')
    if (!key || key === 'narrator' || defined.has(key)) continue
    defined.add(key)
    script += `define ${key} = Character("${escapeRenpyString(character.displayName || character.characterKey)}")\n`
  }
  return script ? script + '\n' : ''
}

function safeRenpyIdentifier(value?: string, fallback = ''): string {
  if (!value) return fallback
  let identifier = value.replace(/[^a-zA-Z0-9_]/g, '_')
  if (!identifier) return fallback
  if (/^[0-9]/.test(identifier)) identifier = `_${identifier}`
  return identifier
}

function escapeRenpyString(value: string): string {
  return value.replace(/\\/g, '\\\\').replace(/"/g, '\\"')
}

function getRenpyVoicePath(block: ContentBlock): string {
  if (block.voiceAssetKey) {
    return `audio/${block.voiceAssetKey}${getAudioExtension(block.voiceFilePath)}`
  }
  if (block.voiceFilePath) {
    return `audio/${block.voiceFilePath.replace(/\\/g, '/').split('/').pop()}`
  }
  return ''
}

function getRenpyAudioPath(assetKey?: string): string {
  if (!assetKey) return ''
  const asset = editorStore.assets.find(item => item.assetKey === assetKey)
  return `audio/${assetKey}${getAudioExtension(asset?.filePath)}`
}

function getAudioExtension(path?: string): string {
  const fileName = path?.replace(/\\/g, '/').split('/').pop() || ''
  const dotIndex = fileName.lastIndexOf('.')
  return dotIndex >= 0 ? fileName.slice(dotIndex) : '.mp3'
}

function getPortraitTransform(position?: string, spriteSize?: string): string {
  const positionName = position === 'left' || position === 'right' ? position : 'center'
  const sizeName = spriteSize === 'small' || spriteSize === 'large' ? spriteSize : 'medium'
  return `portrait_${positionName}_${sizeName}`
}

async function handleWebBuild() {
  webBuildLoading.value = true
  showRenpyPreview.value = true
  webBuildStatus.value = 'QUEUED'
  webBuildMessage.value = '正在提交构建请求...'
  webBuildProgress.value = 10

  try {
    if (editorStore.currentNode?.id) {
      webBuildMessage.value = '正在保存当前节点...'
      await nodeApi.updateNode(editorStore.currentNode.id, editorStore.currentNode)
    }
    webBuildMessage.value = '正在提交构建请求...'
    const res = await webBuildApi.triggerBuild(projectId.value)
    webBuildStatus.value = res.data.status
    webBuildMessage.value = res.data.message

    if (res.data.status === 'FAILED') {
      webBuildLoading.value = false
      return
    }

    // 开始轮询构建状态
    startBuildPolling()
  } catch {
    webBuildStatus.value = 'FAILED'
    webBuildMessage.value = '请求构建接口失败，请检查后端服务'
    webBuildLoading.value = false
  }
}

function startBuildPolling() {
  stopBuildPolling()
  webBuildProgress.value = 20

  buildPollTimer = setInterval(async () => {
    try {
      const res = await webBuildApi.getBuildStatus(projectId.value)
      webBuildStatus.value = res.data.status
      webBuildMessage.value = res.data.message

      if (res.data.status === 'BUILDING') {
        webBuildProgress.value = Math.min(webBuildProgress.value + 5, 90)
      } else if (res.data.status === 'SUCCESS') {
        webBuildProgress.value = 100
        renpyPreviewUrl.value = withCacheBuster(res.data.previewUrl ?? '')
        webBuildLoading.value = false
        stopBuildPolling()
      } else if (res.data.status === 'FAILED') {
        webBuildLoading.value = false
        stopBuildPolling()
      }
    } catch {
      // 轮询失败不中断，继续重试
    }
  }, 2000)
}

function stopBuildPolling() {
  if (buildPollTimer) {
    clearInterval(buildPollTimer)
    buildPollTimer = null
  }
}

function withCacheBuster(url: string): string {
  if (!url) return ''
  const separator = url.includes('?') ? '&' : '?'
  return `${url}${separator}t=${Date.now()}`
}

watch(showRenpyPreview, (v) => {
  if (!v) stopBuildPolling()
})

onUnmounted(() => {
  flushNodePositionSaves()
  stopBuildPolling()
})

function handleExport() {
  exportApi
    .exportZip(projectId.value)
    .then(res => {
      const blob = new Blob([res.data], { type: 'application/zip' })
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `${editorStore.currentProject?.name ?? 'renpy-project'}.zip`
      link.click()
      window.URL.revokeObjectURL(url)
    })
    .catch(() => ElMessage.info('导出功能暂未实现'))
}
</script>

<style scoped>
.project-editor {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 100px);
  overflow: hidden;
  margin: -20px;
}

.editor-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: rgba(15, 18, 24, 0.95);
  backdrop-filter: blur(16px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.project-name {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.95);
  letter-spacing: 0.5px;
}

.toolbar-right {
  display: flex;
  gap: 10px;
}

/* 工具栏按钮升级 */
.editor-toolbar .el-button {
  background: rgba(22, 27, 34, 0.9) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  backdrop-filter: blur(12px);
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  color: rgba(255, 255, 255, 0.8) !important;
  font-weight: 500;
}

.editor-toolbar .el-button:hover {
  background: rgba(35, 45, 60, 0.95) !important;
  border-color: rgba(255, 255, 255, 0.2) !important;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.4);
  color: #fff !important;
}

.editor-toolbar .el-button--primary {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.25), rgba(64, 158, 255, 0.15)) !important;
  border-color: rgba(64, 158, 255, 0.35) !important;
}

.editor-toolbar .el-button--primary:hover {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.4), rgba(64, 158, 255, 0.25)) !important;
  border-color: rgba(64, 158, 255, 0.5) !important;
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.3) !important;
}

.editor-toolbar .el-button--success {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.2), rgba(103, 194, 58, 0.1)) !important;
  border-color: rgba(103, 194, 58, 0.3) !important;
}

.editor-toolbar .el-button--success:hover {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.35), rgba(103, 194, 58, 0.2)) !important;
  border-color: rgba(103, 194, 58, 0.45) !important;
  box-shadow: 0 6px 20px rgba(103, 194, 58, 0.25) !important;
}

.editor-toolbar .el-button--warning {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.2), rgba(230, 162, 60, 0.1)) !important;
  border-color: rgba(230, 162, 60, 0.3) !important;
}

.editor-toolbar .el-button--warning:hover {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.35), rgba(230, 162, 60, 0.2)) !important;
  border-color: rgba(230, 162, 60, 0.45) !important;
  box-shadow: 0 6px 20px rgba(230, 162, 60, 0.25) !important;
}

.editor-canvas {
  flex: 1;
  overflow: hidden;
  position: relative;
}

/* 抽屉样式 */
.node-detail-drawer {
  --el-drawer-bg-color: rgba(15, 18, 24, 0.95) !important;
  backdrop-filter: blur(20px) saturate(1.5);
}

.node-detail-drawer :deep(.el-drawer__header) {
  background: rgba(22, 27, 34, 0.8) !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08) !important;
  margin-bottom: 0 !important;
  padding: 16px 20px !important;
}

.node-detail-drawer :deep(.el-drawer__header .el-drawer__title) {
  color: rgba(255, 255, 255, 0.9) !important;
  font-weight: 600;
  font-size: 16px;
}

.node-detail-drawer :deep(.el-drawer__body) {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  height: 100%;
  padding: 0;
  box-sizing: border-box;
  background: rgba(13, 17, 23, 0.6) !important;
}

.node-detail-drawer :deep(.el-drawer__footer) {
  background: rgba(22, 27, 34, 0.8) !important;
  border-top: 1px solid rgba(255, 255, 255, 0.08) !important;
  padding: 12px 16px !important;
}

.no-selection {
  padding: 40px 20px;
}

.drawer-inner {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  height: 100%;
}

.node-detail-scroll {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 16px;
}

.detail-card {
  margin-bottom: 16px;
  background: rgba(22, 27, 34, 0.7) !important;
  border: 1px solid rgba(255, 255, 255, 0.08) !important;
  border-radius: 12px !important;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.detail-card:hover {
  border-color: rgba(255, 255, 255, 0.12) !important;
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.25);
}

.detail-card :deep(.el-card__header) {
  padding: 14px 16px;
  background: rgba(255, 255, 255, 0.02) !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06) !important;
}

.detail-card :deep(.el-card__body) {
  padding: 16px !important;
  background: transparent !important;
}

/* 表单样式升级 */
.detail-card :deep(.el-form-item__label) {
  color: rgba(255, 255, 255, 0.7) !important;
  font-weight: 500;
}

.detail-card :deep(.el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  box-shadow: none !important;
  transition: all 0.2s ease;
}

.detail-card :deep(.el-input__wrapper:hover) {
  border-color: rgba(255, 255, 255, 0.2) !important;
}

.detail-card :deep(.el-input__wrapper.is-focus) {
  border-color: rgba(64, 158, 255, 0.5) !important;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1) !important;
}

.detail-card :deep(.el-input__inner) {
  color: rgba(255, 255, 255, 0.9) !important;
}

.detail-card :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.35) !important;
}

/* Select 下拉框暗色化 */
.detail-card :deep(.el-select .el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3) !important;
}

.detail-card :deep(.el-select-dropdown) {
  background: rgba(22, 27, 34, 0.95) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4) !important;
}

.detail-card :deep(.el-select-dropdown__item) {
  color: rgba(255, 255, 255, 0.8) !important;
}

.detail-card :deep(.el-select-dropdown__item:hover) {
  background: rgba(64, 158, 255, 0.15) !important;
}

.detail-card :deep(.el-select-dropdown__item.selected) {
  color: rgba(64, 158, 255, 0.9) !important;
  font-weight: 600;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.blocks-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.blocks-add-bottom {
  padding-top: 4px;
}

.block-stack {
  display: flex;
  flex-direction: column;
}

.block-insert-zone {
  position: relative;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.block-insert-line {
  position: absolute;
  left: 12px;
  right: 12px;
  height: 1px;
  background: rgba(64, 158, 255, 0.55);
  opacity: 0;
  transform: scaleX(0.35);
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.block-insert-button {
  position: relative;
  z-index: 1;
  width: 22px;
  height: 22px;
  border: 1px solid rgba(64, 158, 255, 0.65);
  border-radius: 50%;
  background: rgba(11, 18, 32, 0.96);
  color: rgba(147, 197, 253, 0.95);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  cursor: pointer;
  opacity: 0;
  transform: scale(0.78);
  transition: opacity 0.18s ease, transform 0.18s ease, border-color 0.18s ease;
}

.block-insert-zone:hover .block-insert-line,
.block-insert-zone:focus-within .block-insert-line {
  opacity: 1;
  transform: scaleX(1);
}

.block-insert-zone:hover .block-insert-button,
.block-insert-zone:focus-within .block-insert-button {
  opacity: 1;
  transform: scale(1);
}

.block-insert-button:hover {
  border-color: rgba(96, 165, 250, 0.95);
  color: #fff;
}

.block-item-card {
  position: relative;
  overflow: hidden;
  border: 1px solid color-mix(in srgb, var(--block-color), rgba(255, 255, 255, 0.1) 72%);
  border-radius: 10px;
  padding: 14px 14px 14px 18px;
  background:
    linear-gradient(90deg, var(--block-soft), rgba(0, 0, 0, 0.25) 44%),
    rgba(0, 0, 0, 0.25);
  transition: all 0.25s ease;
}

.block-item-card::before {
  content: '';
  position: absolute;
  inset: 0 auto 0 0;
  width: 4px;
  background: var(--block-color);
}

.block-item-card:hover {
  border-color: color-mix(in srgb, var(--block-color), white 12%);
  background:
    linear-gradient(90deg, var(--block-soft), rgba(0, 0, 0, 0.35) 50%),
    rgba(0, 0, 0, 0.35);
  box-shadow: 0 0 0 1px color-mix(in srgb, var(--block-color), transparent 72%) inset;
}

.block-item-card.is-dragging {
  opacity: 0.55;
}

.block-item-card.is-drag-over {
  border-color: var(--block-color);
  box-shadow: 0 0 0 1px color-mix(in srgb, var(--block-color), transparent 45%) inset;
}

.block-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
}

.block-drag-handle {
  width: 22px;
  height: 22px;
  flex: 0 0 22px;
  border: 0;
  border-radius: 4px;
  background: transparent;
  cursor: grab;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.block-drag-handle:active {
  cursor: grabbing;
}

.block-drag-handle span,
.block-drag-handle span::before,
.block-drag-handle span::after {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.45);
  box-shadow: 8px 0 0 rgba(255, 255, 255, 0.45);
  content: '';
  display: block;
}

.block-drag-handle span {
  position: relative;
}

.block-drag-handle span::before,
.block-drag-handle span::after {
  position: absolute;
  left: 0;
}

.block-drag-handle span::before {
  top: -7px;
}

.block-drag-handle span::after {
  top: 7px;
}

.block-drag-handle:hover span,
.block-drag-handle:hover span::before,
.block-drag-handle:hover span::after {
  background: rgba(64, 158, 255, 0.95);
  box-shadow: 8px 0 0 rgba(64, 158, 255, 0.95);
}

.block-index {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.35);
  font-weight: 600;
  font-family: 'SF Mono', monospace;
  background: rgba(255, 255, 255, 0.05);
  padding: 2px 6px;
  border-radius: 4px;
}

.block-type-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  width: fit-content;
  font-size: 12px;
  line-height: 1;
  color: var(--block-color);
  font-weight: 600;
  flex: 1;
  border: 1px solid color-mix(in srgb, var(--block-color), transparent 58%);
  border-radius: 999px;
  background: var(--block-soft);
  padding: 5px 9px;
}

.block-type-label .el-icon {
  font-size: 13px;
}

.block-actions {
  display: flex;
  gap: 4px;
}

/* 内容块内部表单 */
.block-content-form {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.show-block-fields,
.music-block-fields {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.show-control-row {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.show-control-label {
  flex: 0 0 34px;
  color: rgba(255, 255, 255, 0.55);
  font-size: 12px;
  font-weight: 600;
}

.voice-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
  flex-wrap: wrap;
}

.voice-status-line {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.voice-file-name {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: rgba(255, 255, 255, 0.45);
  font-size: 12px;
  font-family: 'SF Mono', monospace;
}

.empty-branches {
  padding: 12px 0;
}

.branches-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.branch-item {
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  padding: 14px;
  background: rgba(0, 0, 0, 0.25);
  transition: all 0.25s ease;
}

.branch-item:hover {
  border-color: rgba(255, 255, 255, 0.15);
}

.branch-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.branch-order {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.3), rgba(64, 158, 255, 0.15));
  border: 1px solid rgba(64, 158, 255, 0.4);
  color: #66b1ff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.branch-actions {
  display: flex;
  gap: 4px;
}

.branch-form {
  display: flex;
  flex-direction: column;
}

.branch-target-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel-actions {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding: 12px 16px;
  background: #0f0f0f;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.panel-actions-right {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: flex-end;
  margin-left: auto;
}

/* Ren'Py Web Build 预览样式 */
.renpy-build-loading {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: calc(100vh - 100px);
  gap: 22px;
  overflow: hidden;
  background:
    radial-gradient(circle at 50% 36%, rgba(255, 143, 171, 0.14), transparent 28%),
    linear-gradient(180deg, #17171c 0%, #101014 100%);
}

.renpy-build-loading::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.045), transparent),
    repeating-linear-gradient(90deg, rgba(255,255,255,0.025) 0 1px, transparent 1px 72px);
  transform: translateX(-100%);
  animation: buildScan 3.2s linear infinite;
  pointer-events: none;
}

.build-orbit {
  position: relative;
  width: 116px;
  height: 116px;
  z-index: 1;
}

.orbit-ring {
  position: absolute;
  inset: 8px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.16);
}

.ring-one {
  border-top-color: rgba(255, 143, 171, 0.95);
  border-right-color: rgba(255, 143, 171, 0.5);
  animation: orbitSpin 1.35s linear infinite;
}

.ring-two {
  inset: 22px;
  border-bottom-color: rgba(96, 165, 250, 0.95);
  border-left-color: rgba(96, 165, 250, 0.5);
  animation: orbitSpinReverse 1.85s linear infinite;
}

.orbit-core {
  position: absolute;
  inset: 43px;
  border-radius: 50%;
  background: #fff;
  box-shadow:
    0 0 18px rgba(255, 255, 255, 0.6),
    0 0 36px rgba(255, 143, 171, 0.38);
  animation: corePulse 1.4s ease-in-out infinite;
}

.build-copy {
  position: relative;
  z-index: 1;
  text-align: center;
}

.build-title {
  font-size: 22px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.92);
  letter-spacing: 0;
}

.build-status-text {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.58);
  margin-top: 10px;
}

.build-progress-wrap {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 14px;
  width: min(520px, calc(100vw - 64px));
}

.build-progress-track {
  position: relative;
  flex: 1;
  height: 12px;
  overflow: hidden;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.08);
}

.build-progress-fill {
  position: absolute;
  inset: 0 auto 0 0;
  min-width: 18px;
  border-radius: inherit;
  background: linear-gradient(90deg, #60a5fa, #ff8fab, #ffd0da);
  box-shadow: 0 0 22px rgba(255, 143, 171, 0.38);
  transition: width 0.35s ease;
}

.build-progress-shine {
  position: absolute;
  top: 0;
  bottom: 0;
  left: -35%;
  width: 28%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.85), transparent);
  transform: skewX(-18deg);
  animation: progressShine 1.7s ease-in-out infinite;
}

.build-progress-value {
  min-width: 42px;
  color: rgba(255, 255, 255, 0.72);
  font-size: 15px;
  font-weight: 700;
}

.build-steps {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
  width: min(720px, calc(100vw - 64px));
}

.build-step {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  min-height: 38px;
  padding: 0 10px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.035);
  color: rgba(255, 255, 255, 0.42);
  font-size: 13px;
  transition: border-color 0.25s, color 0.25s, background 0.25s;
}

.build-step.active {
  color: rgba(255, 255, 255, 0.78);
  border-color: rgba(255, 143, 171, 0.22);
}

.build-step.current {
  color: #fff;
  background: rgba(255, 143, 171, 0.12);
  border-color: rgba(255, 143, 171, 0.5);
}

.build-step-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
}

.build-step.active .build-step-dot {
  background: #ff8fab;
  box-shadow: 0 0 12px rgba(255, 143, 171, 0.7);
}

.renpy-build-error {
  display: flex;
  align-items: center;
  justify-content: center;
  height: calc(100vh - 100px);
}

.renpy-iframe {
  width: 100%;
  height: calc(100vh - 60px);
  border: none;
}

@keyframes orbitSpin {
  to { transform: rotate(360deg); }
}

@keyframes orbitSpinReverse {
  to { transform: rotate(-360deg); }
}

@keyframes corePulse {
  0%, 100% { transform: scale(0.9); opacity: 0.7; }
  50% { transform: scale(1.15); opacity: 1; }
}

@keyframes progressShine {
  0% { left: -35%; opacity: 0; }
  30% { opacity: 1; }
  100% { left: 110%; opacity: 0; }
}

@keyframes buildScan {
  to { transform: translateX(100%); }
}

@media (max-width: 760px) {
  .build-steps {
    grid-template-columns: 1fr;
    max-width: 360px;
  }
}
</style>

<style>
.renpy-preview-dialog .el-dialog__body {
  padding: 0;
  overflow: hidden;
}
</style>

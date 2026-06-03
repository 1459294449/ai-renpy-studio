<template>
  <div class="ai-draft-hub-page">
    <div class="page-header">
      <h1 class="page-title">AI 草稿</h1>
      <div class="header-actions">
        <el-text type="info" size="small">
          当前为会话内草稿（刷新页面会清空，后端草稿接口接入后将自动同步）
        </el-text>
      </div>
    </div>

    <!-- 节点续写区 -->
    <el-card shadow="never" class="continue-card">
      <template #header>
        <div class="card-header">
          <span>节点 AI 续写</span>
        </div>
      </template>

      <el-form label-position="top">
        <el-form-item label="选择节点">
          <el-select
            v-model="selectedNodeId"
            placeholder="选择需要续写的节点"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="node in editorStore.nodes"
              :key="node.id"
              :label="node.title"
              :value="node.id!"
            >
              <div class="node-option">
                <el-tag :type="getNodeTag(node.nodeType)" size="small">
                  {{ getNodeTypeLabel(node.nodeType) }}
                </el-tag>
                <span>{{ node.title }}</span>
                <span class="node-label">{{ node.labelName }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="generating"
            :disabled="!selectedNodeId"
            @click="handleAiContinue"
          >
            <el-icon><MagicStick /></el-icon>
            AI 续写当前节点
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 草稿列表 -->
    <el-card shadow="never" class="draft-list-card">
      <template #header>
        <div class="card-header">
          <span>草稿列表 ({{ drafts.length }})</span>
          <el-button
            v-if="drafts.length > 0"
            type="danger"
            text
            size="small"
            @click="clearAll"
          >
            <el-icon><Delete /></el-icon>
            清空
          </el-button>
        </div>
      </template>

      <el-table :data="drafts" stripe empty-text="暂无草稿">
        <el-table-column label="节点" min-width="160">
          <template #default="{ row }">
            <div class="node-cell">
              <el-tag :type="getNodeTag(row.nodeType)" size="small">
                {{ getNodeTypeLabel(row.nodeType) }}
              </el-tag>
              <span>{{ row.nodeTitle }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="生成时间" prop="createdAt" width="180" />

        <el-table-column label="内容摘要" min-width="260">
          <template #default="{ row }">
            <span class="prompt-ellipsis">{{ summarize(row.content) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row, $index }">
            <el-button type="primary" link size="small" @click="openDetail(row)">
              查看
            </el-button>
            <el-button type="danger" link size="small" @click="removeAt($index)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 详情抽屉 -->
    <el-drawer
      v-model="detailVisible"
      title="草稿详情"
      direction="rtl"
      size="480px"
    >
      <template v-if="selected">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="节点">
            {{ selected.nodeTitle }}
          </el-descriptions-item>
          <el-descriptions-item label="类型">
            {{ getNodeTypeLabel(selected.nodeType) }}
          </el-descriptions-item>
          <el-descriptions-item label="生成时间">
            {{ selected.createdAt }}
          </el-descriptions-item>
        </el-descriptions>
        <el-divider />
        <h4>生成内容</h4>
        <el-input
          v-model="selected.content"
          type="textarea"
          :rows="16"
          readonly
        />
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { MagicStick, Delete } from '@element-plus/icons-vue'
import { nodeApi, type Node } from '../api/nodeApi'
import { choiceApi } from '../api/choiceApi'
import { useEditorStore } from '../stores/editorStore'

interface AiDraft {
  id: number
  nodeId: number
  nodeTitle: string
  nodeType: Node['nodeType']
  content: string
  createdAt: string
}

const route = useRoute()
const editorStore = useEditorStore()

const projectId = computed(() => Number(route.params.projectId))

const selectedNodeId = ref<number | null>(null)
const generating = ref(false)
const drafts = ref<AiDraft[]>([])

const detailVisible = ref(false)
const selected = ref<AiDraft | null>(null)

onMounted(async () => {
  await editorStore.ensureCurrentProject(projectId.value)
  await reload()
})

async function reload() {
  try {
    const res = await nodeApi.getNodes(projectId.value)
    editorStore.setNodes(res.data)
    const choicePromises = res.data.map(n =>
      choiceApi.getChoices(n.id!).catch(() => ({ data: [] }))
    )
    const choiceResults = await Promise.all(choicePromises)
    editorStore.setChoices(choiceResults.flatMap(r => r.data))
  } catch (e) {
    ElMessage.error('加载节点失败')
  }
}

async function handleAiContinue() {
  if (!selectedNodeId.value) return
  const node = editorStore.nodes.find(n => n.id === selectedNodeId.value)
  if (!node) return

  generating.value = true
  try {
    const res = await nodeApi.aiContinue(node.id!)
    drafts.value.unshift({
      id: Date.now(),
      nodeId: node.id!,
      nodeTitle: node.title,
      nodeType: node.nodeType,
      content: res.data.content,
      createdAt: new Date().toLocaleString()
    })
    ElMessage.success('AI 续写完成，草稿已添加')
  } catch (e) {
    ElMessage.error('AI 续写失败')
  } finally {
    generating.value = false
  }
}

function openDetail(row: AiDraft) {
  selected.value = row
  detailVisible.value = true
}

function removeAt(index: number) {
  drafts.value.splice(index, 1)
}

function clearAll() {
  drafts.value = []
}

function summarize(content: string): string {
  if (!content) return '(空)'
  return content.length > 80 ? content.slice(0, 80) + '...' : content
}

function getNodeTypeLabel(type: Node['nodeType']): string {
  return type === 'start' ? '开始' : type === 'ending' ? '结局' : '剧情'
}

function getNodeTag(type: Node['nodeType']): 'success' | 'warning' | 'primary' {
  return type === 'start' ? 'success' : type === 'ending' ? 'warning' : 'primary'
}
</script>

<style scoped>
.ai-draft-hub-page {
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #fff;
}

.header-actions {
  display: flex;
  align-items: center;
}

.continue-card,
.draft-list-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.node-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.node-label {
  margin-left: auto;
  font-size: 11px;
  color: #909399;
}

.node-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.prompt-ellipsis {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>

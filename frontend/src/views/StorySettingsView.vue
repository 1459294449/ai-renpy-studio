<template>
  <div class="story-settings" v-loading="loading">
    <h2>故事设定与风格配置</h2>

    <!-- 项目风格 -->
    <el-card shadow="never" class="settings-card">
      <template #header>
        <span class="card-title">项目风格</span>
      </template>

      <el-form label-position="top">
        <el-form-item>
          <template #label>
            <span>画风描述</span>
            <span class="hint-keywords">关键词参考：日系赛璐璐、水彩风、写实、像素风、厚涂</span>
          </template>
          <el-input
            v-model="projectForm.artStyle"
            type="textarea"
            :rows="2"
            placeholder="描述本项目的图片画风，如：日系赛璐璐风格，柔和光影，暖色调"
          />
        </el-form-item>
        <el-form-item>
          <template #label>
            <span>叙事风格</span>
            <span class="hint-keywords">关键词参考：轻松日常、悬疑紧张、文艺抒情、幽默搞笑</span>
          </template>
          <el-input
            v-model="projectForm.narrativeStyle"
            type="textarea"
            :rows="2"
            placeholder="描述对白和旁白的整体风格，如：文艺清新，短句为主，注重环境氛围描写"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveProjectStyle">保存风格配置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Story Bible 管理 -->
    <el-card shadow="never" class="settings-card">
      <template #header>
        <div class="card-header-row">
          <span class="card-title">故事圣经</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            添加条目
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="角色设定" name="character" />
        <el-tab-pane label="世界观" name="world" />
        <el-tab-pane label="关键事件" name="event" />
        <el-tab-pane label="自定义" name="custom" />
      </el-tabs>

      <div class="bible-list">
        <div v-if="filteredEntries.length === 0" class="empty-hint">
          暂无条目，点击上方按钮添加
        </div>
        <div
          v-for="entry in filteredEntries"
          :key="entry.id"
          class="bible-entry"
        >
          <div class="entry-header">
            <span class="entry-key">{{ entry.entryKey }}</span>
            <div class="entry-actions">
              <el-button text size="small" @click="editEntry(entry)">编辑</el-button>
              <el-button text size="small" type="danger" @click="deleteEntry(entry.id!)">删除</el-button>
            </div>
          </div>
          <div class="entry-content">{{ entry.content }}</div>
          <div v-if="entry.triggerKeywords" class="entry-keywords">
            触发词：{{ entry.triggerKeywords }}
          </div>
        </div>
      </div>
    </el-card>

    <!-- 添加/编辑条目对话框 -->
    <el-dialog v-model="showAddDialog" :title="editingEntry ? '编辑条目' : '添加条目'" width="550px">
      <el-form :model="entryForm" label-position="top">
        <el-form-item label="条目名称" required>
          <el-input v-model="entryForm.entryKey" placeholder="如：王府花园、第一次相遇" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="entryForm.category" style="width: 100%">
            <el-option label="角色设定" value="character" />
            <el-option label="世界观" value="world" />
            <el-option label="关键事件" value="event" />
            <el-option label="自定义" value="custom" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="entryForm.content"
            type="textarea"
            :rows="4"
            placeholder="详细描述该设定条目的内容"
          />
        </el-form-item>
        <el-form-item label="触发关键词">
          <el-input
            v-model="entryForm.triggerKeywords"
            placeholder="多个关键词用逗号分隔，如：花园,王府,散步"
          />
          <div class="form-tip">当节点内容包含这些关键词时，该条目会被自动注入 AI 上下文</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveEntry">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { projectApi, type Project } from '../api/projectApi'
import { storyBibleApi, type StoryBible } from '../api/storyBibleApi'

const route = useRoute()
const projectId = computed(() => Number(route.params.projectId))

const loading = ref(false)
const showAddDialog = ref(false)
const activeTab = ref('character')
const editingEntry = ref<StoryBible | null>(null)

const projectForm = reactive<{ artStyle: string; narrativeStyle: string }>({
  artStyle: '',
  narrativeStyle: ''
})

const entries = ref<StoryBible[]>([])

const entryForm = reactive<Partial<StoryBible>>({
  entryKey: '',
  category: 'character',
  content: '',
  triggerKeywords: ''
})

const filteredEntries = computed(() =>
  entries.value.filter(e => e.category === activeTab.value)
)

onMounted(async () => {
  loading.value = true
  try {
    const [projRes, bibleRes] = await Promise.all([
      projectApi.getProject(projectId.value),
      storyBibleApi.getAll(projectId.value)
    ])
    projectForm.artStyle = projRes.data.artStyle || ''
    projectForm.narrativeStyle = projRes.data.narrativeStyle || ''
    entries.value = bibleRes.data
  } catch {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
})

async function saveProjectStyle() {
  try {
    await projectApi.updateProject(projectId.value, {
      name: '', // 后端 update 会保留原值
      artStyle: projectForm.artStyle,
      narrativeStyle: projectForm.narrativeStyle
    } as Project)
    ElMessage.success('风格配置已保存')
  } catch {
    ElMessage.error('保存失败')
  }
}

function editEntry(entry: StoryBible) {
  editingEntry.value = entry
  Object.assign(entryForm, {
    entryKey: entry.entryKey,
    category: entry.category,
    content: entry.content,
    triggerKeywords: entry.triggerKeywords || ''
  })
  showAddDialog.value = true
}

async function saveEntry() {
  if (!entryForm.entryKey || !entryForm.content) {
    ElMessage.warning('请填写名称和内容')
    return
  }

  const payload: StoryBible = {
    projectId: projectId.value,
    entryKey: entryForm.entryKey!,
    category: entryForm.category as StoryBible['category'],
    content: entryForm.content!,
    triggerKeywords: entryForm.triggerKeywords || ''
  }

  try {
    if (editingEntry.value) {
      const res = await storyBibleApi.update(editingEntry.value.id!, payload)
      const idx = entries.value.findIndex(e => e.id === editingEntry.value!.id)
      if (idx >= 0) entries.value[idx] = res.data
    } else {
      const res = await storyBibleApi.create(payload)
      entries.value.push(res.data)
    }
    showAddDialog.value = false
    editingEntry.value = null
    resetEntryForm()
    ElMessage.success('保存成功')
  } catch {
    ElMessage.error('保存失败')
  }
}

async function deleteEntry(id: number) {
  try {
    await storyBibleApi.delete(id)
    entries.value = entries.value.filter(e => e.id !== id)
    ElMessage.success('已删除')
  } catch {
    ElMessage.error('删除失败')
  }
}

function resetEntryForm() {
  Object.assign(entryForm, { entryKey: '', category: 'character', content: '', triggerKeywords: '' })
}
</script>

<style scoped>
.story-settings {
  max-width: 800px;
  margin: 0 auto;
}

.story-settings h2 {
  margin-bottom: 20px;
  color: rgba(255, 255, 255, 0.9);
}

.settings-card {
  margin-bottom: 20px;
}

.card-title {
  font-weight: 600;
  font-size: 15px;
}

.card-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.hint-keywords {
  display: block;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  margin-top: 2px;
  font-weight: normal;
}

.bible-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 12px;
}

.empty-hint {
  text-align: center;
  color: rgba(255, 255, 255, 0.35);
  padding: 20px 0;
  font-size: 13px;
}

.bible-entry {
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.02);
}

.entry-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.entry-key {
  font-weight: 600;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
}

.entry-actions {
  display: flex;
  gap: 4px;
}

.entry-content {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.65);
  line-height: 1.5;
  white-space: pre-wrap;
}

.entry-keywords {
  margin-top: 8px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.form-tip {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  margin-top: 4px;
}
</style>

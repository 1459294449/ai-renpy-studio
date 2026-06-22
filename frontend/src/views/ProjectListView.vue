<template>
  <div class="project-list-page" v-loading="loading">
    <div class="page-header">
      <h1 class="page-title">我的项目</h1>
      <el-button type="primary" size="large" @click="goCreate">
        <el-icon><Plus /></el-icon>
        创建项目
      </el-button>
    </div>

    <div class="projects-grid">
      <el-card
        v-for="project in projects"
        :key="project.id"
        class="project-card"
        shadow="hover"
      >
        <div class="project-card-content">
          <div class="project-cover">
            <img v-if="project.coverImage" :src="project.coverImage" alt="" class="project-cover-img" />
            <div v-else class="project-cover-empty">
              <el-icon size="44" color="rgba(255,255,255,0.68)"><Collection /></el-icon>
              <span>未设置封面</span>
            </div>
          </div>

          <div class="project-info">
            <h3 class="project-name">{{ project.name }}</h3>
            <p class="project-description">{{ project.description || '暂无简介' }}</p>

            <div class="project-stats">
              <el-tag size="small" type="info" effect="plain">
                {{ project.status ?? 'active' }}
              </el-tag>
              <el-tag v-if="project.updatedAt" size="small" effect="plain">
                {{ formatDate(project.updatedAt) }}
              </el-tag>
            </div>
          </div>

          <div class="project-actions">
            <el-button class="action-btn action-primary" @click="enterEditor(project)">
              <el-icon><EditPen /></el-icon>
              编辑器
            </el-button>
            <el-button class="action-btn action-secondary" @click="goToCharacters(project)">
              <el-icon><User /></el-icon>
              角色
            </el-button>
            <el-button class="action-btn action-secondary" @click="goToAssets(project)">
              <el-icon><Picture /></el-icon>
              资源
            </el-button>
            <el-button class="action-btn action-secondary" @click="goToGui(project)">
              <el-icon><Setting /></el-icon>
              封面
            </el-button>
            <el-button class="action-btn action-secondary" @click="handleGenerate(project.id!)">
              <el-icon><Document /></el-icon>
              脚本
            </el-button>
            <el-button class="action-btn action-danger" @click="handleDelete(project.id!)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </div>
        </div>
      </el-card>

      <!-- 创建新项目卡片 -->
      <el-card class="project-card create-card" shadow="hover" @click="goCreate">
        <div class="create-card-content">
          <el-icon size="48" color="#c0c4cc"><Plus /></el-icon>
          <span class="create-text">创建新项目</span>
        </div>
      </el-card>
    </div>

    <el-empty
      v-if="!loading && projects.length === 0"
      description="还没有项目，点击右上角创建一个吧"
    />

    <!-- 脚本预览 -->
    <el-dialog v-model="scriptDialogVisible" title="生成的 script.rpy" width="700px">
      <el-input v-model="scriptContent" type="textarea" :rows="20" readonly />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Collection,
  EditPen,
  User,
  Picture,
  Setting,
  Document,
  Delete
} from '@element-plus/icons-vue'
import { projectApi, type Project } from '../api/projectApi'
import { exportApi } from '../api/aiApi'
import { useEditorStore } from '../stores/editorStore'

const router = useRouter()
const editorStore = useEditorStore()

const projects = ref<Project[]>([])
const loading = ref(false)

const scriptDialogVisible = ref(false)
const scriptContent = ref('')

onMounted(async () => {
  // 进入项目列表时清空当前项目，避免侧栏二级菜单残留
  editorStore.setCurrentProject(null)
  await loadProjects()
})

async function loadProjects() {
  loading.value = true
  try {
    const res = await projectApi.getProjects()
    projects.value = res.data
  } catch (e) {
    ElMessage.error('获取项目列表失败')
  } finally {
    loading.value = false
  }
}

function goCreate() {
  router.push('/projects/new')
}

function enterEditor(project: Project) {
  editorStore.setCurrentProject(project)
  router.push(`/projects/${project.id}/edit`)
}

function goToCharacters(project: Project) {
  editorStore.setCurrentProject(project)
  router.push(`/projects/${project.id}/characters`)
}

function goToAssets(project: Project) {
  editorStore.setCurrentProject(project)
  router.push(`/projects/${project.id}/assets`)
}

function goToGui(project: Project) {
  editorStore.setCurrentProject(project)
  router.push(`/projects/${project.id}/gui-settings`)
}

async function handleGenerate(id: number) {
  try {
    const res = await exportApi.generateScript(id)
    scriptContent.value = res.data.script || '(空)'
    scriptDialogVisible.value = true
  } catch (e) {
    ElMessage.error('生成脚本失败')
  }
}

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确定要删除该项目吗？', '删除项目', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await projectApi.deleteProject(id)
    ElMessage.success('删除成功')
    projects.value = projects.value.filter(p => p.id !== id)
  } catch (e) {
    /* cancelled */
  }
}

function formatDate(iso: string): string {
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return iso
  return d.toLocaleDateString()
}

</script>

<style scoped>
.project-list-page {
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
  font-size: 28px;
  font-weight: 600;
  color: #fff;
}

.projects-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 22px;
}

.project-card {
  cursor: pointer;
  position: relative;
  overflow: hidden;
  border-radius: 18px;
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.07), transparent 24%),
    linear-gradient(315deg, rgba(255, 255, 255, 0.08), transparent 18%),
    rgba(14, 14, 15, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow:
    0 20px 58px rgba(0, 0, 0, 0.28),
    0 0 0 1px rgba(255, 255, 255, 0.035) inset;
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
}

.project-card :deep(.el-card__body) {
  position: relative;
  padding: 28px;
}

.project-card::before {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  border-radius: inherit;
  background:
    radial-gradient(circle at 0 0, rgba(255, 255, 255, 0.16), transparent 28%),
    radial-gradient(circle at 100% 100%, rgba(255, 255, 255, 0.11), transparent 26%);
  opacity: 0.85;
}

.project-card:hover {
  transform: translateY(-3px);
  border-color: rgba(255, 255, 255, 0.22);
  box-shadow:
    0 28px 76px rgba(0, 0, 0, 0.36),
    0 0 0 1px rgba(255, 255, 255, 0.055) inset;
}

.project-card-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.project-cover {
  aspect-ratio: 16 / 9;
  width: 100%;
  border-radius: 10px;
  overflow: hidden;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.08), rgba(255, 255, 255, 0.02)),
    rgba(255, 255, 255, 0.04);
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.08) inset,
    0 -1px 0 rgba(0, 0, 0, 0.32) inset;
}

.project-cover-img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.project-cover-empty {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.42);
  font-size: 13px;
}

.project-cover-empty :deep(.el-icon) {
  color: rgba(255, 255, 255, 0.78) !important;
  filter: drop-shadow(0 10px 22px rgba(255, 255, 255, 0.08));
}

.project-info {
  text-align: center;
}

.project-name {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.project-description {
  margin: 0 0 12px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.52);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.project-stats {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
}

.project-stats :deep(.el-tag) {
  height: 26px;
  border-radius: 999px;
  border-color: rgba(255, 255, 255, 0.14);
  background: rgba(255, 255, 255, 0.065);
  color: rgba(255, 255, 255, 0.68);
}

.project-actions {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  padding-top: 4px;
}

.project-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}

.project-actions :deep(.action-btn) {
  height: 44px;
  margin: 0;
  border-radius: 12px;
  font-weight: 700;
  transition: transform 0.18s ease, border-color 0.18s ease, box-shadow 0.18s ease, background 0.18s ease;
}

.project-actions :deep(.action-btn:hover) {
  transform: translateY(-1px);
}

.project-actions :deep(.action-primary) {
  grid-column: span 1;
  border-color: rgba(255, 255, 255, 0.42);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.96), rgba(214, 214, 218, 0.88) 48%, rgba(138, 138, 145, 0.92)),
    #e7e7eb;
  color: #101013;
  box-shadow:
    0 12px 30px rgba(255, 255, 255, 0.11),
    0 12px 24px rgba(0, 0, 0, 0.25),
    0 1px 0 rgba(255, 255, 255, 0.9) inset,
    0 -1px 0 rgba(0, 0, 0, 0.22) inset;
}

.project-actions :deep(.action-secondary) {
  border-color: rgba(255, 255, 255, 0.16);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.09), rgba(255, 255, 255, 0.035)),
    rgba(255, 255, 255, 0.04);
  color: rgba(255, 255, 255, 0.78);
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.1) inset,
    0 -1px 0 rgba(0, 0, 0, 0.4) inset;
}

.project-actions :deep(.action-secondary:hover) {
  border-color: rgba(255, 255, 255, 0.28);
  color: #fff;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.13), rgba(255, 255, 255, 0.055)),
    rgba(255, 255, 255, 0.06);
}

.project-actions :deep(.action-danger) {
  border-color: rgba(255, 255, 255, 0.16);
  background: rgba(255, 255, 255, 0.04);
  color: rgba(255, 255, 255, 0.58);
}

.project-actions :deep(.action-danger:hover) {
  border-color: rgba(255, 120, 120, 0.45);
  background: rgba(255, 86, 86, 0.12);
  color: rgba(255, 156, 156, 0.95);
}

.create-card {
  border: 1px dashed rgba(255, 255, 255, 0.18);
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.045), transparent 24%),
    rgba(255, 255, 255, 0.025);
}

.create-card:hover {
  border-color: rgba(255, 255, 255, 0.32);
  background: rgba(255, 255, 255, 0.045);
}

.create-card-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 40px 20px;
}

.create-text {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.55);
  font-weight: 500;
}
</style>

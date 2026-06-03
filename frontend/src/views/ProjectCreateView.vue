<template>
  <div class="project-create-page">
    <el-page-header @back="goBack" title="返回" content="创建项目" />

    <div class="form-container">
      <el-card class="create-form-card">
        <template #header>
          <h2 class="card-title">创建新项目</h2>
        </template>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
        >
          <el-form-item label="项目名称" prop="name">
            <el-input
              v-model="form.name"
              placeholder="输入项目名称"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="项目简介" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="一句话描述这个项目..."
            />
          </el-form-item>

          <el-form-item label="世界观设定" prop="settingText">
            <el-input
              v-model="form.settingText"
              type="textarea"
              :rows="6"
              maxlength="2000"
              show-word-limit
              placeholder="描述故事的世界观、背景、风格..."
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="handleCreate"
            >
              <el-icon><Check /></el-icon>
              创建项目
            </el-button>
            <el-button size="large" @click="goBack">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import { projectApi, type Project } from '../api/projectApi'
import { useEditorStore } from '../stores/editorStore'

const router = useRouter()
const editorStore = useEditorStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive<Partial<Project>>({
  name: '',
  description: '',
  settingText: ''
})

const rules: FormRules = {
  name: [
    { required: true, message: '请输入项目名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  description: [
    { max: 500, message: '简介不能超过 500 个字符', trigger: 'blur' }
  ],
  settingText: [
    { max: 2000, message: '世界观设定不能超过 2000 个字符', trigger: 'blur' }
  ]
}

function goBack() {
  router.push('/projects')
}

async function handleCreate() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await projectApi.createProject(form as Project)
      editorStore.setCurrentProject(res.data)
      ElMessage.success('项目创建成功')
      router.push(`/projects/${res.data.id}/edit`)
    } catch (e) {
      ElMessage.error('创建项目失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.project-create-page {
  min-height: 100%;
  padding-bottom: 48px;
}

.form-container {
  max-width: 820px;
  margin: 32px auto 0;
}

.create-form-card .card-title {
  margin: 0;
  font-size: 24px;
  line-height: 1.2;
  color: #fff;
  letter-spacing: 0;
}

.project-create-page :deep(.el-page-header__icon),
.project-create-page :deep(.el-page-header__title),
.project-create-page :deep(.el-page-header__content) {
  color: rgba(255, 255, 255, 0.7) !important;
}

.project-create-page :deep(.el-card) {
  position: relative;
  overflow: hidden;
  border-radius: 22px;
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.08), transparent 22%),
    linear-gradient(315deg, rgba(255, 255, 255, 0.12), transparent 18%),
    rgba(14, 14, 15, 0.92);
  border: 1px solid rgba(255, 255, 255, 0.14);
  box-shadow:
    0 28px 80px rgba(0, 0, 0, 0.38),
    0 0 0 1px rgba(255, 255, 255, 0.04) inset;
}

.project-create-page :deep(.el-card__header) {
  position: relative;
  border-bottom-color: rgba(255, 255, 255, 0.08);
  padding: 30px 32px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.035), transparent);
}

.project-create-page :deep(.el-card__body) {
  position: relative;
  padding: 32px;
}

.create-form-card::before,
.create-form-card::after {
  content: '';
  position: absolute;
  pointer-events: none;
  border-radius: inherit;
}

.create-form-card::before {
  inset: 0;
  border: 1px solid transparent;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.55), transparent 20%),
    linear-gradient(315deg, rgba(255, 255, 255, 0.42), transparent 18%) border-box;
  mask:
    linear-gradient(#000 0 0) padding-box,
    linear-gradient(#000 0 0);
  mask-composite: exclude;
  opacity: 0.7;
}

.create-form-card::after {
  width: 210px;
  height: 210px;
  left: -80px;
  top: -90px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.2), transparent 65%);
  filter: blur(10px);
  opacity: 0.8;
}

.project-create-page :deep(.el-form-item__label) {
  margin-bottom: 8px;
  color: rgba(255, 255, 255, 0.78) !important;
  font-weight: 600;
}

.project-create-page :deep(.el-input__wrapper),
.project-create-page :deep(.el-input__inner),
.project-create-page :deep(.el-textarea__inner) {
  color: rgba(255, 255, 255, 0.92);
}

.project-create-page :deep(.el-input__wrapper),
.project-create-page :deep(.el-textarea__inner) {
  border-radius: 14px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.055), rgba(255, 255, 255, 0.025)),
    rgba(255, 255, 255, 0.035);
  border: 1px solid rgba(255, 255, 255, 0.16);
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.1) inset,
    0 -1px 0 rgba(0, 0, 0, 0.5) inset !important;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.project-create-page :deep(.el-input__wrapper) {
  min-height: 52px;
  padding: 0 16px;
}

.project-create-page :deep(.el-textarea__inner) {
  padding: 14px 16px;
  resize: vertical;
}

.project-create-page :deep(.el-input__wrapper:hover),
.project-create-page :deep(.el-textarea__inner:hover) {
  border-color: rgba(255, 255, 255, 0.28);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.075), rgba(255, 255, 255, 0.035)),
    rgba(255, 255, 255, 0.045);
}

.project-create-page :deep(.el-input__wrapper.is-focus),
.project-create-page :deep(.el-textarea__inner:focus) {
  border-color: rgba(255, 255, 255, 0.5);
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.16) inset,
    0 0 0 3px rgba(255, 255, 255, 0.08) !important;
}

.project-create-page :deep(.el-input__inner) {
  background: transparent;
  box-shadow: none;
}

.project-create-page :deep(.el-input__inner::placeholder),
.project-create-page :deep(.el-textarea__inner::placeholder) {
  color: rgba(255, 255, 255, 0.25);
}

.project-create-page :deep(.el-input__count-inner) {
  background: transparent;
  color: rgba(255, 255, 255, 0.35);
}

.project-create-page :deep(.el-textarea .el-input__count) {
  right: 12px;
  bottom: 8px;
  border-radius: 8px;
  background: rgba(14, 14, 15, 0.82);
  color: rgba(255, 255, 255, 0.45);
}

.project-create-page :deep(.el-form-item:last-child) {
  margin-bottom: 0;
  padding-top: 4px;
}

.project-create-page :deep(.el-button) {
  border-radius: 12px;
}

.project-create-page :deep(.el-button--primary) {
  border-color: rgba(255, 255, 255, 0.42);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.96), rgba(214, 214, 218, 0.88) 48%, rgba(138, 138, 145, 0.92)),
    #e7e7eb;
  color: #101013;
  box-shadow:
    0 14px 34px rgba(255, 255, 255, 0.12),
    0 14px 30px rgba(0, 0, 0, 0.32),
    0 1px 0 rgba(255, 255, 255, 0.9) inset,
    0 -1px 0 rgba(0, 0, 0, 0.22) inset;
  font-weight: 700;
}

.project-create-page :deep(.el-button--primary:hover) {
  border-color: rgba(255, 255, 255, 0.62);
  background:
    linear-gradient(180deg, #ffffff, rgba(230, 230, 234, 0.94) 48%, rgba(158, 158, 166, 0.96)),
    #f0f0f3;
  color: #08080a;
  box-shadow:
    0 18px 42px rgba(255, 255, 255, 0.16),
    0 16px 34px rgba(0, 0, 0, 0.34),
    0 1px 0 rgba(255, 255, 255, 1) inset,
    0 -1px 0 rgba(0, 0, 0, 0.24) inset;
}

.project-create-page :deep(.el-button--primary:active) {
  background:
    linear-gradient(180deg, rgba(190, 190, 196, 0.96), rgba(242, 242, 245, 0.94)),
    #d8d8dd;
  transform: translateY(1px);
}

.project-create-page :deep(.el-button--default) {
  border-color: rgba(255, 255, 255, 0.14);
  background: rgba(255, 255, 255, 0.92);
  color: #1c1c1f;
}
</style>

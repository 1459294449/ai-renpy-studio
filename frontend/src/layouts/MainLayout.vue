<template>
  <el-container class="app-layout" :class="{ 'theme-vintage': themeStore.currentTheme === 'vintage', 'theme-burgundy': themeStore.currentTheme === 'burgundy', 'theme-sakura': themeStore.currentTheme === 'sakura' }">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="sidebar">
      <div class="sidebar-container">
        <!-- Logo -->
        <div class="logo">
          <el-icon size="26" color="#fff">
            <Collection />
          </el-icon>
          <span class="logo-text">AI Ren'Py</span>
        </div>

        <!-- 主菜单 -->
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          background-color="#0f0f0f"
          text-color="rgba(255,255,255,0.6)"
          active-text-color="#fff"
          router
        >
          <el-menu-item index="/projects">
            <el-icon><FolderOpened /></el-icon>
            <span>项目管理</span>
          </el-menu-item>

          <el-menu-item index="/projects/new">
            <el-icon><Plus /></el-icon>
            <span>新建项目</span>
          </el-menu-item>

          <el-menu-item v-if="authStore.isAdmin" index="/users">
            <el-icon><UserFilled /></el-icon>
            <span>用户管理</span>
          </el-menu-item>

          <el-sub-menu v-if="currentProject" index="current-project">
            <template #title>
              <el-icon><Reading /></el-icon>
              <span>当前项目</span>
            </template>

            <el-menu-item :index="`/projects/${currentProject.id}/edit`">
              <el-icon><EditPen /></el-icon>
              <span>节点编辑器</span>
            </el-menu-item>

            <el-menu-item :index="`/projects/${currentProject.id}/characters`">
              <el-icon><User /></el-icon>
              <span>角色管理</span>
            </el-menu-item>

            <el-menu-item :index="`/projects/${currentProject.id}/assets`">
              <el-icon><Picture /></el-icon>
              <span>资源库</span>
            </el-menu-item>

            <el-menu-item :index="`/projects/${currentProject.id}/ai-drafts`">
              <el-icon><MagicStick /></el-icon>
              <span>AI 草稿</span>
            </el-menu-item>

            <el-menu-item :index="`/projects/${currentProject.id}/gui-settings`">
              <el-icon><Setting /></el-icon>
              <span>GUI 设置</span>
            </el-menu-item>

          </el-sub-menu>
        </el-menu>

        <!-- 当前项目信息 -->
        <div v-if="currentProject" class="project-info">
          <el-divider border-style="dashed" />
          <div class="info-item">
            <el-icon><CircleCheck /></el-icon>
            <span class="info-text">{{ currentProject.name }}</span>
          </div>
        </div>
      </div>
    </el-aside>

    <el-container>
      <!-- 顶栏 -->
      <el-header class="topbar" height="60px">
        <div class="topbar-container">
          <!-- 面包屑 -->
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/projects' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentProject">
              {{ currentProject.name }}
            </el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRouteLabel">
              {{ currentRouteLabel }}
            </el-breadcrumb-item>
          </el-breadcrumb>

          <!-- 用户信息 -->
          <div class="topbar-right">
            <button class="theme-toggle" @click="themeStore.toggleTheme()" :title="themeToggleTitle">
              <svg v-if="themeStore.currentTheme === 'burgundy'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2s6 6.5 6 11a6 6 0 0 1-12 0c0-4.5 6-11 6-11z"/></svg>
              <svg v-else-if="themeStore.currentTheme === 'vintage'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/><line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/></svg>
              <svg v-else-if="themeStore.currentTheme === 'sakura'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3c1.5 2 1.5 4 0 6-1.5-2-1.5-4 0-6zM20.5 9c-2 1.5-4 1.5-6 0 2-1.5 4-1.5 6 0zM17.3 19c-1.6-1.9-1.6-3.9 0-5.8 1.6 1.9 1.6 3.9 0 5.8zM6.7 19c1.6-1.9 1.6-3.9 0-5.8-1.6 1.9-1.6 3.9 0 5.8zM3.5 9c2 1.5 4 1.5 6 0-2-1.5-4-1.5-6 0z"/><circle cx="12" cy="12" r="1.6"/></svg>
              <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>
            </button>
            <div class="user-info">
              <el-avatar :size="32">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">
                {{ authStore.user?.displayName }}
                <el-tag
                  v-if="authStore.user?.role"
                  :type="authStore.user.role === 'ADMIN' ? 'danger' : 'info'"
                  size="small"
                  class="role-tag"
                >
                  {{ authStore.user.role }}
                </el-tag>
              </span>
            </div>
            <button class="logout-button" @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              <span>退出登录</span>
            </button>
          </div>
        </div>
      </el-header>

      <!-- 主内容 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Collection,
  FolderOpened,
  Plus,
  Reading,
  EditPen,
  User,
  Picture,
  MagicStick,
  Setting,
  CircleCheck,
  UserFilled,
  SwitchButton
} from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/authStore'
import { useEditorStore } from '../stores/editorStore'
import { useThemeStore } from '../stores/themeStore'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const editorStore = useEditorStore()
const themeStore = useThemeStore()

const currentProject = computed(() => editorStore.currentProject)

const activeMenu = computed(() => route.path)

const themeToggleTitle = computed(() => {
  const map: Record<string, string> = {
    dark: '切换复古主题',
    vintage: '切换酒红主题',
    burgundy: '切换简约白主题',
    sakura: '切换暗黑主题'
  }
  return map[themeStore.currentTheme]
})

const currentRouteLabel = computed(() => {
  const map: Record<string, string> = {
    Projects: '项目列表',
    ProjectCreate: '新建项目',
    ProjectEdit: '节点编辑器',
    CharacterList: '角色管理',
    AssetLibrary: '资源库',
    AiDraftHub: 'AI 草稿',
    GuiSettings: 'GUI 设置',
    UserManagement: '用户管理'
  }
  return map[(route.name as string) ?? ''] ?? ''
})

function handleLogout() {
  authStore.logout()
  editorStore.setCurrentProject(null)
  router.push('/')
}
</script>

<style scoped>
.app-layout {
  height: 100vh;
  overflow: hidden;
}

/* 侧边栏 */
.sidebar {
  background-color: #0f0f0f;
  color: #fff;
  border-right: 1px solid rgba(255, 255, 255, 0.06);
}

.sidebar-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  color: #fff;
}

.sidebar-menu {
  flex: 1;
  border-right: none;
}

.sidebar-menu :deep(.el-menu) {
  background-color: transparent !important;
}

.sidebar-menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.6) !important;
  background-color: transparent !important;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  color: #fff !important;
  background-color: rgba(255, 255, 255, 0.06) !important;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  color: #fff !important;
  background-color: rgba(255, 255, 255, 0.1) !important;
}

.sidebar-menu :deep(.el-sub-menu__title) {
  color: rgba(255, 255, 255, 0.6) !important;
}

.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.06) !important;
  color: #fff !important;
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item) {
  background-color: rgba(255, 255, 255, 0.03) !important;
  min-width: 100%;
}

.sidebar-menu :deep(.el-sub-menu .el-menu) {
  background-color: transparent !important;
}

.project-info {
  padding: 0 16px 16px;
}

.project-info :deep(.el-divider) {
  border-color: rgba(255, 255, 255, 0.08);
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.5);
  font-size: 12px;
}

.info-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 顶栏 */
.topbar {
  background-color: #0f0f0f;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  padding: 0 20px;
}

.topbar-container {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.breadcrumb {
  font-size: 14px;
}

.breadcrumb :deep(.el-breadcrumb__inner),
.breadcrumb :deep(.el-breadcrumb__separator) {
  color: rgba(255, 255, 255, 0.4) !important;
}

.breadcrumb :deep(.el-breadcrumb__inner a),
.breadcrumb :deep(.el-breadcrumb__inner.is-link) {
  color: rgba(255, 255, 255, 0.6) !important;
  font-weight: 500;
}

.breadcrumb :deep(.el-breadcrumb__inner a:hover) {
  color: #fff !important;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: rgba(255, 255, 255, 0.06);
}

.username {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.user-info :deep(.el-icon) {
  color: rgba(255, 255, 255, 0.5);
}

.role-tag {
  margin-left: 4px;
}

.logout-button {
  height: 38px;
  padding: 8px 20px;
  border-radius: 8px;
  border: none;
  background: linear-gradient(135deg, #ffffff, #e8e8e8);
  color: #0f0f0f;
  font-size: 16px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  box-shadow: 0 8px 24px rgba(255, 255, 255, 0.12);
  transition: all 0.3s ease;
}

.logout-button:hover {
  color: #0f0f0f;
  transform: translateY(-1px);
  box-shadow: 0 10px 28px rgba(255, 255, 255, 0.18);
}

.logout-button :deep(.el-icon) {
  font-size: 15px;
}

/* 主内容 */
.main-content {
  background-color: #0a0a0a;
  padding: 20px;
  overflow-y: auto;
}

/* ===== Theme Toggle ===== */
.theme-toggle {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: rgba(255, 255, 255, 0.6);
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

/* ===== Vintage Theme ===== */
.theme-vintage .sidebar {
  background-color: #111A19;
  border-right-color: rgba(187, 104, 48, 0.15);
}

.theme-vintage .logo-text {
  color: #E8E0C8;
}

.theme-vintage .sidebar-menu :deep(.el-menu-item) {
  color: #809076 !important;
}

.theme-vintage .sidebar-menu :deep(.el-menu-item:hover) {
  color: #E8E0C8 !important;
  background-color: rgba(187, 104, 48, 0.1) !important;
}

.theme-vintage .sidebar-menu :deep(.el-menu-item.is-active) {
  color: #E8E0C8 !important;
  background-color: rgba(187, 104, 48, 0.18) !important;
}

.theme-vintage .sidebar-menu :deep(.el-sub-menu__title) {
  color: #809076 !important;
}

.theme-vintage .sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(187, 104, 48, 0.1) !important;
  color: #E8E0C8 !important;
}

.theme-vintage .sidebar-menu :deep(.el-sub-menu .el-menu-item) {
  background-color: rgba(128, 144, 118, 0.04) !important;
}

.theme-vintage .info-item {
  color: rgba(232, 224, 200, 0.5);
}

.theme-vintage .project-info :deep(.el-divider) {
  border-color: rgba(187, 104, 48, 0.12);
}

.theme-vintage .topbar {
  background-color: #111A19;
  border-bottom-color: rgba(187, 104, 48, 0.15);
}

.theme-vintage .breadcrumb :deep(.el-breadcrumb__inner),
.theme-vintage .breadcrumb :deep(.el-breadcrumb__separator) {
  color: rgba(232, 224, 200, 0.4) !important;
}

.theme-vintage .breadcrumb :deep(.el-breadcrumb__inner a),
.theme-vintage .breadcrumb :deep(.el-breadcrumb__inner.is-link) {
  color: rgba(232, 224, 200, 0.6) !important;
}

.theme-vintage .breadcrumb :deep(.el-breadcrumb__inner a:hover) {
  color: #E8E0C8 !important;
}

.theme-vintage .username {
  color: rgba(232, 224, 200, 0.7);
}

.theme-vintage .user-info :deep(.el-icon) {
  color: rgba(232, 224, 200, 0.5);
}

.theme-vintage .user-info:hover {
  background-color: rgba(187, 104, 48, 0.1);
}

.theme-vintage .theme-toggle {
  background: rgba(187, 104, 48, 0.1);
  border-color: rgba(187, 104, 48, 0.3);
  color: #BB6830;
}

.theme-vintage .theme-toggle:hover {
  background: rgba(187, 104, 48, 0.2);
  color: #d4803e;
}

.theme-vintage .logout-button {
  background: linear-gradient(135deg, #BB6830, #d4803e);
  color: #fff;
  box-shadow: 0 8px 22px rgba(187, 104, 48, 0.22);
}

.theme-vintage .logout-button:hover {
  color: #fff;
  box-shadow: 0 10px 28px rgba(187, 104, 48, 0.3);
}

.theme-vintage .main-content {
  background-color: #0d1412;
}

/* ===== Burgundy Theme ===== */
.theme-burgundy .sidebar {
  background-color: #1b0813;
  border-right-color: rgba(177, 77, 104, 0.16);
}

.theme-burgundy .logo-text {
  color: #fff7fa;
}

.theme-burgundy .sidebar-menu :deep(.el-menu-item) {
  color: #d7b6bf !important;
}

.theme-burgundy .sidebar-menu :deep(.el-menu-item:hover) {
  color: #fff7fa !important;
  background-color: rgba(177, 77, 104, 0.11) !important;
}

.theme-burgundy .sidebar-menu :deep(.el-menu-item.is-active) {
  color: #fff1f4 !important;
  background-color: rgba(177, 77, 104, 0.2) !important;
}

.theme-burgundy .sidebar-menu :deep(.el-sub-menu__title) {
  color: #d7b6bf !important;
}

.theme-burgundy .sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(177, 77, 104, 0.11) !important;
  color: #fff7fa !important;
}

.theme-burgundy .sidebar-menu :deep(.el-sub-menu .el-menu-item) {
  background-color: rgba(109, 31, 58, 0.05) !important;
}

.theme-burgundy .info-item {
  color: rgba(255, 247, 250, 0.66);
}

.theme-burgundy .project-info :deep(.el-divider) {
  border-color: rgba(177, 77, 104, 0.14);
}

.theme-burgundy .topbar {
  background-color: #1b0813;
  border-bottom-color: rgba(177, 77, 104, 0.16);
}

.theme-burgundy .breadcrumb :deep(.el-breadcrumb__inner),
.theme-burgundy .breadcrumb :deep(.el-breadcrumb__separator) {
  color: rgba(255, 247, 250, 0.54) !important;
}

.theme-burgundy .breadcrumb :deep(.el-breadcrumb__inner a),
.theme-burgundy .breadcrumb :deep(.el-breadcrumb__inner.is-link) {
  color: rgba(255, 247, 250, 0.76) !important;
}

.theme-burgundy .breadcrumb :deep(.el-breadcrumb__inner a:hover) {
  color: #fff7fa !important;
}

.theme-burgundy .username {
  color: rgba(255, 247, 250, 0.88);
}

.theme-burgundy .user-info :deep(.el-icon) {
  color: rgba(255, 247, 250, 0.66);
}

.theme-burgundy .user-info:hover {
  background-color: rgba(177, 77, 104, 0.11);
}

.theme-burgundy .theme-toggle {
  background: rgba(177, 77, 104, 0.11);
  border-color: rgba(177, 77, 104, 0.32);
  color: #b14d68;
}

.theme-burgundy .theme-toggle:hover {
  background: rgba(177, 77, 104, 0.22);
  color: #dc6d86;
}

.theme-burgundy .logout-button {
  background: linear-gradient(135deg, #b14d68, #dc6d86);
  color: #fff;
  box-shadow: 0 8px 22px rgba(177, 77, 104, 0.24);
}

.theme-burgundy .logout-button:hover {
  color: #fff7fa;
  box-shadow: 0 10px 28px rgba(177, 77, 104, 0.34);
}

.theme-burgundy .main-content {
  background-color: #15060e;
}

/* ===== Sakura (简约白) Theme ===== */
.theme-sakura .sidebar {
  background-color: #ffffff;
  border-right-color: rgba(244, 143, 177, 0.18);
}

.theme-sakura .logo {
  border-bottom-color: rgba(244, 143, 177, 0.16);
}

.theme-sakura .logo :deep(.el-icon) {
  color: #ec6f9e !important;
}

.theme-sakura .logo-text {
  color: #4a3b41;
}

.theme-sakura .sidebar-menu {
  background-color: #ffffff !important;
}

.theme-sakura .sidebar-menu :deep(.el-menu-item) {
  color: #8a7780 !important;
}

.theme-sakura .sidebar-menu :deep(.el-menu-item:hover) {
  color: #ec407a !important;
  background-color: rgba(244, 143, 177, 0.1) !important;
}

.theme-sakura .sidebar-menu :deep(.el-menu-item.is-active) {
  color: #d81b60 !important;
  background-color: rgba(244, 143, 177, 0.16) !important;
}

.theme-sakura .sidebar-menu :deep(.el-sub-menu__title) {
  color: #8a7780 !important;
}

.theme-sakura .sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(244, 143, 177, 0.1) !important;
  color: #ec407a !important;
}

.theme-sakura .sidebar-menu :deep(.el-sub-menu .el-menu-item) {
  background-color: rgba(244, 143, 177, 0.04) !important;
}

.theme-sakura .info-item {
  color: rgba(74, 59, 65, 0.55);
}

.theme-sakura .project-info :deep(.el-divider) {
  border-color: rgba(244, 143, 177, 0.16);
}

.theme-sakura .topbar {
  background-color: #ffffff;
  border-bottom-color: rgba(244, 143, 177, 0.18);
}

.theme-sakura .breadcrumb :deep(.el-breadcrumb__inner),
.theme-sakura .breadcrumb :deep(.el-breadcrumb__separator) {
  color: rgba(74, 59, 65, 0.45) !important;
}

.theme-sakura .breadcrumb :deep(.el-breadcrumb__inner a),
.theme-sakura .breadcrumb :deep(.el-breadcrumb__inner.is-link) {
  color: rgba(74, 59, 65, 0.7) !important;
}

.theme-sakura .breadcrumb :deep(.el-breadcrumb__inner a:hover) {
  color: #d81b60 !important;
}

.theme-sakura .username {
  color: rgba(74, 59, 65, 0.78);
}

.theme-sakura .user-info :deep(.el-icon) {
  color: rgba(74, 59, 65, 0.5);
}

.theme-sakura .user-info:hover {
  background-color: rgba(244, 143, 177, 0.1);
}

.theme-sakura .theme-toggle {
  background: rgba(244, 143, 177, 0.12);
  border-color: rgba(244, 143, 177, 0.32);
  color: #ec407a;
}

.theme-sakura .theme-toggle:hover {
  background: rgba(244, 143, 177, 0.22);
  color: #d81b60;
}

.theme-sakura .logout-button {
  background: linear-gradient(135deg, #f48fb1, #ec6f9e);
  color: #fff;
  box-shadow: 0 8px 22px rgba(244, 143, 177, 0.28);
}

.theme-sakura .logout-button:hover {
  color: #fff;
  box-shadow: 0 10px 28px rgba(244, 143, 177, 0.4);
}

.theme-sakura .main-content {
  background-color: #fdf7f9;
}

</style>

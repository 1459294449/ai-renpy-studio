import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'Home',
      component: () => import('../views/HomeView.vue')
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/LoginView.vue')
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/RegisterView.vue')
    },
    {
      path: '/',
      component: () => import('../layouts/MainLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: 'projects',
          name: 'Projects',
          component: () => import('../views/ProjectListView.vue')
        },
        {
          path: 'projects/new',
          name: 'ProjectCreate',
          component: () => import('../views/ProjectCreateView.vue')
        },
        {
          path: 'projects/:projectId/edit',
          name: 'ProjectEdit',
          component: () => import('../views/ProjectEditorView.vue')
        },
        {
          path: 'projects/:projectId/characters',
          name: 'CharacterList',
          component: () => import('../views/CharacterListView.vue')
        },
        {
          path: 'projects/:projectId/assets',
          name: 'AssetLibrary',
          component: () => import('../views/AssetLibraryView.vue')
        },
        {
          path: 'projects/:projectId/ai-drafts',
          name: 'AiDraftHub',
          component: () => import('../views/AiDraftHubView.vue')
        },
        {
          path: 'projects/:projectId/gui-settings',
          name: 'GuiSettings',
          component: () => import('../views/GuiSettingsView.vue')
        },
        {
          path: 'users',
          name: 'UserManagement',
          component: () => import('../views/UserManagementView.vue'),
          meta: { requiresAdmin: true }
        }
      ]
    }
  ]
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.path === '/' || to.path === '/login' || to.path === '/register') {
    if ((to.path === '/login' || to.path === '/register') && token) {
      next('/projects')
      return
    }
    next()
    return
  }

  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!token) {
      next('/login')
      return
    }
    // 管理员专属页面校验
    if (to.matched.some(record => record.meta.requiresAdmin)) {
      const stored = localStorage.getItem('user')
      const role = stored ? JSON.parse(stored).role : null
      if (role !== 'ADMIN') {
        next('/projects')
        return
      }
    }
    next()
  } else {
    next()
  }
})

export default router

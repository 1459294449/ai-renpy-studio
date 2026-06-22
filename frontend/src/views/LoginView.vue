<template>
  <div
    class="login-page"
    :class="{
      'theme-vintage': themeStore.currentTheme === 'vintage',
      'theme-burgundy': themeStore.currentTheme === 'burgundy',
      'theme-sakura': themeStore.currentTheme === 'sakura'
    }"
  >
    <div class="login-card">
      <h2 class="page-heading">登录</h2>

      <form class="login-form" @submit.prevent="handleLogin">
        <div class="form-group">
          <label class="form-label"><span class="required">*</span> 用户名</label>
          <input
            v-model="loginForm.username"
            class="form-input"
            type="text"
            placeholder="请输入用户名"
          />
        </div>
        <div class="form-group">
          <label class="form-label"><span class="required">*</span> 密码</label>
          <input
            v-model="loginForm.password"
            class="form-input"
            type="password"
            placeholder="请输入密码"
          />
        </div>
        <button class="submit-btn" type="submit" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>

      <!-- 错误提示 -->
      <div v-if="error" class="error-msg">{{ error }}</div>

      <p class="switch-hint">还没有账号？<router-link to="/register" class="switch-link">去注册</router-link></p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../api/authApi'
import { useAuthStore } from '../stores/authStore'
import { useThemeStore } from '../stores/themeStore'

const router = useRouter()
const authStore = useAuthStore()
const themeStore = useThemeStore()

const loading = ref(false)
const error = ref('')

const loginForm = reactive({
  username: '',
  password: ''
})

async function handleLogin() {
  error.value = ''
  if (!loginForm.username || !loginForm.password) {
    error.value = '请填写用户名和密码'
    return
  }
  loading.value = true
  try {
    const res = await authApi.login(loginForm)
    authStore.setUser(res.data.user, res.data.token)
    router.push('/projects')
  } catch (e: any) {
    error.value = e.response?.data?.error || '登录失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  --login-bg:
    radial-gradient(circle at 50% 45%, rgba(70, 80, 120, 0.16), transparent 35%),
    linear-gradient(180deg, #0a0a0a, #050505);
  --login-card-light: rgba(255, 255, 255, 0.105);
  --login-card-dark: rgba(255, 255, 255, 0.025);
  --login-card-border: rgba(255, 255, 255, 0.13);
  --login-card-highlight: rgba(255, 255, 255, 0.18);
  --login-card-shadow: rgba(0, 0, 0, 0.52);
  --login-text: #ffffff;
  --login-text-secondary: rgba(255, 255, 255, 0.7);
  --login-text-muted: rgba(255, 255, 255, 0.42);
  --login-accent: #ffffff;
  --login-accent-strong: #ffffff;
  --login-input-bg: rgba(255, 255, 255, 0.07);
  --login-input-autofill-bg: #191919;
  --login-input-bg-focus: rgba(255, 255, 255, 0.1);
  --login-input-border: rgba(255, 255, 255, 0.16);
  --login-input-border-focus: rgba(255, 255, 255, 0.38);
  --login-button-bg: #ffffff;
  --login-button-color: #0a0a0a;
  --login-button-shadow: rgba(255, 255, 255, 0.18);

  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--login-bg);
  color: var(--login-text);
  padding: 32px;
  position: relative;
  overflow: hidden;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background:
    linear-gradient(112deg, var(--login-card-light) 0%, rgba(255, 255, 255, 0.045) 46%, var(--login-card-dark) 100%);
  border: 1px solid var(--login-card-border);
  border-radius: 24px;
  padding: 40px 36px;
  position: relative;
  z-index: 2;
  overflow: hidden;
  isolation: isolate;
  backdrop-filter: blur(26px) saturate(1.25);
  -webkit-backdrop-filter: blur(26px) saturate(1.25);
  box-shadow:
    0 24px 72px var(--login-card-shadow),
    inset 0 1px 0 var(--login-card-highlight);
}

.login-card::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -1;
  background:
    linear-gradient(90deg, rgba(255, 255, 255, 0.12) 0%, rgba(255, 255, 255, 0.035) 42%, rgba(0, 0, 0, 0.16) 100%),
    radial-gradient(circle at 16% 0%, var(--login-card-highlight), transparent 34%);
  opacity: 0.72;
}

.login-card::after {
  content: '';
  position: absolute;
  inset: 1px;
  z-index: -1;
  border-radius: 23px;
  border: 1px solid rgba(255, 255, 255, 0.06);
  pointer-events: none;
}

.page-heading {
  margin: 0 0 32px;
  font-size: 24px;
  font-weight: 600;
  color: var(--login-text);
  text-align: center;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--login-text-secondary);
}

.required {
  color: var(--login-accent);
  margin-right: 2px;
}

.form-input {
  width: 100%;
  padding: 12px 14px;
  border: 1px solid var(--login-input-border);
  border-radius: 10px;
  background: var(--login-input-bg);
  color: var(--login-text);
  font-size: 15px;
  outline: none;
  transition: all 0.2s;
  box-sizing: border-box;
}

.form-input::placeholder {
  color: rgba(255, 255, 255, 0.25);
}

.form-input:focus {
  border-color: var(--login-input-border-focus);
  background: var(--login-input-bg-focus);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--login-accent) 15%, transparent);
}

.form-input:-webkit-autofill,
.form-input:-webkit-autofill:hover,
.form-input:-webkit-autofill:focus {
  border-color: var(--login-input-border);
  -webkit-text-fill-color: var(--login-text);
  caret-color: var(--login-text);
  box-shadow:
    0 0 0 1000px var(--login-input-autofill-bg) inset,
    0 0 0 1px var(--login-input-border) inset;
  transition: background-color 9999s ease-out;
}

.submit-btn {
  margin-top: 8px;
  width: 100%;
  padding: 13px 0;
  border: none;
  border-radius: 10px;
  background: var(--login-button-bg);
  color: var(--login-button-color);
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 20px var(--login-button-shadow);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.error-msg {
  margin-top: 16px;
  padding: 10px 14px;
  background: rgba(248, 113, 113, 0.1);
  border: 1px solid rgba(248, 113, 113, 0.2);
  border-radius: 8px;
  color: #f87171;
  font-size: 14px;
  text-align: center;
}

.switch-hint {
  margin-top: 20px;
  text-align: center;
  font-size: 14px;
  color: var(--login-text-muted);
}

.switch-link {
  color: var(--login-accent-strong);
  text-decoration: none;
  font-weight: 500;
}

.switch-link:hover {
  color: var(--login-text);
  text-decoration: underline;
}

/* ===== Vintage Theme ===== */
.theme-vintage.login-page {
  --login-bg:
    radial-gradient(circle at 22% 20%, rgba(187, 104, 48, 0.18), transparent 32%),
    radial-gradient(circle at 74% 72%, rgba(128, 144, 118, 0.14), transparent 34%),
    linear-gradient(180deg, #111a19, #0d1412);
  --login-card-light: rgba(232, 224, 200, 0.14);
  --login-card-dark: rgba(17, 26, 25, 0.44);
  --login-card-border: rgba(187, 104, 48, 0.22);
  --login-card-highlight: rgba(232, 224, 200, 0.2);
  --login-card-shadow: rgba(0, 0, 0, 0.46);
  --login-text: #e8e0c8;
  --login-text-secondary: rgba(232, 224, 200, 0.78);
  --login-text-muted: rgba(232, 224, 200, 0.48);
  --login-accent: #d4803e;
  --login-accent-strong: #e3a46f;
  --login-input-bg: rgba(232, 224, 200, 0.07);
  --login-input-autofill-bg: #1b251f;
  --login-input-bg-focus: rgba(232, 224, 200, 0.105);
  --login-input-border: rgba(187, 104, 48, 0.22);
  --login-input-border-focus: rgba(212, 128, 62, 0.48);
  --login-button-bg: linear-gradient(135deg, #bb6830, #d4803e);
  --login-button-color: #fff;
  --login-button-shadow: rgba(187, 104, 48, 0.34);
}

/* ===== Burgundy Theme ===== */
.theme-burgundy.login-page {
  --login-bg:
    radial-gradient(circle at 18% 22%, rgba(177, 77, 104, 0.24), transparent 34%),
    radial-gradient(circle at 78% 74%, rgba(220, 109, 134, 0.12), transparent 30%),
    linear-gradient(180deg, #1b0813, #15060e);
  --login-card-light: rgba(255, 247, 250, 0.13);
  --login-card-dark: rgba(27, 8, 19, 0.5);
  --login-card-border: rgba(177, 77, 104, 0.24);
  --login-card-highlight: rgba(255, 247, 250, 0.2);
  --login-card-shadow: rgba(0, 0, 0, 0.54);
  --login-text: #fff7fa;
  --login-text-secondary: rgba(255, 247, 250, 0.82);
  --login-text-muted: rgba(255, 247, 250, 0.5);
  --login-accent: #dc6d86;
  --login-accent-strong: #f08fa4;
  --login-input-bg: rgba(177, 77, 104, 0.08);
  --login-input-autofill-bg: #2a0d1a;
  --login-input-bg-focus: rgba(177, 77, 104, 0.12);
  --login-input-border: rgba(177, 77, 104, 0.22);
  --login-input-border-focus: rgba(220, 109, 134, 0.5);
  --login-button-bg: linear-gradient(135deg, #8d2948, #b14d68);
  --login-button-color: #fff;
  --login-button-shadow: rgba(177, 77, 104, 0.36);
}

/* ===== Sakura (简约白) Theme ===== */
.theme-sakura.login-page {
  --login-bg:
    radial-gradient(circle at 22% 20%, rgba(244, 143, 177, 0.22), transparent 34%),
    radial-gradient(circle at 78% 74%, rgba(255, 205, 220, 0.3), transparent 32%),
    linear-gradient(180deg, #fff5f8, #fdeef3);
  --login-card-light: rgba(255, 255, 255, 0.92);
  --login-card-dark: rgba(255, 245, 248, 0.86);
  --login-card-border: rgba(244, 143, 177, 0.28);
  --login-card-highlight: rgba(255, 255, 255, 0.9);
  --login-card-shadow: rgba(244, 143, 177, 0.22);
  --login-text: #4a3b41;
  --login-text-secondary: rgba(74, 59, 65, 0.8);
  --login-text-muted: rgba(74, 59, 65, 0.5);
  --login-accent: #ec407a;
  --login-accent-strong: #d81b60;
  --login-input-bg: #ffffff;
  --login-input-autofill-bg: #fff;
  --login-input-bg-focus: #fff;
  --login-input-border: rgba(244, 143, 177, 0.3);
  --login-input-border-focus: rgba(236, 64, 122, 0.55);
  --login-button-bg: linear-gradient(135deg, #f48fb1, #ec6f9e);
  --login-button-color: #fff;
  --login-button-shadow: rgba(244, 143, 177, 0.4);
}

.theme-sakura.login-page .form-input::placeholder {
  color: rgba(74, 59, 65, 0.38);
}

</style>

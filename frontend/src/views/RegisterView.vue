<template>
  <div
    class="register-page"
    :class="{
      'theme-vintage': themeStore.currentTheme === 'vintage',
      'theme-burgundy': themeStore.currentTheme === 'burgundy',
      'theme-sakura': themeStore.currentTheme === 'sakura'
    }"
  >
    <div class="register-card">
      <h2 class="page-heading">注册</h2>

      <form class="register-form" @submit.prevent="handleRegister">
        <div class="form-group">
          <label class="form-label"><span class="required">*</span> 用户名</label>
          <input
            v-model="registerForm.username"
            class="form-input"
            type="text"
            placeholder="字母开头，可含数字下划线"
          />
        </div>
        <div class="form-group">
          <label class="form-label">展示名（可选）</label>
          <input
            v-model="registerForm.displayName"
            class="form-input"
            type="text"
            placeholder="他人看到的名字"
          />
        </div>
        <div class="form-group">
          <label class="form-label">邮箱（可选）</label>
          <input
            v-model="registerForm.email"
            class="form-input"
            type="email"
            placeholder="example@domain.com"
          />
        </div>
        <div class="form-group">
          <label class="form-label"><span class="required">*</span> 密码</label>
          <input
            v-model="registerForm.password"
            class="form-input"
            type="password"
            placeholder="至少 6 位"
          />
        </div>
        <div class="form-group">
          <label class="form-label"><span class="required">*</span> 确认密码</label>
          <input
            v-model="registerForm.confirmPassword"
            class="form-input"
            type="password"
            placeholder="再次输入密码"
          />
        </div>
        <button class="submit-btn" type="submit" :disabled="loading">
          {{ loading ? '注册中...' : '注册' }}
        </button>
      </form>

      <!-- 错误提示 -->
      <div v-if="error" class="error-msg">{{ error }}</div>
      <!-- 成功提示 -->
      <div v-if="success" class="success-msg">{{ success }}</div>

      <p class="switch-hint">已有账号？<router-link to="/login" class="switch-link">去登录</router-link></p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../api/authApi'
import { useThemeStore } from '../stores/themeStore'

const router = useRouter()
const themeStore = useThemeStore()

const loading = ref(false)
const error = ref('')
const success = ref('')

const registerForm = reactive({
  username: '',
  displayName: '',
  email: '',
  password: '',
  confirmPassword: ''
})

async function handleRegister() {
  error.value = ''
  success.value = ''
  if (!registerForm.username || !registerForm.password || !registerForm.confirmPassword) {
    error.value = '请填写所有必填项'
    return
  }
  if (registerForm.password.length < 6) {
    error.value = '密码至少 6 位'
    return
  }
  if (registerForm.password !== registerForm.confirmPassword) {
    error.value = '两次密码输入不一致'
    return
  }
  loading.value = true
  try {
    await authApi.register({
      username: registerForm.username,
      password: registerForm.password,
      displayName: registerForm.displayName || undefined,
      email: registerForm.email || undefined
    })
    success.value = '注册成功，即将跳转登录...'
    setTimeout(() => {
      router.push('/login')
    }, 1500)
  } catch (e: any) {
    error.value = e.response?.data?.error || '注册失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  --register-bg:
    radial-gradient(circle at 50% 45%, rgba(70, 80, 120, 0.16), transparent 35%),
    linear-gradient(180deg, #0a0a0a, #050505);
  --register-card-light: rgba(255, 255, 255, 0.105);
  --register-card-dark: rgba(255, 255, 255, 0.025);
  --register-card-border: rgba(255, 255, 255, 0.13);
  --register-card-highlight: rgba(255, 255, 255, 0.18);
  --register-card-shadow: rgba(0, 0, 0, 0.52);
  --register-text: #ffffff;
  --register-text-secondary: rgba(255, 255, 255, 0.7);
  --register-text-muted: rgba(255, 255, 255, 0.42);
  --register-accent: #ffffff;
  --register-accent-strong: #ffffff;
  --register-input-bg: rgba(255, 255, 255, 0.07);
  --register-input-autofill-bg: #191919;
  --register-input-bg-focus: rgba(255, 255, 255, 0.1);
  --register-input-border: rgba(255, 255, 255, 0.16);
  --register-input-border-focus: rgba(255, 255, 255, 0.38);
  --register-button-bg: #ffffff;
  --register-button-color: #0a0a0a;
  --register-button-shadow: rgba(255, 255, 255, 0.18);
  --register-success: #4ade80;
  --register-success-bg: rgba(74, 222, 128, 0.1);
  --register-success-border: rgba(74, 222, 128, 0.2);

  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--register-bg);
  color: var(--register-text);
  padding: 32px;
  position: relative;
  overflow: hidden;
}

.register-card {
  width: 100%;
  max-width: 420px;
  background:
    linear-gradient(112deg, var(--register-card-light) 0%, rgba(255, 255, 255, 0.045) 46%, var(--register-card-dark) 100%);
  border: 1px solid var(--register-card-border);
  border-radius: 24px;
  padding: 40px 36px;
  position: relative;
  z-index: 2;
  overflow: hidden;
  isolation: isolate;
  backdrop-filter: blur(26px) saturate(1.25);
  -webkit-backdrop-filter: blur(26px) saturate(1.25);
  box-shadow:
    0 24px 72px var(--register-card-shadow),
    inset 0 1px 0 var(--register-card-highlight);
}

.register-card::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -1;
  background:
    linear-gradient(90deg, rgba(255, 255, 255, 0.12) 0%, rgba(255, 255, 255, 0.035) 42%, rgba(0, 0, 0, 0.16) 100%),
    radial-gradient(circle at 16% 0%, var(--register-card-highlight), transparent 34%);
  opacity: 0.72;
}

.register-card::after {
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
  color: var(--register-text);
  text-align: center;
}

.register-form {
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
  color: var(--register-text-secondary);
}

.required {
  color: var(--register-accent);
  margin-right: 2px;
}

.form-input {
  width: 100%;
  padding: 12px 14px;
  border: 1px solid var(--register-input-border);
  border-radius: 10px;
  background: var(--register-input-bg);
  color: var(--register-text);
  font-size: 15px;
  outline: none;
  transition: all 0.2s;
  box-sizing: border-box;
}

.form-input::placeholder {
  color: rgba(255, 255, 255, 0.25);
}

.form-input:focus {
  border-color: var(--register-input-border-focus);
  background: var(--register-input-bg-focus);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--register-accent) 15%, transparent);
}

.form-input:-webkit-autofill,
.form-input:-webkit-autofill:hover,
.form-input:-webkit-autofill:focus {
  border-color: var(--register-input-border);
  -webkit-text-fill-color: var(--register-text);
  caret-color: var(--register-text);
  box-shadow:
    0 0 0 1000px var(--register-input-autofill-bg) inset,
    0 0 0 1px var(--register-input-border) inset;
  transition: background-color 9999s ease-out;
}

.submit-btn {
  margin-top: 8px;
  width: 100%;
  padding: 13px 0;
  border: none;
  border-radius: 10px;
  background: var(--register-button-bg);
  color: var(--register-button-color);
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 20px var(--register-button-shadow);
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

.success-msg {
  margin-top: 16px;
  padding: 10px 14px;
  background: var(--register-success-bg);
  border: 1px solid var(--register-success-border);
  border-radius: 8px;
  color: var(--register-success);
  font-size: 14px;
  text-align: center;
}

.switch-hint {
  margin-top: 20px;
  text-align: center;
  font-size: 14px;
  color: var(--register-text-muted);
}

.switch-link {
  color: var(--register-accent-strong);
  text-decoration: none;
  font-weight: 500;
}

.switch-link:hover {
  color: var(--register-text);
  text-decoration: underline;
}

/* ===== Vintage Theme ===== */
.theme-vintage.register-page {
  --register-bg:
    radial-gradient(circle at 22% 20%, rgba(187, 104, 48, 0.18), transparent 32%),
    radial-gradient(circle at 74% 72%, rgba(128, 144, 118, 0.14), transparent 34%),
    linear-gradient(180deg, #111a19, #0d1412);
  --register-card-light: rgba(232, 224, 200, 0.14);
  --register-card-dark: rgba(17, 26, 25, 0.44);
  --register-card-border: rgba(187, 104, 48, 0.22);
  --register-card-highlight: rgba(232, 224, 200, 0.2);
  --register-card-shadow: rgba(0, 0, 0, 0.46);
  --register-text: #e8e0c8;
  --register-text-secondary: rgba(232, 224, 200, 0.78);
  --register-text-muted: rgba(232, 224, 200, 0.48);
  --register-accent: #d4803e;
  --register-accent-strong: #e3a46f;
  --register-input-bg: rgba(232, 224, 200, 0.07);
  --register-input-autofill-bg: #1b251f;
  --register-input-bg-focus: rgba(232, 224, 200, 0.105);
  --register-input-border: rgba(187, 104, 48, 0.22);
  --register-input-border-focus: rgba(212, 128, 62, 0.48);
  --register-button-bg: linear-gradient(135deg, #bb6830, #d4803e);
  --register-button-color: #fff;
  --register-button-shadow: rgba(187, 104, 48, 0.34);
  --register-success: #a8d67a;
  --register-success-bg: rgba(128, 144, 118, 0.12);
  --register-success-border: rgba(128, 144, 118, 0.24);
}

/* ===== Burgundy Theme ===== */
.theme-burgundy.register-page {
  --register-bg:
    radial-gradient(circle at 18% 22%, rgba(177, 77, 104, 0.24), transparent 34%),
    radial-gradient(circle at 78% 74%, rgba(220, 109, 134, 0.12), transparent 30%),
    linear-gradient(180deg, #1b0813, #15060e);
  --register-card-light: rgba(255, 247, 250, 0.13);
  --register-card-dark: rgba(27, 8, 19, 0.5);
  --register-card-border: rgba(177, 77, 104, 0.24);
  --register-card-highlight: rgba(255, 247, 250, 0.2);
  --register-card-shadow: rgba(0, 0, 0, 0.54);
  --register-text: #fff7fa;
  --register-text-secondary: rgba(255, 247, 250, 0.82);
  --register-text-muted: rgba(255, 247, 250, 0.5);
  --register-accent: #dc6d86;
  --register-accent-strong: #f08fa4;
  --register-input-bg: rgba(177, 77, 104, 0.08);
  --register-input-autofill-bg: #2a0d1a;
  --register-input-bg-focus: rgba(177, 77, 104, 0.12);
  --register-input-border: rgba(177, 77, 104, 0.22);
  --register-input-border-focus: rgba(220, 109, 134, 0.5);
  --register-button-bg: linear-gradient(135deg, #8d2948, #b14d68);
  --register-button-color: #fff;
  --register-button-shadow: rgba(177, 77, 104, 0.36);
  --register-success: #f4b6c4;
  --register-success-bg: rgba(220, 109, 134, 0.1);
  --register-success-border: rgba(220, 109, 134, 0.22);
}

/* ===== Sakura (简约白) Theme ===== */
.theme-sakura.register-page {
  --register-bg:
    radial-gradient(circle at 18% 20%, rgba(244, 143, 177, 0.22), transparent 36%),
    radial-gradient(circle at 80% 76%, rgba(255, 205, 220, 0.32), transparent 32%),
    linear-gradient(180deg, #fff5f8, #fdeef3);
  --register-card-light: rgba(255, 255, 255, 0.92);
  --register-card-dark: rgba(255, 245, 248, 0.86);
  --register-card-border: rgba(244, 143, 177, 0.28);
  --register-card-highlight: rgba(255, 255, 255, 0.9);
  --register-card-shadow: rgba(244, 143, 177, 0.22);
  --register-text: #4a3b41;
  --register-text-secondary: rgba(74, 59, 65, 0.8);
  --register-text-muted: rgba(74, 59, 65, 0.5);
  --register-accent: #ec407a;
  --register-accent-strong: #d81b60;
  --register-input-bg: #ffffff;
  --register-input-autofill-bg: #fff;
  --register-input-bg-focus: #fff;
  --register-input-border: rgba(244, 143, 177, 0.3);
  --register-input-border-focus: rgba(236, 64, 122, 0.55);
  --register-button-bg: linear-gradient(135deg, #f48fb1, #ec6f9e);
  --register-button-color: #fff;
  --register-button-shadow: rgba(244, 143, 177, 0.4);
  --register-success: #d81b60;
  --register-success-bg: rgba(244, 143, 177, 0.14);
  --register-success-border: rgba(244, 143, 177, 0.3);
}

.theme-sakura.register-page .form-input::placeholder {
  color: rgba(74, 59, 65, 0.38);
}

</style>

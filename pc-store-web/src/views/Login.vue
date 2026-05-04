<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { login } from '../api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const form = ref({ username: '', password: '' })
const loading = ref(false)

async function handleLogin() {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('Please enter username and password')
    return
  }
  loading.value = true
  try {
    const res = await login(form.value.username, form.value.password)
    userStore.setLogin(res.data)
    ElMessage.success('Login successful')
    const redirect = route.query.redirect as string
    router.push(redirect || '/')
  } catch (e) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-header">
        <div class="auth-logo">
          <el-icon size="24" color="#fff"><Monitor /></el-icon>
        </div>
        <h2>Welcome back</h2>
        <p>Sign in to your NEXUS GEAR account</p>
      </div>
      <el-form @submit.prevent="handleLogin" class="auth-form">
        <div class="form-group">
          <label>Username</label>
          <el-input v-model="form.username" placeholder="Enter your username" size="large" />
        </div>
        <div class="form-group">
          <label>Password</label>
          <el-input v-model="form.password" type="password" placeholder="Enter your password" size="large" show-password />
        </div>
        <el-button type="primary" size="large" class="auth-btn" :loading="loading" @click="handleLogin">
          Sign In
        </el-button>
      </el-form>
      <p class="switch-link">
        Don't have an account? <router-link to="/register">Create one</router-link>
      </p>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 70vh;
}
.auth-card {
  width: 420px;
  background: rgba(15, 23, 42, 0.45);
  backdrop-filter: blur(24px) saturate(1.3);
  -webkit-backdrop-filter: blur(24px) saturate(1.3);
  border-radius: var(--radius);
  border: 1px solid rgba(148, 163, 184, 0.08);
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.3), inset 0 1px 0 rgba(255,255,255,0.03);
}
.auth-header {
  text-align: center;
  margin-bottom: 32px;
}
.auth-logo {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  background: linear-gradient(135deg, var(--primary), #3b82f6);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}
.auth-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 6px;
}
.auth-header p {
  font-size: 14px;
  color: var(--text-muted);
}
.auth-form { display: flex; flex-direction: column; gap: 20px; }
.form-group label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 6px;
}
.form-group :deep(.el-input__wrapper) {
  border-radius: 10px;
  height: 46px;
}
.auth-btn {
  width: 100%;
  height: 46px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
}
.switch-link {
  text-align: center;
  margin-top: 24px;
  color: var(--text-muted);
  font-size: 14px;
}
.switch-link a {
  color: var(--primary);
  font-weight: 600;
}
</style>

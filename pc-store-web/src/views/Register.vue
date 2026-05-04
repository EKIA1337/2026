<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { register } from '../api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const form = ref({ username: '', password: '', confirmPassword: '', nickname: '', phone: '' })
const loading = ref(false)

async function handleRegister() {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('Please fill in required fields')
    return
  }
  if (form.value.password !== form.value.confirmPassword) {
    ElMessage.warning('Passwords do not match')
    return
  }
  loading.value = true
  try {
    const res = await register({
      username: form.value.username,
      password: form.value.password,
      nickname: form.value.nickname || undefined,
      phone: form.value.phone || undefined,
    })
    userStore.setLogin(res.data)
    ElMessage.success('Registration successful')
    router.push('/')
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
        <h2>Create account</h2>
        <p>Join NEXUS GEAR and start building</p>
      </div>
      <el-form @submit.prevent="handleRegister" class="auth-form">
        <div class="form-group">
          <label>Username *</label>
          <el-input v-model="form.username" placeholder="Choose a username" size="large" />
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>Password *</label>
            <el-input v-model="form.password" type="password" placeholder="Min 6 characters" size="large" show-password />
          </div>
          <div class="form-group">
            <label>Confirm *</label>
            <el-input v-model="form.confirmPassword" type="password" placeholder="Re-enter" size="large" show-password />
          </div>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>Nickname</label>
            <el-input v-model="form.nickname" placeholder="Display name" size="large" />
          </div>
          <div class="form-group">
            <label>Phone</label>
            <el-input v-model="form.phone" placeholder="Optional" size="large" />
          </div>
        </div>
        <el-button type="primary" size="large" class="auth-btn" :loading="loading" @click="handleRegister">
          Create Account
        </el-button>
      </el-form>
      <p class="switch-link">
        Already have an account? <router-link to="/login">Sign in</router-link>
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
  width: 480px;
  background: rgba(15, 23, 42, 0.45);
  backdrop-filter: blur(24px) saturate(1.3);
  -webkit-backdrop-filter: blur(24px) saturate(1.3);
  border-radius: var(--radius);
  border: 1px solid rgba(148, 163, 184, 0.08);
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.3), inset 0 1px 0 rgba(255,255,255,0.03);
}
.auth-header { text-align: center; margin-bottom: 32px; }
.auth-logo {
  width: 48px; height: 48px; border-radius: 14px;
  background: linear-gradient(135deg, var(--primary), #3b82f6);
  display: inline-flex; align-items: center; justify-content: center;
  margin-bottom: 16px;
}
.auth-header h2 { font-size: 24px; font-weight: 700; color: var(--text-primary); margin-bottom: 6px; }
.auth-header p { font-size: 14px; color: var(--text-muted); }
.auth-form { display: flex; flex-direction: column; gap: 16px; }
.form-row { display: flex; gap: 12px; }
.form-row .form-group { flex: 1; }
.form-group label {
  display: block; font-size: 13px; font-weight: 600;
  color: var(--text-secondary); margin-bottom: 6px;
}
.form-group :deep(.el-input__wrapper) { border-radius: 10px; height: 44px; }
.auth-btn {
  width: 100%; height: 46px; border-radius: 10px;
  font-size: 15px; font-weight: 600; margin-top: 4px;
}
.switch-link {
  text-align: center; margin-top: 24px;
  color: var(--text-muted); font-size: 14px;
}
.switch-link a { color: var(--primary); font-weight: 600; }
</style>

<script setup lang="ts">
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'

const userStore = useUserStore()
const router = useRouter()

function handleLogout() {
  userStore.logout()
  router.push('/')
}
</script>

<template>
  <div class="user-center">
    <div class="marquee-card profile-card">
      <div class="user-info">
        <el-avatar :size="80" icon="UserFilled" class="user-avatar" />
        <div class="user-detail">
          <h2 class="gradient-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h2>
          <p>@{{ userStore.userInfo?.username }}</p>
          <el-tag>{{ userStore.userInfo?.role }}</el-tag>
        </div>
      </div>
    </div>

    <div class="marquee-card" style="margin-top: 20px">
      <div class="card-inner">
        <h3 class="section-title">Quick Links</h3>
        <el-row :gutter="16">
          <el-col :span="6">
            <div class="link-card" @click="router.push('/orders')">
              <el-icon size="32"><List /></el-icon>
              <span>My Orders</span>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="link-card" @click="router.push('/favorites')">
              <el-icon size="32"><Star /></el-icon>
              <span>Favorites</span>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="link-card" @click="router.push('/addresses')">
              <el-icon size="32"><Location /></el-icon>
              <span>Addresses</span>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="link-card" @click="router.push('/cart')">
              <el-icon size="32"><ShoppingCart /></el-icon>
              <span>Cart</span>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <div style="text-align: center; margin-top: 32px">
      <el-button type="danger" size="large" round @click="handleLogout">Logout</el-button>
    </div>
  </div>
</template>

<style scoped>
/* Marquee border card */
.marquee-card {
  position: relative;
  border-radius: 14px;
  padding: 28px;
  background: rgba(15, 23, 42, 0.45);
  backdrop-filter: blur(20px) saturate(1.2);
  -webkit-backdrop-filter: blur(20px) saturate(1.2);
  box-shadow: 0 8px 32px rgba(0,0,0,0.2), inset 0 1px 0 rgba(255,255,255,0.03);
  border: none;
}
.marquee-card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 14px;
  padding: 1.5px;
  background: linear-gradient(90deg, #3b82f6, #a855f7, #ec4899, #f97316, #22d3ee, #3b82f6);
  background-size: 300% 100%;
  animation: marqueeRun 3.5s linear infinite;
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  pointer-events: none;
}
@keyframes marqueeRun {
  0% { background-position: 0% 0; }
  100% { background-position: 300% 0; }
}

/* Profile */
.user-info { display: flex; align-items: center; gap: 24px; }
.user-avatar {
  border: 3px solid transparent;
  background-image: linear-gradient(rgba(15,23,42,1), rgba(15,23,42,1)), linear-gradient(135deg, #3b82f6, #a855f7, #ec4899);
  background-origin: border-box;
  background-clip: padding-box, border-box;
}
.gradient-name {
  font-size: 26px;
  font-weight: 800;
  letter-spacing: -0.5px;
  margin-bottom: 4px;
  background: linear-gradient(90deg, #3b82f6, #a855f7, #ec4899, #f97316, #22d3ee, #3b82f6);
  background-size: 400% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: nameShimmer 2.5s linear infinite;
}
@keyframes nameShimmer {
  0% { background-position: 0% center; }
  100% { background-position: 400% center; }
}
.user-detail p { color: var(--text-muted); margin-bottom: 6px; }

/* Section title */
.section-title {
  margin-bottom: 16px;
  color: var(--text-primary);
  font-size: 17px;
  font-weight: 600;
}

/* Link cards */
.link-card {
  display: flex; flex-direction: column; align-items: center; gap: 8px;
  padding: 20px;
  background: rgba(15, 23, 42, 0.4);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 12px; cursor: pointer;
  transition: all 0.3s;
  border: 1px solid rgba(148, 163, 184, 0.08);
  box-shadow: 0 4px 16px rgba(0,0,0,0.15), inset 0 1px 0 rgba(255,255,255,0.02);
  color: var(--text-secondary);
}
.link-card:hover {
  background: rgba(59,130,246,0.08);
  color: #60a5fa;
  border-color: rgba(96,165,250,0.25);
  box-shadow: 0 8px 32px rgba(59,130,246,0.15);
  transform: translateY(-3px);
}
</style>

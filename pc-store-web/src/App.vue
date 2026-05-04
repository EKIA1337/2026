<script setup lang="ts">
import { useUserStore } from './stores/user'
import { useCartStore } from './stores/cart'
import { computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import ParticleBackground from './components/ParticleBackground.vue'

const userStore = useUserStore()
const cartStore = useCartStore()
const router = useRouter()

const isLoggedIn = computed(() => userStore.isLoggedIn)

watch(isLoggedIn, (val) => {
  if (val) cartStore.fetchCart()
}, { immediate: true })

function handleLogout() {
  userStore.logout()
  router.push('/')
}
</script>

<template>
  <div class="app-wrapper">
    <ParticleBackground />
    <header class="app-header">
      <div class="header-inner">
        <div class="header-left-space"></div>
        <router-link to="/" class="logo-link">
          <span class="logo-text">NEXUS<span class="logo-accent">GEAR</span></span>
        </router-link>
        <div class="header-actions">
          <router-link to="/cart" class="cart-btn">
            <el-badge :value="cartStore.totalCount" :hidden="cartStore.totalCount === 0" :max="99">
              <div class="icon-btn">
                <el-icon size="20"><ShoppingCart /></el-icon>
              </div>
            </el-badge>
          </router-link>
          <template v-if="isLoggedIn">
            <el-dropdown trigger="click" placement="bottom-end">
              <div class="user-avatar-btn">
                <el-avatar :size="34" style="background:var(--primary)">
                  {{ (userStore.nickname || userStore.userInfo?.username || 'U').charAt(0).toUpperCase() }}
                </el-avatar>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <div class="dropdown-user-info">
                    <strong>{{ userStore.nickname || userStore.userInfo?.username }}</strong>
                    <span>@{{ userStore.userInfo?.username }}</span>
                  </div>
                  <el-dropdown-item :icon="'User'" @click="router.push('/user')">User Center</el-dropdown-item>
                  <el-dropdown-item :icon="'List'" @click="router.push('/orders')">My Orders</el-dropdown-item>
                  <el-dropdown-item :icon="'Star'" @click="router.push('/favorites')">Favorites</el-dropdown-item>
                  <el-dropdown-item :icon="'Location'" @click="router.push('/addresses')">Addresses</el-dropdown-item>
                  <el-dropdown-item divided :icon="'SwitchButton'" @click="handleLogout">Logout</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" round @click="router.push('/login')">Sign In</el-button>
          </template>
        </div>
      </div>
    </header>
    <main class="app-main">
      <router-view />
    </main>
    <footer class="app-footer">
      <div class="footer-inner">
        <div class="footer-brand">NEXUS<span style="opacity:0.6">GEAR</span></div>
        <p class="footer-copy">&copy; 2026 NEXUS GEAR. Premium Computer Parts &amp; Components.</p>
        <div class="footer-links">
          <a href="#">Privacy</a>
          <a href="#">Terms</a>
          <a href="#">Support</a>
        </div>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.app-wrapper {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.app-header {
  background: rgba(12, 18, 34, 0.7);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(148, 163, 184, 0.1);
  box-shadow: 0 1px 8px rgba(0,0,0,0.3);
  position: sticky;
  top: 0;
  z-index: 200;
  height: 64px;
}
.header-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  position: relative;
}
.header-left-space {
  width: 120px;
  flex-shrink: 0;
}
.logo-link {
  text-decoration: none;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
}
.logo-text {
  font-family: 'Arial Black', 'Impact', sans-serif;
  font-size: 24px;
  font-weight: 900;
  letter-spacing: 6px;
  background: linear-gradient(90deg, #3b82f6, #a855f7, #ec4899, #f97316, #22d3ee, #3b82f6);
  background-size: 400% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: logoShimmer 2.5s linear infinite;
  filter: drop-shadow(0 0 12px rgba(139,92,246,0.3));
  text-transform: uppercase;
}
.logo-accent {
  letter-spacing: 6px;
  -webkit-text-fill-color: transparent;
}
@keyframes logoShimmer {
  0% { background-position: 0% center; }
  100% { background-position: 400% center; }
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.icon-btn {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg);
  border: 1px solid var(--border);
  cursor: pointer;
  transition: all 0.2s;
  color: var(--text-secondary);
}
.icon-btn:hover {
  background: var(--primary-light);
  border-color: var(--primary);
  color: var(--primary);
}
.user-avatar-btn {
  cursor: pointer;
  transition: transform 0.2s;
}
.user-avatar-btn:hover {
  transform: scale(1.05);
}
.dropdown-user-info {
  padding: 12px 20px;
  border-bottom: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.dropdown-user-info strong {
  font-size: 15px;
  color: var(--text-primary);
}
.dropdown-user-info span {
  font-size: 12px;
  color: var(--text-muted);
}
.app-main {
  max-width: 1280px;
  width: 100%;
  margin: 0 auto;
  padding: 32px;
  flex: 1;
}
.app-footer {
  background: linear-gradient(180deg, rgba(12,18,34,0) 0%, rgba(6,10,20,0.6) 30%, rgba(6,10,20,0.95) 100%);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  padding: 48px 0 32px;
  border-top: 1px solid rgba(148,163,184,0.06);
  position: relative;
}
.app-footer::before {
  content: '';
  position: absolute;
  top: 0;
  left: 10%;
  right: 10%;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(96,165,250,0.2), rgba(168,85,247,0.2), transparent);
}
.footer-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.footer-brand {
  font-family: 'Arial Black', 'Impact', sans-serif;
  font-weight: 900;
  font-size: 16px;
  letter-spacing: 4px;
  color: rgba(148,163,184,0.4);
}
.footer-brand span {
  color: rgba(148,163,184,0.25);
}
.footer-copy {
  font-size: 12px;
  color: rgba(100,116,139,0.6);
  letter-spacing: 0.3px;
}
.footer-links {
  display: flex;
  gap: 24px;
}
.footer-links a {
  font-size: 12px;
  color: rgba(148,163,184,0.45);
  transition: all 0.2s;
  letter-spacing: 0.5px;
  text-transform: uppercase;
  font-weight: 500;
}
.footer-links a:hover {
  color: #60a5fa;
}

@media (max-width: 768px) {
  .header-inner, .app-main, .footer-inner {
    padding: 0 16px;
  }
  .footer-inner {
    flex-direction: column;
    gap: 12px;
    text-align: center;
  }
}
</style>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import type { Product, Category } from '../types'
import { getProducts, searchProducts, getHotProducts } from '../api/product'
import { getCategories } from '../api/category'
import { ElMessage } from 'element-plus'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const products = ref<Product[]>([])
const categories = ref<Category[]>([])
const hotProducts = ref<Product[]>([])
const searchKeyword = ref('')
const loading = ref(false)

const categoryIconMap: Record<string, string> = {
  'Monitor': 'Monitor',
  'Graphics Card': 'VideoCamera',
  'CPU': 'Cpu',
  'RAM': 'Coin',
  'Storage': 'FolderOpened',
  'Case': 'Box',
  'Power Supply': 'Lightning',
  'Cooling': 'IceCream',
  'Motherboard': 'SetUp',
  'Keyboard': 'Keyboard',
  'Mouse': 'Mouse',
  'Audio': 'Headset',
  'Networking': 'Connection',
  'Accessories': 'Briefcase',
}

function getCategoryIcon(name: string): string {
  return categoryIconMap[name] || 'Grid'
}

onMounted(async () => {
  loading.value = true
  try {
    const [prodRes, catRes, hotRes] = await Promise.all([
      getProducts(0, 20),
      getCategories(),
      getHotProducts()
    ])
    products.value = prodRes.data.content
    categories.value = catRes.data
    hotProducts.value = hotRes.data
  } finally {
    loading.value = false
  }
})

async function handleSearch() {
  if (!searchKeyword.value.trim()) {
    const res = await getProducts(0, 20)
    products.value = res.data.content
    return
  }
  loading.value = true
  try {
    const res = await searchProducts(searchKeyword.value, 0, 20)
    products.value = res.data.content
  } finally {
    loading.value = false
  }
}

async function handleAddToCart(product: Product) {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  await cartStore.addItem(product.id)
  ElMessage.success(`${product.name} added to cart`)
}
</script>

<template>
  <div class="home">
    <!-- Hero Banner -->
    <div class="hero">
      <div class="hero-glow hero-glow-1"></div>
      <div class="hero-glow hero-glow-2"></div>
      <div class="hero-grid"></div>
      <div class="hero-inner">
        <div class="hero-content">
          <div class="hero-badge">New Arrivals 2026</div>
          <h1>Build Your<br/><span class="hero-gradient-text">Dream PC</span></h1>
          <p>Premium components from top brands at NEXUS GEAR. Free shipping on orders over $500.</p>
          <div class="hero-search">
            <el-input
              v-model="searchKeyword"
              placeholder="Search for GPUs, CPUs, Monitors..."
              size="large"
              clearable
              @keyup.enter="handleSearch"
              @clear="handleSearch"
              class="search-input"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" size="large" @click="handleSearch" class="search-btn">Search</el-button>
          </div>
        </div>
        <!-- ROG Branding -->
        <div class="hero-rog">
          <div class="rog-title">ROG</div>
          <div class="rog-full">REPUBLIC OF GAMERS</div>
          <div class="rog-divider"></div>
          <div class="rog-slogan">For Those Who Dare</div>
        </div>
      </div>
    </div>

    <!-- Categories -->
    <div class="section">
      <div class="section-header">
        <h2>Shop by Category</h2>
        <span class="section-subtitle">{{ categories.length }} categories available</span>
      </div>
      <div class="category-grid">
        <div
          v-for="cat in categories"
          :key="cat.id"
          class="category-card"
          @click="router.push(`/category/${cat.id}`)"
        >
          <div class="cat-icon-wrap">
            <el-icon size="24"><component :is="getCategoryIcon(cat.name)" /></el-icon>
          </div>
          <span class="category-name">{{ cat.name }}</span>
          <el-icon size="14" class="cat-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <!-- Hot Products -->
    <div class="section" v-if="hotProducts.length">
      <div class="section-header">
        <h2>Trending Now</h2>
        <span class="section-subtitle">Most popular picks this week</span>
      </div>
      <div class="product-grid">
        <div v-for="product in hotProducts.slice(0, 4)" :key="product.id"
             class="product-card hot-card" @click="router.push(`/product/${product.id}`)">
          <div class="product-badge">HOT</div>
          <div class="product-image">
            <img v-if="product.image" :src="product.image" :alt="product.name" class="product-img" />
            <el-icon v-else size="56" color="#cbd5e1"><Box /></el-icon>
          </div>
          <div class="product-info">
            <span class="product-category-tag">{{ product.category.name }}</span>
            <p class="product-name">{{ product.name }}</p>
            <div class="product-bottom">
              <span class="product-price">${{ product.price.toFixed(2) }}</span>
              <button class="add-cart-btn" @click.stop="handleAddToCart(product)">
                <el-icon size="16"><ShoppingCart /></el-icon>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- All Products -->
    <div class="section">
      <div class="section-header">
        <h2>All Products</h2>
        <span class="section-subtitle">{{ products.length }} products</span>
      </div>
      <div class="product-grid" v-loading="loading">
        <div v-for="product in products" :key="product.id"
             class="product-card" @click="router.push(`/product/${product.id}`)">
          <div class="product-image">
            <img v-if="product.image" :src="product.image" :alt="product.name" class="product-img" />
            <el-icon v-else size="56" color="#cbd5e1"><Box /></el-icon>
          </div>
          <div class="product-info">
            <span class="product-category-tag">{{ product.category.name }}</span>
            <p class="product-name">{{ product.name }}</p>
            <div class="product-bottom">
              <span class="product-price">${{ product.price.toFixed(2) }}</span>
              <button class="add-cart-btn" @click.stop="handleAddToCart(product)">
                <el-icon size="16"><ShoppingCart /></el-icon>
              </button>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && products.length === 0" description="No products found" />
    </div>
  </div>
</template>

<style scoped>
.home { padding-bottom: 48px; }

/* Hero */
.hero {
  background: rgba(15, 23, 42, 0.5);
  backdrop-filter: blur(24px) saturate(1.3);
  -webkit-backdrop-filter: blur(24px) saturate(1.3);
  border: none;
  box-shadow: 0 8px 32px rgba(0,0,0,0.3), inset 0 1px 0 rgba(255,255,255,0.03);
  border-radius: 16px;
  padding: 64px 56px;
  margin-bottom: 48px;
  position: relative;
  overflow: hidden;
}
.hero::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 16px;
  padding: 1.5px;
  background: linear-gradient(90deg, #3b82f6, #a855f7, #ec4899, #3b82f6, #22d3ee, #3b82f6);
  background-size: 300% 100%;
  animation: heroMarquee 4s linear infinite;
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  z-index: 1;
  pointer-events: none;
}
@keyframes heroMarquee {
  0% { background-position: 0% 0; }
  100% { background-position: 300% 0; }
}
.hero-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
}
.hero-glow-1 {
  width: 400px;
  height: 400px;
  background: rgba(59,130,246,0.3);
  top: -100px;
  right: -50px;
  animation: glowFloat 8s ease-in-out infinite alternate;
}
.hero-glow-2 {
  width: 300px;
  height: 300px;
  background: rgba(139,92,246,0.25);
  bottom: -80px;
  left: 30%;
  animation: glowFloat 10s ease-in-out infinite alternate-reverse;
}
@keyframes glowFloat {
  0% { transform: translate(0, 0) scale(1); }
  100% { transform: translate(30px, -20px) scale(1.15); }
}
.hero-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255,255,255,0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,255,255,0.03) 1px, transparent 1px);
  background-size: 48px 48px;
  mask-image: radial-gradient(ellipse 60% 60% at 50% 50%, black 20%, transparent 70%);
  -webkit-mask-image: radial-gradient(ellipse 60% 60% at 50% 50%, black 20%, transparent 70%);
}
.hero-inner {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 40px;
}
.hero-content { max-width: 560px; flex-shrink: 0; }
.hero-rog {
  flex-shrink: 0;
  text-align: right;
  position: relative;
}
.rog-title {
  font-family: 'Arial Black', 'Impact', sans-serif;
  font-size: 82px;
  font-weight: 900;
  letter-spacing: 16px;
  line-height: 1;
  background: linear-gradient(90deg, #3b82f6, #a855f7, #ec4899, #f97316, #eab308, #22d3ee, #3b82f6);
  background-size: 400% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: rogShimmer 2.5s linear infinite;
  filter: drop-shadow(0 0 40px rgba(139,92,246,0.4));
  margin-bottom: 6px;
}
@keyframes rogShimmer {
  0% { background-position: 0% center; }
  100% { background-position: 400% center; }
}
.rog-full {
  font-family: 'Arial', sans-serif;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 6px;
  color: rgba(148,163,184,0.6);
  margin-bottom: 16px;
}
.rog-divider {
  width: 100%;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(96,165,250,0.4), rgba(167,139,250,0.4), transparent);
  margin-bottom: 16px;
}
.rog-slogan {
  font-family: 'Georgia', 'Times New Roman', serif;
  font-size: 20px;
  font-style: italic;
  font-weight: 400;
  letter-spacing: 2px;
  background: linear-gradient(90deg, #64748b, #e2e8f0, #a78bfa, #e2e8f0, #64748b);
  background-size: 400% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: sloganShimmer 3s linear infinite;
}
@keyframes sloganShimmer {
  0% { background-position: 0% center; }
  100% { background-position: 400% center; }
}
.hero-badge {
  display: inline-block;
  background: rgba(59,130,246,0.15);
  border: 1px solid rgba(59,130,246,0.3);
  color: #60a5fa;
  font-size: 12px;
  font-weight: 600;
  padding: 6px 14px;
  border-radius: 20px;
  margin-bottom: 20px;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}
.hero h1 {
  font-size: 42px;
  font-weight: 800;
  color: #fff;
  margin-bottom: 16px;
  letter-spacing: -1px;
  line-height: 1.15;
}
.hero-gradient-text {
  background: linear-gradient(90deg, #60a5fa, #a855f7, #ec4899, #f97316, #60a5fa);
  background-size: 400% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: textShimmer 3s linear infinite;
}
@keyframes textShimmer {
  0% { background-position: 0% center; }
  100% { background-position: 400% center; }
}
.hero p {
  font-size: 16px;
  color: #94a3b8;
  margin-bottom: 28px;
  line-height: 1.7;
}
.hero-search {
  display: flex;
  gap: 8px;
}
.search-input {
  flex: 1;
}
.search-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  height: 48px;
  background: rgba(255,255,255,0.95);
  box-shadow: none;
}
.search-btn {
  height: 48px;
  border-radius: 10px;
  padding: 0 28px;
  font-weight: 600;
}

/* Sections */
.section { margin-bottom: 40px; }
.section-header {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 20px;
}
.section-header h2 {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.3px;
}
.section-subtitle {
  font-size: 14px;
  color: var(--text-muted);
}

/* Categories */
.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 12px;
}
.category-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: rgba(15, 23, 42, 0.4);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all 0.25s;
  border: 1px solid rgba(148, 163, 184, 0.08);
  box-shadow: 0 4px 16px rgba(0,0,0,0.15), inset 0 1px 0 rgba(255,255,255,0.02);
}
.category-card:hover {
  border-color: rgba(96, 165, 250, 0.25);
  box-shadow: 0 8px 32px rgba(59,130,246,0.12), inset 0 1px 0 rgba(255,255,255,0.05);
  transform: translateY(-2px);
  background: rgba(59, 130, 246, 0.08);
}
.category-card:hover .cat-icon-wrap {
  background: var(--primary);
  color: #fff;
}
.cat-icon-wrap {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: var(--primary-light);
  color: var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all 0.2s;
}
.category-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  flex: 1;
  line-height: 1.3;
}
.cat-arrow {
  color: var(--text-muted);
  flex-shrink: 0;
}

/* Product Grid */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}
.product-card {
  background: rgba(15, 23, 42, 0.4);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: var(--radius);
  border: 1px solid rgba(148, 163, 184, 0.08);
  box-shadow: 0 4px 16px rgba(0,0,0,0.15), inset 0 1px 0 rgba(255,255,255,0.02);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}
.product-card:hover {
  box-shadow: 0 12px 40px rgba(59,130,246,0.12), inset 0 1px 0 rgba(255,255,255,0.05);
  transform: translateY(-6px);
  border-color: rgba(96, 165, 250, 0.2);
  background: rgba(15, 23, 42, 0.55);
}
/* Hot card marquee border */
.hot-card {
  border: none !important;
  position: relative;
}
.hot-card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: var(--radius);
  padding: 1.5px;
  background: linear-gradient(90deg, #3b82f6, #a855f7, #ec4899, #f97316, #22d3ee, #3b82f6);
  background-size: 300% 100%;
  animation: cardMarquee 3s linear infinite;
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  z-index: 1;
  pointer-events: none;
}
@keyframes cardMarquee {
  0% { background-position: 0% 0; }
  100% { background-position: 300% 0; }
}
.product-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #ec4899, #f97316);
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  padding: 4px 10px;
  border-radius: 6px;
  z-index: 2;
  letter-spacing: 0.5px;
  box-shadow: 0 2px 8px rgba(236,72,153,0.4);
}
.product-image {
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(8, 12, 24, 0.4);
  padding: 16px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.05);
}
.product-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}
.product-info {
  padding: 16px;
}
.product-category-tag {
  display: inline-block;
  font-size: 11px;
  font-weight: 600;
  color: var(--primary);
  background: var(--primary-light);
  padding: 3px 8px;
  border-radius: 4px;
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 0.3px;
}
.product-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 12px;
  line-height: 1.4;
}
.product-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.product-price {
  font-size: 20px;
  font-weight: 800;
  color: var(--text-primary);
  letter-spacing: -0.5px;
}
.add-cart-btn {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  border: none;
  background: var(--primary);
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}
.add-cart-btn:hover {
  background: var(--primary-dark);
  transform: scale(1.1);
}

@media (max-width: 900px) {
  .hero-rog { display: none; }
  .hero-inner { justify-content: center; }
}
@media (max-width: 768px) {
  .hero { padding: 32px 24px; }
  .hero h1 { font-size: 26px; }
  .hero-search { flex-direction: column; }
  .product-grid { grid-template-columns: repeat(2, 1fr); gap: 12px; }
  .category-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>

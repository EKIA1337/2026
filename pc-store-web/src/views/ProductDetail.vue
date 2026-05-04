<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import type { Product } from '../types'
import { getProduct } from '../api/product'
import { addFavorite, removeFavorite, checkFavorite } from '../api/favorite'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const product = ref<Product | null>(null)
const quantity = ref(1)
const isFav = ref(false)
const loading = ref(true)

onMounted(async () => {
  const id = Number(route.params.id)
  try {
    const res = await getProduct(id)
    product.value = res.data
    if (userStore.isLoggedIn) {
      const favRes = await checkFavorite(id)
      isFav.value = favRes.data.isFavorite
    }
  } finally {
    loading.value = false
  }
})

async function handleAddToCart() {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  if (!product.value) return
  await cartStore.addItem(product.value.id, quantity.value)
  ElMessage.success('Added to cart')
}

async function handleBuyNow() {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  if (!product.value) return
  await cartStore.addItem(product.value.id, quantity.value)
  router.push('/checkout')
}

async function toggleFavorite() {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  if (!product.value) return
  if (isFav.value) {
    await removeFavorite(product.value.id)
    isFav.value = false
    ElMessage.success('Removed from favorites')
  } else {
    await addFavorite(product.value.id)
    isFav.value = true
    ElMessage.success('Added to favorites')
  }
}
</script>

<template>
  <div v-loading="loading">
    <el-page-header @back="router.back()" title="Back" />
    <div v-if="product" class="detail">
      <el-row :gutter="32" style="margin-top: 24px">
        <el-col :span="10">
          <div class="image-box">
            <img v-if="product.image" :src="product.image" :alt="product.name" class="detail-img" />
            <el-icon v-else size="120" color="#c0c4cc"><Box /></el-icon>
          </div>
        </el-col>
        <el-col :span="14">
          <h1 class="product-title">{{ product.name }}</h1>
          <el-tag type="info" style="margin-bottom: 12px">{{ product.category.name }}</el-tag>
          <p class="price">${{ product.price.toFixed(2) }}</p>
          <p class="desc">{{ product.description }}</p>
          <div class="stock-info">
            <span>Stock: {{ product.stock }}</span>
            <span>Sales: {{ product.sales }}</span>
          </div>
          <div class="actions">
            <el-input-number v-model="quantity" :min="1" :max="product.stock" size="large" />
            <el-button type="primary" size="large" @click="handleAddToCart">
              <el-icon><ShoppingCart /></el-icon> Add to Cart
            </el-button>
            <el-button type="danger" size="large" @click="handleBuyNow">
              Buy Now
            </el-button>
            <el-button size="large" :type="isFav ? 'warning' : 'default'" @click="toggleFavorite">
              <el-icon><Star /></el-icon> {{ isFav ? 'Favorited' : 'Favorite' }}
            </el-button>
          </div>
          <div v-if="product.specs && product.specs.length" class="specs">
            <h3>Specifications</h3>
            <el-descriptions :column="1" border>
              <el-descriptions-item v-for="spec in product.specs" :key="spec.id" :label="spec.specKey">
                {{ spec.specValue }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<style scoped>
.image-box {
  height: 360px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(8, 12, 24, 0.4);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.08);
  box-shadow: 0 4px 16px rgba(0,0,0,0.15), inset 0 1px 0 rgba(255,255,255,0.02);
  overflow: hidden;
}
.detail-img { max-width: 100%; max-height: 100%; object-fit: contain; }
.product-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; color: var(--text-primary); }
.price { font-size: 28px; font-weight: 700; color: #60a5fa; margin: 12px 0; }
.desc { color: var(--text-secondary); line-height: 1.6; margin-bottom: 16px; }
.stock-info {
  display: flex; gap: 24px; color: var(--text-muted); font-size: 14px; margin-bottom: 20px;
}
.actions { display: flex; gap: 12px; align-items: center; margin-bottom: 24px; }
.specs { margin-top: 24px; }
.specs h3 { margin-bottom: 12px; color: var(--text-primary); }
</style>

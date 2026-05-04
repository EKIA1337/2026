<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import type { Product, Category } from '../types'
import { getProductsByCategory } from '../api/product'
import { getCategories } from '../api/category'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const products = ref<Product[]>([])
const categories = ref<Category[]>([])
const currentCategory = ref<Category | null>(null)
const loading = ref(false)

async function loadData(categoryId: number) {
  if (isNaN(categoryId)) return
  loading.value = true
  try {
    const [prodRes, catRes] = await Promise.all([
      getProductsByCategory(categoryId),
      getCategories()
    ])
    products.value = prodRes.data
    categories.value = catRes.data
    currentCategory.value = categories.value.find(c => c.id === categoryId) || null
  } finally {
    loading.value = false
  }
}

onMounted(() => loadData(Number(route.params.id)))
watch(() => route.params.id, (val) => { if (val) loadData(Number(val)) })

async function handleAddToCart(product: Product) {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  await cartStore.addItem(product.id)
  ElMessage.success(`${product.name} added to cart`)
}
</script>

<template>
  <div>
    <el-page-header @back="router.back()" :title="currentCategory?.name || 'Category'" />

    <div style="margin: 20px 0">
      <el-radio-group :model-value="Number(route.params.id)" @change="(val: any) => { if (val && !isNaN(val)) router.push(`/category/${val}`) }">
        <el-radio-button v-for="cat in categories" :key="cat.id" :label="cat.id">
          {{ cat.name }}
        </el-radio-button>
      </el-radio-group>
    </div>

    <el-row :gutter="16" v-loading="loading">
      <el-col :xs="12" :sm="8" :md="6" v-for="product in products" :key="product.id">
        <el-card shadow="hover" class="product-card" @click="router.push(`/product/${product.id}`)">
          <div class="product-image">
            <img v-if="product.image" :src="product.image" :alt="product.name" class="product-img" />
            <el-icon v-else size="64" color="#c0c4cc"><Box /></el-icon>
          </div>
          <div class="product-info">
            <p class="product-name">{{ product.name }}</p>
            <div class="product-bottom">
              <span class="product-price">${{ product.price.toFixed(2) }}</span>
              <el-button type="primary" size="small" @click.stop="handleAddToCart(product)">
                <el-icon><ShoppingCart /></el-icon>
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && products.length === 0" description="No products in this category" />
  </div>
</template>

<style scoped>
.product-card { margin-bottom: 16px; cursor: pointer; transition: all 0.3s; }
.product-card:hover { transform: translateY(-4px); box-shadow: 0 12px 40px rgba(59,130,246,0.1); }
.product-image {
  height: 140px; display: flex; align-items: center; justify-content: center;
  background: rgba(8,12,24,0.4); border-radius: 8px; margin-bottom: 12px;
  border-bottom: 1px solid rgba(148,163,184,0.05);
}
.product-name {
  font-size: 14px; font-weight: 500; color: var(--text-primary);
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 8px;
}
.product-bottom { display: flex; align-items: center; justify-content: space-between; }
.product-price { font-size: 18px; font-weight: 700; color: #60a5fa; }
.product-img { width: 100%; height: 100%; object-fit: contain; border-radius: 4px; }
</style>

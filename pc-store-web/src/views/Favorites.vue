<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { getFavorites, removeFavorite } from '../api/favorite'
import { ElMessage } from 'element-plus'

const router = useRouter()
const cartStore = useCartStore()
const favorites = ref<any[]>([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const res = await getFavorites()
    favorites.value = res.data
  } finally {
    loading.value = false
  }
})

async function handleRemove(productId: number, index: number) {
  await removeFavorite(productId)
  favorites.value.splice(index, 1)
  ElMessage.success('Removed from favorites')
}

async function handleAddToCart(productId: number) {
  await cartStore.addItem(productId)
  ElMessage.success('Added to cart')
}
</script>

<template>
  <div>
    <h2 style="margin-bottom: 20px">My Favorites</h2>

    <el-empty v-if="!loading && favorites.length === 0" description="No favorites yet">
      <el-button type="primary" @click="router.push('/')">Browse Products</el-button>
    </el-empty>

    <el-row :gutter="16" v-loading="loading">
      <el-col :xs="12" :sm="8" :md="6" v-for="(fav, index) in favorites" :key="fav.id">
        <el-card shadow="hover" class="product-card">
          <div class="product-image" @click="router.push(`/product/${fav.product.id}`)">
            <img v-if="fav.product.image" :src="fav.product.image" :alt="fav.product.name" class="product-img" />
            <el-icon v-else size="64" color="#c0c4cc"><Box /></el-icon>
          </div>
          <p class="product-name" @click="router.push(`/product/${fav.product.id}`)">{{ fav.product.name }}</p>
          <p class="product-price">${{ fav.product.price.toFixed(2) }}</p>
          <div class="actions">
            <el-button type="primary" size="small" @click="handleAddToCart(fav.product.id)">
              <el-icon><ShoppingCart /></el-icon>
            </el-button>
            <el-button type="danger" size="small" plain @click="handleRemove(fav.product.id, index)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.product-card { margin-bottom: 16px; }
.product-image {
  height: 120px; display: flex; align-items: center; justify-content: center;
  background: rgba(15,23,42,0.5); border-radius: 8px; margin-bottom: 8px; cursor: pointer;
}
.product-name {
  font-size: 14px; font-weight: 500; overflow: hidden; text-overflow: ellipsis;
  white-space: nowrap; cursor: pointer; margin-bottom: 4px;
}
.product-price { font-size: 16px; font-weight: 700; color: #60a5fa; margin-bottom: 8px; }
.product-img { width: 100%; height: 100%; object-fit: contain; border-radius: 4px; }
.actions { display: flex; gap: 8px; }
</style>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const cartStore = useCartStore()

onMounted(() => cartStore.fetchCart())

async function handleRemove(id: number) {
  await ElMessageBox.confirm('Remove this item from cart?', 'Confirm')
  await cartStore.removeItem(id)
  ElMessage.success('Removed')
}

function handleCheckout() {
  if (cartStore.selectedItems.length === 0) {
    ElMessage.warning('Please select items to checkout')
    return
  }
  router.push('/checkout')
}
</script>

<template>
  <div>
    <h2 style="margin-bottom: 20px">Shopping Cart</h2>

    <el-empty v-if="cartStore.items.length === 0" description="Your cart is empty">
      <el-button type="primary" @click="router.push('/')">Go Shopping</el-button>
    </el-empty>

    <template v-else>
      <el-table :data="cartStore.items" style="width: 100%">
        <el-table-column label="Product" min-width="300">
          <template #default="{ row }">
            <div style="display:flex;align-items:center;gap:12px;cursor:pointer" @click="router.push(`/product/${row.product.id}`)">
              <img v-if="row.product.image" :src="row.product.image" :alt="row.product.name" style="width:50px;height:50px;object-fit:contain;border-radius:4px" />
              <el-icon v-else size="40" color="#c0c4cc"><Box /></el-icon>
              <div>
                <p style="font-weight:500">{{ row.product.name }}</p>
                <p style="font-size:12px;color:#909399">{{ row.product.category.name }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="Price" width="120">
          <template #default="{ row }">
            <span style="color:#f56c6c;font-weight:600">${{ row.product.price.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="Quantity" width="160">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="1" :max="row.product.stock" size="small"
              @change="(val: number) => cartStore.updateQty(row.id, val)" />
          </template>
        </el-table-column>
        <el-table-column label="Subtotal" width="120">
          <template #default="{ row }">
            <span style="color:#f56c6c;font-weight:700">${{ (row.product.price * row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="Action" width="100">
          <template #default="{ row }">
            <el-button type="danger" text @click="handleRemove(row.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="cart-footer">
        <div class="cart-total">
          Total: <span class="total-price">${{ cartStore.totalPrice.toFixed(2) }}</span>
        </div>
        <el-button type="primary" size="large" @click="handleCheckout">
          Checkout ({{ cartStore.items.length }} items)
        </el-button>
      </div>
    </template>
  </div>
</template>

<style scoped>
.cart-footer {
  display: flex; justify-content: flex-end; align-items: center; gap: 24px;
  margin-top: 24px; padding: 20px;
  background: rgba(15, 23, 42, 0.45);
  backdrop-filter: blur(20px) saturate(1.2);
  -webkit-backdrop-filter: blur(20px) saturate(1.2);
  border-radius: var(--radius);
  border: 1px solid rgba(148, 163, 184, 0.08);
  box-shadow: 0 8px 32px rgba(0,0,0,0.2), inset 0 1px 0 rgba(255,255,255,0.03);
}
.cart-total { font-size: 16px; color: var(--text-secondary); }
.total-price { font-size: 24px; font-weight: 700; color: #60a5fa; }
</style>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import type { OrderInfo } from '../types'
import { getOrders, updateOrderStatus } from '../api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const orders = ref<OrderInfo[]>([])
const loading = ref(false)

const statusMap: Record<string, { label: string; type: string }> = {
  PENDING_PAYMENT: { label: 'Pending Payment', type: 'warning' },
  PAID: { label: 'Paid', type: 'primary' },
  SHIPPED: { label: 'Shipped', type: '' },
  DELIVERED: { label: 'Delivered', type: 'success' },
  COMPLETED: { label: 'Completed', type: 'info' },
  CANCELLED: { label: 'Cancelled', type: 'danger' },
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getOrders()
    orders.value = res.data
  } finally {
    loading.value = false
  }
})

async function handlePay(order: OrderInfo) {
  await updateOrderStatus(order.id, 'PAID')
  ElMessage.success('Payment successful')
  order.status = 'PAID'
}

async function handleCancel(order: OrderInfo) {
  await ElMessageBox.confirm('Cancel this order?', 'Confirm')
  await updateOrderStatus(order.id, 'CANCELLED')
  ElMessage.success('Order cancelled')
  order.status = 'CANCELLED'
}

async function handleConfirm(order: OrderInfo) {
  await updateOrderStatus(order.id, 'COMPLETED')
  ElMessage.success('Order completed')
  order.status = 'COMPLETED'
}
</script>

<template>
  <div>
    <h2 style="margin-bottom: 20px">My Orders</h2>

    <el-empty v-if="!loading && orders.length === 0" description="No orders yet">
      <el-button type="primary" @click="router.push('/')">Go Shopping</el-button>
    </el-empty>

    <div v-loading="loading">
      <el-card v-for="order in orders" :key="order.id" style="margin-bottom: 16px">
        <div class="order-header">
          <span>Order: {{ order.orderNumber }}</span>
          <el-tag :type="(statusMap[order.status]?.type as any) || 'info'">
            {{ statusMap[order.status]?.label || order.status }}
          </el-tag>
        </div>
        <div v-for="item in order.items" :key="item.id" class="order-item">
          <span>{{ item.productName }} x {{ item.quantity }}</span>
          <span>${{ (item.price * item.quantity).toFixed(2) }}</span>
        </div>
        <el-divider style="margin: 8px 0" />
        <div class="order-footer">
          <span class="order-total">Total: <b>${{ order.total.toFixed(2) }}</b></span>
          <div class="order-actions">
            <el-button v-if="order.status === 'PENDING_PAYMENT'" type="primary" size="small" @click="handlePay(order)">Pay Now</el-button>
            <el-button v-if="order.status === 'PENDING_PAYMENT'" size="small" @click="handleCancel(order)">Cancel</el-button>
            <el-button v-if="order.status === 'DELIVERED'" type="success" size="small" @click="handleConfirm(order)">Confirm Receipt</el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; color: var(--text-muted); }
.order-item { display: flex; justify-content: space-between; padding: 4px 0; color: var(--text-secondary); }
.order-footer { display: flex; justify-content: space-between; align-items: center; }
.order-total { color: #60a5fa; font-size: 16px; }
.order-actions { display: flex; gap: 8px; }
</style>

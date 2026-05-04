<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import type { Address } from '../types'
import { getAddresses } from '../api/address'
import { createOrder } from '../api/order'
import { ElMessage } from 'element-plus'

const router = useRouter()
const cartStore = useCartStore()

const addresses = ref<Address[]>([])
const selectedAddressId = ref<number | null>(null)
const paymentMethod = ref('ALIPAY')
const loading = ref(false)

onMounted(async () => {
  const res = await getAddresses()
  addresses.value = res.data
  const defaultAddr = addresses.value.find(a => a.isDefault)
  if (defaultAddr) selectedAddressId.value = defaultAddr.id
  else if (addresses.value.length) selectedAddressId.value = addresses.value[0].id
})

async function handleSubmit() {
  if (!selectedAddressId.value) {
    ElMessage.warning('Please select a shipping address')
    return
  }
  loading.value = true
  try {
    await createOrder(selectedAddressId.value, paymentMethod.value)
    ElMessage.success('Order placed successfully!')
    await cartStore.fetchCart()
    router.push('/orders')
  } catch (e) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <el-page-header @back="router.back()" title="Checkout" />

    <el-card style="margin-top: 20px">
      <h3 style="margin-bottom: 16px">Shipping Address</h3>
      <el-empty v-if="addresses.length === 0" description="No address found">
        <el-button type="primary" @click="router.push('/addresses')">Add Address</el-button>
      </el-empty>
      <el-radio-group v-model="selectedAddressId" v-else>
        <div v-for="addr in addresses" :key="addr.id" class="address-item">
          <el-radio :value="addr.id">
            <strong>{{ addr.name }}</strong> {{ addr.phone }}
            <br />
            <span style="color:#909399">{{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.street }} {{ addr.detailAddress }}</span>
            <el-tag v-if="addr.isDefault" size="small" type="success" style="margin-left:8px">Default</el-tag>
          </el-radio>
        </div>
      </el-radio-group>
    </el-card>

    <el-card style="margin-top: 16px">
      <h3 style="margin-bottom: 16px">Payment Method</h3>
      <el-radio-group v-model="paymentMethod">
        <el-radio value="ALIPAY">Alipay</el-radio>
        <el-radio value="WECHAT_PAY">WeChat Pay</el-radio>
        <el-radio value="CREDIT_CARD">Credit Card</el-radio>
        <el-radio value="PAYPAL">PayPal</el-radio>
      </el-radio-group>
    </el-card>

    <el-card style="margin-top: 16px">
      <h3 style="margin-bottom: 16px">Order Summary</h3>
      <div v-for="item in cartStore.items" :key="item.id" class="order-item">
        <span>{{ item.product.name }} x {{ item.quantity }}</span>
        <span style="color:#f56c6c">${{ (item.product.price * item.quantity).toFixed(2) }}</span>
      </div>
      <el-divider />
      <div class="summary-row"><span>Subtotal</span><span>${{ cartStore.totalPrice.toFixed(2) }}</span></div>
      <div class="summary-row"><span>Shipping</span><span>$10.00</span></div>
      <div class="summary-row total"><span>Total</span><span>${{ (cartStore.totalPrice + 10).toFixed(2) }}</span></div>
    </el-card>

    <div style="text-align: right; margin-top: 24px">
      <el-button type="primary" size="large" :loading="loading" @click="handleSubmit">
        Place Order
      </el-button>
    </div>
  </div>
</template>

<style scoped>
.address-item { margin-bottom: 12px; padding: 8px; border-bottom: 1px solid var(--border); }
.order-item { display: flex; justify-content: space-between; padding: 8px 0; color: var(--text-primary); }
.order-item span:last-child { color: #60a5fa; }
.summary-row { display: flex; justify-content: space-between; padding: 4px 0; color: var(--text-secondary); }
.summary-row.total { font-size: 18px; font-weight: 700; color: #60a5fa; padding-top: 8px; }
</style>

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { CartItem } from '../types'
import * as cartApi from '../api/cart'

export const useCartStore = defineStore('cart', () => {
  const items = ref<CartItem[]>([])

  const totalCount = computed(() => items.value.reduce((sum, item) => sum + item.quantity, 0))
  const selectedItems = computed(() => items.value.filter(item => item.isSelected))
  const totalPrice = computed(() =>
    selectedItems.value.reduce((sum, item) => sum + item.product.price * item.quantity, 0)
  )

  async function fetchCart() {
    const res = await cartApi.getCart()
    items.value = res.data || []
  }

  async function addItem(productId: number, quantity = 1) {
    await cartApi.addToCart(productId, quantity)
    await fetchCart()
  }

  async function removeItem(id: number) {
    await cartApi.removeFromCart(id)
    await fetchCart()
  }

  async function updateQty(id: number, quantity: number) {
    await cartApi.updateQuantity(id, quantity)
    await fetchCart()
  }

  return { items, totalCount, selectedItems, totalPrice, fetchCart, addItem, removeItem, updateQty }
})

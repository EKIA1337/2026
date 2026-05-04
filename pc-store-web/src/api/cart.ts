import api from './index'
import type { ApiResponse, CartItem } from '../types'

export const getCart = () =>
  api.get<any, ApiResponse<CartItem[]>>('/cart')

export const addToCart = (productId: number, quantity = 1) =>
  api.post<any, ApiResponse<CartItem>>('/cart', { productId, quantity })

export const updateQuantity = (id: number, quantity: number) =>
  api.put<any, ApiResponse<CartItem>>(`/cart/${id}/quantity`, { quantity })

export const updateSelected = (id: number, selected: boolean) =>
  api.put<any, ApiResponse<CartItem>>(`/cart/${id}/selected`, { selected })

export const removeFromCart = (id: number) =>
  api.delete<any, ApiResponse<void>>(`/cart/${id}`)

export const clearCart = () =>
  api.delete<any, ApiResponse<void>>('/cart')

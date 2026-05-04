import api from './index'
import type { ApiResponse, OrderInfo } from '../types'

export const createOrder = (addressId: number, paymentMethod: string) =>
  api.post<any, ApiResponse<OrderInfo>>('/orders', { addressId, paymentMethod })

export const getOrders = () =>
  api.get<any, ApiResponse<OrderInfo[]>>('/orders')

export const getOrdersByStatus = (status: string) =>
  api.get<any, ApiResponse<OrderInfo[]>>(`/orders/status/${status}`)

export const getOrderDetail = (id: number) =>
  api.get<any, ApiResponse<OrderInfo>>(`/orders/${id}`)

export const updateOrderStatus = (id: number, status: string) =>
  api.put<any, ApiResponse<OrderInfo>>(`/orders/${id}/status`, { status })

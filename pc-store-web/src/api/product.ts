import api from './index'
import type { ApiResponse, Product, Page } from '../types'

export const getProducts = (page = 0, size = 20, sortBy = 'default') =>
  api.get<any, ApiResponse<Page<Product>>>('/products', { params: { page, size, sortBy } })

export const getProduct = (id: number) =>
  api.get<any, ApiResponse<Product>>(`/products/${id}`)

export const getProductsByCategory = (categoryId: number) =>
  api.get<any, ApiResponse<Product[]>>(`/products/category/${categoryId}`)

export const searchProducts = (keyword: string, page = 0, size = 20) =>
  api.get<any, ApiResponse<Page<Product>>>('/products/search', { params: { keyword, page, size } })

export const getHotProducts = () =>
  api.get<any, ApiResponse<Product[]>>('/products/hot')

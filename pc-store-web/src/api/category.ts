import api from './index'
import type { ApiResponse, Category } from '../types'

export const getCategories = () =>
  api.get<any, ApiResponse<Category[]>>('/categories')

import api from './index'
import type { ApiResponse } from '../types'

export const getFavorites = () =>
  api.get<any, ApiResponse<any[]>>('/favorites')

export const addFavorite = (productId: number) =>
  api.post<any, ApiResponse<any>>(`/favorites/${productId}`)

export const removeFavorite = (productId: number) =>
  api.delete<any, ApiResponse<void>>(`/favorites/${productId}`)

export const checkFavorite = (productId: number) =>
  api.get<any, ApiResponse<{ isFavorite: boolean }>>(`/favorites/check/${productId}`)

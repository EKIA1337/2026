import api from './index'
import type { ApiResponse, LoginResponse } from '../types'

export const login = (username: string, password: string) =>
  api.post<any, ApiResponse<LoginResponse>>('/auth/login', { username, password })

export const register = (data: { username: string; password: string; nickname?: string; phone?: string; email?: string }) =>
  api.post<any, ApiResponse<LoginResponse>>('/auth/register', data)

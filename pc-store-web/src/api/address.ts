import api from './index'
import type { ApiResponse, Address } from '../types'

export const getAddresses = () =>
  api.get<any, ApiResponse<Address[]>>('/addresses')

export const addAddress = (data: Omit<Address, 'id'>) =>
  api.post<any, ApiResponse<Address>>('/addresses', data)

export const updateAddress = (id: number, data: Omit<Address, 'id'>) =>
  api.put<any, ApiResponse<Address>>(`/addresses/${id}`, data)

export const deleteAddress = (id: number) =>
  api.delete<any, ApiResponse<void>>(`/addresses/${id}`)

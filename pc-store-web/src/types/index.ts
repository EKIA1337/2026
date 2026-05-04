export interface User {
  id: number
  username: string
  nickname: string
  email?: string
  phone?: string
  avatar?: string
  role: string
}

export interface Category {
  id: number
  name: string
  icon?: string
  sortOrder: number
}

export interface ProductSpec {
  id: number
  specKey: string
  specValue: string
}

export interface Product {
  id: number
  name: string
  category: Category
  price: number
  originalPrice?: number
  image?: string
  description: string
  stock: number
  sales: number
  status: number
  specs?: ProductSpec[]
}

export interface CartItem {
  id: number
  product: Product
  quantity: number
  isSelected: boolean
}

export interface Address {
  id: number
  name: string
  phone: string
  province: string
  city: string
  district: string
  street?: string
  detailAddress: string
  isDefault: boolean
}

export interface OrderItem {
  id: number
  productId: number
  productName: string
  productImage?: string
  price: number
  quantity: number
}

export interface OrderInfo {
  id: number
  orderNumber: string
  addressSnapshot: string
  paymentMethod: string
  subtotal: number
  shippingFee: number
  total: number
  status: string
  items: OrderItem[]
  createdAt: string
}

export interface LoginResponse {
  token: string
  userId: number
  username: string
  nickname: string
  role: string
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface Page<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

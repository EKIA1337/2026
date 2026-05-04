package com.example.myapplication.api

data class ApiResponse<T>(
    val code: Int,
    val message: String?,
    val data: T?
)

data class LoginRequest(val username: String, val password: String)
data class RegisterRequest(
    val username: String,
    val password: String,
    val nickname: String? = null,
    val phone: String? = null
)
data class LoginResponse(
    val token: String,
    val userId: Long,
    val username: String,
    val nickname: String?,
    val role: String
)
data class CartItemRequest(val productId: Long, val quantity: Int = 1)
data class OrderRequest(val addressId: Long, val paymentMethod: String)
data class AddressRequest(
    val name: String,
    val phone: String,
    val province: String,
    val city: String,
    val district: String,
    val street: String?,
    val detailAddress: String,
    val isDefault: Boolean = false
)

data class PageData<T>(
    val content: List<T>,
    val totalElements: Long,
    val totalPages: Int,
    val number: Int,
    val size: Int
)

data class ApiProduct(
    val id: Long,
    val name: String,
    val category: ApiCategory,
    val price: Double,
    val originalPrice: Double?,
    val image: String?,
    val description: String?,
    val stock: Int,
    val sales: Int,
    val status: Int
)

data class ApiCategory(
    val id: Long,
    val name: String,
    val icon: String?,
    val sortOrder: Int?
)

data class ApiCartItem(
    val id: Long,
    val product: ApiProduct,
    val quantity: Int,
    val isSelected: Boolean
)

data class ApiAddress(
    val id: Long,
    val name: String,
    val phone: String,
    val province: String,
    val city: String,
    val district: String,
    val street: String?,
    val detailAddress: String,
    val isDefault: Boolean
)

data class ApiOrderItem(
    val id: Long,
    val productId: Long,
    val productName: String,
    val productImage: String?,
    val price: Double,
    val quantity: Int
)

data class ApiOrder(
    val id: Long,
    val orderNumber: String,
    val addressSnapshot: String?,
    val paymentMethod: String,
    val subtotal: Double,
    val shippingFee: Double,
    val total: Double,
    val status: String,
    val items: List<ApiOrderItem>?,
    val createdAt: String?
)

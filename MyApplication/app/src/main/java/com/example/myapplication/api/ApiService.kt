package com.example.myapplication.api

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginResponse>>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<LoginResponse>>

    // Products
    @GET("products")
    suspend fun getProducts(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50,
        @Query("sortBy") sortBy: String = "default"
    ): Response<ApiResponse<PageData<ApiProduct>>>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Long): Response<ApiResponse<ApiProduct>>

    @GET("products/category/{categoryId}")
    suspend fun getProductsByCategory(@Path("categoryId") categoryId: Long): Response<ApiResponse<List<ApiProduct>>>

    @GET("products/search")
    suspend fun searchProducts(
        @Query("keyword") keyword: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): Response<ApiResponse<PageData<ApiProduct>>>

    @GET("products/hot")
    suspend fun getHotProducts(): Response<ApiResponse<List<ApiProduct>>>

    // Categories
    @GET("categories")
    suspend fun getCategories(): Response<ApiResponse<List<ApiCategory>>>

    // Cart
    @GET("cart")
    suspend fun getCart(): Response<ApiResponse<List<ApiCartItem>>>

    @POST("cart")
    suspend fun addToCart(@Body request: CartItemRequest): Response<ApiResponse<ApiCartItem>>

    @PUT("cart/{id}/quantity")
    suspend fun updateCartQuantity(@Path("id") id: Long, @Body body: Map<String, Int>): Response<ApiResponse<ApiCartItem>>

    @DELETE("cart/{id}")
    suspend fun removeFromCart(@Path("id") id: Long): Response<ApiResponse<Void>>

    @DELETE("cart")
    suspend fun clearCart(): Response<ApiResponse<Void>>

    // Favorites
    @GET("favorites")
    suspend fun getFavorites(): Response<ApiResponse<List<Map<String, Any>>>>

    @POST("favorites/{productId}")
    suspend fun addFavorite(@Path("productId") productId: Long): Response<ApiResponse<Any>>

    @DELETE("favorites/{productId}")
    suspend fun removeFavorite(@Path("productId") productId: Long): Response<ApiResponse<Void>>

    @GET("favorites/check/{productId}")
    suspend fun checkFavorite(@Path("productId") productId: Long): Response<ApiResponse<Map<String, Boolean>>>

    // Orders
    @POST("orders")
    suspend fun createOrder(@Body request: OrderRequest): Response<ApiResponse<ApiOrder>>

    @GET("orders")
    suspend fun getOrders(): Response<ApiResponse<List<ApiOrder>>>

    @GET("orders/{id}")
    suspend fun getOrderDetail(@Path("id") id: Long): Response<ApiResponse<ApiOrder>>

    @PUT("orders/{id}/status")
    suspend fun updateOrderStatus(@Path("id") id: Long, @Body body: Map<String, String>): Response<ApiResponse<ApiOrder>>

    // Addresses
    @GET("addresses")
    suspend fun getAddresses(): Response<ApiResponse<List<ApiAddress>>>

    @POST("addresses")
    suspend fun addAddress(@Body request: AddressRequest): Response<ApiResponse<ApiAddress>>

    @PUT("addresses/{id}")
    suspend fun updateAddress(@Path("id") id: Long, @Body request: AddressRequest): Response<ApiResponse<ApiAddress>>

    @DELETE("addresses/{id}")
    suspend fun deleteAddress(@Path("id") id: Long): Response<ApiResponse<Void>>
}

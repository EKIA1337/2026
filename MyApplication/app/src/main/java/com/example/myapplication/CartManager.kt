package com.example.myapplication

import com.example.myapplication.api.ApiClient
import com.example.myapplication.api.CartItemRequest

object CartManager {

    suspend fun getCartItems(): List<CartItem> {
        return try {
            val response = ApiClient.getService().getCart()
            if (response.isSuccessful && response.body()?.code == 200) {
                response.body()!!.data?.map { apiItem ->
                    CartItem(
                        id = apiItem.id.toInt(),
                        product = apiItem.product.let { p ->
                            Product(p.id.toInt(), p.name, p.category.name, p.price, imageUrl = p.image)
                        },
                        quantity = apiItem.quantity,
                        isSelected = apiItem.isSelected
                    )
                } ?: emptyList()
            } else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addItem(product: Product, quantity: Int = 1): Boolean {
        return try {
            val response = ApiClient.getService().addToCart(CartItemRequest(product.id.toLong(), quantity))
            response.isSuccessful && response.body()?.code == 200
        } catch (e: Exception) {
            false
        }
    }

    suspend fun removeItem(cartItem: CartItem) {
        try {
            ApiClient.getService().removeFromCart(cartItem.id.toLong())
        } catch (_: Exception) {}
    }

    suspend fun updateQuantity(cartItemId: Int, quantity: Int) {
        try {
            ApiClient.getService().updateCartQuantity(cartItemId.toLong(), mapOf("quantity" to quantity))
        } catch (_: Exception) {}
    }

    suspend fun clearCart() {
        try {
            ApiClient.getService().clearCart()
        } catch (_: Exception) {}
    }

    suspend fun getTotalPrice(): Double {
        return getCartItems().filter { it.isSelected }.sumOf { it.getTotalPrice() }
    }

    suspend fun getSelectedItems(): List<CartItem> {
        return getCartItems().filter { it.isSelected }
    }
}


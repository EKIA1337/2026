package com.example.myapplication

import java.io.Serializable

data class CartItem(
    val id: Int,
    val product: Product,
    var quantity: Int = 1,
    var isSelected: Boolean = true
) : Serializable {
    fun getTotalPrice(): Double {
        return product.price * quantity
    }
}


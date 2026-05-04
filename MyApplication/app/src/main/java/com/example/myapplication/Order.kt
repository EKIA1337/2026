package com.example.myapplication

import java.io.Serializable

enum class OrderStatus : Serializable {
    PENDING_PAYMENT,
    PAID,
    SHIPPED,
    DELIVERED,
    COMPLETED,
    CANCELLED
}

enum class PaymentMethod : Serializable {
    CREDIT_CARD,
    DEBIT_CARD,
    PAYPAL,
    ALIPAY,
    WECHAT_PAY
}

data class Order(
    val id: Int,
    val orderNumber: String,
    val items: List<CartItem>,
    val address: Address,
    val paymentMethod: PaymentMethod,
    val subtotal: Double,
    val shippingFee: Double = 10.0,
    val total: Double,
    val status: OrderStatus,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable {
    fun getTotalItems(): Int {
        return items.sumOf { it.quantity }
    }
}


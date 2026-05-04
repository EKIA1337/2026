package com.example.myapplication

import com.example.myapplication.api.ApiClient
import com.example.myapplication.api.ApiOrder
import com.example.myapplication.api.OrderRequest

object OrderManager {

    suspend fun getOrders(): List<Order> {
        return try {
            val response = ApiClient.getService().getOrders()
            if (response.isSuccessful && response.body()?.code == 200) {
                response.body()!!.data?.map { it.toOrder() } ?: emptyList()
            } else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createOrder(addressId: Long, paymentMethod: String): Order? {
        return try {
            val response = ApiClient.getService().createOrder(OrderRequest(addressId, paymentMethod))
            if (response.isSuccessful && response.body()?.code == 200) {
                response.body()!!.data?.toOrder()
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateOrderStatus(orderId: Int, status: String): Boolean {
        return try {
            val response = ApiClient.getService().updateOrderStatus(orderId.toLong(), mapOf("status" to status))
            response.isSuccessful && response.body()?.code == 200
        } catch (e: Exception) {
            false
        }
    }
}

fun ApiOrder.toOrder(): Order {
    val statusEnum = try { OrderStatus.valueOf(this.status) } catch (_: Exception) { OrderStatus.PENDING_PAYMENT }
    return Order(
        id = this.id.toInt(),
        orderNumber = this.orderNumber,
        items = emptyList(),
        address = Address(0, "", "", "", "", "", "", "", false),
        paymentMethod = try { PaymentMethod.valueOf(this.paymentMethod) } catch (_: Exception) { PaymentMethod.ALIPAY },
        subtotal = this.subtotal,
        shippingFee = this.shippingFee,
        total = this.total,
        status = statusEnum
    )
}


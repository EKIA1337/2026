package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class OrderAdapter(
    private val orders: MutableList<Order>,
    private val onViewDetailsClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val orderNumber: TextView = itemView.findViewById(R.id.order_number)
        private val orderStatus: TextView = itemView.findViewById(R.id.order_status)
        private val orderItemsPreview: TextView = itemView.findViewById(R.id.order_items_preview)
        private val orderTotal: TextView = itemView.findViewById(R.id.order_total)
        private val viewDetailsButton: Button = itemView.findViewById(R.id.view_details_button)

        fun bind(order: Order) {
            orderNumber.text = "Order #${order.orderNumber}"
            orderStatus.text = getStatusText(order.status)
            orderItemsPreview.text = "${order.getTotalItems()} item(s)"
            orderTotal.text = "$${String.format("%.2f", order.total)}"

            viewDetailsButton.addButtonAnimation()
            viewDetailsButton.setOnClickListener {
                onViewDetailsClick(order)
            }
            
            // Add card animation to whole item
            itemView.addCardAnimation()
        }

        private fun getStatusText(status: OrderStatus): String {
            return when (status) {
                OrderStatus.PENDING_PAYMENT -> "Pending Payment"
                OrderStatus.PAID -> "Paid"
                OrderStatus.SHIPPED -> "Shipped"
                OrderStatus.DELIVERED -> "Delivered"
                OrderStatus.COMPLETED -> "Completed"
                OrderStatus.CANCELLED -> "Cancelled"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    fun updateOrders(newOrders: MutableList<Order>) {
        orders.clear()
        orders.addAll(newOrders)
        notifyDataSetChanged()
    }
}


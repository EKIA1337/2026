package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CartAdapter(
    private val onItemChanged: () -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    private var items: MutableList<CartItem> = mutableListOf()

    fun updateItems(newItems: List<CartItem>) {
        items = newItems.toMutableList()
        notifyDataSetChanged()
    }

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val checkbox: CheckBox = itemView.findViewById(R.id.cart_item_checkbox)
        private val productImage: ImageView = itemView.findViewById(R.id.cart_item_image)
        private val productName: TextView = itemView.findViewById(R.id.cart_item_name)
        private val productSpec: TextView = itemView.findViewById(R.id.cart_item_spec)
        private val productPrice: TextView = itemView.findViewById(R.id.cart_item_price)
        private val quantityText: TextView = itemView.findViewById(R.id.cart_item_quantity)
        private val decreaseButton: android.widget.Button = itemView.findViewById(R.id.quantity_decrease)
        private val increaseButton: android.widget.Button = itemView.findViewById(R.id.quantity_increase)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.cart_item_delete)

        fun bind(cartItem: CartItem) {
            checkbox.isChecked = cartItem.isSelected
            productName.text = cartItem.product.name
            productSpec.text = "Category: ${cartItem.product.category}"
            productPrice.text = "$${String.format("%.2f", cartItem.product.price)}"
            quantityText.text = cartItem.quantity.toString()

            if (!cartItem.product.imageUrl.isNullOrEmpty()) {
                com.bumptech.glide.Glide.with(itemView.context)
                    .load("http://10.0.2.2:8080${cartItem.product.imageUrl}")
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(productImage)
            } else if (cartItem.product.imageResId != 0) {
                productImage.setImageResource(cartItem.product.imageResId)
            } else {
                productImage.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            checkbox.setOnCheckedChangeListener(null)
            checkbox.isChecked = cartItem.isSelected
            checkbox.setOnCheckedChangeListener { _, isChecked ->
                cartItem.isSelected = isChecked
                onItemChanged()
            }

            decreaseButton.setOnClickListener {
                if (cartItem.quantity > 1) {
                    cartItem.quantity--
                    quantityText.text = cartItem.quantity.toString()
                    CoroutineScope(Dispatchers.IO).launch {
                        CartManager.updateQuantity(cartItem.id, cartItem.quantity)
                    }
                    onItemChanged()
                }
            }

            increaseButton.setOnClickListener {
                cartItem.quantity++
                quantityText.text = cartItem.quantity.toString()
                CoroutineScope(Dispatchers.IO).launch {
                    CartManager.updateQuantity(cartItem.id, cartItem.quantity)
                }
                onItemChanged()
            }

            deleteButton.setOnClickListener {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION && pos < items.size) {
                    val removed = items.removeAt(pos)
                    notifyItemRemoved(pos)
                    CoroutineScope(Dispatchers.IO).launch {
                        CartManager.removeItem(removed)
                    }
                    onItemChanged()
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}


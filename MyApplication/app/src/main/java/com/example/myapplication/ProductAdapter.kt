package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductAdapter(
    private var products: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val productImage: ImageView = itemView.findViewById(R.id.product_image)
        private val productName: TextView = itemView.findViewById(R.id.product_name)
        private val productCategory: TextView = itemView.findViewById(R.id.product_category)
        private val productPrice: TextView = itemView.findViewById(R.id.product_price)

        fun bind(product: Product) {
            productName.text = product.name
            productCategory.text = product.category
            productPrice.text = "$${String.format("%.2f", product.price)}"
            
            // Load image: network URL first, then local resource, then placeholder
            if (!product.imageUrl.isNullOrEmpty()) {
                com.bumptech.glide.Glide.with(itemView.context)
                    .load("http://10.0.2.2:8080${product.imageUrl}")
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(productImage)
            } else if (product.imageResId != 0) {
                productImage.setImageResource(product.imageResId)
            } else {
                productImage.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            // Add card animation
            itemView.addCardAnimation()
            itemView.setOnClickListener {
                onItemClick(product)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size
}


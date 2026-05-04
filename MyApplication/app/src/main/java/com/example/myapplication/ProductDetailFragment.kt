package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.api.ApiClient
import kotlinx.coroutines.launch

class ProductDetailFragment : Fragment() {

    private lateinit var productImage: ImageView
    private lateinit var backButton: ImageButton
    private lateinit var favoriteButton: ImageButton
    private lateinit var productName: TextView
    private lateinit var productPrice: TextView
    private lateinit var productOriginalPrice: TextView
    private lateinit var productDescription: TextView
    private lateinit var specificationsContainer: LinearLayout
    private lateinit var addToCartButton: Button
    private lateinit var buyNowButton: Button

    private var product: Product? = null
    private var isFavorite: Boolean = false

    companion object {
        private const val ARG_PRODUCT = "product"

        fun newInstance(product: Product): ProductDetailFragment {
            val fragment = ProductDetailFragment()
            val args = Bundle()
            args.putSerializable(ARG_PRODUCT, product)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            product = it.getSerializable(ARG_PRODUCT) as? Product
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_product_detail_with_actions, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        productImage = view.findViewById(R.id.product_image)
        backButton = view.findViewById(R.id.back_button)
        favoriteButton = view.findViewById(R.id.favorite_button)
        productName = view.findViewById(R.id.product_name)
        productPrice = view.findViewById(R.id.product_price)
        productOriginalPrice = view.findViewById(R.id.product_original_price)
        productDescription = view.findViewById(R.id.product_description)
        specificationsContainer = view.findViewById(R.id.specifications_container)
        addToCartButton = view.findViewById(R.id.add_to_cart_button)
        buyNowButton = view.findViewById(R.id.buy_now_button)

        backButton.setOnClickListener {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }

        favoriteButton.addButtonAnimation()
        favoriteButton.setOnClickListener {
            if (!ApiClient.isLoggedIn()) {
                (activity as? MainActivity)?.replaceFragment(LoginFragment())
                return@setOnClickListener
            }
            product?.let { p ->
                lifecycleScope.launch {
                    if (isFavorite) {
                        FavoritesManager.removeFavorite(p.id)
                        isFavorite = false
                        updateFavoriteButton()
                        Toast.makeText(context, "Removed from favorites", Toast.LENGTH_SHORT).show()
                    } else {
                        if (FavoritesManager.addFavorite(p)) {
                            isFavorite = true
                            updateFavoriteButton()
                            Toast.makeText(context, "Added to favorites", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        product?.let { displayProduct(it) }

        // Check favorite status
        if (ApiClient.isLoggedIn()) {
            lifecycleScope.launch {
                product?.let { isFavorite = FavoritesManager.isFavorite(it.id); updateFavoriteButton() }
            }
        }

        addToCartButton.addButtonAnimation()
        addToCartButton.setOnClickListener {
            if (!ApiClient.isLoggedIn()) {
                (activity as? MainActivity)?.replaceFragment(LoginFragment())
                return@setOnClickListener
            }
            product?.let { p ->
                lifecycleScope.launch {
                    if (CartManager.addItem(p, 1)) {
                        Toast.makeText(context, "Added ${p.name} to cart", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        buyNowButton.addButtonAnimation()
        buyNowButton.setOnClickListener {
            if (!ApiClient.isLoggedIn()) {
                (activity as? MainActivity)?.replaceFragment(LoginFragment())
                return@setOnClickListener
            }
            product?.let { p ->
                lifecycleScope.launch {
                    CartManager.addItem(p, 1)
                    val selected = CartManager.getSelectedItems()
                    val fragment = CheckoutFragment.newInstance(selected)
                    (activity as? MainActivity)?.replaceFragment(fragment)
                }
            }
        }
    }

    private fun displayProduct(product: Product) {
        if (!product.imageUrl.isNullOrEmpty()) {
            com.bumptech.glide.Glide.with(this)
                .load("http://10.0.2.2:8080${product.imageUrl}")
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(productImage)
        } else if (product.imageResId != 0) {
            productImage.setImageResource(product.imageResId)
        } else {
            productImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        productName.text = product.name

        updateFavoriteButton()

        // Display price
        productPrice.text = "$${String.format("%.2f", product.price)}"

        // Display original price if exists (for discount)
        product.originalPrice?.let { originalPrice ->
            if (originalPrice > product.price) {
                productOriginalPrice.text = "$${String.format("%.2f", originalPrice)}"
                productOriginalPrice.visibility = View.VISIBLE
                productOriginalPrice.paintFlags = 
                    productOriginalPrice.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            }
        }

        // Display description
        productDescription.text = product.description.ifEmpty { 
            "High-quality ${product.category.lowercase()} designed for optimal performance and reliability."
        }

        // Display specifications - safely handle serialization
        val specs = try {
            when (val s = product.specifications) {
                is Map<*, *> -> {
                    s.mapNotNull { entry ->
                        val key = entry.key
                        val value = entry.value
                        if (key is String && value is String) {
                            key to value
                        } else {
                            null
                        }
                    }.toMap()
                }
                else -> emptyMap<String, String>()
            }
        } catch (e: Exception) {
            emptyMap<String, String>()
        }
        displaySpecifications(specs)
    }

    private fun displaySpecifications(specs: Map<String, String>) {
        specificationsContainer.removeAllViews()

        // Safely convert specs to Map<String, String>
        val specificationsMap = try {
            when (specs) {
                is Map<*, *> -> {
                    specs.mapNotNull { entry ->
                        val key = entry.key
                        val value = entry.value
                        if (key is String && value is String) {
                            key to value
                        } else {
                            null
                        }
                    }.toMap()
                }
                else -> emptyMap()
            }
        } catch (e: Exception) {
            emptyMap()
        }

        if (specificationsMap.isEmpty()) {
            // Add default specifications if none provided
            val defaultSpecs = getDefaultSpecifications(product?.category ?: "")
            defaultSpecs.forEach { entry ->
                addSpecificationRow(entry.key, entry.value)
            }
        } else {
            specificationsMap.forEach { entry ->
                addSpecificationRow(entry.key, entry.value)
            }
        }
    }

    private fun addSpecificationRow(label: String, value: String) {
        val row = TextView(context).apply {
            text = "$label: $value"
            setTextColor(android.graphics.Color.parseColor("#666666"))
            textSize = 14f
            setPadding(
                resources.getDimensionPixelSize(android.R.dimen.app_icon_size) / 2,
                resources.getDimensionPixelSize(android.R.dimen.app_icon_size) / 3,
                resources.getDimensionPixelSize(android.R.dimen.app_icon_size) / 2,
                resources.getDimensionPixelSize(android.R.dimen.app_icon_size) / 3
            )
        }

        specificationsContainer.addView(row)
    }

    private fun getDefaultSpecifications(category: String): Map<String, String> {
        val brandName = product?.name?.takeIf { it.isNotBlank() }?.substringBefore(" ") ?: "Unknown"
        return when (category.lowercase()) {
            "cpu" -> mapOf(
                "Brand" to brandName,
                "Cores" to "16",
                "Threads" to "24",
                "Base Clock" to "3.0 GHz",
                "Boost Clock" to "5.0 GHz",
                "Socket" to "AM5/LGA1700"
            )
            "graphics card" -> mapOf(
                "Brand" to brandName,
                "VRAM" to "24GB GDDR6X",
                "Memory Bus" to "384-bit",
                "CUDA Cores" to "16384",
                "Boost Clock" to "2520 MHz",
                "Power Consumption" to "450W"
            )
            "monitor" -> mapOf(
                "Screen Size" to "27 inch",
                "Resolution" to "4K UHD (3840x2160)",
                "Refresh Rate" to "144Hz",
                "Panel Type" to "IPS",
                "Response Time" to "1ms",
                "Connectivity" to "HDMI, DisplayPort, USB-C"
            )
            else -> mapOf(
                "Category" to category,
                "Brand" to brandName,
                "Warranty" to "2 Years",
                "In Stock" to "Yes"
            )
        }
    }

    private fun updateFavoriteButton() {
        if (isFavorite) {
            favoriteButton.setImageResource(android.R.drawable.btn_star_big_on)
            favoriteButton.contentDescription = "Remove from favorites"
        } else {
            favoriteButton.setImageResource(android.R.drawable.btn_star_big_off)
            favoriteButton.contentDescription = "Add to favorites"
        }
    }
}


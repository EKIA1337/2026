package com.example.myapplication

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.api.ApiClient
import com.example.myapplication.api.ApiProduct
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var productAdapter: ProductAdapter
    private lateinit var searchEditText: TextInputEditText
    private var allProducts: List<Product> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.products_recycler_view)
        recyclerView.layoutManager = GridLayoutManager(context, 2)

        searchEditText = view.findViewById(R.id.search_edit_text)

        productAdapter = ProductAdapter(emptyList()) { product ->
            val fragment = ProductDetailFragment.newInstance(product)
            (activity as? MainActivity)?.replaceFragment(fragment, useScaleAnimation = true)
        }
        recyclerView.adapter = productAdapter

        loadProducts()
        setupSearch()
    }

    private fun loadProducts() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.getService().getProducts(0, 50)
                if (response.isSuccessful && response.body()?.code == 200) {
                    val apiProducts = response.body()!!.data!!.content
                    allProducts = apiProducts.map { it.toProduct() }
                    productAdapter.updateProducts(allProducts)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load products", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSearch() {
        searchEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(searchEditText.text.toString())
                true
            } else {
                false
            }
        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                performSearch(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) {
            productAdapter.updateProducts(allProducts)
            return
        }
        lifecycleScope.launch {
            try {
                val response = ApiClient.getService().searchProducts(query)
                if (response.isSuccessful && response.body()?.code == 200) {
                    val results = response.body()!!.data!!.content.map { it.toProduct() }
                    productAdapter.updateProducts(results)
                }
            } catch (e: Exception) {
                val filtered = allProducts.filter {
                    it.name.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
                }
                productAdapter.updateProducts(filtered)
            }
        }
    }
}

fun ApiProduct.toProduct(): Product {
    return Product(
        id = this.id.toInt(),
        name = this.name,
        category = this.category.name,
        price = this.price,
        imageResId = 0,
        description = this.description ?: "",
        originalPrice = this.originalPrice,
        imageUrl = this.image
    )
}


package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.api.ApiClient
import kotlinx.coroutines.launch

class CategoryProductsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var titleTextView: TextView
    private lateinit var backButton: ImageButton
    private lateinit var productAdapter: ProductAdapter
    private var categoryName: String = ""

    companion object {
        private const val ARG_CATEGORY_NAME = "category_name"

        fun newInstance(categoryName: String): CategoryProductsFragment {
            val fragment = CategoryProductsFragment()
            val args = Bundle()
            args.putString(ARG_CATEGORY_NAME, categoryName)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            categoryName = it.getString(ARG_CATEGORY_NAME, "")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_category_products, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        titleTextView = view.findViewById(R.id.category_products_title)
        titleTextView.text = categoryName

        backButton = view.findViewById(R.id.back_button)
        backButton.setOnClickListener {
            // Go back to category fragment
            activity?.onBackPressedDispatcher?.onBackPressed()
        }

        recyclerView = view.findViewById(R.id.category_products_recycler_view)
        recyclerView.layoutManager = GridLayoutManager(context, 2)

        productAdapter = ProductAdapter(emptyList()) { product ->
            val fragment = ProductDetailFragment.newInstance(product)
            (activity as? MainActivity)?.replaceFragment(fragment, useScaleAnimation = true)
        }
        recyclerView.adapter = productAdapter

        loadCategoryProducts()
    }

    private fun loadCategoryProducts() {
        lifecycleScope.launch {
            try {
                val catResponse = ApiClient.getService().getCategories()
                if (catResponse.isSuccessful && catResponse.body()?.code == 200) {
                    val category = catResponse.body()!!.data?.find {
                        it.name.equals(categoryName, ignoreCase = true)
                    }
                    if (category != null) {
                        val prodResponse = ApiClient.getService().getProductsByCategory(category.id)
                        if (prodResponse.isSuccessful && prodResponse.body()?.code == 200) {
                            val products = prodResponse.body()!!.data?.map { it.toProduct() } ?: emptyList()
                            productAdapter.updateProducts(products)
                        }
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load products", Toast.LENGTH_SHORT).show()
            }
        }
    }
}


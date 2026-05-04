package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.api.ApiClient
import kotlinx.coroutines.launch

class CategoryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var categoryAdapter: CategoryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.categories_recycler_view)
        recyclerView.layoutManager = GridLayoutManager(context, 3)

        categoryAdapter = CategoryAdapter(emptyList()) { category ->
            val fragment = CategoryProductsFragment.newInstance(category.name)
            (activity as? MainActivity)?.replaceFragment(fragment, useScaleAnimation = true)
        }
        recyclerView.adapter = categoryAdapter

        loadCategories()
    }

    private fun loadCategories() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.getService().getCategories()
                if (response.isSuccessful && response.body()?.code == 200) {
                    val categories = response.body()!!.data?.map {
                        Category(it.id.toInt(), it.name)
                    } ?: emptyList()
                    categoryAdapter.updateCategories(categories)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load categories", Toast.LENGTH_SHORT).show()
            }
        }
    }
}


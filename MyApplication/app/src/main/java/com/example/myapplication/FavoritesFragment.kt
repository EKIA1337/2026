package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment() {

    private lateinit var backButton: ImageButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var productAdapter: ProductAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_favorites, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        backButton = view.findViewById(R.id.back_button)
        recyclerView = view.findViewById(R.id.favorites_recycler_view)
        emptyState = view.findViewById(R.id.empty_state)

        recyclerView.layoutManager = GridLayoutManager(context, 2)

        backButton.setOnClickListener { activity?.onBackPressedDispatcher?.onBackPressed() }

        productAdapter = ProductAdapter(emptyList()) { product ->
            val fragment = ProductDetailFragment.newInstance(product)
            (activity as? MainActivity)?.replaceFragment(fragment, useScaleAnimation = true)
        }
        recyclerView.adapter = productAdapter

        loadFavorites()
    }

    private fun loadFavorites() {
        lifecycleScope.launch {
            val favorites = FavoritesManager.getFavorites()
            if (favorites.isEmpty()) {
                recyclerView.visibility = View.GONE
                emptyState.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyState.visibility = View.GONE
                productAdapter.updateProducts(favorites)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::recyclerView.isInitialized) loadFavorites()
    }
}


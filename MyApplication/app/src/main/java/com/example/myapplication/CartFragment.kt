package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class CartFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var cartAdapter: CartAdapter
    private lateinit var selectAllCheckbox: CheckBox
    private lateinit var totalPriceText: TextView
    private lateinit var checkoutButton: Button
    private var cartItems: MutableList<CartItem> = mutableListOf()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_cart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.cart_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(context)

        selectAllCheckbox = view.findViewById(R.id.select_all_checkbox)
        totalPriceText = view.findViewById(R.id.total_price_text)
        checkoutButton = view.findViewById(R.id.checkout_button)

        cartAdapter = CartAdapter { loadCart() }
        recyclerView.adapter = cartAdapter

        checkoutButton.addButtonAnimation()
        checkoutButton.setOnClickListener {
            lifecycleScope.launch {
                val selected = CartManager.getSelectedItems()
                if (selected.isEmpty()) {
                    Toast.makeText(context, "Please select items to checkout", Toast.LENGTH_SHORT).show()
                } else {
                    val fragment = CheckoutFragment.newInstance(selected)
                    (activity as? MainActivity)?.replaceFragment(fragment)
                }
            }
        }

        loadCart()
    }

    private fun loadCart() {
        lifecycleScope.launch {
            cartItems = CartManager.getCartItems().toMutableList()
            cartAdapter.updateItems(cartItems)
            val total = cartItems.filter { it.isSelected }.sumOf { it.getTotalPrice() }
            totalPriceText.text = "$${String.format("%.2f", total)}"
        }
    }

    override fun onResume() {
        super.onResume()
        loadCart()
    }
}


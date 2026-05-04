package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {

    private lateinit var backButton: ImageButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var orderAdapter: OrderAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_orders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        backButton = view.findViewById(R.id.back_button)
        recyclerView = view.findViewById(R.id.orders_recycler_view)
        emptyState = view.findViewById(R.id.empty_state)

        recyclerView.layoutManager = LinearLayoutManager(context)
        backButton.setOnClickListener { activity?.onBackPressedDispatcher?.onBackPressed() }

        orderAdapter = OrderAdapter(mutableListOf()) { order ->
            Toast.makeText(context, "Order #${order.orderNumber}\nStatus: ${order.status}\nTotal: $${String.format("%.2f", order.total)}", Toast.LENGTH_LONG).show()
        }
        recyclerView.adapter = orderAdapter

        loadOrders()
    }

    private fun loadOrders() {
        lifecycleScope.launch {
            val orders = OrderManager.getOrders()
            if (orders.isEmpty()) {
                recyclerView.visibility = View.GONE
                emptyState.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyState.visibility = View.GONE
                orderAdapter.updateOrders(orders.toMutableList())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::recyclerView.isInitialized) loadOrders()
    }
}


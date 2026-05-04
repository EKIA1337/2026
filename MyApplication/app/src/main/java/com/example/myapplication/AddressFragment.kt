package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class AddressFragment : Fragment() {

    private lateinit var backButton: ImageButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var addAddressButton: Button
    private lateinit var addressAdapter: AddressAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_address, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        backButton = view.findViewById(R.id.back_button)
        recyclerView = view.findViewById(R.id.address_recycler_view)
        emptyState = view.findViewById(R.id.empty_state)
        addAddressButton = view.findViewById(R.id.add_address_button)

        recyclerView.layoutManager = LinearLayoutManager(context)
        backButton.setOnClickListener { activity?.onBackPressedDispatcher?.onBackPressed() }

        addAddressButton.addButtonAnimation()
        addAddressButton.setOnClickListener {
            (activity as? MainActivity)?.replaceFragment(EditAddressFragment.newInstance(null))
        }

        addressAdapter = AddressAdapter(
            mutableListOf(),
            onEditClick = { address ->
                (activity as? MainActivity)?.replaceFragment(EditAddressFragment.newInstance(address))
            },
            onDeleteClick = { address ->
                lifecycleScope.launch {
                    AddressManager.removeAddress(address.id)
                    loadAddresses()
                    Toast.makeText(context, "Address deleted", Toast.LENGTH_SHORT).show()
                }
            },
            onDefaultChange = { address, _ ->
                lifecycleScope.launch {
                    val updated = address.copy(isDefault = true)
                    AddressManager.updateAddress(updated)
                    loadAddresses()
                }
            }
        )
        recyclerView.adapter = addressAdapter

        loadAddresses()
    }

    private fun loadAddresses() {
        lifecycleScope.launch {
            val addresses = AddressManager.getAddresses()
            if (addresses.isEmpty()) {
                recyclerView.visibility = View.GONE
                emptyState.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyState.visibility = View.GONE
                addressAdapter.updateAddresses(addresses.toMutableList())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::recyclerView.isInitialized) loadAddresses()
    }
}


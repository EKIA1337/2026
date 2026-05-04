package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AddressSelectorAdapter(
    private val addresses: List<Address>,
    private val onAddressSelected: (Address) -> Unit
) : RecyclerView.Adapter<AddressSelectorAdapter.AddressViewHolder>() {

    inner class AddressViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.selector_address_name)
        private val phoneText: TextView = itemView.findViewById(R.id.selector_address_phone)
        private val fullAddressText: TextView = itemView.findViewById(R.id.selector_address_full)
        private val defaultLabel: TextView = itemView.findViewById(R.id.selector_default_label)

        fun bind(address: Address) {
            nameText.text = address.name
            phoneText.text = address.phone
            fullAddressText.text = address.getFullAddress()
            defaultLabel.visibility = if (address.isDefault) View.VISIBLE else View.GONE

            // Add card animation
            itemView.addCardAnimation()
            itemView.setOnClickListener {
                onAddressSelected(address)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_address_selector, parent, false)
        return AddressViewHolder(view)
    }

    override fun onBindViewHolder(holder: AddressViewHolder, position: Int) {
        holder.bind(addresses[position])
    }

    override fun getItemCount(): Int = addresses.size
}


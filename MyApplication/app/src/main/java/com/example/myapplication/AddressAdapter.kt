package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AddressAdapter(
    private val addresses: MutableList<Address>,
    private val onEditClick: (Address) -> Unit,
    private val onDeleteClick: (Address) -> Unit,
    private val onDefaultChange: (Address, Boolean) -> Unit
) : RecyclerView.Adapter<AddressAdapter.AddressViewHolder>() {

    inner class AddressViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.address_name)
        private val phoneText: TextView = itemView.findViewById(R.id.address_phone)
        private val fullAddressText: TextView = itemView.findViewById(R.id.address_full)
        private val defaultLabel: TextView = itemView.findViewById(R.id.default_label)
        private val editButton: Button = itemView.findViewById(R.id.edit_button)
        private val deleteButton: Button = itemView.findViewById(R.id.delete_button)
        private val defaultCheckbox: CheckBox = itemView.findViewById(R.id.default_checkbox)

        fun bind(address: Address) {
            nameText.text = address.name
            phoneText.text = address.phone
            fullAddressText.text = address.getFullAddress()
            
            defaultLabel.visibility = if (address.isDefault) View.VISIBLE else View.GONE
            defaultCheckbox.isChecked = address.isDefault

            editButton.addButtonAnimation()
            editButton.setOnClickListener {
                onEditClick(address)
            }

            deleteButton.addButtonAnimation()
            deleteButton.setOnClickListener {
                onDeleteClick(address)
            }

            defaultCheckbox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    onDefaultChange(address, true)
                }
            }
            
            // Add card animation to whole item
            itemView.addCardAnimation()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_address, parent, false)
        return AddressViewHolder(view)
    }

    override fun onBindViewHolder(holder: AddressViewHolder, position: Int) {
        holder.bind(addresses[position])
    }

    override fun getItemCount(): Int = addresses.size

    fun updateAddresses(newAddresses: MutableList<Address>) {
        addresses.clear()
        addresses.addAll(newAddresses)
        notifyDataSetChanged()
    }
}


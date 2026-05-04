package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class EditAddressFragment : Fragment() {

    private lateinit var backButton: ImageButton
    private lateinit var nameEdit: TextInputEditText
    private lateinit var phoneEdit: TextInputEditText
    private lateinit var provinceEdit: TextInputEditText
    private lateinit var cityEdit: TextInputEditText
    private lateinit var districtEdit: TextInputEditText
    private lateinit var streetEdit: TextInputEditText
    private lateinit var detailAddressEdit: TextInputEditText
    private lateinit var defaultCheckbox: CheckBox
    private lateinit var saveButton: Button

    private var editingAddress: Address? = null

    companion object {
        private const val ARG_ADDRESS = "address"

        fun newInstance(address: Address?): EditAddressFragment {
            val fragment = EditAddressFragment()
            if (address != null) {
                val args = Bundle()
                args.putSerializable(ARG_ADDRESS, address)
                fragment.arguments = args
            }
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            editingAddress = it.getSerializable(ARG_ADDRESS) as? Address
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_edit_address, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        backButton = view.findViewById(R.id.back_button)
        nameEdit = view.findViewById(R.id.edit_name)
        phoneEdit = view.findViewById(R.id.edit_phone)
        provinceEdit = view.findViewById(R.id.edit_province)
        cityEdit = view.findViewById(R.id.edit_city)
        districtEdit = view.findViewById(R.id.edit_district)
        streetEdit = view.findViewById(R.id.edit_street)
        detailAddressEdit = view.findViewById(R.id.edit_detail_address)
        defaultCheckbox = view.findViewById(R.id.edit_default_checkbox)
        saveButton = view.findViewById(R.id.save_button)

        // Setup back button
        backButton.setOnClickListener {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }

        // Update title based on edit mode
        val titleTextView = view.findViewById<android.widget.TextView>(R.id.edit_address_title)
        titleTextView.text = if (editingAddress != null) "Edit Address" else "Add Address"

        // Load address data if editing
        editingAddress?.let { address ->
            nameEdit.setText(address.name)
            phoneEdit.setText(address.phone)
            provinceEdit.setText(address.province)
            cityEdit.setText(address.city)
            districtEdit.setText(address.district)
            streetEdit.setText(address.street)
            detailAddressEdit.setText(address.detailAddress)
            defaultCheckbox.isChecked = address.isDefault
        }

        saveButton.addButtonAnimation()
        saveButton.setOnClickListener {
            saveAddress()
        }
    }

    private fun saveAddress() {
        val name = nameEdit.text?.toString()?.trim() ?: ""
        val phone = phoneEdit.text?.toString()?.trim() ?: ""
        val province = provinceEdit.text?.toString()?.trim() ?: ""
        val city = cityEdit.text?.toString()?.trim() ?: ""
        val district = districtEdit.text?.toString()?.trim() ?: ""
        val street = streetEdit.text?.toString()?.trim() ?: ""
        val detailAddress = detailAddressEdit.text?.toString()?.trim() ?: ""
        val isDefault = defaultCheckbox.isChecked

        if (name.isEmpty() || phone.isEmpty() || province.isEmpty() ||
            city.isEmpty() || district.isEmpty() || detailAddress.isEmpty()) {
            Toast.makeText(context, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        saveButton.isEnabled = false
        lifecycleScope.launch {
            val address = Address(editingAddress?.id ?: 0, name, phone, province, city, district, street, detailAddress, isDefault)
            val success = if (editingAddress != null) {
                AddressManager.updateAddress(address)
            } else {
                AddressManager.addAddress(address)
            }
            if (success) {
                Toast.makeText(context, if (editingAddress != null) "Address updated" else "Address added", Toast.LENGTH_SHORT).show()
                activity?.onBackPressedDispatcher?.onBackPressed()
            } else {
                Toast.makeText(context, "Failed to save address", Toast.LENGTH_SHORT).show()
                saveButton.isEnabled = true
            }
        }
    }
}


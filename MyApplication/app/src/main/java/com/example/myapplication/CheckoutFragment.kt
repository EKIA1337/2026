package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

class CheckoutFragment : Fragment() {

    private lateinit var backButton: ImageButton
    private lateinit var addressSection: LinearLayout
    private lateinit var selectedAddressName: TextView
    private lateinit var selectedAddressPhone: TextView
    private lateinit var selectedAddressFull: TextView
    private lateinit var changeAddressButton: Button
    private lateinit var paymentMethodGroup: RadioGroup
    private lateinit var checkoutItemsRecyclerView: RecyclerView
    private lateinit var subtotalText: TextView
    private lateinit var shippingFeeText: TextView
    private lateinit var totalText: TextView
    private lateinit var bottomTotalText: TextView
    private lateinit var payButton: Button

    private var checkoutItems: List<CartItem> = emptyList()
    private var selectedAddress: Address? = null
    private lateinit var productAdapter: ProductAdapter

    companion object {
        private var checkoutItemsCache: List<CartItem>? = null

        fun newInstance(items: List<CartItem>): CheckoutFragment {
            checkoutItemsCache = items
            return CheckoutFragment()
        }
        
        fun newInstanceForBuyNow(product: Product): CheckoutFragment {
            val cartItem = CartItem(
                id = 1,
                product = product,
                quantity = 1,
                isSelected = true
            )
            checkoutItemsCache = listOf(cartItem)
            return CheckoutFragment()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Get items from cache
        checkoutItems = checkoutItemsCache ?: emptyList()
        checkoutItemsCache = null // Clear cache after use
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_checkout_with_actions, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        backButton = view.findViewById(R.id.back_button)
        addressSection = view.findViewById(R.id.address_section)
        selectedAddressName = view.findViewById(R.id.selected_address_name)
        selectedAddressPhone = view.findViewById(R.id.selected_address_phone)
        selectedAddressFull = view.findViewById(R.id.selected_address_full)
        changeAddressButton = view.findViewById(R.id.change_address_button)
        paymentMethodGroup = view.findViewById(R.id.payment_method_group)
        checkoutItemsRecyclerView = view.findViewById(R.id.checkout_items_recycler_view)
        subtotalText = view.findViewById(R.id.subtotal_text)
        shippingFeeText = view.findViewById(R.id.shipping_fee_text)
        totalText = view.findViewById(R.id.total_text)
        bottomTotalText = view.findViewById(R.id.bottom_total_text)
        payButton = view.findViewById(R.id.pay_button)

        // Setup back button
        backButton.setOnClickListener {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }

        // Load default address async
        lifecycleScope.launch {
            selectedAddress = AddressManager.getDefaultAddress()
            updateAddressDisplay()
        }

        // Setup change address button
        changeAddressButton.addButtonAnimation()
        changeAddressButton.setOnClickListener {
            showAddressSelectorDialog()
        }

        // Setup items recycler view
        checkoutItemsRecyclerView.layoutManager = LinearLayoutManager(context)
        val products = checkoutItems.map { it.product }
        productAdapter = ProductAdapter(products) { product ->
            val fragment = ProductDetailFragment.newInstance(product)
            (activity as? MainActivity)?.replaceFragment(fragment, useScaleAnimation = true)
        }
        checkoutItemsRecyclerView.adapter = productAdapter

        // Calculate and display totals
        updateTotals()

        // Setup pay button
        payButton.addButtonAnimation()
        payButton.setOnClickListener {
            processPayment()
        }
    }

    private fun updateAddressDisplay() {
        selectedAddress?.let { address ->
            selectedAddressName.text = address.name
            selectedAddressPhone.text = address.phone
            selectedAddressFull.text = address.getFullAddress()
        } ?: run {
            selectedAddressName.text = "No address selected"
            selectedAddressPhone.text = ""
            selectedAddressFull.text = "Please add an address"
        }
    }

    private fun updateTotals() {
        val subtotal = checkoutItems.sumOf { it.getTotalPrice() }
        val shippingFee = 10.0
        val total = subtotal + shippingFee

        subtotalText.text = "$${String.format("%.2f", subtotal)}"
        shippingFeeText.text = "$${String.format("%.2f", shippingFee)}"
        totalText.text = "$${String.format("%.2f", total)}"
        bottomTotalText.text = "$${String.format("%.2f", total)}"
    }

    private fun getSelectedPaymentMethod(): PaymentMethod {
        return when (paymentMethodGroup.checkedRadioButtonId) {
            R.id.payment_credit_card -> PaymentMethod.CREDIT_CARD
            R.id.payment_debit_card -> PaymentMethod.DEBIT_CARD
            R.id.payment_alipay -> PaymentMethod.ALIPAY
            R.id.payment_wechat -> PaymentMethod.WECHAT_PAY
            else -> PaymentMethod.CREDIT_CARD
        }
    }

    private fun processPayment() {
        if (selectedAddress == null) {
            Toast.makeText(context, "Please select a shipping address", Toast.LENGTH_SHORT).show()
            return
        }

        if (checkoutItems.isEmpty()) {
            Toast.makeText(context, "No items to checkout", Toast.LENGTH_SHORT).show()
            return
        }

        val paymentMethod = getSelectedPaymentMethod()
        payButton.isEnabled = false

        lifecycleScope.launch {
            val order = OrderManager.createOrder(selectedAddress!!.id.toLong(), paymentMethod.name)
            if (order != null) {
                OrderManager.updateOrderStatus(order.id, "PAID")
                Toast.makeText(context, "Payment successful! Order #${order.orderNumber}", Toast.LENGTH_SHORT).show()
                (activity as? MainActivity)?.replaceFragment(OrdersFragment())
            } else {
                Toast.makeText(context, "Order failed, please try again", Toast.LENGTH_SHORT).show()
                payButton.isEnabled = true
            }
        }
    }

    private fun showAddressSelectorDialog() {
        lifecycleScope.launch {
            val addresses = AddressManager.getAddresses()
            if (addresses.isEmpty()) {
                Toast.makeText(context, "Please add an address first", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val dialog = BottomSheetDialog(requireContext())
            val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_address_selector, null)
            dialog.setContentView(dialogView)

            val rv = dialogView.findViewById<RecyclerView>(R.id.address_selector_recycler_view)
            rv.layoutManager = LinearLayoutManager(context)
            rv.adapter = AddressSelectorAdapter(addresses) { address ->
                selectedAddress = address
                updateAddressDisplay()
                dialog.dismiss()
            }
            dialog.show()
        }
    }
}


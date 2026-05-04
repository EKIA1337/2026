package com.example.myapplication

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.myapplication.api.ApiClient
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize API client
        ApiClient.init(this)

        bottomNavigationView = findViewById(R.id.bottom_navigation)
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    replaceFragment(HomeFragment(), addToBackStack = false, withAnimation = false)
                    true
                }
                R.id.navigation_category -> {
                    replaceFragment(CategoryFragment(), addToBackStack = false, withAnimation = false)
                    true
                }
                R.id.navigation_cart -> {
                    if (!ApiClient.isLoggedIn()) {
                        replaceFragment(LoginFragment())
                        return@setOnItemSelectedListener false
                    }
                    replaceFragment(CartFragment(), addToBackStack = false, withAnimation = false)
                    true
                }
                R.id.navigation_user -> {
                    if (!ApiClient.isLoggedIn()) {
                        replaceFragment(LoginFragment(), addToBackStack = false, withAnimation = false)
                    } else {
                        replaceFragment(UserFragment(), addToBackStack = false, withAnimation = false)
                    }
                    true
                }
                else -> false
            }
        }

        // Listen to back stack changes
        supportFragmentManager.addOnBackStackChangedListener {
            updateBottomNavigationVisibility()
        }

        // Set default fragment
        if (savedInstanceState == null) {
            replaceFragment(HomeFragment(), addToBackStack = false, withAnimation = false)
            bottomNavigationView.selectedItemId = R.id.navigation_home
        } else {
            updateBottomNavigationVisibility()
        }
    }

    fun onLoginSuccess() {
        // Clear back stack and go to home
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        replaceFragment(HomeFragment(), addToBackStack = false, withAnimation = false)
        bottomNavigationView.selectedItemId = R.id.navigation_home
    }

    fun onLogout() {
        ApiClient.logout()
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        replaceFragment(HomeFragment(), addToBackStack = false, withAnimation = false)
        bottomNavigationView.selectedItemId = R.id.navigation_home
    }

    fun replaceFragment(fragment: Fragment, addToBackStack: Boolean = true, withAnimation: Boolean = true, useScaleAnimation: Boolean = false) {
        val transaction = supportFragmentManager.beginTransaction()
        
        if (withAnimation) {
            if (useScaleAnimation) {
                // Scale animation: expand from center (for product details and category products)
                transaction.setCustomAnimations(
                    R.anim.scale_in,   // enter animation (new fragment scales in from center)
                    android.R.anim.fade_out, // exit animation (old fragment fades out)
                    android.R.anim.fade_in,  // pop enter animation (when back pressed, previous fragment fades in)
                    R.anim.scale_out   // pop exit animation (when back pressed, current fragment scales out to center)
                )
            } else {
                // Slide animation: slide from right (for other pages)
                transaction.setCustomAnimations(
                    R.anim.slide_in_right, // enter animation (new fragment slides in from right)
                    R.anim.slide_out_left, // exit animation (old fragment slides out to left)
                    R.anim.slide_in_left,  // pop enter animation (when back pressed, previous fragment slides in from left)
                    R.anim.slide_out_right // pop exit animation (when back pressed, current fragment slides out to right)
                )
            }
        }
        
        transaction.replace(R.id.fragment_container, fragment)
        
        if (addToBackStack) {
            transaction.addToBackStack(null)
        }
        
        transaction.commit()
        
        // Update visibility immediately (will also be updated by back stack listener if needed)
        updateBottomNavigationVisibility()
    }

    private fun updateBottomNavigationVisibility() {
        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFragment is ProductDetailFragment || 
            currentFragment is FavoritesFragment || 
            currentFragment is AddressFragment ||
            currentFragment is EditAddressFragment ||
            currentFragment is CheckoutFragment ||
            currentFragment is OrdersFragment ||
            currentFragment is CategoryProductsFragment ||
            currentFragment is LoginFragment ||
            currentFragment is RegisterFragment) {
            bottomNavigationView.visibility = View.GONE
        } else {
            bottomNavigationView.visibility = View.VISIBLE
        }
    }
}
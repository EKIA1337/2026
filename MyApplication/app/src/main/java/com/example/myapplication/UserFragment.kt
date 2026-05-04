package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.myapplication.api.ApiClient

class UserFragment : Fragment() {

    private lateinit var userName: TextView
    private lateinit var userLevel: TextView
    private lateinit var userAvatar: ImageView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_user, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userName = view.findViewById(R.id.user_name)
        userLevel = view.findViewById(R.id.user_level)
        userAvatar = view.findViewById(R.id.user_avatar)

        userName.text = ApiClient.getNickname() ?: ApiClient.getUsername() ?: "User"
        userLevel.text = "@${ApiClient.getUsername() ?: "user"}"

        setupOrderStatusClicks(view)
        setupMenuClicks(view)
    }

    private fun setupOrderStatusClicks(view: View) {
        val ordersButton = view.findViewById<LinearLayout>(R.id.menu_orders)
        ordersButton.addCardAnimation()
        ordersButton.setOnClickListener {
            (activity as? MainActivity)?.replaceFragment(OrdersFragment())
        }
    }

    private fun setupMenuClicks(view: View) {
        view.findViewById<View>(R.id.menu_favorites).apply {
            addCardAnimation()
            setOnClickListener {
                (activity as? MainActivity)?.replaceFragment(FavoritesFragment())
            }
        }

        view.findViewById<View>(R.id.menu_address).apply {
            addCardAnimation()
            setOnClickListener {
                (activity as? MainActivity)?.replaceFragment(AddressFragment())
            }
        }
    }
}


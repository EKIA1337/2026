package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.api.ApiClient
import com.example.myapplication.api.RegisterRequest
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_register, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val regUsername = view.findViewById<TextInputEditText>(R.id.reg_username)
        val regPassword = view.findViewById<TextInputEditText>(R.id.reg_password)
        val regNickname = view.findViewById<TextInputEditText>(R.id.reg_nickname)
        val regPhone = view.findViewById<TextInputEditText>(R.id.reg_phone)
        val registerButton = view.findViewById<Button>(R.id.register_button)
        val loginLink = view.findViewById<TextView>(R.id.login_link)

        registerButton.setOnClickListener {
            val username = regUsername.text.toString().trim()
            val password = regPassword.text.toString().trim()
            val nickname = regNickname.text.toString().trim().ifEmpty { null }
            val phone = regPhone.text.toString().trim().ifEmpty { null }

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Username and password are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password.length < 6) {
                Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registerButton.isEnabled = false
            lifecycleScope.launch {
                try {
                    val response = ApiClient.getService().register(
                        RegisterRequest(username, password, nickname, phone)
                    )
                    if (response.isSuccessful && response.body()?.code == 200) {
                        val data = response.body()!!.data!!
                        ApiClient.saveLogin(data.token, data.userId, data.username, data.nickname)
                        Toast.makeText(context, "Registration successful!", Toast.LENGTH_SHORT).show()
                        (activity as? MainActivity)?.onLoginSuccess()
                    } else {
                        val msg = response.body()?.message ?: "Registration failed"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Network error: ${e.message}", Toast.LENGTH_SHORT).show()
                } finally {
                    registerButton.isEnabled = true
                }
            }
        }

        loginLink.setOnClickListener {
            (activity as? MainActivity)?.replaceFragment(LoginFragment())
        }
    }
}

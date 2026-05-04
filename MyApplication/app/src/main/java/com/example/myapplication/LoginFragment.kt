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
import com.example.myapplication.api.LoginRequest
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val editUsername = view.findViewById<TextInputEditText>(R.id.edit_username)
        val editPassword = view.findViewById<TextInputEditText>(R.id.edit_password)
        val loginButton = view.findViewById<Button>(R.id.login_button)
        val registerLink = view.findViewById<TextView>(R.id.register_link)

        loginButton.setOnClickListener {
            val username = editUsername.text.toString().trim()
            val password = editPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Please enter username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginButton.isEnabled = false
            lifecycleScope.launch {
                try {
                    val response = ApiClient.getService().login(LoginRequest(username, password))
                    if (response.isSuccessful && response.body()?.code == 200) {
                        val data = response.body()!!.data!!
                        ApiClient.saveLogin(data.token, data.userId, data.username, data.nickname)
                        Toast.makeText(context, "Login successful!", Toast.LENGTH_SHORT).show()
                        (activity as? MainActivity)?.onLoginSuccess()
                    } else {
                        val msg = response.body()?.message ?: "Login failed"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Network error: ${e.message}", Toast.LENGTH_SHORT).show()
                } finally {
                    loginButton.isEnabled = true
                }
            }
        }

        registerLink.setOnClickListener {
            (activity as? MainActivity)?.replaceFragment(RegisterFragment())
        }
    }
}

package com.example.myapplication.api

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    // Change this to your computer's local IP when testing on a real device
    // Use 10.0.2.2 for Android emulator (maps to host localhost)
    private const val BASE_URL = "http://10.0.2.2:8080/api/"

    private var retrofit: Retrofit? = null
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences("nexus_gear", Context.MODE_PRIVATE)
    }

    fun getService(): ApiService {
        if (retrofit == null) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val authInterceptor = Interceptor { chain ->
                val token = getToken()
                val request = if (token != null) {
                    chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer $token")
                        .build()
                } else {
                    chain.request()
                }
                chain.proceed(request)
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!.create(ApiService::class.java)
    }

    fun saveLogin(token: String, userId: Long, username: String, nickname: String?) {
        prefs?.edit()?.apply {
            putString("token", token)
            putLong("userId", userId)
            putString("username", username)
            putString("nickname", nickname)
            apply()
        }
    }

    fun getToken(): String? = prefs?.getString("token", null)
    fun getUserId(): Long = prefs?.getLong("userId", 0) ?: 0
    fun getUsername(): String? = prefs?.getString("username", null)
    fun getNickname(): String? = prefs?.getString("nickname", null)
    fun isLoggedIn(): Boolean = getToken() != null

    fun logout() {
        prefs?.edit()?.clear()?.apply()
        retrofit = null
    }
}

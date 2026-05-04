package com.example.myapplication

import java.io.Serializable

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    val imageResId: Int = 0,
    val description: String = "",
    val specifications: Map<String, String> = emptyMap(),
    val originalPrice: Double? = null,
    val imageUrl: String? = null
) : Serializable


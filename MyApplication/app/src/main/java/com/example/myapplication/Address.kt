package com.example.myapplication

import java.io.Serializable

data class Address(
    val id: Int,
    val name: String,
    val phone: String,
    val province: String,
    val city: String,
    val district: String,
    val street: String,
    val detailAddress: String,
    var isDefault: Boolean = false
) : Serializable {
    fun getFullAddress(): String {
        return "$province $city $district $street $detailAddress"
    }
}


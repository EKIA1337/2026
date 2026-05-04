package com.example.myapplication

import com.example.myapplication.api.AddressRequest
import com.example.myapplication.api.ApiClient

object AddressManager {

    suspend fun getAddresses(): List<Address> {
        return try {
            val response = ApiClient.getService().getAddresses()
            if (response.isSuccessful && response.body()?.code == 200) {
                response.body()!!.data?.map { a ->
                    Address(a.id.toInt(), a.name, a.phone, a.province, a.city, a.district, a.street ?: "", a.detailAddress, a.isDefault)
                } ?: emptyList()
            } else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addAddress(address: Address): Boolean {
        return try {
            val response = ApiClient.getService().addAddress(
                AddressRequest(address.name, address.phone, address.province, address.city, address.district, address.street, address.detailAddress, address.isDefault)
            )
            response.isSuccessful && response.body()?.code == 200
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateAddress(address: Address): Boolean {
        return try {
            val response = ApiClient.getService().updateAddress(
                address.id.toLong(),
                AddressRequest(address.name, address.phone, address.province, address.city, address.district, address.street, address.detailAddress, address.isDefault)
            )
            response.isSuccessful && response.body()?.code == 200
        } catch (e: Exception) {
            false
        }
    }

    suspend fun removeAddress(addressId: Int): Boolean {
        return try {
            val response = ApiClient.getService().deleteAddress(addressId.toLong())
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getDefaultAddress(): Address? {
        return getAddresses().find { it.isDefault } ?: getAddresses().firstOrNull()
    }
}


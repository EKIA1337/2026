package com.example.myapplication

import com.example.myapplication.api.ApiClient

object FavoritesManager {

    suspend fun getFavorites(): List<Product> {
        return try {
            val response = ApiClient.getService().getFavorites()
            if (response.isSuccessful && response.body()?.code == 200) {
                response.body()!!.data?.mapNotNull { map ->
                    val productMap = map["product"] as? Map<*, *> ?: return@mapNotNull null
                    val categoryMap = productMap["category"] as? Map<*, *>
                    Product(
                        id = (productMap["id"] as? Double)?.toInt() ?: 0,
                        name = productMap["name"] as? String ?: "",
                        category = categoryMap?.get("name") as? String ?: "",
                        price = productMap["price"] as? Double ?: 0.0,
                        imageUrl = productMap["image"] as? String
                    )
                } ?: emptyList()
            } else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addFavorite(product: Product): Boolean {
        return try {
            val response = ApiClient.getService().addFavorite(product.id.toLong())
            response.isSuccessful && response.body()?.code == 200
        } catch (e: Exception) {
            false
        }
    }

    suspend fun removeFavorite(productId: Int): Boolean {
        return try {
            val response = ApiClient.getService().removeFavorite(productId.toLong())
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun isFavorite(productId: Int): Boolean {
        return try {
            val response = ApiClient.getService().checkFavorite(productId.toLong())
            if (response.isSuccessful && response.body()?.code == 200) {
                response.body()!!.data?.get("isFavorite") ?: false
            } else false
        } catch (e: Exception) {
            false
        }
    }
}


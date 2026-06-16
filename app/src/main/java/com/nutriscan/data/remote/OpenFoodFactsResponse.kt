package com.nutriscan.data.remote

import com.google.gson.annotations.SerializedName

data class OpenFoodFactsResponse(
    val count: Int,
    val page: Int,
    val products: List<OffProduct>
)

data class OffProduct(
    @SerializedName("id") val id: String,
    @SerializedName("product_name") val productName: String?,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("nutriments") val nutriments: OffNutriments?
)

data class OffNutriments(
    @SerializedName("energy-kcal_100g") val energyKcal100g: Double?,
    @SerializedName("proteins_100g") val proteins100g: Double?,
    @SerializedName("carbohydrates_100g") val carbohydrates100g: Double?,
    @SerializedName("fat_100g") val fat100g: Double?
)

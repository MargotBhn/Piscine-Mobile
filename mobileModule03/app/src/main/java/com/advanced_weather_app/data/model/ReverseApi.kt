package com.advanced_weather_app.data.model

import com.google.gson.annotations.SerializedName


data class ReverseApiResponse(
    val placeId: Long,
    val licence: String,
    val osmType: String,
    val osmId: Long,
    val lat: String,
    val lon: String,
    @SerializedName("class")
    val locationClass: String,
    val type: String,
    val placeRank: Int,
    val importance: Double,
    @SerializedName("addresstype")
    val addressType: String,
    val name: String,
    @SerializedName("display_name")
    val displayName: String,
    val address: Address,
    @SerializedName("boundingbox")
    val boundingBox: List<String>
)

data class Address(
    val neighbourhood: String?,
    val village: String?,
    val road: String?,
    val county: String?,
    val suburb: String?,
    val town: String?,
    val city: String?,
    @SerializedName("state_district")
    val stateDistrict: String?,
    val state: String?,
    @SerializedName("postcode")
    val postCode: String?,
    val country: String,
    @SerializedName("country_code") val countryCode: String
)
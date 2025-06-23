package com.advanced_weather_app.data.model

data class CitySearchResponse(
    val results: List<City>?
)

data class City(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val elevation: Double?,
    val feature_code: String?,
    val country_code: String?,
    val admin1_id: Long?,
    val admin2_id: Long?,
    val admin3_id: Long?,
    val admin4_id: Long?,
    val timezone: String?,
    val population: Long?,
    val postcodes: List<String>?,
    val country_id: Long?,
    val country: String?,
    val admin1: String?,
    val admin2: String?,
    val admin3: String?,
    val admin4: String?
)

data class SearchCity(
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)


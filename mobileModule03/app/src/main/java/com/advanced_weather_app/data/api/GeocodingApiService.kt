package com.advanced_weather_app.data.api

import com.advanced_weather_app.data.model.CitySearchResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query


interface GeocodingApiService {
    @GET("search")
    suspend fun searchCities(
        @Query("name") name: String,
        @Query("count") count: Int = 5,
        @Query("format") format: String = "json",
        @Query("language") language: String = "fr"
    ): CitySearchResponse
}

object SearchApiInstance {
    private const val BASE_URL = "https://geocoding-api.open-meteo.com/v1/"
    val api: GeocodingApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeocodingApiService::class.java)
    }
}



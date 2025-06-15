package com.medium_weather_app.data.api


import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SearchApiInstance {
    private const val BASE_URL = "https://geocoding-api.open-meteo.com/v1/"
    val api : GeocodingApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeocodingApiService::class.java)
    }
}
package com.advanced_weather_app.data.api

import com.advanced_weather_app.data.model.ReverseApiResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

//https://nominatim.openstreetmap.org/reverse?format=json&lat=52.5487429714954&lon=-1.81602098644987&zoom=13
interface ReverseGeocodingApiService {
    @GET("reverse")
    suspend fun getReverseGeocoding(
        @Header("User-Agent") userAgent: String = "medium_weather_app mbihan@42.fr",
        @Query("format") format: String = "json",
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("zoom") zoom: Number = 18,
    ): ReverseApiResponse
}

object ReverseGeocodingApiInstance {
    private const val BASE_URL = "https://nominatim.openstreetmap.org/"
    val api: ReverseGeocodingApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ReverseGeocodingApiService::class.java)
    }
}
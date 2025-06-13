package com.medium_weather_app.data.api

import com.medium_weather_app.data.model.CitySearchResponse
import retrofit2.http.GET
import retrofit2.http.Query


//https://medium.com/@desiappdev24/fetching-data-using-retrofit-in-jetpack-compose-a-complete-guide-97f4c2101cb7
interface GeocodingApiService {
    @GET("v1/search")
    suspend fun searchCities(
        @Query("name") name: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "fr",
        @Query("format") format: String = "json"
    ): CitySearchResponse
}

package com.medium_weather_app.data.api

import com.medium_weather_app.data.model.CitySearchResponse
import retrofit2.http.GET
import retrofit2.http.Query


//https://medium.com/@desiappdev24/fetching-data-using-retrofit-in-jetpack-compose-a-complete-guide-97f4c2101cb7
interface GeocodingApiService {
    @GET("search")
    suspend fun searchCities(
        @Query("name") name: String,
        @Query("count") count: Int = 10,
        @Query("format") format: String = "json",
        @Query("language") language: String = "fr"
    ): CitySearchResponse
//    https://api.open-meteo.com/v1/forecast?latitude=52.52&longitude=13.41&daily=weather_code,temperature_2m_max,temperature_2m_min&hourly=temperature_2m,weather_code,wind_speed_10m&current=temperature_2m,weather_code,wind_speed_10m&timezone=Europe%2FBerlin

    @GET("forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min",
        @Query("hourly") hourly: String = "temperature_2m,weather_code,wind_speed_10m",
        @Query("current") current: String = "temperature_2m,weather_code,wind_speed_10m",
        @Query("timezone") timezone : String = "Europe%2FBerlin"
    ) : WeatherResponse

}

package com.medium_weather_app.data.model

import android.R
import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    @SerializedName("generationtime_ms")
    val generationTimeMs: Double,
    @SerializedName("utc_offset_seconds")
    val utcOffsetSeconds: Int,
    val timezone: String,
    @SerializedName("timezone_abbreviation")
    val timezoneAbbreviation: String,
    val elevation: Double,
    @SerializedName("current_units")
    val currentUnits: CurrentUnits,
    val current: Current,
    @SerializedName("hourly_units")
    val hourlyUnits: HourlyUnits,
    val hourly: Hourly,
    @SerializedName("daily_units")
    val dailyUnits: DailyUnits,
    val daily: Daily
)

data class CurrentUnits(
    val time: String,
    val interval: String,
    @SerializedName("temperature_2m")
    val temperature2m: String,
    @SerializedName("weather_code")
    val weatherCode: String,
    @SerializedName("wind_speed_10m")
    val windSpeed10m: String
)

data class Current(
    val time: String,
    val interval: Int,
    @SerializedName("temperature_2m")
    val temperature2m: Double,
    @SerializedName("weather_code")
    val weatherCode: Int,
    @SerializedName("wind_speed_10m")
    val windSpeed10m: Double
)

data class HourlyUnits(
    val time: String,
    @SerializedName("temperature_2m")
    val temperature2m: String,
    @SerializedName("weather_code")
    val weatherCode: String,
    @SerializedName("wind_speed_10m")
    val windSpeed10m: String
)

data class Hourly(
    val time: List<String>,
    @SerializedName("temperature_2m")
    val temperature2m: List<Double>,
    @SerializedName("weather_code")
    val weatherCode: List<Int>,
    @SerializedName("wind_speed_10m")
    val windSpeed10m: List<Double>
)

data class DailyUnits(
    val time: String,
    @SerializedName("weather_code")
    val weatherCode: String,
    @SerializedName("temperature_2m_max")
    val temperature2mMax: String,
    @SerializedName("temperature_2m_min")
    val temperature2mMin: String
)

data class Daily(
    val time: List<String>,
    @SerializedName("weather_code")
    val weatherCode: List<Int>,
    @SerializedName("temperature_2m_max")
    val temperature2mMax: List<Double>,
    @SerializedName("temperature_2m_min")
    val temperature2mMin: List<Double>
)


data class CurrentWeather(
    val name: String,
    val region: String,
    val country: String,
    val temperature: Double,
    val weatherCode: Int,
    val weatherDescription: String,
    val windSpeed: Double,
    val time: String
)

data class HourlyWeather(
    val time: String,
    val temperature: Double,
    val weatherCode: Int,
    val weatherDescription: String,
    val windSpeed: Double
)

data class TodayWeather(
    val name: String,
    val region: String,
    val country: String,
    val hourlyForecasts: List<HourlyWeather>
)

data class DailyWeather(
    val date: String,
    val weatherCode: Int,
    val weatherDescription: String,
    val maxTemperature: Double,
    val minTemperature: Double
)

data class WeeklyWeather(
    val name: String,
    val region: String,
    val country: String,
    val dailyForecasts: List<DailyWeather>
)

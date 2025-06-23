package com.advanced_weather_app.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Today
import androidx.compose.ui.graphics.vector.ImageVector

enum class WeatherTabEnum(
    val title: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
) {
    CURRENTLY(
        title = "Currently",
        iconSelected = Icons.Filled.Schedule,
        iconUnselected = Icons.Outlined.Schedule
    ),
    TODAY(
        title = "Today",
        iconSelected = Icons.Filled.Today,
        iconUnselected = Icons.Outlined.Today
    ),
    WEEKLY(
        title = "Weekly",
        iconSelected = Icons.Filled.DateRange,
        iconUnselected = Icons.Outlined.DateRange
    )
}


object WeatherCodeMapper {
    private val codeToDescription = mapOf(
        0 to "Clear sky",
        1 to "Mainly clear",
        2 to "Partly cloudy",
        3 to "Overcast",
        45 to "Fog",
        48 to "Depositing rime fog",
        51 to "Light drizzle",
        53 to "Moderate drizzle",
        55 to "Dense drizzle",
        56 to "Light freezing drizzle",
        57 to "Dense freezing drizzle",
        61 to "Slight rain",
        63 to "Moderate rain",
        65 to "Heavy rain",
        66 to "Light freezing rain",
        67 to "Heavy freezing rain",
        71 to "Slight snow fall",
        73 to "Moderate snow fall",
        75 to "Heavy snow fall",
        77 to "Snow grains",
        80 to "Slight rain showers",
        81 to "Moderate rain showers",
        82 to "Violent rain showers",
        85 to "Slight snow showers",
        86 to "Heavy snow showers",
        95 to "Thunderstorm",
        96 to "Thunderstorm with slight hail",
        99 to "Thunderstorm with heavy hail"
    )

    fun getDescription(code: Int): String {
        return codeToDescription[code] ?: "Unknown weather condition"
    }
}
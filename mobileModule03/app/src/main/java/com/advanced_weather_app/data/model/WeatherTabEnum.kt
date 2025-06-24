package com.advanced_weather_app.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Today
import androidx.compose.ui.graphics.vector.ImageVector
import com.weatherapp.R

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

    object WeatherIcons {
        private val codeToIconGroup = mapOf(
            0 to "clear_sky",
            1 to "clear_sky",

            2 to "cloudy",
            3 to "cloudy",

            45 to "fog",
            48 to "fog",

            51 to "drizzle",
            53 to "drizzle",
            55 to "drizzle",
            56 to "drizzle",
            57 to "drizzle",

            61 to "rain",
            63 to "rain",
            65 to "rain",
            66 to "rain",
            67 to "rain",
            80 to "rain",
            81 to "rain",
            82 to "rain",

            71 to "snow",
            73 to "snow",
            75 to "snow",
            77 to "snow",
            85 to "snow",
            86 to "snow",

            95 to "thunderstorm",
            96 to "thunderstorm",
            99 to "thunderstorm"
        )

    fun getIconResource(weatherCode: Int): Int {
        return when (codeToIconGroup[weatherCode]) {
            "sunny" -> Icons.Default.WbSunny
            "cloudy" -> Icons.Default.WbCloudy
            "fog" -> Icons.Default.ClearAll
//            "drizzle" -> R.drawable.ic_drizzle // TODO: Ajouter l'icône
//            "rain" -> R.drawable.ic_rain // TODO: Ajouter l'icône
//            "snow" -> R.drawable.ic_snow // TODO: Ajouter l'icône
            "thunderstorm" -> Icons.Default.Thunderstorm
//            else -> R.drawable.ic_unknown // TODO: Icône par défaut
        }
    }
        }
}
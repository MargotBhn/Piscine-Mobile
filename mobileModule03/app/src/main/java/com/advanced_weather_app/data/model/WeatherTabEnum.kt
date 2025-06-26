package com.advanced_weather_app.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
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
            0 to "clearSky",

            1 to "partlyCloudy",
            2 to "partlyCloudy",

            3 to "overcast",

            45 to "fog",
            48 to "fog",

            51 to "rainyLight",
            53 to "rainyLight",
            56 to "rainyLight",
            61 to "rainyLight",
            80 to "rainyLight",

            55 to "rain",
            57 to "rain",
            63 to "rain",
            66 to "rain",
            81 to "rain",

            65 to "heavyRain",
            67 to "heavyRain",
            82 to "heavyRain",

            71 to "snow",
            77 to "snow",
            85 to "snow",


            73 to "snowHeavy",
            75 to "snowHeavy",
            86 to "snow_heavy",

            95 to "thunderstorm",
            96 to "thunderstorm",
            99 to "thunderstorm"
        )


        @Composable
        fun GetIconResource(weatherCode: Int, modifier: Modifier) {
            return when (codeToIconGroup[weatherCode]) {
                "clearSky" -> Icon(
                    painterResource(R.drawable.clearday),
                    contentDescription = "Sunny",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )

                "partlyCloudy" -> Icon(
                    painterResource(R.drawable.partlycloud),
                    contentDescription = "Partly Cloudy",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )

                "overcast" -> Icon(
                    painterResource(R.drawable.cloud),
                    contentDescription = "Overcast",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )

                "fog" -> Icon(
                    painterResource(R.drawable.foggy),
                    contentDescription = "Foggy",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )

                "rainyLight" -> Icon(
                    painterResource(R.drawable.rainy_light),
                    contentDescription = "Rainy Light",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )

                "rain" -> Icon(
                    painterResource(R.drawable.rainy),
                    contentDescription = "Rain",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )

                "heavyRain" -> Icon(
                    painterResource(R.drawable.heavyrain),
                    contentDescription = "heavyRain",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )

                "snow" -> Icon(
                    painterResource(R.drawable.snowy),
                    contentDescription = "snowy",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )

                "snowHeavy" -> Icon(
                    painterResource(R.drawable.snowing_heavy),
                    contentDescription = "heavy Snow",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )

                "thunderstorm" -> Icon(
                    painterResource(R.drawable.thunderstormy),
                    contentDescription = "heavyRain",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )

                else -> Icon(
                    painterResource(R.drawable.partlycloud),
                    contentDescription = "Partly Cloudy",
                    modifier = modifier,
                    tint = Color(0xFFFF8A65)
                )
            }
        }
    }
}
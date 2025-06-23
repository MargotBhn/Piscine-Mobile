package com.advanced_weather_app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import com.advanced_weather_app.data.model.ScreenStateEnum
import com.advanced_weather_app.viewModels.WeatherViewModel

@Composable
fun CurrentlyScreen(
    screenState: ScreenStateEnum,
    viewModel: WeatherViewModel,
    adaptiveFontSize : TextUnit
) {
    val currentWeather by viewModel.currentWeather.collectAsState()
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        when (screenState) {
            ScreenStateEnum.LOADING -> {
                CircularProgressIndicator()
            }

            ScreenStateEnum.ERROR -> {
                Text(
                    text = viewModel.getErrorMessage(),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }


            ScreenStateEnum.SUCCESS_GPS -> {
                currentWeather?.let { current ->
                    Text(
                        text = (
                                current.region + "\n" +
                                        current.name + "\n" +
                                        current.country + "\n" +
                                        current.temperature + "°C\n" +
                                        current.windSpeed + "km/h\n" +
                                        current.weatherDescription

                                ),
                        color = Color(0xFF2D3748),
                        textAlign = TextAlign.Center,
                        fontSize = adaptiveFontSize
                    )
                }
            }

            ScreenStateEnum.EMPTY -> {
                Text(
                    text = "Enter a location to see the forecast",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
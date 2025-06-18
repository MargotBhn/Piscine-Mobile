package com.medium_weather_app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.medium_weather_app.data.model.ScreenStateEnum
import com.medium_weather_app.data.model.SearchCity
import com.medium_weather_app.viewModels.WeatherViewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp


@Composable
fun WeeklyScreen(
    tabName: String,
//    location: String,
    screenState: ScreenStateEnum,
    citySelected: SearchCity?,
    viewModel: WeatherViewModel
) {
    val weeklyWeather by viewModel.weeklyWeather.collectAsState()
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = tabName,
            color = MaterialTheme.colorScheme.primary
        )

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

//            ScreenStateEnum.SUCCESS_TEXT_FIELD -> {
//                Text(
//                    text = location,
//                    color = MaterialTheme.colorScheme.primary
//                )
//            }

            ScreenStateEnum.SUCCESS_GPS -> {

                weeklyWeather?.let { weeklyList ->
                    LazyColumn {
                        items(weeklyList){
                            daily ->
                            Text(text = daily.date)
                        }
                    }
//                    Text(
//                        text = (
//                                current.region + "\n" +
//                                        current.name + "\n" +
//                                        current.country + "\n" +
//                                        current.temperature + "°C\n" +
//                                        current.windSpeed + "km/h"
//                                ),
//                        color = MaterialTheme.colorScheme.primary,
//                        textAlign = TextAlign.Center,
//                        fontSize = 20.sp
//                    )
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
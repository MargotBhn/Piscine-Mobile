package com.medium_weather_app.ui.screens

import android.util.Log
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
import androidx.compose.ui.text.style.TextAlign
import com.medium_weather_app.data.model.ScreenStateEnum
import com.medium_weather_app.data.model.SearchCity
import com.medium_weather_app.viewModels.WeatherViewModel

@Composable
fun CurrentlyScreen(
    tabName: String,
//    location: String,
    screenState: ScreenStateEnum,
    citySelected: SearchCity?,
    viewModel: WeatherViewModel
) {
    val currentWeather by viewModel.currentWeather.collectAsState()
//    val currentWeather by viewModel.currentWeather.collectAsState()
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
                Log.d("debug","error message curr = ${viewModel.errorMessage}")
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
////                Button(onClick = "ToDo") { }
//            }

            ScreenStateEnum.SUCCESS_GPS -> {
                Text(
                    text = "${citySelected?.name} ${citySelected?.latitude} ${citySelected?.longitude}",
                    color = MaterialTheme.colorScheme.primary
                )
                println("currentWeather = $currentWeather")
                currentWeather?.let { current ->
                    Text("Actuellement: ${current.temperature}°C")
                    Text("Vent: ${current.windSpeed} km/h")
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
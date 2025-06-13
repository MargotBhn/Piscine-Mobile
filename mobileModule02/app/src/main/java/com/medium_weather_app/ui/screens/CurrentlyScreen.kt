package com.medium_weather_app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.medium_weather_app.data.model.LocationCoordinates
import com.medium_weather_app.data.model.ScreenStateEnum


@Composable
fun CurrentlyScreen(
    tabName: String,
    location: String,
    screenState: ScreenStateEnum,
    locationCoordinates: LocationCoordinates?
) {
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
                    text = "Geolocation is not available, please enable it in your App settings",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            ScreenStateEnum.SUCCESS_TEXT_FIELD -> {
                Text(
                    text = location,
                    color = MaterialTheme.colorScheme.primary
                )
//                Button(onClick = "ToDo") { }
            }

            ScreenStateEnum.SUCCESS_GPS -> {
                Text(
                    text = "${locationCoordinates?.latitude} ${locationCoordinates?.longitude}",
                    color = MaterialTheme.colorScheme.primary
                )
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
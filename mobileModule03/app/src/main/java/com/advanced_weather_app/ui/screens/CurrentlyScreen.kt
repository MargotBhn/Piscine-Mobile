package com.advanced_weather_app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.advanced_weather_app.data.model.ScreenStateEnum
import com.advanced_weather_app.data.model.WeatherCodeMapper
import com.advanced_weather_app.viewModels.WeatherViewModel

@Composable
fun CurrentlyScreen(
    screenState: ScreenStateEnum,
    viewModel: WeatherViewModel,
    adaptiveFontSize: TextUnit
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
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 20.dp, top = 40.dp, end = 20.dp, bottom = 40.dp),
                    )
                    {
                        Column(
                            modifier = Modifier
                                .weight(0.1f)
//                                .border(
//                                    border = BorderStroke(2.dp, Color.Red),
//                                )
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = current.name,
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize * 2,
                                )
                            Text(
                                text = current.country + ", " + current.region,
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(0.2f)
//                                .border(
//                                    border = BorderStroke(2.dp, Color.Red)
//                                )
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = current.temperature.toString() + " °C",
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize * 2.5,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }


                        Column(
                            modifier = Modifier
                                .weight(0.2f)
//                                .border(
//                                    border = BorderStroke(2.dp, Color.Red),
//                                )
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            WeatherCodeMapper.WeatherIcons.GetIconResource(
                                weatherCode = current.weatherCode,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .size(100.dp)
                            )
                            Text(
                                text = current.weatherDescription,
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize * 1.2
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(0.1f)
//                                .border(
//                                    border = BorderStroke(2.dp, Color.Red)
//                                )                                .border(
//                                    border = BorderStroke(2.dp, Color.Red)
//                                )
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = current.windSpeed.toString() + "km/h",
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize
                            )
                        }
                    }
//                    Text(
//                        text = (
//                                current.region + "\n" +
//                                        current.name + "\n" +
//                                        current.country + "\n" +
//                                        current.temperature + "°C\n" +
//                                        current.windSpeed + "km/h\n" +
//                                        current.weatherDescription
//
//                                ),
//                        color = Color(0xFF2D3748),
//                        textAlign = TextAlign.Center,
//                        fontSize = adaptiveFontSize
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
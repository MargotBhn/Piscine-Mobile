package com.advanced_weather_app.ui.screens

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.advanced_weather_app.data.model.HourlyWeather
import com.advanced_weather_app.data.model.ScreenStateEnum
import com.advanced_weather_app.viewModels.WeatherViewModel


@Composable
fun TodayScreen(
    screenState: ScreenStateEnum,
    viewModel: WeatherViewModel,
    adaptiveFontSize : TextUnit
) {
    val todayWeather by viewModel.todayWeather.collectAsState()
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        val isPortrait =
            LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT


        when (screenState) {
            ScreenStateEnum.LOADING -> {
                CircularProgressIndicator()
            }

            ScreenStateEnum.ERROR -> {
                Log.d("debug","error message today= ${viewModel.errorMessage}")
                Text(
                    text = viewModel.getErrorMessage(),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
            ScreenStateEnum.SUCCESS_GPS -> {
                todayWeather?.let { today ->
                    Column (
                        modifier = Modifier
                            .fillMaxWidth()
                        .then(
                            if (isPortrait)
                                Modifier.padding(
                                    start = 20.dp,
                                    top = 40.dp,
                                    end = 20.dp,
                                    bottom = 40.dp
                                )
                            else
                                Modifier.verticalScroll(rememberScrollState())
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally


                    ){
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isPortrait)
                                        Modifier.weight(0.2f)
                                    else
                                        Modifier.padding(horizontal = 20.dp, vertical = 1.dp)
                                ),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = today.name,
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize * 2,
                            )
                            Text(
                                text = today.country + ", " + today.region,
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize * 1.2
                            )
                        }

                        CustomLineChart(today.hourlyForecasts)

//                        item {
//                            Text(
//                                text = (
//                                        today.name + "\n" +
//                                                today.region + "\n" +
//                                                today.country
//                                        ),
//                                textAlign = TextAlign.Center,
//                                color = Color(0xFF4A5568),
//                                fontSize = adaptiveFontSize,
//                            )
//                        }
//                        items(today.hourlyForecasts) { hourlyWeather ->
//                            Row (
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .padding(12.dp),
//                                horizontalArrangement = Arrangement.SpaceBetween
//                            ) {
//                                Text(
//                                    text = hourlyWeather.time,
//                                    modifier = Modifier.weight(1f),
//                                    textAlign = TextAlign.Center,
//                                    color = Color(0xFF4A5568),
//                                    fontSize = adaptiveFontSize
//
//                                )
//                                Text(
//                                    text = "${hourlyWeather.temperature}°C",
//                                    modifier = Modifier.weight(1f),
//                                    textAlign = TextAlign.Center,
//                                    color = Color(0xFF4A5568),
//                                    fontSize = adaptiveFontSize
//                                )
//                                Text(
//                                    text = "${hourlyWeather.windSpeed} km/h",
//                                    modifier = Modifier.weight(1.5f),
//                                    textAlign = TextAlign.Center,
//                                    color = Color(0xFF4A5568),
//                                    fontSize = adaptiveFontSize
//                                )
//                                Text(
//                                    text = hourlyWeather.weatherDescription,
//                                    modifier = Modifier.weight(2f),
//                                    textAlign = TextAlign.Center,
//                                    color = Color(0xFF4A5568),
//                                    fontSize = adaptiveFontSize
//                                )

//                            }
//                        }
                    }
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

@Composable
fun CustomLineChart(
    hourlyForecasts: List<HourlyWeather>,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(16.dp)
    ) {
        val path = Path()
        val temperatures = hourlyForecasts.map { it.temperature.toFloat() }
        val maxTemp = temperatures.maxOrNull() ?: 0f
        val minTemp = temperatures.minOrNull() ?: 0f
        val range = maxTemp - minTemp

        temperatures.forEachIndexed { index, temp ->
            val x = (index.toFloat() / (temperatures.size - 1)) * size.width
            val y = size.height - ((temp - minTemp) / range) * size.height

            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = Color.Blue,
            style = Stroke(width = 4.dp.toPx())
        )
    }
}
package com.advanced_weather_app.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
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
import androidx.compose.ui.platform.LocalConfiguration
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


    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        val isPortrait =
            LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
        val currentWeather by viewModel.currentWeather.collectAsState()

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
                            )
                    )
                    {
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
                                text = current.name,
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize * 2,
                            )
                            Text(
                                text = current.country + ", " + current.region,
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize * 1.2
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isPortrait)
                                        Modifier.weight(1f)
                                    else
                                        Modifier.padding(horizontal = 20.dp, vertical = 1.dp)
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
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
                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = current.temperature.toString() + " °C",
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize * 2.5,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Air,
                                    contentDescription = "Wind",
                                    tint = Color(0xFF4299E1),
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Wind",
                                    color = Color(0xFF718096),
                                    fontSize = adaptiveFontSize * 1.2f
                                )
                                Text(
                                    text = current.windSpeed.toString() + "km/h",
                                    color = Color(0xFF2D3748),
//                                textAlign = TextAlign.Center,
                                    fontSize = adaptiveFontSize * 1.3f,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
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
fun portraitCurrent(
    adaptiveFontSize: TextUnit,
    viewModel: WeatherViewModel

) {
    val currentWeather by viewModel.currentWeather.collectAsState()

    currentWeather?.let { current ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, top = 40.dp, end = 20.dp, bottom = 40.dp)

        )
        {
            Column(
                modifier = Modifier
                    .weight(0.2f)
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
                    fontSize = adaptiveFontSize * 1.2
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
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
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = current.temperature.toString() + " °C",
                    color = Color(0xFF2D3748),
                    textAlign = TextAlign.Center,
                    fontSize = adaptiveFontSize * 2.5,
                    fontWeight = FontWeight.ExtraBold
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Air,
                        contentDescription = "Wind",
                        tint = Color(0xFF4299E1),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Wind",
                        color = Color(0xFF718096),
                        fontSize = adaptiveFontSize * 1.2f
                    )
                    Text(
                        text = current.windSpeed.toString() + "km/h",
                        color = Color(0xFF2D3748),
//                                textAlign = TextAlign.Center,
                        fontSize = adaptiveFontSize * 1.3f,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun landscapeCurrent(
    adaptiveFontSize: TextUnit,
    viewModel: WeatherViewModel
) {
    val currentWeather by viewModel.currentWeather.collectAsState()


    currentWeather?.let { current ->
        Column(
            modifier = Modifier
                .fillMaxSize()
//                .padding(start = 20.dp, top = 40.dp, end = 20.dp, bottom = 40.dp)
                .verticalScroll(rememberScrollState())
        )
        {
            Column(
                modifier = Modifier
//                    .weight(0.2f)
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
                    fontSize = adaptiveFontSize * 1.2
                )
            }

            Column(
                modifier = Modifier
//                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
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
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = current.temperature.toString() + " °C",
                    color = Color(0xFF2D3748),
                    textAlign = TextAlign.Center,
                    fontSize = adaptiveFontSize * 2.5,
                    fontWeight = FontWeight.ExtraBold
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Air,
                        contentDescription = "Wind",
                        tint = Color(0xFF4299E1),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Wind",
                        color = Color(0xFF718096),
                        fontSize = adaptiveFontSize * 1.2f
                    )
                    Text(
                        text = current.windSpeed.toString() + "km/h",
                        color = Color(0xFF2D3748),
//                                textAlign = TextAlign.Center,
                        fontSize = adaptiveFontSize * 1.3f,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
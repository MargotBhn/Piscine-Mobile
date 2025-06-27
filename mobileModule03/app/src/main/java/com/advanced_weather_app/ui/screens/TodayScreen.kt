package com.advanced_weather_app.ui.screens

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.advanced_weather_app.data.model.ScreenStateEnum
import com.advanced_weather_app.data.model.WeatherCodeMapper
import com.advanced_weather_app.viewModels.WeatherViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter


@Composable
fun TodayScreen(
    screenState: ScreenStateEnum,
    viewModel: WeatherViewModel,
    adaptiveFontSize: TextUnit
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
                Log.d("debug", "error message today= ${viewModel.errorMessage}")
                Text(
                    text = viewModel.getErrorMessage(),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            ScreenStateEnum.SUCCESS_GPS -> {

                todayWeather?.let { today ->

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isPortrait)
                                    Modifier.padding(
                                        start = 15.dp,
                                        top = 20.dp,
                                        end = 20.dp,
                                        bottom = 15.dp
                                    )
                                else
                                    Modifier.verticalScroll(rememberScrollState())
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally


                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isPortrait)
                                        Modifier.weight(0.3f)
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
                        TemperatureLineChart(
                            viewModel = viewModel,
                            modifier = Modifier.fillMaxWidth(),
                            adaptiveFontSize = adaptiveFontSize
                        )
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isPortrait)
                                        Modifier.weight(0.4f)
                                    else
                                        Modifier.padding(horizontal = 20.dp, vertical = 1.dp)
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(today.hourlyForecasts.size) { index ->
                                val hourlyForecast = today.hourlyForecasts[index]
                                Column(
                                    modifier = Modifier
                                        .padding(vertical = 10.dp, horizontal = 5.dp)
                                        .background(
                                            color = Color.White.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(8.dp)
                                        ),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,

                                ) {
                                    Text(
                                        modifier = Modifier.padding(4.dp),
                                        text = hourlyForecast.time,
                                        color =Color(0xFF2D3748),
                                        fontSize = adaptiveFontSize * 1.1,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${hourlyForecast.temperature} °C",
                                        color =Color(0xFF2D3748),
                                        fontSize = adaptiveFontSize * 1.2
                                    )
                                    WeatherCodeMapper.WeatherIcons.GetIconResource(
                                        weatherCode = hourlyForecast.weatherCode,
                                        modifier = Modifier
                                            .size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.padding(5.dp),
                                        verticalAlignment = Alignment.CenterVertically

                                    ){
                                        Icon(
                                            imageVector = Icons.Default.Air,
                                            contentDescription = "Wind",
                                            tint = Color(0xFF4299E1),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "${hourlyForecast.windSpeed} km/h",
                                            color =Color(0xFF2D3748),
                                            fontSize = adaptiveFontSize
                                        )
                                    }

                                }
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
fun TemperatureLineChart(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier,
    adaptiveFontSize: TextUnit
) {
    val todayWeather by viewModel.todayWeather.collectAsState()


    todayWeather?.let { todayWeather ->
        AndroidView(
            modifier = modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(10.dp),
            factory = { context ->
                val chart = LineChart(context)

                chart.apply {
                    description.isEnabled = false
                    legend.isEnabled = false
                    setTouchEnabled(false)
                    isDragEnabled = false
                    setScaleEnabled(false)
                    setPinchZoom(false)

                    xAxis.apply {
                        position = XAxis.XAxisPosition.BOTTOM
                        labelRotationAngle = -45f
                        valueFormatter =
                            IndexAxisValueFormatter(todayWeather.hourlyForecasts.map { it.time })
                        textColor = Color(0xFF2D3748).toArgb()
                        textSize = adaptiveFontSize.value
                    }

                    axisLeft.apply {
                        textColor = Color(0xFF2D3748).toArgb()
                        textSize = adaptiveFontSize.value
                        valueFormatter = object : ValueFormatter() {
                            override fun getFormattedValue(value: Float): String {
                                return "${value.toInt()}°C"
                            }
                        }
                    }
                    axisRight.isEnabled = false
                }
            },
            update = { chart ->
                val entries = todayWeather.hourlyForecasts.mapIndexed { index, hour ->
                    Entry(index.toFloat(), hour.temperature.toFloat())
                }
                val dataSet = LineDataSet(entries, "Temperature").apply {
                    color = Color(0xFFFF8A65).toArgb()
                    setDrawCircles(false)
                    setDrawValues(false)
                    lineWidth = 2f
                    mode = LineDataSet.Mode.CUBIC_BEZIER
                    cubicIntensity = 0.2f
                }
                chart.data = LineData(dataSet)
                chart.xAxis.valueFormatter =
                    IndexAxisValueFormatter(todayWeather.hourlyForecasts.map { it.time })
                chart.invalidate()
            }
        )
    }

}
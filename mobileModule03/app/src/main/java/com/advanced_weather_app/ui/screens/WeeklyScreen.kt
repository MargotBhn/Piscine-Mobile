package com.advanced_weather_app.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.advanced_weather_app.data.model.ScreenStateEnum
import com.advanced_weather_app.viewModels.WeatherViewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.advanced_weather_app.data.model.WeatherCodeMapper
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import androidx.core.graphics.toColorInt


@Composable
fun WeeklyScreen(
    screenState: ScreenStateEnum,
    viewModel: WeatherViewModel,
    adaptiveFontSize: TextUnit
) {
    val weeklyWeather by viewModel.weeklyWeather.collectAsState()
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

                Text(
                    text = viewModel.getErrorMessage(),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            ScreenStateEnum.SUCCESS_GPS -> {
                weeklyWeather?.let { weekly ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isPortrait)
                                    Modifier.padding(
                                        start = 20.dp,
                                        top = 15.dp,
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
                                text = weekly.name,
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize * 2,
                            )
                            Text(
                                text = weekly.country + ", " + weekly.region,
                                color = Color(0xFF2D3748),
                                textAlign = TextAlign.Center,
                                fontSize = adaptiveFontSize * 1.2
                            )
                        }

                        WeeklyTemperatureChart(
                            viewModel = viewModel,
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
                            items(weekly.dailyForecasts.size) { index ->
                                val dailyForecast = weekly.dailyForecasts[index]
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
                                        text = dailyForecast.date.drop(5),
                                        color = Color(0xFF2D3748),
                                        fontSize = adaptiveFontSize * 1.1,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "max ${dailyForecast.maxTemperature} °C",
                                        color = Color(0xFF2D3748),
                                        fontSize = adaptiveFontSize * 1.2
                                    )
                                    Text(
                                        text = "min ${dailyForecast.minTemperature} °C",
                                        color = Color(0xFF2D3748),
                                        fontSize = adaptiveFontSize * 1.2
                                    )
                                    WeatherCodeMapper.WeatherIcons.GetIconResource(
                                        weatherCode = dailyForecast.weatherCode,
                                        modifier = Modifier
                                            .size(40.dp)
                                    )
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
fun WeeklyTemperatureChart(
    viewModel: WeatherViewModel,
    adaptiveFontSize: TextUnit
) {
    val weeklyWeather = viewModel.weeklyWeather.collectAsState()
    weeklyWeather.value.let { weekly ->

        val dailyForecasts =
            weekly?.dailyForecasts
        if (dailyForecasts == null)
            return

        val maxTempEntries = dailyForecasts.mapIndexed { index, daily ->
            Entry(index.toFloat(), daily.maxTemperature.toFloat())
        }
        val minTempEntries = dailyForecasts.mapIndexed { index, daily ->
            Entry(index.toFloat(), daily.minTemperature.toFloat())
        }

        val dayLabels = dailyForecasts.map { daily ->
            daily.date.drop(5)
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(10.dp),

            factory = { context ->
                val chart = LineChart(context)
                chart.apply {
                    description.isEnabled = false
                    setTouchEnabled(false)
                    isDragEnabled = false
                    setScaleEnabled(false)
                    setPinchZoom(false)
                    setDrawGridBackground(false)

                    xAxis.apply {
                        position = XAxis.XAxisPosition.BOTTOM
                        labelRotationAngle = -45f
                        setDrawGridLines(false)
                        valueFormatter = IndexAxisValueFormatter(dayLabels)
                        textColor = Color(0xFF2D3748).toArgb()
                        textSize = adaptiveFontSize.value
                    }

                    axisLeft.apply {
                        setDrawGridLines(true)
                        textColor = "#2D3748".toColorInt()
                        textSize = adaptiveFontSize.value
                        valueFormatter = object : ValueFormatter() {
                            override fun getFormattedValue(value: Float): String {
                                return "${value.toInt()}°C"
                            }
                        }
                    }

                    axisRight.isEnabled = false

                    legend.apply {
                        isEnabled = true
                        textColor = "#2D3748".toColorInt()
                        textSize = adaptiveFontSize.value
                        form = Legend.LegendForm.LINE
                        orientation = Legend.LegendOrientation.HORIZONTAL
                        horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                        verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
                    }
                }
            },
            update = { chart ->
                val maxTempDataSet = LineDataSet(maxTempEntries, "Temp. Max").apply {
                    color = "#FF6B6B".toColorInt()
                    setCircleColor("#FF6B6B".toColorInt())
                    lineWidth = 3f
                    circleRadius = 6f
                    setDrawCircleHole(false)
                    setDrawValues(true)
                    valueTextColor = "#2D3748".toColorInt()
                    valueTextSize = adaptiveFontSize.value
                    var index = 0
                    valueFormatter = object : ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            val result = if (index == 0) "" else "${value.toInt()}°C"
                            index++
                            return result
                        }
                    }
                }

                val minTempDataSet = LineDataSet(minTempEntries, "Temp. Min").apply {
                    color = "#4FC3F7".toColorInt()
                    setCircleColor("#4FC3F7".toColorInt())
                    lineWidth = 3f
                    circleRadius = 6f
                    setDrawCircleHole(false)
                    setDrawValues(true)
                    valueTextColor = "#2D3748".toColorInt()
                    valueTextSize = adaptiveFontSize.value
                    var index = 0
                    valueFormatter = object : ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            val result = if (index == 0) "" else "${value.toInt()}°C"
                            index++
                            return result
                        }
                    }
                }

                val lineData = LineData(maxTempDataSet, minTempDataSet)
                chart.data = lineData
                chart.invalidate()
            }
        )
    }
}
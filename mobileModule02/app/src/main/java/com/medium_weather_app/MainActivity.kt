package com.medium_weather_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medium_weather_app.ui.components.BottomBar
import com.medium_weather_app.ui.components.Content
import com.medium_weather_app.ui.components.TopBar
import com.medium_weather_app.ui.theme.WeatherAppTheme
import com.medium_weather_app.viewModels.WeatherViewModel
import com.weatherapp.data.model.WeatherTabEnum


class MainActivity : ComponentActivity() {


    private var isGranted by mutableStateOf(false)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherAppTheme {
                WeatherApp()
            }
        }
    }
}

@Composable
fun WeatherApp() {
    val viewModel: WeatherViewModel = viewModel()

    val selectedIndex by viewModel.selectedIndex.collectAsState()

    //viewModel.setLocationPermissionGranted(locationGranted)

    val pagerState =
        rememberPagerState(initialPage = selectedIndex) { WeatherTabEnum.entries.size }

    val focusManager = LocalFocusManager.current

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp
    val adaptiveFontSize = (minOf(screenWidth, screenHeight) / 25).sp


    // This effect animates to the selected tab when a button is clicked
    LaunchedEffect(selectedIndex) {
        pagerState.animateScrollToPage(selectedIndex)
    }

    // This effect updates the selected tab index when the page changes due to swipe
    LaunchedEffect(pagerState.currentPage) {
        // targetPage represents the page that the user intends to go to
        // - During animation, currentPage might change several times (causing flicker)
        // - targetPage only changes when the final destination is determined
        viewModel.setSelectedIndex(pagerState.targetPage)
    }

    Scaffold(
        topBar = {
            TopBar(
                focusManager = focusManager,
                //  requestLocationPermission = requestLocationPermission,
                viewModel = viewModel
            )
        }, bottomBar = {
            BottomBar(
                adaptiveFontSize,
                viewModel = viewModel
            )
        }) { contentPadding ->
        Content(
            contentPadding = contentPadding,
            pagerState = pagerState,
            focusManager = focusManager,
            viewModel = viewModel
        )
    }
}


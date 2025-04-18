package com.weatherapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.weatherapp.data.model.weatherTabEnum
import com.weatherapp.ui.components.BottomBar
import com.weatherapp.ui.components.Content
import com.weatherapp.ui.components.TopBar
import com.weatherapp.ui.theme.WeatherAppTheme
import com.weatherapp.viewModels.WeatherViewModel


class MainActivity : ComponentActivity() {


    private var isGranted by mutableStateOf(false)



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        isGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val locationRequest = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            isGranted = granted
            if (granted) {
                Log.d("weather", "Granted")
            } else
                Log.d("weather", "Not Granted")
        }

        setContent {
            WeatherAppTheme {
                WeatherApp(
                    requestLocationPermission = {
                        locationRequest.launch(
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    },
                    isGranted
                )
            }

        }
    }
}

@Composable
fun WeatherApp(
    requestLocationPermission: () -> Unit,
    locationGranted : Boolean
) {
    val viewModel : WeatherViewModel = viewModel()

    val selectedIndex by viewModel.selectedIndex.collectAsState()

    viewModel.locationGranted = locationGranted

    val pagerState =
        rememberPagerState(initialPage = selectedIndex) { weatherTabEnum.entries.size }

    val focusManager = LocalFocusManager.current

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp
    val adaptiveFontSize = (minOf(screenWidth, screenHeight) / 25).sp


    // This effect animates to the selected tab when a button is clicked
    LaunchedEffect(viewModel.selectedIndex) {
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
                requestLocationPermission = requestLocationPermission,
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


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    WeatherAppTheme {

    }
}
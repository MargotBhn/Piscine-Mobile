package com.example.weatherappmaison

import android.Manifest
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
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import com.example.weatherappmaison.data.model.WeatherDays
import com.example.weatherappmaison.ui.components.BottomBar
import com.example.weatherappmaison.ui.components.Content
import com.example.weatherappmaison.ui.components.TopBar
import com.example.weatherappmaison.ui.theme.WeatherAppMaisonTheme
import com.example.weatherappmaison.viewModel.WeatherAppViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.viewmodel.viewModel


class MainActivity : ComponentActivity() {

    var locationGranted = mutableStateOf(false)

    val locationRequest = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationGranted.value = granted
        if (granted) {
            Log.d("weather", "Granted")
        } else
            Log.d("weather", "Not Granted")
    }




    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WeatherAppMaisonTheme {

                WeatherApp(
                    requestLocationPermission = { locationRequest.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                    locationGranted = locationGranted
                )
            }

        }
    }
}

@Composable
fun WeatherApp(
    requestLocationPermission: () -> Unit,
    locationGranted : State<Boolean>,
    viewModel: WeatherAppViewModel = view
) {

//    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
//    var searchLocation by rememberSaveable { mutableStateOf("") }

    val pagerState = rememberPagerState(initialPage = weatherviewAppModel.selectedTabIndex) { WeatherDays.entries.size }

    val focusManager = LocalFocusManager.current

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp
    val adaptiveFontSize = (minOf(screenWidth, screenHeight) / 25).sp


    // This effect animates to the selected tab when a button is clicked
    LaunchedEffect(weatherviewAppModel.selectedTabIndex) {
        pagerState.animateScrollToPage(weatherviewAppModel.selectedTabIndex)
    }

    // This effect updates the selected tab index when the page changes due to swipe
    LaunchedEffect(pagerState.currentPage) {
        // targetPage represents the page that the user intends to go to
        // - During animation, currentPage might change several times (causing flicker)
        // - targetPage only changes when the final destination is determined
        weatherviewAppModel.selectedTabIndex = pagerState.targetPage
    }



    Scaffold(
        topBar = {
            TopBar(
                searchLocation = { data -> searchLocation = data },
                focusManager = focusManager,
                requestLocationPermission = requestLocationPermission,
                locationGranted = locationGranted
            )
        }, bottomBar = {
            BottomBar(
                tabClicked = { newIndex ->
                    weatherviewAppModel.selectedTabIndex = newIndex
                },
                adaptiveFontSize
            )
        }) { contentPadding ->
        Content(
            contentPadding = contentPadding,
            pagerState = pagerState,
            searchLocation = searchLocation,
            focusManager = focusManager
        )
    }
}


//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    WeatherAppMaisonTheme {
//        WeatherApp()
//    }
//}
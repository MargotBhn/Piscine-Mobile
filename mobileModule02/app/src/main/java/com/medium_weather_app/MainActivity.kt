package com.medium_weather_app

import android.Manifest
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.medium_weather_app.ui.components.BottomBar
import com.medium_weather_app.ui.components.Content
import com.medium_weather_app.ui.components.TopBar
import com.medium_weather_app.ui.theme.WeatherAppTheme
import com.medium_weather_app.utils.LocationUtils
import com.medium_weather_app.viewModels.WeatherViewModel
import com.weatherapp.data.model.WeatherTabEnum


class MainActivity : ComponentActivity() {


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


//fun checkLocationPermission(context: Context, viewModel: WeatherViewModel) : Boolean{
//    val locationUtils = LocationUtils(context, viewModel)
//    var hasFineLocation = locationUtils.hasLocationPermission(context, "FINE")
//    var hasCoarseLocation = locationUtils.hasLocationPermission(context, "COARSE")
//
//    viewModel.setHasFineLocationPermission(hasFineLocation)
//    viewModel.setHasCoarseLocationPermission(hasCoarseLocation)
//
//    println("Fine = $hasFineLocation Coarse = $hasCoarseLocation")
//    if (hasFineLocation || hasCoarseLocation)
//        return true
//    return false
//}
//
//@Composable
//fun RequestLocationPermission(viewModel: WeatherViewModel){
//    val context = LocalContext.current
//    val permissionLauncher =
//        rememberLauncherForActivityResult(
//            contract = ActivityResultContracts.RequestPermission(),
//            onResult = { isGranted ->
////                viewModel.onPermissionResult(isGranted)
//                checkLocationPermission(context, viewModel)
//            })
//
//    // because of the launch uni
//    LaunchedEffect(Unit) {
//        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
//    }
//}

@Composable
fun WeatherApp() {
    val context = LocalContext.current

    val viewModel: WeatherViewModel = viewModel()
    Log.d("loading", "start loading = ${viewModel.isLoading}")
    val locationUtils = LocationUtils(context, viewModel)

    val selectedIndex by viewModel.selectedIndex.collectAsState()

//    if (!checkLocationPermission(context, viewModel))
//        RequestLocationPermission(viewModel)
    locationUtils.checkLocationPermission(context, viewModel)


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
                viewModel = viewModel,
                locationUtils = locationUtils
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
            viewModel = viewModel,
            locationUtils = locationUtils
        )
    }
}


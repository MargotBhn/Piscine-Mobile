package com.advanced_weather_app

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.advanced_weather_app.data.model.WeatherTabEnum
import com.advanced_weather_app.ui.components.BottomBar
import com.advanced_weather_app.ui.components.Content
import com.advanced_weather_app.ui.components.TopBar
import com.advanced_weather_app.ui.theme.WeatherAppTheme
import com.advanced_weather_app.utils.LocationUtils
import com.advanced_weather_app.viewModels.WeatherViewModel
import com.weatherapp.R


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

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun WeatherApp() {
    val context = LocalContext.current

    val viewModel: WeatherViewModel = viewModel()
    val locationUtils = LocationUtils()

    val selectedIndex by viewModel.selectedIndex.collectAsState()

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

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions(),
            onResult = { permissions ->
                val hasFineLocation = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
                var hasCoarseLocation = false
                if (!hasFineLocation)
                    hasCoarseLocation =
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                val hasAnyLocationPermission = hasFineLocation || hasCoarseLocation
                if (hasAnyLocationPermission) {
                    viewModel.setLocationPermissionGranted(true)
                    viewModel.setSearchGPSLocation(true)
                    viewModel.setToggleGetGPSLocation()
                } else {
                    viewModel.setLocationPermissionGranted(false)
                    viewModel.setError()
                    viewModel.setErrorMessage(
                        "Location permission is required to get your current location." +
                                "Please enable location access in your device settings and try again."
                    )
                    viewModel.finishLoading()
                }
            })

    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission)
            locationUtils.requestLocationPermission(permissionLauncher)
        else
            viewModel.setLocationPermissionGranted(true)
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.weatherl_background),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopBar(
                    focusManager = focusManager,
                    viewModel = viewModel,
                    locationUtils = locationUtils,
                    adaptiveFontSize = adaptiveFontSize
                )
            }, bottomBar = {
                BottomBar(
                    adaptiveFontSize = adaptiveFontSize,
                    viewModel = viewModel
                )
            }) { contentPadding ->
            Content(
                contentPadding = contentPadding,
                pagerState = pagerState,
                focusManager = focusManager,
                viewModel = viewModel,
                locationUtils = locationUtils,
                adaptiveFontSize = adaptiveFontSize
            )
        }
    }
}


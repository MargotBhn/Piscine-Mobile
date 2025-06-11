package com.medium_weather_app.ui.components

import android.Manifest
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import com.medium_weather_app.data.model.ScreenStateEnum
import com.medium_weather_app.ui.screens.CurrentlyScreen
import com.medium_weather_app.ui.screens.TodayScreen
import com.medium_weather_app.ui.screens.WeeklyScreen
import com.medium_weather_app.utils.LocationUtils
import com.medium_weather_app.viewModels.WeatherViewModel
import com.weatherapp.data.model.WeatherTabEnum


//https://www.youtube.com/watch?v=6h9epNm3FAk
@Composable
fun Content(
    contentPadding: PaddingValues,
    pagerState: PagerState,
    focusManager: FocusManager,
    viewModel: WeatherViewModel,
    locationUtils: LocationUtils
) {
//    LoadingObserver(viewModel) { isLoadingValue ->
//        // Utilisez isLoadingValue directement ici
//        val screenState = when {
//            isLoadingValue -> ScreenStateEnum.LOADING
//            // Reste de la logique...
//            else -> ScreenStateEnum.EMPTY
//        }
//    }


    Log.d("testo", "Content construction")
    // Create an interaction source instance to prevent interference with other native components (like buttons)
    val interactionSource = remember { MutableInteractionSource() }

    val isLoading = viewModel.isLoading.collectAsState()
    val lastSearchMethod = viewModel.lastSearchMethod.collectAsState()
    val locationPermissionGranted = viewModel.locationPermissionGranted.collectAsState()
    val searchLocation = viewModel.searchLocation.collectAsState()
    val locationCoordinates = viewModel.locationCoordinates.collectAsState()

    val finePermission by remember { mutableStateOf(Manifest.permission.ACCESS_FINE_LOCATION) }
    val coarsePermission by remember { mutableStateOf(Manifest.permission.ACCESS_COARSE_LOCATION) }

//    LaunchedEffect(finePermission, coarsePermission) {
//        if (lastSearchMethod.value == WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString()) {
//            viewModel.startLoading()
//            Log.d("loading", "Content launch permission")
//        }
//    }


    println("is isRequestingLocation ${isLoading.value}, locationPermissionGranted ${locationPermissionGranted.value}, searchLocation ${searchLocation.value}")
    Log.d("loading", "Content lastSearchMethod = ${lastSearchMethod.value}, is loading = ${isLoading.value}, search locaion = ${searchLocation.value}")
//    println("lastSearchMethod = ${lastSearchMethod.value}, is loading = ${isLoading.value}")
    if (lastSearchMethod.value == WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString() &&
        isLoading.value
    ) {
        Log.d("loading", "Content inside function get location")
        getLocation(viewModel, locationUtils)
    }

    val screenState = when {
        isLoading.value -> ScreenStateEnum.LOADING

        lastSearchMethod.value == WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString() &&
                locationCoordinates.value == null-> ScreenStateEnum.ERROR

        searchLocation.value.isNotEmpty() &&
                lastSearchMethod.value == WeatherViewModel.SearchMethod.TEXT_INPUT.toString() -> ScreenStateEnum.SUCCESS_TEXT_FIELD

        locationCoordinates.value != null &&
                lastSearchMethod.value == WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString() -> ScreenStateEnum.SUCCESS_GPS

        else -> ScreenStateEnum.EMPTY
    }
    Log.d("loading", "Content Scren State = $screenState")

        Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,


        modifier = Modifier
            .padding(contentPadding)
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            // Makes the entire column clickable to allow exiting focus from the text field when clicking elsewhere on the screen
            .clickable(
                enabled = true,
                onClick = {
                    // Clear focus from any currently focused component (keyboard)
                    focusManager.clearFocus()
                },
                interactionSource = interactionSource,
                // Prevents any visual feedback effect when clicking on the column
                indication = null
            )

    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            when (pageIndex) {
                0 -> CurrentlyScreen(
                    tabName = WeatherTabEnum.entries[pageIndex].title,
                    location = searchLocation.value,
                    screenState = screenState,
                    locationCoordinates = locationCoordinates.value
                )

                1 -> TodayScreen(
                    tabName = WeatherTabEnum.entries[pageIndex].title,
                    location = searchLocation.value,
                    screenState = screenState,
                    locationCoordinates = locationCoordinates.value
                )

                2 -> WeeklyScreen(
                    tabName = WeatherTabEnum.entries[pageIndex].title,
                    location = searchLocation.value,
                    screenState = screenState,
                    locationCoordinates = locationCoordinates.value
                )

            }
        }
    }
}

@Composable
fun getLocation(viewModel: WeatherViewModel, locationUtils: LocationUtils){
    Log.d("loading","La")
    val locationPermission = requestGeolocation(viewModel, locationUtils)
    viewModel.setLocationPermissionGranted(locationPermission)
    Log.d("loading","Content Inside getLocation Content location permision = $locationPermission")
    if (locationPermission)
        locationUtils.getGpsCoordinates(context = LocalContext.current, viewModel)
    else {
        viewModel.finishLoading()
        Log.d("loading","Stop Loading")
    }
}

@Composable
fun requestGeolocation(viewModel: WeatherViewModel, locationUtils: LocationUtils): Boolean {
    Log.d("loading","Content inside request location")
    val context = LocalContext.current
    if (locationUtils.hasLocationPermission(context))
        return true

    // Check if we should display rationale to user for permission request
    locationUtils.showRational(context, viewModel)

    locationUtils.RequestLocationPermission(viewModel)
    return locationUtils.hasLocationPermission(context)
}

//@Composable
//fun LoadingObserver(
//    viewModel: WeatherViewModel,
//    content: @Composable (isLoading: Boolean) -> Unit
//) {
//    val isLoading = viewModel.isLoading.collectAsState()
//    Log.d("testo", "LoadingObserver: isLoading=$isLoading")
//    content(isLoading.value)
//}


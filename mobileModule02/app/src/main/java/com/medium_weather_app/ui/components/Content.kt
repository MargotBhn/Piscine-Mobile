package com.medium_weather_app.ui.components

import android.util.Log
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalContext
import com.medium_weather_app.data.model.ScreenStateEnum
import com.medium_weather_app.ui.screens.CurrentlyScreen
import com.medium_weather_app.ui.screens.TodayScreen
import com.medium_weather_app.ui.screens.WeeklyScreen
import com.medium_weather_app.utils.LocationUtils
import com.medium_weather_app.viewModels.WeatherViewModel
import com.weatherapp.data.model.WeatherTabEnum

@Composable
fun Content(
    contentPadding: PaddingValues,
    pagerState: PagerState,
    focusManager: FocusManager,
    viewModel: WeatherViewModel,
    locationUtils: LocationUtils
) {

    Log.d("loading", "Inside Content")
    // Create an interaction source instance to prevent interference with other native components (like buttons)
    val interactionSource = remember { MutableInteractionSource() }


    val isLoading = viewModel.isLoading.collectAsState()
    val lastSearchMethod = viewModel.lastSearchMethod.collectAsState()
    val locationPermissionGranted = viewModel.locationPermissionGranted.collectAsState()
//    val searchLocation = viewModel.searchLocation.collectAsState()
//    val locationCoordinates = viewModel.locationCoordinates.collectAsState()
    val citySelected by viewModel.citySelected.collectAsState()
    val toggleLocationSearch= viewModel.toggleLocationSearch.collectAsState()
    val error = viewModel.error.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(citySelected) {
        Log.d("debug", "Current dans launch effect, citySelected = $citySelected")
        citySelected?.let { city ->
            viewModel.getWeather(city)
        }
    }

    LaunchedEffect(locationPermissionGranted.value, toggleLocationSearch.value) {
        if (lastSearchMethod.value == WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString() &&
            locationPermissionGranted.value &&
            isLoading.value
        ) {
            Log.d("debug", "content, searching location via button")
            // Permission accordée, récupérer la localisation
            locationUtils.getGpsCoordinates(context = context, viewModel)
        }
    }
    Log.d("debug", "content inside")
    if (lastSearchMethod.value == WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString() &&
        isLoading.value
    ) {
        getLocation(viewModel, locationUtils)
    }

    Log.d("debug", "citySelected = $citySelected")
    val screenState = when {
        isLoading.value -> ScreenStateEnum.LOADING

        error.value == true ->  ScreenStateEnum.ERROR
//        lastSearchMethod.value == WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString() &&
//                !locationPermissionGranted.value -> ScreenStateEnum.ERROR

//        citySelected.value != null &&
//                lastSearchMethod.value == WeatherViewModel.SearchMethod.TEXT_INPUT.toString() -> ScreenStateEnum.SUCCESS_TEXT_FIELD
//
//        citySelected.value != null &&
//                lastSearchMethod.value == WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString() -> ScreenStateEnum.SUCCESS_GPS
        citySelected != null -> ScreenStateEnum.SUCCESS_GPS

        else -> ScreenStateEnum.EMPTY
    }
    Log.d("debut", "screenState = $screenState")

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
//                    focusManager.clearFocus()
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
//                    location = searchLocation.value,
                    screenState = screenState,
                    citySelected = citySelected,
                    viewModel = viewModel
                )

                1 -> TodayScreen(
                    tabName = WeatherTabEnum.entries[pageIndex].title,
//                    location = searchLocation.value,
                    screenState = screenState,
                    citySelected = citySelected,
                    viewModel = viewModel
                )

                2 -> WeeklyScreen(
                    tabName = WeatherTabEnum.entries[pageIndex].title,
//                    location = searchLocation.value,
                    screenState = screenState,
                    citySelected = citySelected,
                    viewModel = viewModel
                )

            }
        }
    }
}

@Composable
fun getLocation(viewModel: WeatherViewModel, locationUtils: LocationUtils) {
    viewModel.startLoading()
    val locationPermission = requestGeolocation(viewModel, locationUtils)
    viewModel.setLocationPermissionGranted(locationPermission)

    if (locationPermission)
        viewModel.setLocationPermissionGranted(true)
    else {
        viewModel.setLocationPermissionGranted(false)
        viewModel.finishLoading()
    }


}

@Composable
fun requestGeolocation(viewModel: WeatherViewModel, locationUtils: LocationUtils): Boolean {
    val context = LocalContext.current
    if (locationUtils.hasLocationPermission(context)) {
        return true
    }

    // Check if we should display rationale to user for permission request
//    locationUtils.showRational(context, viewModel)

    locationUtils.RequestLocationPermission(viewModel)
    return locationUtils.hasLocationPermission(context)
}


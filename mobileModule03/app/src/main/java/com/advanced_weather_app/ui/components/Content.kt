package com.advanced_weather_app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.TextUnit
import com.advanced_weather_app.data.model.ScreenStateEnum
import com.advanced_weather_app.ui.screens.CurrentlyScreen
import com.advanced_weather_app.ui.screens.TodayScreen
import com.advanced_weather_app.ui.screens.WeeklyScreen
import com.advanced_weather_app.utils.LocationUtils
import com.advanced_weather_app.viewModels.WeatherViewModel

@Composable
fun Content(
    contentPadding: PaddingValues,
    pagerState: PagerState,
    focusManager: FocusManager,
    viewModel: WeatherViewModel,
    locationUtils: LocationUtils,
    adaptiveFontSize: TextUnit
) {

    // Create an interaction source instance to prevent interference with other native components (like buttons)
    val interactionSource = remember { MutableInteractionSource() }


    val isLoading by viewModel.isLoading.collectAsState()
    val lastSearchMethod by viewModel.lastSearchMethod.collectAsState()
    val locationPermissionGranted by viewModel.locationPermissionGranted.collectAsState()
    val citySelected by viewModel.citySelected.collectAsState()
    val error by viewModel.error.collectAsState()
    val toggleGetGPSLocation by viewModel.toggleGPSLocation.collectAsState()
    val getWeather by viewModel.getWeather.collectAsState()
    val searchGPSLocation by viewModel.searchGPSLocation.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(citySelected) {
        if (getWeather) {
            citySelected?.let { city ->
                viewModel.getWeather(city)
            }
        }
    }

    LaunchedEffect(toggleGetGPSLocation) {
        if (searchGPSLocation && lastSearchMethod == WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString() &&
            locationPermissionGranted
        ) {
            locationUtils.getGpsCoordinates(context = context, viewModel)
            viewModel.setSearchGPSLocation(false)
        }
    }



    val screenState = when {
        isLoading -> ScreenStateEnum.LOADING
        error == true -> ScreenStateEnum.ERROR
        citySelected != null -> ScreenStateEnum.SUCCESS_GPS
        else -> ScreenStateEnum.EMPTY
    }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,


        modifier = Modifier
            .padding(contentPadding)
            .fillMaxSize()
//            .background(MaterialTheme.colorScheme.surfaceContainer)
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
                    screenState = screenState,
                    viewModel = viewModel,
                    adaptiveFontSize = adaptiveFontSize
                )

                1 -> TodayScreen(
                    screenState = screenState,
                    viewModel = viewModel,
                    adaptiveFontSize = adaptiveFontSize
                )

                2 -> WeeklyScreen(
                    screenState = screenState,
                    viewModel = viewModel,
                    adaptiveFontSize = adaptiveFontSize
                )

            }
        }
    }
}

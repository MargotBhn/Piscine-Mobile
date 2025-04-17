package com.weatherapp.ui.components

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import com.weatherapp.data.model.weatherTabEnum
import com.weatherapp.ui.screens.CurrentlyScreen
import com.weatherapp.ui.screens.TodayScreen
import com.weatherapp.ui.screens.WeeklyScreen
import com.weatherapp.viewModels.WeatherViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun Content(
    contentPadding: PaddingValues,
    pagerState: PagerState,
    focusManager: FocusManager,
    viewModel: WeatherViewModel = viewModel()
) {

    // Create an interaction source instance to prevent interference with other native components (like buttons)
    val interactionSource = remember { MutableInteractionSource() }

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
            when(pageIndex){
                0 -> CurrentlyScreen(weatherTabEnum.entries[pageIndex].title, viewModel.searchLocation)
                1 -> TodayScreen(weatherTabEnum.entries[pageIndex].title, viewModel.searchLocation)
                2 -> WeeklyScreen(weatherTabEnum.entries[pageIndex].title, viewModel.searchLocation)

            }
        }
    }
}

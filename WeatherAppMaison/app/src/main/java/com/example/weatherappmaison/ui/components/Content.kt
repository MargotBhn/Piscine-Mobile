package com.example.weatherappmaison.ui.components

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
import com.example.weatherappmaison.data.model.WeatherDays
import com.example.weatherappmaison.ui.screens.CurrentlyScreen
import com.example.weatherappmaison.ui.screens.TodayScreen
import com.example.weatherappmaison.ui.screens.WeeklyScreen

@Composable
fun Content(
    contentPadding: PaddingValues,
    pagerState: PagerState,
    searchLocation: String,
    focusManager: FocusManager
) {

    // Creer une instance d'interaction afin qu'elle n'interfere pas avec les autres natives (genre bouton)
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,


        modifier = Modifier
            .padding(contentPadding)
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            //rend toute la colonne cliquable afin de pouvoir quitter le focus du text field quand on clique ailleur sur l'ecran
            .clickable(
                enabled = true,
                onClick = {
                    // clear focus cree afin d'annuler le focus du textField quand on clique en dehors
                    focusManager.clearFocus()
                },
                interactionSource = interactionSource,
                // Permet de ne creer aucun effet visuel quand on clique sur la colonne
                indication = null
            )

    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            when(pageIndex){
                0 -> CurrentlyScreen(WeatherDays.entries[pageIndex].title, searchLocation)
                1 -> TodayScreen(WeatherDays.entries[pageIndex].title, searchLocation)
                2 -> WeeklyScreen(WeatherDays.entries[pageIndex].title, searchLocation)

            }
        }
    }
}

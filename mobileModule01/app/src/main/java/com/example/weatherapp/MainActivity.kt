package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.weatherapp.presentation.WeatherDays
import com.example.weatherapp.ui.theme.Weather_appTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Weather_appTheme {
                WeatherApp()
            }
        }
    }
}

@Composable
fun WeatherApp() {
    var selectedTabIndex by remember { mutableIntStateOf(1) }
    val state = rememberPagerState(initialPage = selectedTabIndex) { WeatherDays.entries.size }

    LaunchedEffect(selectedTabIndex) {
        state.animateScrollToPage(selectedTabIndex)
    }
    LaunchedEffect(state.currentPage, state.isScrollInProgress) {
        if (!state.isScrollInProgress) {
            selectedTabIndex = state.currentPage
        }
    }

    Scaffold(topBar = {
        TopBar()
    }, bottomBar = {
        BottomBar(
            selectedTabIndex, tabClicked = { newIndex -> selectedTabIndex = newIndex })
    }) { contentPadding ->
        Content(
            contentPadding = contentPadding, state = state
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar() {
    CenterAlignedTopAppBar(
        title = {
            Text(text = "TopBar")
        })

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomBar(
    selectedTabIndex: Int, tabClicked: (Int) -> Unit
) {
    BottomAppBar(
        modifier = Modifier
            .background(Color.Blue)
    ) {
        TabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier
                .background(Color.Green)
        ) {

            WeatherDays.entries.forEachIndexed { index, dayTab ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Yellow)
                )
                {
                    Tab(
                        selected = index == selectedTabIndex, onClick = {
                            tabClicked(index)
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            //.background(Color.Green)
                    ) {
                        Text(
                            text = dayTab.title,
                            fontWeight = if (index == selectedTabIndex) FontWeight.ExtraBold else FontWeight.Light
                        )
                        Icon(
                            imageVector = if (index == selectedTabIndex) dayTab.iconSelected else dayTab.iconUnselectec,
                            contentDescription = dayTab.title,
                        )
                    }
                }

            }
        }
    }

}

@Composable
fun Content(
    contentPadding: PaddingValues, state: PagerState
) {

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,

        modifier = Modifier
            .padding(contentPadding)
            .fillMaxSize()
            .background(Color.Red)

    ) {
        HorizontalPager(
            state = state, modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()

            ) {
                Text(text = WeatherDays.entries[pageIndex].title)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Weather_appTheme {
        WeatherApp()
    }
}
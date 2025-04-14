package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp


    // Calculate adaptive font sizes based on the smallest screen dimension
    val adaptiveFontSize = (minOf(screenWidth, screenHeight) / 25).sp


    // This effect animates to the selected tab when a button is clicked
    LaunchedEffect(selectedTabIndex) {

        state.animateScrollToPage(selectedTabIndex)
    }

    // This effect updates the selected tab index when the page changes due to swipe
    LaunchedEffect(state.currentPage) {
        // targetPage represents the page that the user intends to go to
        // - During animation, currentPage might change several times (causing flicker)
        // - targetPage only changes when the final destination is determined
        selectedTabIndex = state.targetPage
    }



    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            TopBar()
        }, bottomBar = {
            BottomBar(
                selectedTabIndex,
                tabClicked = { newIndex ->
                    selectedTabIndex = newIndex
                },
                adaptiveFontSize
            )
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
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            titleContentColor = MaterialTheme.colorScheme.primary
        )
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomBar(
    selectedTabIndex: Int,
    tabClicked: (Int) -> Unit,
    adaptiveFontSize: TextUnit
) {


    BottomAppBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier.fillMaxWidth()
        ) {
            WeatherDays.entries.forEachIndexed { index, dayTab ->
                Button(
                    onClick = {
                        tabClicked(index)
                    },
                    shape = RoundedCornerShape(100),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (index != selectedTabIndex) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 5.dp, end = 5.dp)


                ) {
                    Column(


                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = dayTab.title,
                            fontSize = adaptiveFontSize,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.primary

                        )
                        Icon(
                            imageVector = if (index == selectedTabIndex) dayTab.iconSelected else dayTab.iconUnselectec,
                            contentDescription = dayTab.title,
                            tint = MaterialTheme.colorScheme.primary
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
            .background(MaterialTheme.colorScheme.surfaceContainer)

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
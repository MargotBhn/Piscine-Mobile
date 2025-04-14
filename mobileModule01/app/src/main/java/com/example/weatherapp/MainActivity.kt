package com.example.weatherapp

import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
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
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier.fillMaxWidth()
            //        modifier = Modifier.background(color = MaterialTheme.colorScheme.background)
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
                        .padding(start = 8.dp, end = 8.dp)


                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dayTab.title,
                            fontSize = 15.sp,
                            fontWeight = if (index == selectedTabIndex) FontWeight.ExtraBold else FontWeight.Normal,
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
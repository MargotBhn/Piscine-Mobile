package com.example.weatherapp

import android.R
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    val pagerState = rememberPagerState(initialPage = selectedTabIndex) { WeatherDays.entries.size }

    var searchLocation by rememberSaveable { mutableStateOf("") }

    val focusManager = LocalFocusManager.current


    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp


    // Calculate adaptive font sizes based on the smallest screen dimension
    val adaptiveFontSize = (minOf(screenWidth, screenHeight) / 25).sp


    // This effect animates to the selected tab when a button is clicked
    LaunchedEffect(selectedTabIndex) {
        pagerState.animateScrollToPage(selectedTabIndex)
    }

    // This effect updates the selected tab index when the page changes due to swipe
    LaunchedEffect(pagerState.currentPage) {
        // targetPage represents the page that the user intends to go to
        // - During animation, currentPage might change several times (causing flicker)
        // - targetPage only changes when the final destination is determined
        selectedTabIndex = pagerState.targetPage
    }



    Scaffold(
        //   containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            TopBar(
                searchLocation = { data -> searchLocation = data },
                focusManager = focusManager
            )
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
            contentPadding = contentPadding,
            pagerState = pagerState,
            searchLocation = searchLocation,
            focusManager = focusManager
        )
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    searchLocation: (String) -> Unit,
    focusManager: FocusManager
) {
    var enteredText by rememberSaveable { mutableStateOf("") }

    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                // .background(MaterialTheme.colorScheme.surfaceContainer)
            )
            {
                TextField(
                    value = enteredText,
                    onValueChange = { data -> enteredText = data },
                    label = {
                        Text(
                            text = "Location",
                            color = MaterialTheme.colorScheme.secondary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(100),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Location",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            searchLocation(enteredText)
                            enteredText = ""
                            focusManager.clearFocus()
                        }
                    ),

                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedTextColor = MaterialTheme.colorScheme.primary,
                        unfocusedTextColor = MaterialTheme.colorScheme.primary,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent

                    ),
                    modifier = Modifier
                        .weight(1f)
                )
                IconButton(
                    onClick = {
                        searchLocation("Geolocation")
                        focusManager.clearFocus()
                    },

                    ) {

                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Search Current Location",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .size(30.dp)
                    )
                }

            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer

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
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()

            ) {
                Text(
                    text = WeatherDays.entries[pageIndex].title,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = searchLocation,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
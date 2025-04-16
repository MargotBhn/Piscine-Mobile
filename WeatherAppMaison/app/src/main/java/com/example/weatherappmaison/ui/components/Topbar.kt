package com.example.weatherappmaison.ui.components

import android.util.Log
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    searchLocation: (String) -> Unit,
    focusManager: FocusManager,
    requestLocationPermission : () -> Unit,
    locationGranted : State<Boolean>
) {
    var enteredText by rememberSaveable { mutableStateOf("") }

    var granted by rememberSaveable { mutableStateOf(locationGranted.value) }

    LaunchedEffect(locationGranted.value) {
        granted = locationGranted.value
    }

    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                // .background(MaterialTheme.colorScheme.surfaceContainer)
            )
            {
                Text(
                    text = granted.toString()
                )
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
                        askPermission(
                            requestLocationPermission = requestLocationPermission,
                            locationGranted = locationGranted)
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

fun askPermission(
    requestLocationPermission : () -> Unit,
    locationGranted: State<Boolean>
){
    Log.d("weather","location granted ? ${locationGranted.value}")
 //   val locationManager
    if (locationGranted.value == false) {
        requestLocationPermission()
//        if (locationGranted.value == true){
//            println("J'ai reussi ???")}
//        else
//            println("NONNN")
    }
 //println("Permission = ${locationGranted.value}")
// locationRequest
}
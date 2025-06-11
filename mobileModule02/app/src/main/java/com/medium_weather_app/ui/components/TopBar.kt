package com.medium_weather_app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.medium_weather_app.utils.LocationUtils
import com.medium_weather_app.viewModels.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    focusManager: FocusManager,
    viewModel: WeatherViewModel,
    locationUtils: LocationUtils
) {
    var enteredText by rememberSaveable { mutableStateOf("") }
    val getLocation by rememberSaveable { mutableStateOf(false) }
//    val locationPermissionGranted = viewModel.locationPermissionGranted.collectAsState()


//    val locationUtils = LocationUtils(context, viewModel)

//    val permissionLauncher =
//        rememberLauncherForActivityResult(
//            contract = ActivityResultContracts.RequestPermission(),
//            onResult = { isGranted ->
//                viewModel.onPermissionResult(isGranted)
//                locationUtils.getGpsCoordinates(context, viewModel)
//            })


    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
            )
            {
                // -------------------------------------
                //              TEXT FIELD
                // -------------------------------------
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
                            viewModel.setLastSearchMethod(WeatherViewModel.SearchMethod.TEXT_INPUT.toString())
                            viewModel.setSearchLocation(enteredText)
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
                // -------------------------------------
                //              GEOLOCATION BUTTON
                // -------------------------------------

                IconButton(
                    onClick = {
                        focusManager.clearFocus()

                        viewModel.startLoading()
                        viewModel.setLastSearchMethod(WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString())


                        // Check if location Permission already granted
//                        if (!locationPermissionGranted.value) {
//                            viewModel.setLocationPermissionGranted(
//                                ContextCompat.checkSelfPermission(
//                                    context,
//                                    Manifest.permission.ACCESS_FINE_LOCATION
//                                ) == PackageManager.PERMISSION_GRANTED
//                            )
//                        }
//
//                        // If not granted, request permission
//                        if (!locationPermissionGranted.value) {
//                            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
//                        } else {
//                            locationUtils.getGpsCoordinates(context, viewModel)
//                        }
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













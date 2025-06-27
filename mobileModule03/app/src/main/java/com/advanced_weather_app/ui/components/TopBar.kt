package com.advanced_weather_app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.advanced_weather_app.utils.LocationUtils
import com.advanced_weather_app.viewModels.WeatherViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    focusManager: FocusManager,
    viewModel: WeatherViewModel,
    locationUtils: LocationUtils,
    adaptiveFontSize: TextUnit
) {
    val context = LocalContext.current
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions(),
            onResult = { permissions ->
                val hasFineLocation = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
                var hasCoarseLocation = false
                if (!hasFineLocation)
                    hasCoarseLocation =
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                val hasAnyLocationPermission = hasFineLocation || hasCoarseLocation
                if (hasAnyLocationPermission) {
                    viewModel.setLocationPermissionGranted(true)
                    viewModel.setToggleGetGPSLocation()

                } else {
                    viewModel.setLocationPermissionGranted(false)
                    viewModel.setError()
                    viewModel.setErrorMessage("Location permission is required to get your current location. Please enable location access in your device settings and try again.")
                    viewModel.finishLoading()
                }
            })

    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
            )
            {
                ResearchBar(
                    focusManager = focusManager,
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f),
                    adaptiveFontSize = adaptiveFontSize
                )
                // -------------------------------------
                //              GEOLOCATION BUTTON
                // -------------------------------------

                IconButton(
                    onClick = {
                        viewModel.clearError()
                        focusManager.clearFocus()
                        viewModel.clearSelectedCity()
                        viewModel.startLoading()
                        viewModel.setLastSearchMethod(WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString())

                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED

                        if (!hasPermission) locationUtils.requestLocationPermission(
                            permissionLauncher
                        )
                        else {
                            viewModel.setLocationPermissionGranted(true)
                            viewModel.setSearchGPSLocation(true)
                            viewModel.setToggleGetGPSLocation()
                        }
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
            containerColor = Color.Transparent

        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResearchBar(
    focusManager: FocusManager,
    viewModel: WeatherViewModel,
    modifier: Modifier,
    adaptiveFontSize: TextUnit
) {
    var enteredText by rememberSaveable { mutableStateOf("") }
    var expended by rememberSaveable { mutableStateOf(false) }

    val citiesSelection = viewModel.citiesSelection.collectAsState()

    ExposedDropdownMenuBox(
        expanded = expended && citiesSelection.value?.isNotEmpty() == true,
        onExpandedChange = { expended = it },
        modifier = modifier
    ) {
        TextField(
            value = enteredText,
            onValueChange = { data ->
                enteredText = data
                viewModel.clearCitiesSelection()
                viewModel.fetchSearchCities(enteredText)
                expended = true

            },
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
                    println("on search : ${citiesSelection.value}")
                    viewModel.setLastSearchMethod(WeatherViewModel.SearchMethod.TEXT_INPUT.toString())
                    expended = false
//                    viewModel.clearSelectedCity()
                    focusManager.clearFocus()
                    if (citiesSelection.value?.isEmpty() == false) {
                        viewModel.setSelectedCity(citiesSelection.value?.first(), null, null)
                        viewModel.clearError()
                        enteredText = ""
                    } else {
                        viewModel.clearError()
                        kotlinx.coroutines.MainScope().launch {
                            kotlinx.coroutines.delay(2)
                            viewModel.setError()
                        }

                    }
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
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryEditable)
        )
        if (citiesSelection.value?.isNotEmpty() == true) {
            ExposedDropdownMenu(
                expanded = expended,
                onDismissRequest = { expended = false }
            ) {
                citiesSelection.value?.forEach { city ->
                    DropdownMenuItem(
                        text = {
                            Text(text = buildAnnotatedString {
                                withStyle(
                                    style = SpanStyle(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF4A5568),
                                        fontSize = adaptiveFontSize * 1.2
                                    )
                                )
                                {
                                    append(city.name)
                                }
                                withStyle(
                                    style = SpanStyle
                                        (
                                        color = Color(0xFF4A5568),
                                        fontSize = adaptiveFontSize
                                    )
                                )
                                { append(" ${city.region}, ${city.country}") }
                            })
                        },
                        onClick = {
                            viewModel.setLastSearchMethod(WeatherViewModel.SearchMethod.TEXT_INPUT.toString())
                            expended = false
                            viewModel.clearError()
                            viewModel.clearSelectedCity()
                            enteredText = ""
//                          enteredText = city.name
                            focusManager.clearFocus()
                            viewModel.setSelectedCity(city, null, null)
                        }

                    )
                }
            }
        }
    }
}












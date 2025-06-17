package com.medium_weather_app.ui.components

import android.util.Log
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.medium_weather_app.utils.LocationUtils
import com.medium_weather_app.viewModels.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    focusManager: FocusManager,
    viewModel: WeatherViewModel,
    locationUtils: LocationUtils
) {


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
                    modifier = Modifier.weight(1f)
                )
                // -------------------------------------
                //              GEOLOCATION BUTTON
                // -------------------------------------

                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.clearSelectedCity()
                        viewModel.startLoading()
                        viewModel.setLastSearchMethod(WeatherViewModel.SearchMethod.LOCATION_BUTTON.toString())
                        viewModel.setToggleLocationSearch()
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
fun ResearchBar(focusManager: FocusManager, viewModel: WeatherViewModel, modifier: Modifier) {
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
                    viewModel.setLastSearchMethod(WeatherViewModel.SearchMethod.TEXT_INPUT.toString())
                    expended = false
                    viewModel.clearSelectedCity()
                    focusManager.clearFocus()
                    if (citiesSelection.value?.isEmpty() == false) {
                        Log.d("debug", "citiesSelection not empty")
                        viewModel.setSelectedCity(citiesSelection.value?.first(), null, null)
                    } else {
                        Log.d("debug", "citiesSelection empty")
                        viewModel.setErrorMessage("Location not found")
                        viewModel.setError()
                    }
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
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                )
                                {
                                    append(city.name)
                                }
                                withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.secondary))
                                { append(" ${city.region}, ${city.country}") }
                            })
                        },
                        onClick = {
                            expended = false
                            viewModel.clearSelectedCity()
                            enteredText = city.name
                            focusManager.clearFocus()
                            viewModel.setSelectedCity(city, null, null)
                        }

                    )
                }
            }
        }
    }

}












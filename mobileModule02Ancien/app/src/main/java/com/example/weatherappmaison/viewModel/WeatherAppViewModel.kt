package com.example.weatherappmaison.viewModel

import android.location.Location
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// Inherit from ViewModel Class
class WeatherAppViewModel() : ViewModel(){

    var selectedTabIndex by mutableIntStateOf(0)

    var searchLocation by mutableStateOf("")

}
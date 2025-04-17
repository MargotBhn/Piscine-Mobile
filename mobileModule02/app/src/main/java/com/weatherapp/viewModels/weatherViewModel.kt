package com.weatherapp.viewModels

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class WeatherViewModel : ViewModel(){
    var selectedIndex by mutableIntStateOf(0)

    var searchLocation by  mutableStateOf("")

    var locationGranted by mutableStateOf(false)

    fun askPermission(
        requestLocationPermission : () -> Unit,
    ){
        Log.d("weather","location granted ? $locationGranted")
        if (locationGranted == false) {
            requestLocationPermission()
        }
    }

    fun getCoordinates(){
        searchLocation = "49rq37t98327"
    }
}
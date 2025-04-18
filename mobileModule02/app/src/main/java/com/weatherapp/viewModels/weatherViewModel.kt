package com.weatherapp.viewModels

import android.R
import android.util.Log
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// si la personne a refuse, griser le bouton et s'il appuie dessus, lui dire de modifier les parametres pour acceder
// a la geolocalisation

class WeatherViewModel : ViewModel(){


    private val _selectedIndex = MutableStateFlow(0)

    val selectedIndex = _selectedIndex.asStateFlow()

    var searchLocation by  mutableStateOf("")

    var locationGranted by mutableStateOf(false)

   // var textColor by mutableStateOf(MaterialTheme.colorScheme.primary)

    fun setSelectedIndex(index : Int){
        _selectedIndex.value = index
    }
    fun askPermission(
        requestLocationPermission : () -> Unit,
    ){
        Log.d("weather","location granted ? $locationGranted")
        if (locationGranted == false) {
            Log.d("weather","Asking Permission")
            requestLocationPermission()
        }
    }

    fun getCoordinates(){
        searchLocation = "49rq37t98327"
    }


    fun changeTextColor(){

    }
}
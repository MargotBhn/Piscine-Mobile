package com.medium_weather_app.viewModels

import androidx.compose.runtime.MutableIntState
import androidx.lifecycle.ViewModel
import com.medium_weather_app.data.model.LocationCoordinates
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow


class WeatherViewModel : ViewModel() {

    // enum to know from which input user wants to access weather
    enum class SearchMethod {
        TEXT_INPUT,
        LOCATION_BUTTON
    }


    // -------------------------------------
    // State declarations (private mutable / public read-only)
    // -------------------------------------

    private val _selectedIndex = MutableStateFlow(0)
    val selectedIndex = _selectedIndex.asStateFlow()

    private val _searchLocation = MutableStateFlow("")
    val searchLocation = _searchLocation.asStateFlow()

    private val _locationPermissionGranted = MutableStateFlow(false)
    val locationPermissionGranted = _locationPermissionGranted.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _lastSearchMethod = MutableStateFlow(SearchMethod.LOCATION_BUTTON.toString())
    val lastSearchMethod = _lastSearchMethod.asStateFlow()

    private val _locationCoordinates = MutableStateFlow<LocationCoordinates?>(null)
    val locationCoordinates = _locationCoordinates.asStateFlow()

    private val _rationalMessage = MutableStateFlow("")
    val rationalMessage = _rationalMessage.asStateFlow()

    private val _showRationalMessage = MutableStateFlow(false)
    val showRationalMessage = _showRationalMessage.asStateFlow()



    // -------------------------------------
    //              SETTERS
    // -------------------------------------

    fun setSelectedIndex(index: Int) {
        _selectedIndex.value = index
    }

    fun setSearchLocation(text: String) {
        _searchLocation.value = text
    }

    fun setIsLoading(bool: Boolean) {
        _isLoading.value = bool
    }

    fun setLastSearchMethod(search: String) {
        _lastSearchMethod.value = search
    }

    fun setLocationPermissionGranted(bool: Boolean) {
        _locationPermissionGranted.value = bool
    }

    fun setLocationCoordinates(coordinates: LocationCoordinates){
        _locationCoordinates.value = coordinates
        println("Coordinates = $coordinates")
        _isLoading.value = false
    }

    fun setRationalMessage(message : String){
        _rationalMessage.value = message
    }

    fun setShowRationalMessage(bool : Boolean){
        _showRationalMessage.value = bool
    }

    // -------------------------------------
    //              GPS FUNCTIONS
    // -------------------------------------


    fun onPermissionResult(isGranted: Boolean) {
      //  _isLoading.value = false
        if (isGranted) {
            _locationPermissionGranted.value = true
            _searchLocation.value = "Geolocation"
        } else {
            _locationPermissionGranted.value = false
        }
    }

//    fun clearGps(){
//        val nullCoordinates: LocationCoordinates? = null
//        _locationCoordinates.value= nullCoordinates
//    }

    fun startLoading() {
        setIsLoading(true)
       // clearGps()
    }

    fun finishLoading() {
        setIsLoading(false)
        _isLoading.value = false
    }

    // -------------------------------------
    //              test
    // -------------------------------------

    fun printRequesting(){
        println("Is requesting = ${_isLoading.value}")
    }


}
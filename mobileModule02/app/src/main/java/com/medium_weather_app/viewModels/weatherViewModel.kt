package com.medium_weather_app.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medium_weather_app.data.api.SearchApiInstance
import com.medium_weather_app.data.model.City
import com.medium_weather_app.data.model.LocationCoordinates
import com.medium_weather_app.data.model.SearchCity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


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

//    private val _searchLocation = MutableStateFlow("")
//    val searchLocation = _searchLocation.asStateFlow()

    private val _locationPermissionGranted = MutableStateFlow(false)
    val locationPermissionGranted = _locationPermissionGranted.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _lastSearchMethod = MutableStateFlow(SearchMethod.LOCATION_BUTTON.toString())
    val lastSearchMethod = _lastSearchMethod.asStateFlow()

//    private val _locationCoordinates = MutableStateFlow<LocationCoordinates?>(null)
//    val locationCoordinates = _locationCoordinates.asStateFlow()

    private val _toggleLocationSearch = MutableStateFlow(false)
    val toggleLocationSearch = _toggleLocationSearch.asStateFlow()

    private val _citiesSelection = MutableStateFlow<List<SearchCity>?>(emptyList())
    val citiesSelection = _citiesSelection.asStateFlow()

    private val _citySelected = MutableStateFlow<SearchCity?>(null)
    val citySelected = _citySelected.asStateFlow()

    private val _error = MutableStateFlow(false)
    val error = _error.asStateFlow()

    private val _errorMessage = MutableStateFlow("")
    val errorMessage = _errorMessage.asStateFlow()
    // -------------------------------------
    //              SETTERS
    // -------------------------------------

    fun setSelectedIndex(index: Int) {
        _selectedIndex.value = index
    }

//    fun setSearchLocation(text: String) {
//        _searchLocation.value = text
//    }

    fun setIsLoading(bool: Boolean) {
        _isLoading.value = bool
    }

    fun setLastSearchMethod(search: String) {
        _lastSearchMethod.value = search
    }

    fun setLocationPermissionGranted(bool: Boolean) {
        _locationPermissionGranted.value = bool
    }
//
//    fun setLocationCoordinates(coordinates: LocationCoordinates?){
//        _locationCoordinates.value = coordinates
//    }

    fun setToggleLocationSearch(){
        _toggleLocationSearch.value = !_toggleLocationSearch.value
    }

    fun setSelectedCity(city:SearchCity? ,latitude: Double?, longitude: Double?){
        Log.d("debug", "viewModel city = $city, latitude = $latitude longitude = $longitude")

        if (city != null) {
            clearSelectedCity()
            _citySelected.value = SearchCity(
                name = city.name,
                country = city.country,
                region = city.region,
                latitude = city.latitude,
                longitude = city.longitude
            )
            Log.d("debug", "viewmodel ${_citySelected.value}")
            Log.d("debug", "viewModel coordonnees via search field")
            clearError()
        }
        else if (latitude != null && longitude != null) {
            clearSelectedCity()
            _citySelected.value = SearchCity(
                name = "",
                country = "",
                region = "",
                latitude = latitude,
                longitude = longitude
            )
            Log.d("debug", "viewModel coordonnees via bouton")
            clearError()
        }
        else{
            setError()
            setErrorMessage("Could not find the location. Please try again")
        }
        println("View Model Coordinates = ${_citySelected.value}")
    }

    fun clearSelectedCity(){
        _citySelected.value = null
    }

    fun setError(){
        _error.value = true
    }

    fun clearError(){
        _error.value = false
    }


    fun setErrorMessage(message : String){
        _errorMessage.value = message
    }

    fun getErrorMessage() : String{
        return _errorMessage.value
    }

    fun clearErrorMessage(){
        _errorMessage.value = ""
    }

    fun clearCitiesSelection(){
        _citiesSelection.value = emptyList()
    }


    // -------------------------------------
    //              GPS FUNCTIONS
    // -------------------------------------


//    fun onPermissionResult(isGranted: Boolean) {
//        if (isGranted) {
//            _locationPermissionGranted.value = true
//            _searchLocation.value = "Geolocation"
//        } else {
//            _locationPermissionGranted.value = false
//        }
//    }

    fun startLoading() {
        setIsLoading(true)
    }

    fun finishLoading() {
        setIsLoading(false)
    }

    // -------------------------------------
    //              Search API
    // -------------------------------------

    fun fetchSearchCities(enteredText : String){
        viewModelScope.launch {
            try{
                clearErrorMessage()
                val response = SearchApiInstance.api.searchCities(enteredText)
                 val cities = response.results ?: emptyList()
                _citiesSelection.value = mapToSearchCities(cities)
                clearError()
                println("api reponse = ${_citiesSelection.value}")
            }catch (e: Exception){
                setError()
                setErrorMessage("The service connection lost. Please check your internet connection or try later")
                println("Error on geocoding search api:\n${e.message}")
            }
        }
    }

    fun mapToSearchCities(cities : List<City>): List<SearchCity>{
        return cities.map{
            city ->
            SearchCity(
                name = city.name,
                region = city.admin1 ?: city.admin2 ?:  "",
                country = city.country ?: city.country_code ?: "",
                latitude = city.latitude,
                longitude = city.longitude
            )
        }
    }

    fun getWeather (latitude: Double, longitude: Double){

    }



    // -------------------------------------
    //              test
    // -------------------------------------

    fun printRequesting(){
        println("Is requesting = ${_isLoading.value}")
    }


}
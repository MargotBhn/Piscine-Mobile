package com.medium_weather_app.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medium_weather_app.data.api.SearchApiInstance
import com.medium_weather_app.data.model.City
import com.medium_weather_app.data.model.LocationCoordinates
import com.medium_weather_app.data.model.SearchCities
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

    private val _toggleLocationSearch = MutableStateFlow(false)
    val toggleLocationSearch = _toggleLocationSearch.asStateFlow()

    private val _citiesSelection = MutableStateFlow<List<SearchCities>?>(emptyList())
    val citiesSelection = _citiesSelection.asStateFlow()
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

    fun setLocationCoordinates(coordinates: LocationCoordinates?){
        _locationCoordinates.value = coordinates
    }

    fun setToggleLocationSearch(){
        _toggleLocationSearch.value = !_toggleLocationSearch.value
    }

    // -------------------------------------
    //              GPS FUNCTIONS
    // -------------------------------------


    fun onPermissionResult(isGranted: Boolean) {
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
    }

    // -------------------------------------
    //              Search API
    // -------------------------------------

    fun fetchSearchCities(enteredText : String){
        viewModelScope.launch {
            try{
                val response = SearchApiInstance.api.searchCities(enteredText)
                 val cities = response.results ?: emptyList()
                _citiesSelection.value = mapToSearchCities(cities)
                println("api reponse = ${_citiesSelection.value}")
            }catch (e: Exception){
                println("Error on geocoding search api:\n${e.message}")
            }
        }
    }

    fun mapToSearchCities(cities : List<City>): List<SearchCities>{
        return cities.map{
            city ->
            SearchCities(
                name = city.name,
                region = city.admin1 ?: city.admin2 ?:  "",
                country = city.country ?: city.country_code ?: "",
                latitude = city.latitude,
                longitude = city.longitude
            )
        }
    }

    fun searchResultObject(){

    }

    // -------------------------------------
    //              test
    // -------------------------------------

    fun printRequesting(){
        println("Is requesting = ${_isLoading.value}")
    }


}
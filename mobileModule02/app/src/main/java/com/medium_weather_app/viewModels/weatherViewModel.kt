package com.medium_weather_app.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medium_weather_app.data.api.ReverseGeocodingApiInstance
import com.medium_weather_app.data.api.ReverseGeocodingApiService
import com.medium_weather_app.data.api.SearchApiInstance
import com.medium_weather_app.data.api.WeatherApiInstance
import com.medium_weather_app.data.model.City
import com.medium_weather_app.data.model.Current
import com.medium_weather_app.data.model.CurrentWeather
import com.medium_weather_app.data.model.Daily
import com.medium_weather_app.data.model.DailyWeather
import com.medium_weather_app.data.model.Hourly
import com.medium_weather_app.data.model.HourlyWeather
import com.medium_weather_app.data.model.ReverseApiResponse
import com.medium_weather_app.data.model.SearchCity
import com.medium_weather_app.data.model.TodayWeather
import com.medium_weather_app.data.model.WeeklyWeather
import com.weatherapp.data.model.WeatherCodeMapper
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

    private val _currentWeather = MutableStateFlow<CurrentWeather?>(null)
    val currentWeather = _currentWeather.asStateFlow()

    private val _todayWeather = MutableStateFlow<TodayWeather?>(null)
    val todayWeather = _todayWeather.asStateFlow()

    private val _weeklyWeather = MutableStateFlow<WeeklyWeather?>(null)
    val weeklyWeather = _weeklyWeather.asStateFlow()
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

    fun setToggleLocationSearch() {
        _toggleLocationSearch.value = !_toggleLocationSearch.value
    }

    fun setSelectedCity(city: SearchCity?, latitude: Double?, longitude: Double?) {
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
        } else if (latitude != null && longitude != null) {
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
        } else {
            setError()
            setErrorMessage("Could not find the location. Please try again")
        }
        println("View Model Coordinates = ${_citySelected.value}")
    }

    fun clearSelectedCity() {
        _citySelected.value = null
    }

    fun setError() {
        _error.value = true
    }

    fun clearError() {
        _error.value = false
    }


    fun setErrorMessage(message: String) {
        _errorMessage.value = message
    }

    fun getErrorMessage(): String {
        return _errorMessage.value
    }

    fun clearErrorMessage() {
        _errorMessage.value = ""
    }

    fun clearCitiesSelection() {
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

    fun fetchSearchCities(enteredText: String) {
        viewModelScope.launch {
            try {
                clearErrorMessage()
                val response = SearchApiInstance.api.searchCities(enteredText)
                val cities = response.results ?: emptyList()
                _citiesSelection.value = mapToSearchCities(cities)
                clearError()
                Log.d("api", "api reponse = ${_citiesSelection.value}")
            } catch (e: Exception) {
                setError()
                setErrorMessage("The service connection lost. Please check your internet connection or try later")
                Log.d("api", "Error on geocoding search api:\n${e.message}")
            }
        }
    }

    fun mapToSearchCities(cities: List<City>): List<SearchCity> {
        return cities.map { city ->
            SearchCity(
                name = city.name,
                region = city.admin1 ?: city.admin2 ?: "",
                country = city.country ?: city.country_code ?: "",
                latitude = city.latitude,
                longitude = city.longitude
            )
        }
    }
    // -------------------------------------
    //              Reverse Geocoding API
    // -------------------------------------

    fun fetchReverseGeocoding(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            try {
                clearError()
                clearErrorMessage()
                val response = ReverseGeocodingApiInstance.api.getReverseGeocoding(
                    lat = latitude,
                    lon = longitude
                )
                mapToCitySelected(latitude, longitude, response)
            } catch (e: Exception) {
                setError()
                setErrorMessage("The service connection lost. Please check your internet connection or try later")
                Log.d("api", "Error on reverse geocoding api:\n${e.message}")
            }
        }
    }

    fun mapToCitySelected(latitude : Double, longitude: Double, reverseResponse : ReverseApiResponse){
        _citySelected.value = SearchCity(
            name = reverseResponse.address.city ?: reverseResponse.address.town ?: reverseResponse.address.suburb ?: "",
            country = reverseResponse.address.country,
            region = reverseResponse.address.state ?: reverseResponse.address.stateDistrict ?:"",
            latitude = latitude,
            longitude = longitude
        )



    }


    // -------------------------------------
    //              Weather API
    // -------------------------------------

    fun getWeather(searchedCity: SearchCity) {
        viewModelScope.launch {
            try {
                clearErrorMessage()
                clearError()
                val response = WeatherApiInstance.api.getWeather(
                    latitude = searchedCity.latitude,
                    longitude = searchedCity.longitude
                )
                val currentWeather = mapToCurrentWeather(response.current, searchedCity)
                val todayWeather = mapToTodayWeather(response.hourly, searchedCity)
                val weeklyWeather = mapToWeeklyWeather(response.daily, searchedCity)

                _currentWeather.value = currentWeather
                _todayWeather.value = todayWeather
                _weeklyWeather.value = weeklyWeather

            } catch (e: Exception) {
                setError()
                setErrorMessage("Unable to retrieve weather data. Please check your internet connection.")
            }
        }
    }

    private fun mapToCurrentWeather(current: Current,searchedCity: SearchCity): CurrentWeather {
        return CurrentWeather(
            name = searchedCity.name,
            region = searchedCity.region,
            country = searchedCity.country,
            temperature = current.temperature2m,
            weatherCode = current.weatherCode,
            windSpeed = current.windSpeed10m,
            time = current.time,
            weatherDescription = WeatherCodeMapper.getDescription(current.weatherCode)
        )
    }

    private fun mapToTodayWeather(hourly: Hourly, searchedCity: SearchCity): TodayWeather {
        val hourlyForecasts = hourly.time.mapIndexed { index, time ->
            HourlyWeather(
                time = time,
                temperature = hourly.temperature2m[index],
                weatherCode = hourly.weatherCode[index],
                windSpeed = hourly.windSpeed10m[index],
                weatherDescription = WeatherCodeMapper.getDescription(hourly.weatherCode[index])
            )
        }
        return TodayWeather(
            hourlyForecasts = hourlyForecasts,
            name = searchedCity.name,
            region = searchedCity.region,
            country = searchedCity.country
        )
    }

    private fun mapToWeeklyWeather(daily: Daily, searchedCity: SearchCity): WeeklyWeather {
        val dailyForecasts = daily.time.mapIndexed { index, date ->
            DailyWeather(
                date = date,
                weatherCode = daily.weatherCode[index],
                maxTemperature = daily.temperature2mMax[index],
                minTemperature = daily.temperature2mMin[index],
                weatherDescription = WeatherCodeMapper.getDescription(daily.weatherCode[index])
            )
        }

        return WeeklyWeather(
            dailyForecasts = dailyForecasts,
            name = searchedCity.name,
            region = searchedCity.region,
            country = searchedCity.country
        )
    }


    // -------------------------------------
    //              test
    // -------------------------------------

    fun printRequesting() {
        println("Is requesting = ${_isLoading.value}")
    }


}
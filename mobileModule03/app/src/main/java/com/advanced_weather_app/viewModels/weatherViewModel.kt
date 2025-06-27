package com.advanced_weather_app.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.advanced_weather_app.data.api.ReverseGeocodingApiInstance
import com.advanced_weather_app.data.api.SearchApiInstance
import com.advanced_weather_app.data.api.WeatherApiInstance
import com.advanced_weather_app.data.model.City
import com.advanced_weather_app.data.model.Current
import com.advanced_weather_app.data.model.CurrentWeather
import com.advanced_weather_app.data.model.Daily
import com.advanced_weather_app.data.model.DailyWeather
import com.advanced_weather_app.data.model.Hourly
import com.advanced_weather_app.data.model.HourlyWeather
import com.advanced_weather_app.data.model.ReverseApiResponse
import com.advanced_weather_app.data.model.SearchCity
import com.advanced_weather_app.data.model.TodayWeather
import com.advanced_weather_app.data.model.WeatherCodeMapper
import com.advanced_weather_app.data.model.WeeklyWeather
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

    private val _locationPermissionGranted = MutableStateFlow(false)
    val locationPermissionGranted = _locationPermissionGranted.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _lastSearchMethod = MutableStateFlow(SearchMethod.LOCATION_BUTTON.toString())
    val lastSearchMethod = _lastSearchMethod.asStateFlow()

    private val _toggleGetGPSLocation = MutableStateFlow(false)
    val toggleGPSLocation = _toggleGetGPSLocation.asStateFlow()

    private val _citiesSelection = MutableStateFlow<List<SearchCity>?>(emptyList())
    val citiesSelection = _citiesSelection.asStateFlow()

    private val _citySelected = MutableStateFlow<SearchCity?>(null)
    val citySelected = _citySelected.asStateFlow()

    private val _getWeather = MutableStateFlow(false)
    val getWeather = _getWeather.asStateFlow()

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

    private val _searchGPSLocation = MutableStateFlow(true)
    val searchGPSLocation = _searchGPSLocation.asStateFlow()


    // -------------------------------------
    //              SETTERS - GETTERS
    // -------------------------------------

    fun setSelectedIndex(index: Int) {
        _selectedIndex.value = index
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

    fun setToggleGetGPSLocation() {
        _toggleGetGPSLocation.value = !_toggleGetGPSLocation.value
    }

    fun setSelectedCity(city: SearchCity?, latitude: Double?, longitude: Double?) {
        if (city != null) {
            clearSelectedCity()
            _citySelected.value = SearchCity(
                name = city.name,
                country = city.country,
                region = city.region,
                latitude = city.latitude,
                longitude = city.longitude
            )
            setGetWeather(true)
            clearError()
        } else if (latitude != null && longitude != null) {
            clearSelectedCity()
            fetchReverseGeocoding(latitude, longitude)
            clearError()
        } else {
            setError()
            setErrorMessage("Could not find the location. Please try again")
        }
    }

    fun clearSelectedCity() {
        _citySelected.value = null
    }

    fun setGetWeather(bool: Boolean) {
        _getWeather.value = bool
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

    fun startLoading() {
        setIsLoading(true)
    }

    fun finishLoading() {
        setIsLoading(false)
    }

    fun setSearchGPSLocation(bool: Boolean){
        _searchGPSLocation.value = bool
    }

    // -------------------------------------
    //              Search API
    // -------------------------------------

    fun fetchSearchCities(enteredText: String) {
        viewModelScope.launch {
            try {
                val response = SearchApiInstance.api.searchCities(enteredText)
                val cities = response.results ?: emptyList()
                if (cities.isEmpty())
                    setErrorMessage("Could not find any result for the supplied address")
                _citiesSelection.value = mapToSearchCities(cities)
            } catch (e: Exception) {
                setErrorMessage("The service connection lost. Please check your internet connection.")
                println("Error on Search api ${e.message}")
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
        startLoading()
        viewModelScope.launch {
            try {
                clearError()
                clearErrorMessage()
                val response = ReverseGeocodingApiInstance.api.getReverseGeocoding(
                    lat = latitude,
                    lon = longitude
                )
                setGetWeather(true)
                mapToCitySelected(latitude, longitude, response)
                println("RESPONSE = $response")
            } catch (e: Exception) {
                finishLoading()
                println("Error on reverse api: ${e.message}")

                if (e.message?.contains("403") == true)
                    setErrorMessage(
                        "Free Reverse Geocoding Service temporarily blocked due to excessive requests." +
                                "This happens when you make too many location queries or when the free service is overloaded." +
                                "Please try again in a few minutes."
                    )
                else if (e.message?.contains(("null object reference")) == true)
                    setErrorMessage("Could not find any result for the supplied coordinates")
                else
                    setErrorMessage("Service unavailable. Please check your internet connection or try again later.")
                setError()
            }
        }
    }

    fun mapToCitySelected(
        latitude: Double,
        longitude: Double,
        reverseResponse: ReverseApiResponse
    ) {
        _citySelected.value = SearchCity(
            name = reverseResponse.address.city
                ?: reverseResponse.address.town
                ?: reverseResponse.address.village
                ?: reverseResponse.address.county
                ?: reverseResponse.address.neighbourhood
                ?: reverseResponse.address.road
                ?: "",
            country = reverseResponse.address.country,
            region = reverseResponse.address.state
                ?: reverseResponse.address.stateDistrict
                ?: reverseResponse.address.suburb ?: "",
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
//                clearCitiesSelection()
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
                finishLoading()
                setGetWeather(false)

            } catch (e: Exception) {
                clearCitiesSelection()
                setError()
                setErrorMessage("Unable to retrieve weather data. Please check your internet connection.")
                println("Error on Weather API : ${e.message}")
                finishLoading()
                setGetWeather(false)
            }
        }
    }

    private fun mapToCurrentWeather(current: Current, searchedCity: SearchCity): CurrentWeather {
        return CurrentWeather(
            name = searchedCity.name,
            region = searchedCity.region,
            country = searchedCity.country,
            temperature = current.temperature2m,
            windSpeed = current.windSpeed10m,
            weatherDescription = WeatherCodeMapper.getDescription(current.weatherCode),
            weatherCode = current.weatherCode
        )
    }

    private fun mapToTodayWeather(hourly: Hourly, searchedCity: SearchCity): TodayWeather {
        val hourlyForecasts = hourly.time.take(24).mapIndexed { index, time ->
            HourlyWeather(
                time = time.substring(startIndex = time.length - 5, endIndex = time.length),
                temperature = hourly.temperature2m[index],
                windSpeed = hourly.windSpeed10m[index],
                weatherDescription = WeatherCodeMapper.getDescription(hourly.weatherCode[index]),
                weatherCode = hourly.weatherCode[index]
            )
        }
        return TodayWeather(
            name = searchedCity.name,
            region = searchedCity.region,
            country = searchedCity.country,
            hourlyForecasts = hourlyForecasts,
        )
    }

    private fun mapToWeeklyWeather(daily: Daily, searchedCity: SearchCity): WeeklyWeather {
        val dailyForecasts = daily.time.mapIndexed { index, date ->
            DailyWeather(
                date = date,
                maxTemperature = daily.temperature2mMax[index],
                minTemperature = daily.temperature2mMin[index],
                weatherDescription = WeatherCodeMapper.getDescription(daily.weatherCode[index]),
                weatherCode = daily.weatherCode[index]
            )
        }

        return WeeklyWeather(
            name = searchedCity.name,
            region = searchedCity.region,
            country = searchedCity.country,
            dailyForecasts = dailyForecasts,
        )
    }
}
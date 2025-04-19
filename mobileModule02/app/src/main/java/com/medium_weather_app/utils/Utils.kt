package com.medium_weather_app.utils

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.medium_weather_app.data.model.LocationCoordinates
import com.medium_weather_app.viewModels.WeatherViewModel


class LocationUtils(context: Context, viewModel: WeatherViewModel) {

    private val _fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    private val _cancellationToken = CancellationTokenSource()




    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun getGpsCoordinates(
        context: Context,
        viewModel: WeatherViewModel
    ) {
        _fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY, _cancellationToken.token
        ).addOnSuccessListener { location ->
            if (location != null) {
                println("utils location = $location")
                val locationCoordinates = LocationCoordinates(location.latitude, location.longitude)
                viewModel.setLocationCoordinates(locationCoordinates)
                viewModel.printRequesting()
                viewModel.finishLoading()

            } else {
                println("Impossible d'obtenir la position actuelle")
                viewModel.finishLoading()
            }
        }.addOnFailureListener { e ->
            println("Erreur: ${e.message}")
            viewModel.finishLoading()
        }


    }
}
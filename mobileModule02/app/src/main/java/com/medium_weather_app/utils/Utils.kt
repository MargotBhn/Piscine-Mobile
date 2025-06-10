package com.medium_weather_app.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.medium_weather_app.data.model.LocationCoordinates
import com.medium_weather_app.viewModels.WeatherViewModel


class LocationUtils(context: Context, viewModel: WeatherViewModel) {

    private val _fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    private val _cancellationToken = CancellationTokenSource()

    fun hasLocationPermission(context: Context, permissionString: String): Boolean {
        val permission = if(permissionString == "FINE") Manifest.permission.ACCESS_FINE_LOCATION
        else Manifest.permission.ACCESS_COARSE_LOCATION
        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }


    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun getGpsCoordinates(
        context: Context,
        viewModel: WeatherViewModel
    ) {
        if (!hasLocationPermission(context, "FINE")) {
            println("Permission de localisation non accordée")
            viewModel.finishLoading()
            return
        }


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
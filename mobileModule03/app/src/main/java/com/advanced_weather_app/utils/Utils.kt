package com.advanced_weather_app.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.advanced_weather_app.viewModels.WeatherViewModel


class LocationUtils() {

    fun requestLocationPermission(
        permissionLauncher: ActivityResultLauncher<Array<String>>
    ) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    fun hasLocationPermission(context: Context): Boolean {
        return (
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED ||
                        (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED)
                )
    }

    @SuppressLint("MissingPermission")
    fun getGpsCoordinates(
        context: Context,
        viewModel: WeatherViewModel
    ) {
        if (!hasLocationPermission(context)) {
            viewModel.setError()
            viewModel.setErrorMessage(
                "Location permission is required to get your current location." +
                        "Please enable location access in your device settings and try again."
            )
            viewModel.finishLoading()
            return
        }
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        val cancellationToken = CancellationTokenSource()

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY, cancellationToken.token
        ).addOnSuccessListener { location ->
            if (location != null)
                viewModel.setSelectedCity(null, location.latitude, location.longitude)
            else {
                viewModel.setError()
                viewModel.setErrorMessage(
                    "Location not found. Please ensure GPS is enabled and you have a clear signal, then try again.\n" +
                            "If you are using an emulator or simulator, make sure to set a precise location in the device settings."
                )
                viewModel.finishLoading()
            }
        }.addOnFailureListener { e ->
            viewModel.setError()
            viewModel.setErrorMessage("Location not found. Please ensure GPS is enabled and you have a clear signal, then try again.")
            println(e.message)
            viewModel.finishLoading()
        }
    }
}
package com.medium_weather_app.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.medium_weather_app.data.model.LocationCoordinates
import com.medium_weather_app.viewModels.WeatherViewModel


class LocationUtils(context: Context, viewModel: WeatherViewModel) {

    @Composable
    fun checkLocationPermission(context: Context, viewModel: WeatherViewModel): Boolean {

        if (hasLocationPermission(context))
            return true

        RequestLocationPermission(viewModel)
        return hasLocationPermission(context)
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

    @Composable
    fun RequestLocationPermission(viewModel: WeatherViewModel) {
        var countPermissionRequest by remember { mutableIntStateOf(0) }
        var context = LocalContext.current
        val permissionLauncher =
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { isGranted ->
                    if (isGranted) {
                        viewModel.clearError()
//                        viewModel.setToggleLocationSearch()
                        getGpsCoordinates(context, viewModel)
                    } else {
                        if (countPermissionRequest < 2) {
                            countPermissionRequest++
                        }
                        viewModel.setError()
                        viewModel.setErrorMessage("Location permission is required to get your current location. Please enable location access in your device settings and try again.")
                    }
                })

        // Launch permission request when counter changes (max 2 attempts per Android rules)
        LaunchedEffect(countPermissionRequest) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private val _fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    private val _cancellationToken = CancellationTokenSource()


    @SuppressLint("MissingPermission")
    fun getGpsCoordinates(
        context: Context,
        viewModel: WeatherViewModel
    ) {
        if (!hasLocationPermission(context)) {
            Log.d("loading", "Permission de localisation non accordée")
            viewModel.setError()
            viewModel.setErrorMessage("Location permission is required to get your current location. Please enable location access in your device settings and try again.")
            viewModel.finishLoading()
            return
        }


        _fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY, _cancellationToken.token
        ).addOnSuccessListener { location ->
            if (location != null) {
                println("INSIDE UTILS ASKING PERMISSION")
                viewModel.setSelectedCity(null, location.latitude, location.longitude)

            } else {
                viewModel.setError()
                viewModel.setErrorMessage("Location not found. Please ensure GPS is enabled and you have a clear signal, then try again.")
                viewModel.finishLoading()
            }
        }.addOnFailureListener { e ->
            viewModel.setError()
            viewModel.setErrorMessage("Location not found. Please ensure GPS is enabled and you have a clear signal, then try again.")
            Log.d("loading", "Erreur: ${e.message}")
            viewModel.finishLoading()
        }
    }
}
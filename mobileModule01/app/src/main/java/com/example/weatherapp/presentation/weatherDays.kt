package com.example.weatherapp.presentation


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Today
import androidx.compose.ui.graphics.vector.ImageVector

enum class WeatherDays (
    val title : String,
    val iconSelected : ImageVector,
    val iconUnselected : ImageVector
){
    CURRENTLY(
        title = "Currently",
        iconSelected = Icons.Filled.Schedule,
        iconUnselected = Icons.Outlined.Schedule
    ),
    TODAY(
        title = "Today",
        iconSelected = Icons.Filled.Today,
        iconUnselected = Icons.Outlined.Today
    ),
    WEEKLY(
        title = "Weekly",
        iconSelected = Icons.Filled.DateRange,
        iconUnselected = Icons.Outlined.DateRange
    )

}
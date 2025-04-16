package com.example.weatherappmaison.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun CurrentlyScreen(
    tabName : String,
    searchLocation : String
){
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()

    ) {
        Text(
            text = tabName,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = searchLocation,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

}
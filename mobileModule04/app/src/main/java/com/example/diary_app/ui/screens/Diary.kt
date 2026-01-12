package com.example.diary_app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diary_app.viewModels.DiaryViewModel

@Composable
fun Diary(viewModel: DiaryViewModel){

    val user by viewModel.user.collectAsStateWithLifecycle()

    viewModel.getUserMail()

    Button(
        onClick = { viewModel.logout() }
    ) {
        Text(
            text="Logout"
        )

    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = user)
    }
}
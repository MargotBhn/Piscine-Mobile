package com.example.diary_app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.diary_app.ui.components.DiaryPrimaryButton
import com.example.diary_app.viewModels.DiaryViewModel

@Composable
fun LoginChoice(viewModel: DiaryViewModel){
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        DiaryPrimaryButton(
            text = "Login with Google",
            onClick = {}
        )

        DiaryPrimaryButton(
            text = "Login with Github",
            onClick = {}
        )

    }
}
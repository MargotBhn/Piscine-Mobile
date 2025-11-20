package com.example.diary_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.diary_app.viewModels.DiaryViewModel

@Composable
fun LoginButton( viewModel: DiaryViewModel){

    val isLoggedIn by viewModel.isLoggedIn.collectAsState()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.LightGray),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,

        ) {

        Button(
            onClick = {
                if (isLoggedIn) {
                    Diary(viewModel = viewModel)
                } else {
                    LoginPage(viewModel = viewModel)

                }
            }

        ){
            Text(
                text = "Login",
                fontWeight = FontWeight.Bold

            )

        }
    }
}
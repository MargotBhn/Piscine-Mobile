package com.example.diary_app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diary_app.ui.components.DiaryPrimaryButton
import com.example.diary_app.viewModels.DiaryViewModel


@Composable
fun LoginButton( viewModel: DiaryViewModel){

//    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val user by viewModel.user.collectAsStateWithLifecycle()
    println("user = $user")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.LightGray),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,

        ) {

        DiaryPrimaryButton(
            text = "Login",
            onClick = {
                if (user != ""){
                    viewModel.setScreenState(DiaryViewModel.Screens.DIARY)
                }
                else{
                    viewModel.setScreenState(DiaryViewModel.Screens.LOGIN_CHOICE)
                }
            },

        )
    }
}
package com.example.diary_app.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diary_app.R
import com.example.diary_app.ui.components.DiaryPrimaryButton
import com.example.diary_app.viewModels.DiaryViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption


@Composable
fun LoginButton( viewModel: DiaryViewModel){

//    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
//    val user by viewModel.user.collectAsStateWithLifecycle()
    val user = null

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
                if (user != null){
                    viewModel.setScreenState(DiaryViewModel.Screens.DIARY)
                }
                else{
                    viewModel.setScreenState(DiaryViewModel.Screens.LOGIN_CHOICE)
                }
            },

        )
    }
}
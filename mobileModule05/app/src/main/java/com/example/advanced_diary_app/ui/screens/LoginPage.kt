package com.example.advanced_diary_app.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.advanced_diary_app.R
import com.example.advanced_diary_app.ui.components.ErrorBanner
import com.example.advanced_diary_app.ui.components.SignInButton
import com.example.advanced_diary_app.viewModels.AuthViewModel


@Composable
fun LoginChoice(authViewModel: AuthViewModel){
    val displayError by authViewModel.displayError.collectAsStateWithLifecycle()
    val errorMessage by authViewModel.errorMessage.collectAsStateWithLifecycle()

    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {


        SignInButton(
            text = "Log in with Google",
            onClick =  {
                authViewModel.clearError()
                authViewModel.googleLogin()
            },
            icon = painterResource(id = R.drawable.ic_google_logo),
            contentDescription = "Log in with Google"
        )

        Spacer(modifier = Modifier.size(30.dp))

        SignInButton(
            text = "Log in with Github",
            onClick =  {
                authViewModel.clearError()
                val activity = context as? Activity
                if (activity != null) {
                    authViewModel.githubLogin(activity)
                }
            },
            icon = painterResource(id = R.drawable.github_mark),
            contentDescription = "Log in with Github"
        )

        if (displayError){
            Spacer(modifier = Modifier.size(40.dp))
            ErrorBanner(errorMessage)
        }


    }
}
package com.example.diary_app.ui.screens

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diary_app.R
import com.example.diary_app.ui.components.DiaryPrimaryButton
import com.example.diary_app.ui.components.SignInButton
import com.example.diary_app.viewModels.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import java.nio.file.WatchEvent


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
            text = "Sign in with Google",
            onClick =  {
                authViewModel.clearError()
                authViewModel.googleLogin()
            },
            icon = painterResource(id = R.drawable.ic_google_logo),
        )

        Spacer(modifier = Modifier.size(30.dp))

        SignInButton(
            text = "Sign in with Github",
            onClick =  {
                authViewModel.clearError()
                val activity = context as? Activity
                if (activity != null) {
                    authViewModel.githubLogin(activity)
                }
            },
            icon = painterResource(id = R.drawable.github_mark),
        )

        if (displayError){
            Text(
                text = errorMessage
            )
        }


    }
}
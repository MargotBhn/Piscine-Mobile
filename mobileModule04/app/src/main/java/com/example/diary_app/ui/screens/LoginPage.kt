package com.example.diary_app.ui.screens

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diary_app.R
import com.example.diary_app.ui.components.DiaryPrimaryButton
import com.example.diary_app.viewModels.DiaryViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL






@Composable
fun LoginChoice(viewModel: DiaryViewModel){
    val displayError by viewModel.displayError.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        DiaryPrimaryButton(
            text = "Login with Google",
            onClick = {
                viewModel.clearError()
                viewModel.googleLogin()
            }
        )

        DiaryPrimaryButton(
            text = "Login with Github",
            onClick = {
                viewModel.clearError()
                val activity = context as? Activity
                if (activity != null) {
                    viewModel.githubLogin(activity)
                }
            }
        )

        if (displayError){
            Text(
                text = errorMessage
            )
        }


    }
}
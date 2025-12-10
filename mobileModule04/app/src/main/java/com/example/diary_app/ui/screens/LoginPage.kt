package com.example.diary_app.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.diary_app.R
import com.example.diary_app.ui.components.DiaryPrimaryButton
import com.example.diary_app.viewModels.DiaryViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL


suspend fun bottomSheetGoogleSignIn(context: Context){
    val webClientId = context.getString(R.string.default_web_client_id)

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true) //Users can choose between available accounts to sign in
        .setServerClientId(webClientId)
        .setNonce("") // for security, verify that each request is unique
        .setAutoSelectEnabled(false) //allow all user account, not only the previous we signed in with
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    val result = CredentialManager.create(context).getCredential(
        request = request,
        context = context
    )

    if (result.credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL){


    }

}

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
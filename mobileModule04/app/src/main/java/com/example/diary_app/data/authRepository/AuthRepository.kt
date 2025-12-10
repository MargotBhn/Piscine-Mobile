package com.example.diary_app.data.authRepository


import com.example.diary_app.R
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.example.diary_app.data.models.User
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthCredential
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await


//https://www.youtube.com/watch?v=WFTsyOKMUKU
class AuthRepository (private val context: Context){

//    creates an instance of firebase auth
    private val firebaseAuth : FirebaseAuth = FirebaseAuth.getInstance()
    private val credentialManager = CredentialManager.create(context)

    val webClientId = context.getString(R.string.default_web_client_id)

    fun isSignedIn() : Boolean{

    }

    suspend fun signIn() : Boolean{
        if (isSignedIn()) return true

        try {
            val result = buildCredentialRequest()


        }
        catch (e: Exception){
            println("Error on sign in : ${e.message}")
        }

    }

    private suspend fun buildCredentialRequest() : GetCredentialResponse{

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
        return result
    }

    private suspend fun handleSignIn(result : GetCredentialResponse) : Boolean{
        val credential = result.credential

        if (credential is CustomCredential
            && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL){
            try{
                val tokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                println(tokenCredential.id)
                println(tokenCredential.displayName)

                val authCredential = GoogleAuthProvider.getCredential(
                    tokenCredential.idToken, null
                )
                val authResult = firebaseAuth.signInWithCredential(authCredential).await()

                return authResult.user != null
            }
            catch (e : Exception){
                println("Error on Google Id Token : ${e.message}")
                return false
            }

        }
        else{
            println("Error : credentials are not in google credential format as expected")
            return false
        }
    }












    fun signInWithGoogle(token: String) : User{
        val user = User("email")
        return user
    }

    fun signInWithGithub(token:String): User{
        val user = User("email")
        return user
    }

    fun logout(){

    }
}
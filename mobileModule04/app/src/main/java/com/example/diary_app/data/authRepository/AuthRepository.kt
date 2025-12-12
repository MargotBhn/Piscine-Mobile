package com.example.diary_app.data.authRepository


import com.example.diary_app.R
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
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
import com.google.firebase.auth.FirebaseAuthException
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

        if (firebaseAuth.currentUser != null){
            println("Already signed in : user = " + firebaseAuth.currentUser)
            return true
        }
        return false

    }

    suspend fun signIn() : String{
//        if (isSignedIn()) return true

        try {
            val result = buildCredentialRequest()
            return handleSignIn(result)


        }
        catch (e: Exception){
            println("Error on sign in : ${e.message}")
            throw e
//            return ""
        }

    }

    private suspend fun buildCredentialRequest() : GetCredentialResponse{

        try {
            println("webClientId $webClientId")
            // Instantiate a Google sign-in request
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false) //Users can choose between any google account on the device
                .setServerClientId(webClientId)
                .setNonce("") // for security, verify that each request is unique
                .setAutoSelectEnabled(false) //allow all user account, not only the previous we signed in with
                .build()

            println("googleIdOption = $googleIdOption")

            // Create the Credential Manager request
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            println("request = $request")

            val result = CredentialManager.create(context).getCredential(
                request = request,
                context = context
            )

            println("result = $result")
            return result
        }
        catch (e : Exception){
            println("Error on building credential " + e.message)
            throw e
        }
    }

    private suspend fun handleSignIn(result : GetCredentialResponse) : String{
        val credential = result.credential

        // Check if credential is of type Google ID
        if (credential is CustomCredential
            && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL){
            try{
                // Create Google ID Token
                val tokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                println(tokenCredential.id)
                println(tokenCredential.displayName)

                // Sign in to Firebase with using the token
                val authCredential = GoogleAuthProvider.getCredential(
                    tokenCredential.idToken, null
                )
                val authResult = firebaseAuth.signInWithCredential(authCredential).await()

                println("user = " + authResult.user)
                if (authResult.user != null) {
                    return tokenCredential.id
                }
                return ""
            }
            catch (e : Exception){
                //A network error (such as timeout, interrupted connection or unreachable host) has occurred
                println("Error on Google Id Token : ${e.message}")
                throw e
            }

        }
        else{
            println("Error : credentials are not in google credential format as expected")
            return ""
        }
    }


    fun signInWithGithub(token:String): User{
        val user = User("email")
        return user
    }

    suspend fun logout(){
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
        firebaseAuth.signOut()
    }
}
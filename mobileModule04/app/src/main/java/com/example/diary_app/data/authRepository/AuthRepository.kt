package com.example.diary_app.data.authRepository


import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.example.diary_app.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await


//https://www.youtube.com/watch?v=WFTsyOKMUKU
class AuthRepository (private val context: Context){

//    creates an instance of firebase auth
    private val firebaseAuth : FirebaseAuth = FirebaseAuth.getInstance()
    private val credentialManager = CredentialManager.create(context)

    val webClientId = context.getString(R.string.default_web_client_id)

    val provider = OAuthProvider.newBuilder("github.com").apply { scopes = listOf("user:email") }

    fun isSignedIn() : Boolean {

        if (firebaseAuth.currentUser != null){
            println("Already signed in : user = " + firebaseAuth.currentUser)
            return true
        }
        return false
    }

    fun getUserMail() : String{
            val user = Firebase.auth.currentUser
            if (user != null) {
                val uid = user.uid
                val email = user.email
                val name = user.displayName
                val userProfilPic = user.photoUrl
                println("User ID: $uid, mail : $email, name = $name")
                return email.toString()
            } else {
                return ""
            }

    }

    suspend fun logout(){
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
        firebaseAuth.signOut()
    }

//  ----- SIGN IN WITH GOOGLE ------

    suspend fun signInWithGoogle() : String{
//        if (isSignedIn()) return true

        try {
            val result = buildCredentialRequestWithGoogle()
            return handleSignInWithGoogle(result)


        }
        catch (e: Exception){
            println("Error on sign in : ${e.message}")
            throw e
//            return ""
        }

    }

//    recupere Token Google
    private suspend fun buildCredentialRequestWithGoogle() : GetCredentialResponse{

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
//    Conversion du token Google en credential Firebase et connexion a Firebase
    private suspend fun handleSignInWithGoogle(result : GetCredentialResponse) : String{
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

//   ----- SIGN IN WITH GITHUB -----

    fun signInWithGithub(token:String): String{
        checkGithubPendingTask()
        return ""
    }



    fun checkGithubPendingTask(){
        val pendingResultTask = firebaseAuth.pendingAuthResult
        if (pendingResultTask != null) {
            // L'utilisateur est deja en train de s'identifier
            pendingResultTask
                .addOnSuccessListener {
                    // User is signed in.
                    // IdP data available in
                    // authResult.getAdditionalUserInfo().getProfile().
                    // The OAuth access token can also be retrieved:
                    // ((OAuthCredential)authResult.getCredential()).getAccessToken().
                    // The OAuth secret can be retrieved by calling:
                    // ((OAuthCredential)authResult.getCredential()).getSecret().
                }
                .addOnFailureListener {
                    // Handle failure.
                }
        } else {
//            githubSignIn()
        }
    }

    fun githubSignIn(activity : Activity){
        firebaseAuth
            .startActivityForSignInWithProvider(activity, provider.build())
            .addOnSuccessListener {
                // User is signed in.
                // IdP data available in
                // authResult.getAdditionalUserInfo().getProfile().
                // The OAuth access token can also be retrieved:
                // ((OAuthCredential)authResult.getCredential()).getAccessToken().
                // The OAuth secret can be retrieved by calling:
                // ((OAuthCredential)authResult.getCredential()).getSecret().
            }
            .addOnFailureListener {
                // Handle failure.
            }
    }


}
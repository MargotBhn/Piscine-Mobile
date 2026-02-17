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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume

// J'ai decide d'utiliser l'UID Firebase comme identifiant plutot que l'email pour plusieurs raisons :
//
// 1. C'est la pratique recommandee par Firebase (immuable, toujours present, unique)
//
// 2. L'email peut etre null avec certains providers (Github avec email prive)
//
// 3. Contrairement au displayName, il n'est pas possible de modifier l'email via updateProfile() de Firebase
//    La seule facon de stocker l'email serait de creer une collection Firestore separee,
//    ce qui ajoute de la complexite sans benefice reel pour ce projet
//
// 4. Account linking : Firebase permet de lier deux comptes avec le meme email (Github + Google)
//    J'ai decide de ne pas implementer cette feature car elle necessite :
//    - Gestion complexe des collisions (FirebaseAuthUserCollisionException)
//    - Stockage temporaire des credentials en attente
//    - Navigation et dialogues utilisateur multiples
//    - Tests exhaustifs de tous les scenarios
//
//    Pour ce projet de piscine, un utilisateur avec le meme email via Github et Google
//    sera considere comme deux comptes distincts (deux UIDs differents).
//    En production, cette feature serait prioritaire pour l'UX.

class AuthRepository(private val context: Context) {

    //    creates an instance of firebase auth
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val credentialManager = CredentialManager.create(context)

    private val webClientId = context.getString(R.string.default_web_client_id)


    fun getCurrentUser(): FirebaseUser? {
        return firebaseAuth.currentUser
    }

    suspend fun logout() {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
        firebaseAuth.signOut()
    }

//    2 methodes differentes
//      - Google utilise le credential manager d'android. Le token est recupere localement
//      - Github utilise un OAuth classique avec redirection dans naigateur.
//          Cela impose de gerer l'interruption potentielle de l'app et le callback de firebase


//  ----- SIGN IN WITH GOOGLE ------

    suspend fun signInWithGoogle(): FirebaseUser {

//        Defines credential type : Google Id Token
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false) //Users can choose between any Google account on the device
            .setServerClientId(webClientId) // identifies the firebase app to Google
            .setAutoSelectEnabled(false) // forces the account selector to display even if there is only one account
            .build()

        // Create the Credential Manager request with this Google credential
        // GetCredentialRequest can accept multiple credential types simultaneously
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        // Displays the native Android Google account selector
        val result = CredentialManager.create(context).getCredential(
            request = request,
            context = context
        )

        return handleSignInWithGoogle(result)
    }


    // Converts the Google ID Token into a Firebase credential and signs in to Firebase
    private suspend fun handleSignInWithGoogle(result: GetCredentialResponse): FirebaseUser {
        val credential = result.credential

        // Check if credential is of type Google ID and not another credential type
        if (credential is CustomCredential
            && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            try {

                // Parses the raw credential data into a GoogleIdTokenCredential object
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                // Converts the Google JWT into a Firebase-readable credential
                val authCredential = GoogleAuthProvider.getCredential(
                    googleIdTokenCredential.idToken, null
                )

                // Sends the Firebase credential to Firebase Auth
                // Firebase verifies the token against Google's servers
                // Creates or retrieves the user in Firebase, then returns an AuthResult
                // Suspends the coroutine until Firebase responds
                val authResult = firebaseAuth.signInWithCredential(authCredential).await()

                return authResult.user ?: throw Exception("Error on Google Log in: User is null")
            } catch (e: Exception) {
                println("Error on Google Auth : $e")
                throw Exception("Error on Google Log in")
            }

        } else {
            throw Exception("Error on Google Log in: Invalid credential format")
        }
    }

//   ----- SIGN IN WITH GITHUB -----

// Firebase's GitHub API only provides callbacks (addOnSuccessListener/addOnFailureListener)
// suspendCancellableCoroutine bridges the callback world and the coroutine world :
//    1. startActivityForSignInWithProvider() opens the browser on the GitHub login page
//    2. The coroutine suspends at the end of the suspendCancellableCoroutine block
//    3. The user authenticates on GitHub
//    4. GitHub sends the result back to Firebase
//    5. Firebase calls addOnSuccessListener or addOnFailureListener
//    6. continuation.resume() is called → the coroutine resumes
// The Cancellable part allows the coroutine to be cancelled if the user leaves the app
// while waiting for GitHub to respond (e.g. Android kills the app to free RAM)

    suspend fun signInWithGithub(activity: Activity): Result<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->

            // Configures the GitHub OAuth provider and requests access to email and profile data
            val provider = OAuthProvider.newBuilder("github.com")
            provider.scopes = listOf("user:email", "read:user")

            // Checks if a sign-in task was already started before the app was killed by Android
            // If a pending task exists, reuses it instead of starting a new OAuth flow
            // If no pending task exists, starts a new one by opening the browser on GitHub
            val pendingResultTask = firebaseAuth.pendingAuthResult
            val task = pendingResultTask ?: firebaseAuth.startActivityForSignInWithProvider(
                activity,
                provider.build()
            )

            // Registers the callbacks that will resume the coroutine once Firebase responds
            // The coroutine stays suspended until one of these callbacks is called
            task.addOnSuccessListener { authResult ->
                val user = authResult.user

                // Retrieves the GitHub profile data sent back by Firebase
                val profile = authResult.additionalUserInfo?.profile

                if (user != null) {
                    // GitHub does not guarantee a display name, so we retrieve the login as a fallback
                    val githubLogin = profile?.get("login") as? String

                    // If the user has no display name, updates the Firebase profile with the GitHub login
                    if (user.displayName.isNullOrEmpty() && githubLogin != null) {

                        // Builds the profile update request with the GitHub login as display name
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(githubLogin)
                            .build()

                        // Sends the profile update to Firebase
                        // Resumes the coroutine once the update is complete
                        // Checks isActive first in case the app was killed while waiting
                        user.updateProfile(profileUpdates).addOnCompleteListener {
                            if (continuation.isActive) {
                                continuation.resume(Result.success(authResult.user!!))
                            }
                        }
                    } else {
                        // GitHub provided a display name, no profile update needed
                        // Checks isActive in case the app was killed while waiting for Firebase
                        if (continuation.isActive) {
                            continuation.resume(Result.success(authResult.user!!))
                        }
                    }
                }
            }.addOnFailureListener { error ->
                if (continuation.isActive) {
                    continuation.resume(Result.failure(error))
                }
            }
        }
}
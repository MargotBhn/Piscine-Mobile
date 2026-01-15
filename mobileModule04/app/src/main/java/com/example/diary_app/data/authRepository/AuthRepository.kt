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
// 3. Contrairement au displayName, il n'est pas possible de modifier l'email via updateProfile()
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

//  ----- SIGN IN WITH GOOGLE ------

    suspend fun signInWithGoogle(): FirebaseUser {


        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false) //Users can choose between any google account on the device
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false) //allow all user account, not only the previous we signed in with
            .build()

        // Create the Credential Manager request
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = CredentialManager.create(context).getCredential(
            request = request,
            context = context
        )

        return handleSignInWithGoogle(result)
    }


    //    Conversion du token Google en credential Firebase et connexion a Firebase
    private suspend fun handleSignInWithGoogle(result: GetCredentialResponse): FirebaseUser {
        val credential = result.credential

        // Check if credential is of type Google ID
        if (credential is CustomCredential
            && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            try {

                // Create Google ID Token
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                // Sign in to Firebase with using the token
                val authCredential = GoogleAuthProvider.getCredential(
                    googleIdTokenCredential.idToken, null
                )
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


    // Coroutine suspendCancellable : Le Cancel permet d'annuler la corritine si l'utilisateur quitte l'ecran github
//    1. startActivityForSignInWithProvider() s'exécute → ouvre le navigateur/webview GitHub
//    2. La fonction atteint la fin du bloc suspendCancellableCoroutine → la coroutine se suspend
//    3. L'utilisateur se connecte sur GitHub
//    4. GitHub renvoie le résultat à Firebase
//    5. Firebase appelle addOnSuccessListener ou addOnFailureListener
//    6. continuation.resume() est appelé → la coroutine reprend

    suspend fun signInWithGithub(activity: Activity): Result<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->

            // configue du provider pour Github
            val provider = OAuthProvider.newBuilder("github.com")
            provider.scopes = listOf("user:email", "read:user")

            // gestion de la persistance.
            // Si imaginons le telephone a tue diaryapp pour liberer de la RAM pour ouvrir la page internet,
            // on doit pouvoir recuperer la tache quand on revient sur l'application.
            // Si pas de tache en cours (on clique pour la premiere fois) ca lance la tache de demande de connexion,
            // sinon on recupere celle qui etait lancee
            val pendingResultTask = firebaseAuth.pendingAuthResult
            val task = pendingResultTask ?: firebaseAuth.startActivityForSignInWithProvider(
                activity,
                provider.build()
            )

            // Ici on attend la reponse de Github. La coroutine est suspendue le temps d'avoir la reponse.
            // On attend les callback OnSuccess ou OnFailure de Github

            task.addOnSuccessListener { authResult ->
                val user = authResult.user

                // On recupere les donnees du profile envoyees par Github
                val profile = authResult.additionalUserInfo?.profile

                if (user != null) {
                    // Github n'a pas forcement de display name, alors on recupere le login
                    val githubLogin = profile?.get("login") as? String

                    // si on n'a pas le display name, on va utiliser le Login a la place
                    if (user.displayName.isNullOrEmpty() && githubLogin != null) {

                        // Demande a Firebase de remplacer le display name par le login dans la base de donnee
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(githubLogin)
                            .build()

                        // On demande et attend la mise a jour du profil sur Firebase
                        user.updateProfile(profileUpdates).addOnCompleteListener {
                            // on verifie que la coroutine est toujours en cours. Si l'utilisateur a pas quitte la page de connexion
                            if (continuation.isActive) {
                                continuation.resume(Result.success(authResult.user!!))
                            }
                        }
                    } else {
                        // si on a bien un display name via github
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
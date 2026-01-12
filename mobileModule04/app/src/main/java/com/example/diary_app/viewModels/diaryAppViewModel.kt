package com.example.diary_app.viewModels

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.diary_app.data.authRepository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DiaryViewModel(application: Application) : AndroidViewModel(application) {

    enum class Screens {
        HOME,
        LOGIN_CHOICE,
        DIARY,
        LOADING

    }

    private val authRepository = AuthRepository(context = application.applicationContext)

    private val _user = MutableStateFlow<FirebaseUser?>(authRepository.getCurrentUser())
    val user = _user.asStateFlow()


//    private val _isLoggedIn = MutableStateFlow(false)
//    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _screen = MutableStateFlow<Screens>(Screens.HOME)
    val screenValue = _screen.asStateFlow()

    private val _errorMessage = MutableStateFlow<String>("")
    val errorMessage = _errorMessage.asStateFlow()

    private val _displayError = MutableStateFlow<Boolean>(false)
    val displayError = _displayError.asStateFlow()

//    private val _firebaseUser = MutableStateFlow<FirebaseUser?>(null)


    // -------------------------------------
    //              SETTERS - GETTERS
    // -------------------------------------

    fun setUser(user: FirebaseUser?) {
        _user.value = user
    }

    fun setError(message: String?) {
        if (message != null) {
            _errorMessage.value = message
        } else {
            _errorMessage.value = "An error occurred"
        }
        _displayError.value = true
    }

    fun clearError() {
        _errorMessage.value = ""
        _displayError.value = false
    }

    fun setScreenState(screen: Screens) {
        _screen.value = screen
    }


    fun googleLogin() {
        viewModelScope.launch {
            try {
                val user = authRepository.signInWithGoogle()
                setUser(user)
                setScreenState(Screens.DIARY)
            } catch (e: Exception) {
                setError(e.message)
                setScreenState(Screens.LOGIN_CHOICE)
                setError("Something wrong append during connexion. Please try again")
                println("Error on signIn : $e")
            }
        }
    }

    fun githubLogin(activity: Activity) {
        viewModelScope.launch {
            setScreenState(Screens.LOADING)

            val result = authRepository.signInWithGithub(activity)
            result.onSuccess { user ->
                setScreenState(Screens.DIARY)
                println("Github user = $user")
                setUser(user)
            }.onFailure { error ->
                error.printStackTrace()
                setScreenState(Screens.LOGIN_CHOICE)
                setUser(null)
                setError("Error on trying to login via Github")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            setUser(null)
            setScreenState(Screens.HOME)
        }
    }


}
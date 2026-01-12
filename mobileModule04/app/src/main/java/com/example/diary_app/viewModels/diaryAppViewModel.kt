package com.example.diary_app.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.diary_app.data.authRepository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DiaryViewModel (application: Application) : AndroidViewModel(application){

enum class Screens {
        LOGIN_BUTTON,
        LOGIN_CHOICE,
        DIARY
    }

    private val authRepository = AuthRepository(context = application.applicationContext)

    private val _user = MutableStateFlow("")
    val user = _user.asStateFlow()


//    private val _isLoggedIn = MutableStateFlow(false)
//    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _screen = MutableStateFlow<Screens>(Screens.LOGIN_BUTTON)
    val screenValue = _screen.asStateFlow()

    private val _errorMessage = MutableStateFlow<String>("")
    val errorMessage = _errorMessage.asStateFlow()

    private val _displayError = MutableStateFlow<Boolean>(false)
    val displayError = _displayError.asStateFlow()



    // -------------------------------------
    //              SETTERS - GETTERS
    // -------------------------------------

    fun setUser(mail: String){
        _user.value = mail
    }

    fun isSignedIn() : Boolean{
        return authRepository.isSignedIn()
    }

    fun getUserMail() : String {
        val mail = authRepository.getUserMail()
        println("User mail = $mail")
        return mail
    }

    fun clearUser(){
        _user.value = ""
    }

    fun setError(message: String?){
        if (message != null) {
            _errorMessage.value = message
        }
        else{
            _errorMessage.value = "An error occurred"
        }
        _displayError.value = true
    }
    fun clearError(){
        _errorMessage.value = ""
        _displayError.value = false
    }

//    fun setIsLoggedIn(boolean: Boolean){
//        _isLoggedIn.value = boolean
//    }

    fun setScreenState(screen : Screens){
        _screen.value = screen
    }

    fun getAllDiary(){

    }

    fun googleLogin(){
        viewModelScope.launch {
            try {
                val user = authRepository.signInWithGoogle()
                if (user != "") {
                    setUser(user)
                    setScreenState(Screens.DIARY)
                }
                else{
                    setScreenState(Screens.LOGIN_BUTTON)
                    setError("Something wrong append during connexion. Please try again")
                }
            }
            catch (e: Exception){
                setError(e.message)
                println("Error on signIn : $e")
            }
        }
    }

    fun logout(){
        viewModelScope.launch{
            authRepository.logout()
            setUser("")
            setScreenState(Screens.LOGIN_BUTTON)
        }
    }



}
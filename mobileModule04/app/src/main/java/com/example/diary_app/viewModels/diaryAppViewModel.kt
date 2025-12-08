package com.example.diary_app.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.diary_app.data.authRepository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DiaryViewModel : ViewModel(){

    enum class Screens {
        LOGIN_BUTTON,
        LOGIN_CHOICE,
        DIARY
    }

    private val _authRepository = AuthRepository()

    private val _user = MutableStateFlow(null)
    val user = _user.asStateFlow()


//    private val _isLoggedIn = MutableStateFlow(false)
//    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _screen = MutableStateFlow<Screens>(Screens.LOGIN_BUTTON)
    val screenValue = _screen.asStateFlow()



    // -------------------------------------
    //              SETTERS - GETTERS
    // -------------------------------------

//    fun setUser(mail: String){
//        _user.value = mail
//    }

//    fun setIsLoggedIn(boolean: Boolean){
//        _isLoggedIn.value = boolean
//    }

    fun setScreenState(screen : Screens){
        _screen.value = screen
    }

    fun getAllDiary(){

    }

}
package com.example.diary_app.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DiaryViewModel : ViewModel(){

    enum class Screens {
        LOGIN_BUTTON,
        LOGIN_CHOICE,
        DIARY
    }

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _screen = MutableStateFlow<Screens>(Screens.LOGIN_BUTTON)
    val ScreenValue = _screen.asStateFlow()

    // -------------------------------------
    //              SETTERS - GETTERS
    // -------------------------------------

    fun setIsLoggedIn(boolean: Boolean){
        _isLoggedIn.value = boolean
    }

    fun setScreenState(screen : Screens){
        _screen.value = screen
    }

}
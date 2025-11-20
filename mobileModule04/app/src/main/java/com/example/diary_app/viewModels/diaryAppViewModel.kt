package com.example.diary_app.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DiaryViewModel : ViewModel(){

    enum class screens : {
        LOGIN_BUTON,
        LOGIN_CHOICE,
        DIARY
    }

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _screen = MutableStateFlow<screens>(screens.LOGIN_BUTON)
    val ScreenValue = _screen.asStateFlow()

    // -------------------------------------
    //              SETTERS - GETTERS
    // -------------------------------------

    fun setIsLoggedIn(boolean: Boolean){
        _isLoggedIn.value = boolean
    }

    fun setScreenState(screen : screens){
        _screen.value = screen
    }

    // -------------------------------------
    //             Login
    // -------------------------------------

    fun onClickLogin (){
        if (_isLoggedIn.value) setScreenState(screens.DIARY)
        else{
            setScreenState(screens.LOGIN_CHOICE)
        }
    }
}
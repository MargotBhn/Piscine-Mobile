package com.example.diary_app.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DiaryViewModel : ViewModel(){
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    // -------------------------------------
    //              SETTERS - GETTERS
    // -------------------------------------

    fun setIsLoggedIn(boolean: Boolean){
        _isLoggedIn.value = boolean
    }

    // -------------------------------------
    //             Login
    // -------------------------------------

    fun onClickLogin (){
        Log.d("login", "login clicked")
    }
}
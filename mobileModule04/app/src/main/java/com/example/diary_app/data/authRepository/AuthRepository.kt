package com.example.diary_app.data.authRepository

import com.example.diary_app.data.models.User
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class AuthRepository {

//    creates an instance of firebase auth
    private val _auth : FirebaseAuth = Firebase.auth

    fun signInWithGoogle(token: String) : User{
        val user = User("email")
        return user
    }

    fun signInWithGithub(token:String): User{
        val user = User("email")
        return user
    }
}
package com.example.diary_app.data.authRepository

import com.example.diary_app.data.models.User

class AuthRepository {
    fun signInWithGoogle(token: String) : User{
        val user = User("email")
        return user
    }

    fun signInWithGithub(token:String): User{
        val user = User("email")
        return user
    }
}
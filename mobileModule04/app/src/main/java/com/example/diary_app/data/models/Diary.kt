package com.example.diary_app.data.models

import java.time.LocalDate

data class Diary(
    val email: String,
    val date: LocalDate,
    val title : String,
    val feeling: String,
    val content: String
)
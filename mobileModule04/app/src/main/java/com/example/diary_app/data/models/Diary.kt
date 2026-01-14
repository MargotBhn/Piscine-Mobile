package com.example.diary_app.data.models

import java.util.Date

data class Diary(
    val userId: String = "",
    val date: Date = Date(),
    val title : String = "",
    val feeling: Int = 0,
    val content: String = ""
)
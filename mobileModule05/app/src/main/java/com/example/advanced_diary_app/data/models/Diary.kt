package com.example.advanced_diary_app.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Diary(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: Timestamp = Timestamp.now(),
    val title : String = "",
    val feeling: Int = 1,
    val content: String = "",
    val mail: String = ""
){
    init {
        require(feeling in 1..5){ "Feeling must be between 1 and 5" }
        require(title.length <= 60) { "Title must be 60 characters max" }
        require(content.length <= 10000) { "Content must be 10000 characters max" }
    }
}
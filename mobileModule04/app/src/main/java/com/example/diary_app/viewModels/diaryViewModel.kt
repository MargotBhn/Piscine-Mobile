package com.example.diary_app.viewModels

import androidx.lifecycle.ViewModel
import com.example.diary_app.data.models.Diary
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DiaryViewModel(private val userId: String? = null) : ViewModel(){

    private var _diaryEntries = MutableStateFlow<List<Diary>>(emptyList())
    var diaryList = _diaryEntries.asStateFlow()

    private val db = Firebase.firestore

    init {
        if (userId != null) {
            try {
                subscribeToDiaryUpdates(userId)
            }
            catch  (e : Exception){
                println("Error on reading firebase : $e")
            }
        }
    }

    private fun subscribeToDiaryUpdates(userId: String) : List<Diary>{
        println("userId = $userId")

        db.collection("Diary")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null){
                    println("Error on reading database : ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null){
                    val entries = snapshot.toObjects(Diary::class.java)
                    _diaryEntries.value = entries
                }
            }
        return emptyList()
    }


}
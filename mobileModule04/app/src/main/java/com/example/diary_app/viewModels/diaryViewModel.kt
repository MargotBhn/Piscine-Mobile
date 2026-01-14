package com.example.diary_app.viewModels

import androidx.lifecycle.ViewModel
import com.example.diary_app.data.models.Diary
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DiaryViewModel() : ViewModel(){

    private var _diaryEntries = MutableStateFlow<List<Diary>>(emptyList())
    var diaryList = _diaryEntries.asStateFlow()

    private val db = Firebase.firestore

    init {
        try {
            getDiaryList()
        }
        catch  (e : Exception){
            println("Error on reading firebase : $e")
        }
    }

    private fun getDiaryList() : List<Diary>{


        db.collection("Diary")
            .addSnapshotListener { value, error ->
                if (error != null){
                    return@addSnapshotListener
                }
                if (value != null){
                    _diaryEntries.value = value.toObjects()
                }
            }
        return emptyList()
    }

    
}
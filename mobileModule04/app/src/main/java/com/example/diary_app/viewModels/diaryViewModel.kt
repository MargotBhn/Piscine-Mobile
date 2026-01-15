package com.example.diary_app.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.diary_app.data.models.Diary
import com.google.firebase.Firebase
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DiaryViewModel() : ViewModel(){

    private var _diaryEntries = MutableStateFlow<List<Diary>>(emptyList())
    var diaryList = _diaryEntries.asStateFlow()

    private val db = Firebase.firestore
    private var listenerRegistration: ListenerRegistration? = null


    fun loadUserDiary(userId : String){
        listenerRegistration?.remove()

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

    }

    // ajoute a la fonction de base onCleared du viewmodel un clear du listener
    // afin de ne pas avoir de fuites de memoire
    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }


}
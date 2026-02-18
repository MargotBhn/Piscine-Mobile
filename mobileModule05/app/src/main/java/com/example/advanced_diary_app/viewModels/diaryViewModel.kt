package com.example.advanced_diary_app.viewModels

import androidx.lifecycle.ViewModel
import com.example.advanced_diary_app.data.models.Diary
import com.google.firebase.Firebase
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DiaryViewModel() : ViewModel(){

    private var _diaryEntries = MutableStateFlow<List<Diary>>(emptyList())
    var diaryList = _diaryEntries.asStateFlow()

    private val db = Firebase.firestore
    private var listenerRegistration: ListenerRegistration? = null


    private val _snackBarErrorMessage = MutableStateFlow<String?>(null)
    var snackBarErrorMessage = _snackBarErrorMessage.asStateFlow()

    private val  _isLoading= MutableStateFlow<Boolean>(false)
    val isLoading = _isLoading.asStateFlow()

    private val _profilePageSelected = MutableStateFlow(true)
    val profilePageSelected = _profilePageSelected.asStateFlow()

    fun setSnackBarErrorMessage(value : String) {
        _snackBarErrorMessage.value = value
    }

    fun clearSnackBarError(){
        _snackBarErrorMessage.value = null
    }
    fun setIsLoading(value : Boolean){
        _isLoading.value = value
    }


    fun loadUserDiary(userId : String){
        listenerRegistration?.remove()

        db.collection("Diary")
            .whereEqualTo("userId", userId)
            .orderBy("date", Query.Direction.DESCENDING)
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

    fun validateForm(entry : Diary) : Boolean{
        if (entry.title.isEmpty() || entry.title.length >60){
            setSnackBarErrorMessage("Title must be between 1 and 60 characters")
            return false
        }
        if (entry.content.isEmpty() || entry.content.length > 1000){
            setSnackBarErrorMessage("Content must be between 1 and 1000 characters")
            return false
        }
        if (entry.userId.isEmpty()) {
            setSnackBarErrorMessage("User not found")
            return false
        }

        return true

    }

    fun deleteEntry(entryId : String, onSuccess : () -> Unit){
        setIsLoading(true)
        db.collection("Diary")
            .document(entryId)
            .delete()
            .addOnSuccessListener {
                setIsLoading(false)
                onSuccess()
            }
            .addOnFailureListener { e->
                setIsLoading(false)
                setSnackBarErrorMessage(e.message?: "Unknown error")
            }
    }

    fun addEntry(entry : Diary, onSuccess : () -> Unit){
        setIsLoading(true)
        if (!validateForm(entry)){
            setIsLoading(false)
            return
        }
        db.collection("Diary")
            .add(entry)
            .addOnSuccessListener {
                setIsLoading(false)
                onSuccess()
            }
            .addOnFailureListener { e->
                setIsLoading(false)
                setSnackBarErrorMessage(e.message?: "Unknown error")
            }
    }


    // ajoute a la fonction de base onCleared du viewmodel un clear du listener
    // afin de ne pas avoir de fuites de memoire
    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }

    fun setProfilePageSelected(bool: Boolean){
        _profilePageSelected.value = bool
    }





}
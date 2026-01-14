package com.example.diary_app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.diary_app.viewModels.AuthViewModel
import com.example.diary_app.viewModels.DiaryViewModel
import androidx.compose.foundation.lazy.items


@Composable
fun Diary(authViewModel: AuthViewModel, diaryViewModel : DiaryViewModel = viewModel()){

    val user by authViewModel.user.collectAsStateWithLifecycle()
    if (user?.email == null){
        authViewModel.setError("Error : Email cannot be null")
        authViewModel.setScreenState(AuthViewModel.Screens.LOGIN_CHOICE)
    }

    val diary by diaryViewModel.diaryList.collectAsStateWithLifecycle()
    Button(
        onClick = { authViewModel.logout() }
    ) {
        Text(
            text="Logout"
        )

    }

    val paddingValues = null
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
         verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
            items(diary){ entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text ="mail =  ${entry.email}")
                    Text(text = "title ${entry.title}")
                    Text(text = entry.content)
                    Text(text = entry.date.toString())
                    Text(text = entry.feeling.toString())
                }

            }
    }

//    Column(
//        modifier = Modifier.fillMaxSize(),
//        verticalArrangement = Arrangement.Center,
//        horizontalAlignment = Alignment.CenterHorizontally,
//    ) {
//
//
//        Text(text = user?.displayName ?: user?.email ?: "Unknown user")
//    }
}
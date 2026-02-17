package com.example.advanced_diary_app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.advanced_diary_app.R
import com.example.advanced_diary_app.data.models.Diary
import com.example.advanced_diary_app.ui.components.CreateNewEntry
import com.example.advanced_diary_app.ui.components.DiaryIconButton
import com.example.advanced_diary_app.ui.components.DisplayEntry
import com.example.advanced_diary_app.ui.components.ListEntries
import com.example.advanced_diary_app.ui.theme.BlancCasse
import com.example.advanced_diary_app.ui.theme.Bleu
import com.example.advanced_diary_app.ui.theme.Orange
import com.example.advanced_diary_app.viewModels.AuthViewModel
import com.example.advanced_diary_app.viewModels.DiaryViewModel


@Composable
fun Diary(authViewModel: AuthViewModel) {

    val user by authViewModel.user.collectAsStateWithLifecycle()
    var showCreateEntry by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<Diary?>(null) }

    val context = LocalContext.current


    if (user == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val diaryViewModel: DiaryViewModel = viewModel()

    // !! asserts non-null at runtime — safe here because null case returns early above
    LaunchedEffect(user!!.uid) {
        diaryViewModel.loadUserDiary(user!!.uid)
    }

    val diary by diaryViewModel.diaryList.collectAsStateWithLifecycle()


    // -------------------------------------
    //              Error Toast
    // -------------------------------------
    val currentToast = remember { mutableStateOf<Toast?>(null) }
    val snackBarError by diaryViewModel.snackBarErrorMessage.collectAsStateWithLifecycle()
    LaunchedEffect(snackBarError) {
        snackBarError?.let {
            diaryViewModel.clearSnackBarError()
            currentToast.value?.cancel()
            currentToast.value = Toast.makeText(context, snackBarError, Toast.LENGTH_SHORT)
            currentToast.value?.show()
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)

        ) {
            // -------------------------------------
            //              HEADER
            // -------------------------------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,

                ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        modifier = Modifier
                            .background(
                                color = Bleu.copy(alpha = 0.8f),
                                shape = CircleShape
                            )
                            .padding(vertical = 8.dp, horizontal = 16.dp),
                        text = user?.displayName.toString(),
                        color = BlancCasse,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                }

                DiaryIconButton(
                    onClick = { authViewModel.logout() },
                    modifier = Modifier
                        .size(40.dp),
                    icon = painterResource(id = R.drawable.logoutsvg),
                    iconColor = BlancCasse,
                    iconModifier = Modifier.size(20.dp),
                    border = BorderStroke(1.5.dp, Color.White),
                    contentDescription = "Logout",
                    backgroundColor = Bleu.copy(alpha = 0.3f),
                )

            }

            Spacer(modifier = Modifier.height(16.dp))
            // -------------------------------------
            //             List of Entries
            // -------------------------------------


            ListEntries(diary = diary, selectEntry = { selectedEntry = it })

        }
        // -------------------------------------
        //              ADD - BUTTON FLOATING
        // -------------------------------------
        DiaryIconButton(
            onClick = { showCreateEntry = true },
            modifier = Modifier
//            .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(45.dp),
            icon = painterResource(id = R.drawable.add),
            iconColor = BlancCasse,
            iconModifier = Modifier.size(24.dp),
            border = BorderStroke(2.dp, Color.White),
            contentDescription = "Add new entry",
            backgroundColor = Orange,
        )

        // -------------------------------------
        //             VIEW / DELETE - Selected entry
        // -------------------------------------
        selectedEntry?.let {
            DisplayEntry(
                entry = it,
                onDismiss = {
                    selectedEntry = null
                    diaryViewModel.setIsLoading(false)
                },
                diaryViewModel = diaryViewModel
            )
        }

        // -------------------------------------
        //             CREATE ENTRY
        // -------------------------------------

        if (showCreateEntry) {
            CreateNewEntry(
                user = user!!,
                onDismiss = {
                    showCreateEntry = false
                    diaryViewModel.setIsLoading(false)
                },
                diaryViewModel = diaryViewModel
            )
        }

    }


}
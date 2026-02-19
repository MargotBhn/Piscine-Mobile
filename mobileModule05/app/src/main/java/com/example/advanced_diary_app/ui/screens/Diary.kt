package com.example.advanced_diary_app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.advanced_diary_app.R
import com.example.advanced_diary_app.ui.components.CalendarPage
import com.example.advanced_diary_app.ui.components.DiaryIconButton
import com.example.advanced_diary_app.ui.components.ProfilePage
import com.example.advanced_diary_app.ui.theme.BlancCasse
import com.example.advanced_diary_app.ui.theme.Bleu
import com.example.advanced_diary_app.ui.theme.Orange
import com.example.advanced_diary_app.viewModels.AuthViewModel
import com.example.advanced_diary_app.viewModels.DiaryViewModel


@Composable
fun Diary(authViewModel: AuthViewModel) {

    val user by authViewModel.user.collectAsStateWithLifecycle()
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

    val diaryList by diaryViewModel.diaryList.collectAsStateWithLifecycle()
    val profilePageSelected by diaryViewModel.profilePageSelected.collectAsStateWithLifecycle()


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
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier.weight(12f)
            ) {
                if (profilePageSelected) {
                    ProfilePage(
                        diaryViewModel = diaryViewModel,
                        authViewModel = authViewModel,
                        diaryList = diaryList,
                        user = user!!
                    )
                } else {
                    CalendarPage(diaryViewModel = diaryViewModel)
                }
            }


            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically

            ) {

                DiaryIconButton(
                    onClick = { diaryViewModel.setProfilePageSelected(true) },
                    modifier = Modifier
                        .size(40.dp),
                    icon = painterResource(id = R.drawable.person),
                    iconColor = BlancCasse,
                    iconModifier = Modifier.size(24.dp),
                    border = BorderStroke(2.dp, Color.White),
                    contentDescription = "Navigate to Profile",
                    backgroundColor = Bleu,
                )

                DiaryIconButton(
                    onClick = { diaryViewModel.setProfilePageSelected(false) },
                    modifier = Modifier
                        .size(40.dp),
                    icon = painterResource(id = R.drawable.calendar_month),
                    iconColor = BlancCasse,
                    iconModifier = Modifier.size(24.dp),
                    border = BorderStroke(2.dp, Color.White),
                    contentDescription = "Navigate to Agenda",
                    backgroundColor = Bleu,
                )
            }
        }
    }
}

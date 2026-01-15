package com.example.diary_app.ui.screens

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.diary_app.R
import com.example.diary_app.data.models.Diary
import com.example.diary_app.data.models.Feeling
import com.example.diary_app.ui.components.DiaryIconButton
import com.example.diary_app.ui.theme.BlancCasse
import com.example.diary_app.ui.theme.Bleu
import com.example.diary_app.ui.theme.Orange
import com.example.diary_app.viewModels.AuthViewModel
import com.example.diary_app.viewModels.DiaryViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale


@Composable
fun Diary(authViewModel: AuthViewModel) {

    val user by authViewModel.user.collectAsStateWithLifecycle()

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

    LaunchedEffect(user!!.uid) {
        diaryViewModel.loadUserDiary(user!!.uid)
    }

    val diary by diaryViewModel.diaryList.collectAsStateWithLifecycle()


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
            // -------------------------------------
            //              CONTENT
            // -------------------------------------

            LazyColumn(
                contentPadding = PaddingValues(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                items(diary) { entry ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .height(100.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(color = BlancCasse),

                        ) {
                        val feeling = Feeling.fromFirebaseValue(entry.feeling)
                        val formatedDate =
                            SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).format(entry.date)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center

                        ) {
                            Text(text = formatedDate)
                        }


                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally

                            ) {
                                feeling?.let {
                                    Icon(
                                        modifier = Modifier.size(50.dp),
                                        painter = painterResource(feeling.icon),
                                        contentDescription = feeling.label,
                                        tint = feeling.color
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(2f)
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = entry.title)
                            }


                        }
//                            Spacer(
//                                modifier = Modifier
//                                    .width(1.dp)
//                                    .fillMaxHeight()
//                                    .background(Orange)
//                            )


                    }

                }
            }
        }
        // -------------------------------------
        //              ADD BUTTON FLOATING
        // -------------------------------------

        DiaryIconButton(
            onClick = { },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(45.dp),
            icon = painterResource(id = R.drawable.add),
            iconColor = BlancCasse,
            iconModifier = Modifier.size(24.dp),
            border = BorderStroke(2.dp, Color.White),
            contentDescription = "Add new entry",
            backgroundColor = Orange,
        )
    }
}
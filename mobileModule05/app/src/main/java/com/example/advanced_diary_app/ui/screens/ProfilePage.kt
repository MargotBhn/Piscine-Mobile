package com.example.advanced_diary_app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.advanced_diary_app.R
import com.example.advanced_diary_app.data.models.Diary
import com.example.advanced_diary_app.ui.components.CreateNewEntry
import com.example.advanced_diary_app.ui.components.DiaryIconButton
import com.example.advanced_diary_app.ui.components.DisplayEntry
import com.example.advanced_diary_app.ui.components.FeelingsPercentages
import com.example.advanced_diary_app.ui.components.ListEntries
import com.example.advanced_diary_app.ui.theme.BlancCasse
import com.example.advanced_diary_app.ui.theme.Bleu
import com.example.advanced_diary_app.ui.theme.Orange
import com.example.advanced_diary_app.viewModels.AuthViewModel
import com.example.advanced_diary_app.viewModels.DiaryViewModel
import com.google.firebase.auth.FirebaseUser

@Composable
fun ProfilePage(
    diaryViewModel: DiaryViewModel,
    authViewModel: AuthViewModel,
    diaryList: List<Diary>,
    user: FirebaseUser
) {

    var showCreateEntry by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<Diary?>(null) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // -------------------------------------
            //              HEADER
            // -------------------------------------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 30.dp, horizontal = 16.dp),
            ) {

                DiaryIconButton(
                    onClick = { showCreateEntry = true },
                    modifier = Modifier
                        .size(40.dp)
                        .aspectRatio(1f)
                        .weight(1f),
                    icon = painterResource(id = R.drawable.add),
                    iconColor = BlancCasse,
                    iconModifier = Modifier.size(24.dp),
                    border = BorderStroke(2.dp, Color.White),
                    contentDescription = "Add new entry",
                    backgroundColor = Orange,
                )

                Text(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .background(
                            color = Bleu.copy(alpha = 0.8f),
                            shape = CircleShape
                        )
                        .padding(5.dp)
                        .weight(4f),
                    text = user.displayName.toString(),
                    color = BlancCasse,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                DiaryIconButton(
                    onClick = { authViewModel.logout() },
                    modifier = Modifier
                        .size(40.dp)
                        .aspectRatio(1f)
                        .weight(1f),
                    icon = painterResource(id = R.drawable.logoutsvg),
                    iconColor = BlancCasse,
                    iconModifier = Modifier.size(20.dp),
                    border = BorderStroke(1.5.dp, Color.White),
                    contentDescription = "Logout",
                    backgroundColor = Bleu.copy(alpha = 0.3f),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // -------------------------------------
                //          Feelings Stats
                // -------------------------------------

                Row(
                    modifier = Modifier
                        .weight(1f)

                ) {
                    if (diaryList.isNotEmpty()) {
                        FeelingsPercentages(entries = diaryList)
                    }
                }

                // -------------------------------------
                //             List of Entries
                // -------------------------------------
                Row(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .weight(1f)
                ) {
                    if (diaryList.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(10.dp, Color.Black.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                                    .background(Color.Black.copy(alpha = 0.5f)),

                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = "Your last diary entries",
                                    fontSize = 20.sp,
                                    color = BlancCasse,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            ListEntries(
                                diary = if (diaryList.size == 1) diaryList.subList(
                                    0,
                                    1
                                ) else diaryList.subList(0, 2),
                                selectEntry = { selectedEntry = it },
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )

                        }
                    }
                }

            }
        }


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
                user = user,
                onDismiss = {
                    showCreateEntry = false
                    diaryViewModel.setIsLoading(false)
                },
                diaryViewModel = diaryViewModel
            )
        }
    }

}
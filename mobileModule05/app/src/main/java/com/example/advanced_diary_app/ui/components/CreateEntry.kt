package com.example.advanced_diary_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.advanced_diary_app.data.models.Diary
import com.example.advanced_diary_app.data.models.Feeling
import com.example.advanced_diary_app.ui.theme.BlancCasse
import com.example.advanced_diary_app.ui.theme.Bleu
import com.example.advanced_diary_app.ui.theme.ErrorRed
import com.example.advanced_diary_app.viewModels.DiaryViewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser


@Composable
fun CreateNewEntry(
    user: FirebaseUser,
    onDismiss: () -> Unit,
    diaryViewModel: DiaryViewModel
) {

    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(Timestamp.now()) }
    var feeling by remember { mutableIntStateOf(3) }
    var content by remember { mutableStateOf("") }

    val listFeelings = listOf(1, 2, 3, 4, 5)
    val getFeelingIcon = { feelingId: Int ->
        Feeling.fromFirebaseValue(feelingId)
    }

    val isLoading by diaryViewModel.isLoading.collectAsStateWithLifecycle()



    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BlancCasse),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = title,
                    onValueChange = {
                        if (it.length <= 60) title = it
                    },
                    label = { Text("Title") },
                    shape = RoundedCornerShape(12.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Absolute.SpaceEvenly
                ) {
                    listFeelings.forEach { option ->
                        Column() {

                            val feelingIcon = getFeelingIcon(option)
                            feelingIcon?.let {
                                Icon(
                                    modifier = Modifier.size(50.dp),
                                    painter = painterResource(feelingIcon.icon),
                                    contentDescription = feelingIcon.label,
                                    tint = feelingIcon.color
                                )
                            }
                            RadioButton(
                                selected = feeling == option,
                                onClick = {
                                    feeling = option
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = getFeelingIcon(option)?.color ?: Bleu
                                )
                            )
                        }
                    }

                }
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    value = content,
                    onValueChange = {
                        if (it.length <= 1000) content = it

                    },
                    label = { Text("Text") },
                    shape = RoundedCornerShape(12.dp),
                )


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DiaryPrimaryButton(
                        modifier = Modifier.weight(1f),
                        text = "Cancel",
                        onClick = {
                            onDismiss()
                        },
                        textColor = ErrorRed,
                        backgroundColor = BlancCasse,
                        borderStroke = BorderStroke(1.dp, ErrorRed)
                    )
                    DiaryPrimaryButton(
                        modifier = Modifier.weight(1f),
                        text = "Save",
                        onClick = {
                            val diary = Diary(
                                userId = user.uid,
                                title = title,
                                date = date,
                                feeling = feeling,
                                content = content,
                                mail = user.email ?: ""
                            )

                            diaryViewModel.addEntry(diary, onDismiss)
                        },
                        enabled = !isLoading
                    )


                }

            }
        }
    }
}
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.advanced_diary_app.data.models.Diary
import com.example.advanced_diary_app.data.models.Feeling
import com.example.advanced_diary_app.ui.theme.BlancCasse
import com.example.advanced_diary_app.ui.theme.Bleu
import com.example.advanced_diary_app.ui.theme.ErrorRed
import com.example.advanced_diary_app.viewModels.DiaryViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DisplayEntry(
    entry: Diary,
    onDismiss: () -> Unit,
    diaryViewModel: DiaryViewModel
) {
    println("INSIDE DISAPLY ENTRY, entry = $entry")
    val feeling = Feeling.fromFirebaseValue(entry.feeling)
    val formatedDate =
        SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).format(entry.date.toDate())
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
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Date
                Text(
                    text = formatedDate,
                    fontSize = 13.sp,
                    color = Bleu.copy(alpha = 0.6f)
                )

                // Title
                Text(
                    text = entry.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Bleu
                )

                // Feeling
                feeling?.let { feeling ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(32.dp),
                            painter = painterResource(feeling.icon),
                            contentDescription = feeling.label,
                            tint = feeling.color
                        )
                        Text(
                            text = feeling.label,
                            fontSize = 14.sp,
                            color = feeling.color,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }


                HorizontalDivider(color = Bleu.copy(alpha = 0.1f))

                // content
                Text(
                    text = entry.content,
                    fontSize = 15.sp,
                    color = Color.DarkGray,
                    lineHeight = 22.sp
                )

                // Boutons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DiaryPrimaryButton(
                        text = "Delete",
                        onClick = {
                            diaryViewModel.deleteEntry(
                                entry.id, onSuccess = onDismiss
                            )
                        },
                        modifier = Modifier.weight(1f),
                        textColor = ErrorRed,
                        backgroundColor = BlancCasse,
                        borderStroke = BorderStroke(1.dp, ErrorRed),
                        enabled = !isLoading
                    )
                    DiaryPrimaryButton(
                        text = "Close",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
package com.example.advanced_diary_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.advanced_diary_app.data.models.Diary
import com.example.advanced_diary_app.data.models.Feeling
import com.example.advanced_diary_app.ui.theme.BlancCasse
import com.example.advanced_diary_app.ui.theme.Bleu
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ListEntries(
    diary : List<Diary>,
    selectEntry : (Diary) -> Unit,
    modifier: Modifier = Modifier
){

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
//        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(diary) { entry ->
            Row(
                modifier = Modifier
                    .padding(10.dp)
                    .fillMaxSize()
                    .height(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color = BlancCasse)
                    .clickable(onClick = {
                        selectEntry(entry)
                    }),
            ) {
                val feeling = Feeling.fromFirebaseValue(entry.feeling)
                val formatedDate =
                    SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).format(entry.date.toDate())

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally

                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),

                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = formatedDate,
                            fontSize = 14.sp,
                            color = Bleu
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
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
                }
                Column(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = entry.title,
                        textAlign = TextAlign.Center,
                        color = Bleu
                    )
                }
            }
        }
    }


}
package com.example.advanced_diary_app.ui.components

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.advanced_diary_app.data.models.Diary
import com.example.advanced_diary_app.data.models.Feeling
import com.example.advanced_diary_app.ui.theme.BlancCasse
import com.example.advanced_diary_app.ui.theme.Bleu
import kotlin.math.round

@Composable
fun FeelingsPercentages(entries: List<Diary>) {

    val totalEntries = entries.size
    val terriblePercent = round(entries.count { it.feeling == 1 }.toDouble() * 100 / totalEntries)
    val badPercent = round(entries.count { it.feeling == 2 }.toDouble()  * 100 / totalEntries)
    val neutralPercent = round(entries.count { it.feeling == 3 }.toDouble()  * 100 / totalEntries)
    val goodPercent = round(entries.count { it.feeling == 4 }.toDouble()  * 100 / totalEntries)
    val excellentPercent = round(entries.count { it.feeling == 5 }.toDouble()  * 100 / totalEntries)

    val totalEntriesText = if (entries.size == 1)  "You have a total of 1 entry" else "You have a total of $totalEntries entries"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .border(10.dp, Color.Black.copy(alpha = 0.5f))
            .padding(10.dp),

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = totalEntriesText,
                fontSize = 20.sp,
                color = BlancCasse,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceAround
        ) {
            for (feeling in Feeling.entries) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,

                ) {
                    Icon(
                        modifier = Modifier
                            .padding( horizontal =  20.dp, vertical = 3.dp)
                            .size(50.dp),
                        painter = painterResource(feeling.icon),
                        contentDescription = feeling.label,
                        tint = feeling.color
                    )

                    when (feeling.label) {
                        "Excellent" -> DisplayPercentText(excellentPercent.toInt().toString() + "%")
                        "Satisfied" -> DisplayPercentText(goodPercent.toInt().toString() + "%")
                        "Neutral" -> DisplayPercentText(neutralPercent.toInt().toString() + "%")
                        "Dissatisfied" -> DisplayPercentText(badPercent.toInt().toString() + "%")
                        "Terrible" -> DisplayPercentText(terriblePercent.toInt().toString() + "%")
                    }

                }
            }
        }
    }
}

@Composable
fun DisplayPercentText(label: String){
    Text(
        modifier = Modifier
            .padding(horizontal = 10.dp),
        text = label,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = BlancCasse
    )
}
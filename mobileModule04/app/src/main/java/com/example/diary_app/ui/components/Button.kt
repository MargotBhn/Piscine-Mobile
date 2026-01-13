package com.example.diary_app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DiaryPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textModifier : Modifier = Modifier,
    fontSize : TextUnit = 16.sp,
    fontFamily: FontFamily = FontFamily.Default,
    contentPadding: PaddingValues = PaddingValues(16.dp)
){
    Button(
        onClick = onClick,
        modifier = modifier,
        contentPadding = contentPadding

    ){
        Text(
            text = text,
            modifier = textModifier,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            fontFamily = fontFamily

        )
    }

}
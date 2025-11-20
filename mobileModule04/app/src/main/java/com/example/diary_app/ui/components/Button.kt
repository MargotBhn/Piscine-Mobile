package com.example.diary_app.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

@Composable
fun DiaryPrimaryButton(
    text: String,
    onClick: () -> Unit,
    buttonModifier: Modifier = Modifier,
    textModifier : Modifier = Modifier
){
    Button(
        onClick = onClick,
        modifier = buttonModifier
    ){
        Text(
            text = text,
            modifier = textModifier,
            fontWeight = FontWeight.Bold
        )
    }

}
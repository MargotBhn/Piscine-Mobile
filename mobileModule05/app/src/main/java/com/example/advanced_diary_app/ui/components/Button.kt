package com.example.advanced_diary_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.advanced_diary_app.ui.theme.BlancCasse
import com.example.advanced_diary_app.ui.theme.Bleu

@Composable
fun DiaryPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textModifier : Modifier = Modifier,
    fontSize : TextUnit = 16.sp,
    fontFamily: FontFamily = FontFamily.Default,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    textColor : Color = BlancCasse,
    backgroundColor : Color = Bleu,
    borderStroke: BorderStroke? = null,
    enabled: Boolean = true
){
    Button(
        onClick = onClick,
        modifier = modifier,
        contentPadding = contentPadding,
        border = borderStroke,
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor
        ),
        enabled = enabled

    ){
        Text(
            text = text,
            modifier = textModifier,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            fontFamily = fontFamily,
            color = textColor

        )
    }

}